package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;

public interface ExtratorTipo {
    boolean reconhece(String texto);
    DocumentoExtraido extrair(String texto);
}
