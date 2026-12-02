package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ExtratorEstadual extends ExtratorBase {
    private static final Pattern ASSINATURA = Pattern.compile("(?iu)ARRECADA\\S*\\s+ESTADUAL");
    private static final Pattern TIPO_14 = Pattern.compile("(?iu)TIPO\\s+14");

    @Override protected TipoParcelamento tipo() { return TipoParcelamento.ESTADUAL; }
    @Override public boolean reconhece(String texto) {
        return texto != null && ASSINATURA.matcher(texto).find() && TIPO_14.matcher(texto).find();
    }
    @Override protected String acordo(String texto) {
        return ExtracaoUtil.grupo(ExtracaoUtil.ACORDO_ESTADUAL, texto, 1);
    }
    @Override protected Integer parcelaAtual(String texto) {
        return ExtracaoUtil.inteiro(ExtracaoUtil.grupo(ExtracaoUtil.PARCELA_CAMPO_13, texto, 1));
    }
    @Override protected Integer parcelaTotal(String texto) {
        return ExtracaoUtil.inteiro(ExtracaoUtil.grupo(ExtracaoUtil.TOTAL_PARCELAS, texto, 1));
    }
}
