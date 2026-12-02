package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.TipoParcelamento;

/** Monta nomes sem acesso ao sistema de arquivos, para permitir validação unitária. */
public final class NomeArquivoBuilder {

    public String montar(String empresa, DocumentoExtraido documento, String tributoPlanilha) {
        return montar(empresa, documento, tributoPlanilha, false);
    }

    public String montar(String empresa, DocumentoExtraido documento, String tributoPlanilha,
                         boolean incluirVencimentoPorColisao) {
        String nomeEmpresa = limpar(empresa == null || empresa.isBlank() ? "SEM-IDENTIFICACAO" : empresa);
        TipoParcelamento tipo = documento == null ? null : documento.tipo();
        String rotuloTipo = tipo == null
                ? (tributoPlanilha == null || tributoPlanilha.isBlank() ? "TRIBUTO_NAO_INFORMADO" : tributoPlanilha.trim())
                : tipo.getRotulo();

        String bloco = montarBloco(tipo, documento);
        StringBuilder nome = new StringBuilder(nomeEmpresa)
                .append(" Parcelamento ").append(limpar(rotuloTipo));
        if (bloco != null) nome.append(' ').append(bloco);

        String acordo4 = ultimosDigitos(documento == null ? null : documento.acordo());
        if (acordo4 != null) nome.append(' ').append(acordo4);

        if (incluirVencimentoPorColisao && documento != null && documento.vencimento() != null
                && !("Venc " + documento.vencimento()).equals(bloco)) {
            nome.append(" Venc ").append(documento.vencimento());
        }
        return limpar(nome.toString()) + ".pdf";
    }

    private String montarBloco(TipoParcelamento tipo, DocumentoExtraido documento) {
        if (documento == null) return null;
        // Parcelamento Simplificado não informa total de parcelas nesse modelo de DARF.
        if (tipo == TipoParcelamento.SIMPLIFICADO && documento.parcelaAtual() != null) {
            return "Parcela " + documento.parcelaAtual();
        }
        if ((tipo == TipoParcelamento.SIMPLES_NACIONAL || tipo == TipoParcelamento.RELP
                || tipo == TipoParcelamento.MEI || tipo == TipoParcelamento.ESTADUAL)
                && documento.parcelaAtual() != null && documento.parcelaTotal() != null) {
            return "Parcela " + documento.parcelaAtual() + " de " + documento.parcelaTotal();
        }
        // Sem parcela reconhecida, usa período; sem período, usa vencimento. Nunca estima parcela.
        if (documento.periodoApuracao() != null) return "Periodo " + documento.periodoApuracao();
        if (documento.vencimento() != null) return "Venc " + documento.vencimento();
        return null;
    }

    private String ultimosDigitos(String acordo) {
        if (acordo == null) return null;
        String digitos = acordo.replaceAll("[^0-9]", "");
        if (digitos.length() < 3) return null;
        return digitos.substring(Math.max(0, digitos.length() - 4));
    }

    private String limpar(String texto) {
        return texto == null ? "" : texto.trim()
                .replaceAll("[\\\\/:*?\"<>|]", "")
                .replaceAll("\\s+", " ");
    }
}
