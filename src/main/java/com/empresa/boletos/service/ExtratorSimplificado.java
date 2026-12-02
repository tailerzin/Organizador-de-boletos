package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ExtratorSimplificado extends ExtratorBase {
    private static final Pattern ASSINATURA_DARF = Pattern.compile("(?iu)\\bDARF\\b");
    private static final Pattern CODIGO_RECEITA_1124 = Pattern.compile(
            "(?iu)C[OÓ]DIGO\\s+DA\\s+RECEITA\\s+1124\\b");

    // Mantém a âncora de referência enquanto a variante com espaço após OU não passar
    // em todos os DARFs conhecidos. Falha fechada: parcela/acordo ficam nulos e usam fallback.
    private static final Pattern ANCORA_DARF = Pattern.compile(
            "(?iu)(\\d{20,})\\s+09\\s+VALOR\\s+DOS\\s+JUROS\\s+E\\s*/\\s*OU(\\d{1,3})\\s+ENCARGOS");

    @Override protected TipoParcelamento tipo() { return TipoParcelamento.SIMPLIFICADO; }

    @Override public boolean reconhece(String texto) {
        return texto != null && ASSINATURA_DARF.matcher(texto).find()
                && CODIGO_RECEITA_1124.matcher(texto).find();
    }

    @Override protected String acordo(String texto) {
        Matcher matcher = ANCORA_DARF.matcher(texto);
        return matcher.find() ? matcher.group(1) : null;
    }

    @Override protected Integer parcelaAtual(String texto) {
        Matcher matcher = ANCORA_DARF.matcher(texto);
        return matcher.find() ? ExtracaoUtil.inteiro(matcher.group(2)) : null;
    }

    @Override protected String periodo(String texto) { return ExtracaoUtil.extrairPeriodo(texto); }
}
