package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.TipoParcelamento;

import java.util.List;

/** Classifica pelas assinaturas específicas do texto e delega a extração ao primeiro tipo compatível. */
public class DocumentParser {
    private final List<ExtratorTipo> extratores;

    public DocumentParser() {
        // A ordem evita que assinaturas mais específicas caiam em classificações genéricas.
        this(List.of(
                new ExtratorPgfn(),
                new ExtratorSimplificado(),
                new ExtratorRelp(),
                new ExtratorMei(),
                new ExtratorSimplesNacional(),
                new ExtratorEstadual()));
    }

    DocumentParser(List<ExtratorTipo> extratores) {
        this.extratores = List.copyOf(extratores);
    }

    public DocumentoExtraido extrair(String texto) {
        String t = texto == null ? "" : texto;
        // O primeiro extrator cuja assinatura bate define o tipo; não se adivinha pelo nome do PDF.
        for (ExtratorTipo extrator : extratores) {
            if (extrator.reconhece(t)) return extrator.extrair(t);
        }
        return new DocumentoExtraido(null, null, null, null, null, null,
                ExtracaoUtil.cnpjs(t), List.of("tipo não reconhecido pelas palavras-chave do documento"));
    }
}
