package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

import java.util.regex.Pattern;

public final class ExtratorPgfn extends ExtratorBase {
    private static final Pattern ASSINATURA = Pattern.compile("(?iu)PGFN-SISPAR");

    @Override protected TipoParcelamento tipo() { return TipoParcelamento.PGFN; }
    @Override public boolean reconhece(String texto) {
        return texto != null && ASSINATURA.matcher(texto).find();
    }
    @Override protected String acordo(String texto) {
        return ExtracaoUtil.grupo(ExtracaoUtil.NUMERO_SISPAR, texto, 1);
    }
    @Override protected Integer parcelaAtual(String texto) { return null; }
    @Override protected String periodo(String texto) { return ExtracaoUtil.extrairPeriodo(texto); }
}
