package com.empresa.boletos.model;

import java.util.List;

/** Dados lidos com segurança do texto do documento. Campos não reconhecidos ficam nulos. */
public record DocumentoExtraido(
        TipoParcelamento tipo,
        String acordo,
        Integer parcelaAtual,
        Integer parcelaTotal,
        String periodoApuracao,
        String vencimento,
        List<String> cnpjs,
        List<String> avisos) {

    public DocumentoExtraido {
        cnpjs = cnpjs == null ? List.of() : List.copyOf(cnpjs);
        avisos = avisos == null ? List.of() : List.copyOf(avisos);
    }
}
