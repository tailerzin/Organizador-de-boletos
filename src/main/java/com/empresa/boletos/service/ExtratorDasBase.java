package com.empresa.boletos.service;

abstract class ExtratorDasBase extends ExtratorBase {
    @Override public boolean reconhece(String texto) {
        return ExtracaoUtil.tipoDas(texto) == tipo();
    }

    @Override protected String acordo(String texto) {
        return ExtracaoUtil.grupo(ExtracaoUtil.NUMERO_PARCELAMENTO_DAS, texto, 1);
    }

    @Override protected Integer parcelaAtual(String texto) {
        return ExtracaoUtil.inteiro(ExtracaoUtil.grupo(ExtracaoUtil.PARCELA_DAS, texto, 1));
    }

    @Override protected Integer parcelaTotal(String texto) {
        return ExtracaoUtil.inteiro(ExtracaoUtil.grupo(ExtracaoUtil.PARCELA_DAS, texto, 2));
    }
}
