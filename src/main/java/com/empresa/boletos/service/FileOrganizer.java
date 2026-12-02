package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.DocumentoFiscal;
import com.empresa.boletos.util.FilenameSanitizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Move cada PDF sem sobrescrever arquivos existentes. */
public class FileOrganizer {
    private final Path raizSaida;
    private final NomeArquivoBuilder nomeBuilder;

    public FileOrganizer(Path raizSaida) {
        this(raizSaida, new NomeArquivoBuilder());
    }

    FileOrganizer(Path raizSaida, NomeArquivoBuilder nomeBuilder) {
        this.raizSaida = raizSaida;
        this.nomeBuilder = nomeBuilder;
    }

    public Path organizar(DocumentoFiscal doc) throws IOException {
        Path pastaDestino = doc.isIdentificado()
                ? raizSaida.resolve(FilenameSanitizer.sanitizar(doc.getNomeParaArquivo()))
                : raizSaida.resolve("_NAO_IDENTIFICADO");
        Files.createDirectories(pastaDestino);

        String tributoPlanilha = doc.getEmpresa() == null ? null : doc.getEmpresa().getTributo();
        DocumentoExtraido extraido = doc.getExtraido();
        Path destino = resolverCaminhoFinal(pastaDestino, doc.getNomeParaArquivo(), extraido, tributoPlanilha);
        return Files.move(doc.getArquivoOriginal(), destino);
    }

    private Path resolverCaminhoFinal(Path pasta, String empresa, DocumentoExtraido extraido,
                                      String tributoPlanilha) {
        String nomeBase = nomeBuilder.montar(empresa, extraido, tributoPlanilha);
        Path candidato = pasta.resolve(nomeBase);
        if (!Files.exists(candidato)) return candidato;

        // Em colisão, acrescenta o vencimento; se ainda colidir, usa contador incremental.
        if (extraido != null && extraido.vencimento() != null) {
            String nomeComVencimento = nomeBuilder.montar(empresa, extraido, tributoPlanilha, true);
            Path candidatoComVencimento = pasta.resolve(nomeComVencimento);
            if (!Files.exists(candidatoComVencimento)) return candidatoComVencimento;
            return resolverComSufixoNumerico(pasta, nomeComVencimento);
        }
        return resolverComSufixoNumerico(pasta, nomeBase);
    }

    private Path resolverComSufixoNumerico(Path pasta, String nomeArquivo) {
        String base = nomeArquivo.replaceFirst("\\.pdf$", "");
        int contador = 1;
        Path alternativo;
        do {
            alternativo = pasta.resolve(base + " (" + contador + ").pdf");
            contador++;
        } while (Files.exists(alternativo));
        return alternativo;
    }
}
