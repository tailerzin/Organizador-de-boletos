package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.DocumentoFiscal;
import com.empresa.boletos.model.Empresa;
import com.empresa.boletos.model.TipoParcelamento;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ProcessamentoService {
    private final EmpresaRepository empresaRepository;
    private final PdfTextExtractor extractor;
    private final DocumentParser parser;
    private final FileOrganizer organizer;

    public ProcessamentoService(EmpresaRepository empresaRepository, PdfTextExtractor extractor,
                                DocumentParser parser, FileOrganizer organizer) {
        this.empresaRepository = empresaRepository;
        this.extractor = extractor;
        this.parser = parser;
        this.organizer = organizer;
    }

    public static class Resumo {
        public int totalArquivos;
        public int identificados;
        public int naoIdentificados;
        public int comErro;
        public int comAviso;
    }

    public Resumo processarPasta(Path pastaEntrada, Consumer<String> logger) throws IOException {
        Resumo resumo = new Resumo();
        List<Path> pdfs = listarPdfs(pastaEntrada);
        resumo.totalArquivos = pdfs.size();
        logger.accept(pdfs.size() + " arquivo(s) PDF encontrado(s) em " + pastaEntrada);

        for (Path pdfPath : pdfs) {
            try {
                processarArquivo(pdfPath, resumo, logger);
            } catch (Exception e) {
                resumo.comErro++;
                logger.accept("ERRO ao processar " + pdfPath.getFileName() + ": " + e.getMessage()
                        + " (arquivo mantido na pasta de entrada)");
            }
        }
        logger.accept(String.format(
                "Concluído. Identificados: %d | Não identificados: %d | Com aviso: %d | Erros: %d",
                resumo.identificados, resumo.naoIdentificados, resumo.comAviso, resumo.comErro));
        return resumo;
    }

    private void processarArquivo(Path pdfPath, Resumo resumo, Consumer<String> logger) throws IOException {
        logger.accept("Processando: " + pdfPath.getFileName());
        DocumentoFiscal doc = new DocumentoFiscal();
        doc.setArquivoOriginal(pdfPath);

        PdfTextExtractor.Resultado resultado = extractor.extrair(pdfPath.toFile());
        doc.setTextoViaOcr(resultado.viaOcr);
        if (resultado.viaOcr) logger.accept("  -> texto extraído via OCR (PDF parece escaneado)");

        DocumentoExtraido extraido = parser.extrair(resultado.texto);
        doc.setExtraido(extraido);
        List<String> avisos = new ArrayList<>(extraido.avisos());
        List<Empresa> candidatos = buscarCandidatos(extraido, resultado.texto);
        Empresa empresa = escolherCandidato(candidatos, extraido, avisos);
        doc.setEmpresa(empresa);
        if (empresa != null) doc.setNomeParaArquivo(empresaRepository.getNomeCanonico(empresa));

        for (String aviso : avisos) logger.accept("  -> ATENÇÃO: " + aviso);
        if (!avisos.isEmpty()) resumo.comAviso++;

        if (empresa == null) {
            resumo.naoIdentificados++;
            logger.accept("  -> NÃO identificado por CNPJ ou nome");
        } else {
            resumo.identificados++;
            String tributoExibido = extraido.tipo() != null
                    ? extraido.tipo().getRotulo() : empresa.getTributo();
            logger.accept("  -> identificado: " + empresa.getNome() + " (" + tributoExibido + ")");
        }

        Path destino = organizer.organizar(doc);
        logger.accept("  -> movido para: " + destino);
    }

    private List<Empresa> buscarCandidatos(DocumentoExtraido extraido, String texto) {
        // CNPJ é a chave principal; procura pelo nome só quando o texto não trouxe CNPJ utilizável.
        List<Empresa> porCnpj = new ArrayList<>();
        for (String cnpj : extraido.cnpjs()) {
            for (Empresa empresa : empresaRepository.buscarTodasPorCnpj(cnpj)) {
                if (!porCnpj.contains(empresa)) porCnpj.add(empresa);
            }
        }
        if (!porCnpj.isEmpty()) return porCnpj;
        return empresaRepository.buscarTodasPorNomeNoTexto(texto);
    }

    private Empresa escolherCandidato(List<Empresa> candidatos, DocumentoExtraido extraido,
                                      List<String> avisos) {
        if (candidatos.isEmpty()) return null;

        // Primeiro restringe pelo número do acordo, depois pelo tipo lido no próprio documento.
        List<Empresa> atuais = new ArrayList<>(candidatos);
        if (extraido.acordo() != null) {
            String acordoPdf = digitos(extraido.acordo());
            List<Empresa> porAcordo = atuais.stream()
                    .filter(e -> !digitos(e.getNumeroParcelamento()).isEmpty()
                            && acordoPdf.equals(digitos(e.getNumeroParcelamento())))
                    .toList();
            if (!porAcordo.isEmpty()) atuais = new ArrayList<>(porAcordo);
        }

        if (extraido.tipo() != null) {
            List<Empresa> porTipo = atuais.stream()
                    .filter(e -> tipoPlanilhaCorresponde(e.getTributo(), extraido.tipo()))
                    .toList();
            if (!porTipo.isEmpty()) {
                atuais = new ArrayList<>(porTipo);
            } else {
                boolean existeLinhaDoTipo = candidatos.stream()
                        .anyMatch(e -> tipoPlanilhaCorresponde(e.getTributo(), extraido.tipo()));
                if (!existeLinhaDoTipo) avisos.add("tipo " + extraido.tipo().getRotulo()
                        + " reconhecido no PDF, mas sem linha correspondente na planilha");
            }
        }

        if (atuais.size() == 1) return atuais.get(0);
        if (todosMesmoCnpj(atuais)) {
            avisos.add("desempate da linha da planilha inconclusivo; usada a primeira linha da empresa");
            return atuais.get(0);
        }
        avisos.add("mais de uma empresa corresponde ao documento; identificação omitida");
        return null;
    }

    private boolean tipoPlanilhaCorresponde(String tributo, TipoParcelamento tipo) {
        if (tributo == null || tipo == null) return false;
        String planilha = normalizar(tributo);
        String esperado = normalizar(tipo.getRotulo());
        if (tipo == TipoParcelamento.SIMPLES_NACIONAL) {
            return planilha.equals(esperado) || planilha.equals("SIMPLESNACIONAL");
        }
        return planilha.equals(esperado);
    }

    private boolean todosMesmoCnpj(List<Empresa> empresas) {
        if (empresas.isEmpty()) return false;
        String cnpj = empresas.get(0).getCnpj();
        if (cnpj.isBlank()) return false;
        return empresas.stream().allMatch(e -> cnpj.equals(e.getCnpj()));
    }

    private String digitos(String valor) {
        return valor == null ? "" : valor.replaceAll("[^0-9]", "");
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toUpperCase(java.util.Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }

    private List<Path> listarPdfs(Path pasta) throws IOException {
        List<Path> lista = new ArrayList<>();
        if (!Files.exists(pasta)) return lista;
        try (var stream = Files.list(pasta)) {
            stream.filter(p -> p.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))
                    .sorted().forEach(lista::add);
        }
        return lista;
    }
}
