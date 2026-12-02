package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.TipoParcelamento;

import java.util.ArrayList;
import java.util.List;

abstract class ExtratorBase implements ExtratorTipo {
    protected abstract TipoParcelamento tipo();
    protected abstract String acordo(String texto);
    protected abstract Integer parcelaAtual(String texto);
    protected Integer parcelaTotal(String texto) { return null; }
    protected String periodo(String texto) { return null; }
    protected String vencimento(String texto) { return ExtracaoUtil.extrairVencimento(tipo(), texto); }
    protected void avisosEspecificos(String texto, List<String> avisos) { }

    @Override
    public DocumentoExtraido extrair(String texto) {
        String t = texto == null ? "" : texto;
        String acordo = acordo(t);
        Integer atual = parcelaAtual(t);
        Integer total = parcelaTotal(t);
        String periodo = periodo(t);
        String vencimento = vencimento(t);
        List<String> avisos = new ArrayList<>();

        if (tipo() != TipoParcelamento.PGFN && atual == null) {
            avisos.add("parcela não lida com segurança para " + tipo().getRotulo());
        }
        if (tipo() == TipoParcelamento.SIMPLIFICADO && acordo == null) {
            avisos.add("acordo do DARF não lido com segurança; omitido do nome");
        }
        avisosEspecificos(t, avisos);

        return new DocumentoExtraido(tipo(), acordo, atual, total, periodo, vencimento,
                ExtracaoUtil.cnpjs(t), avisos);
    }
}
