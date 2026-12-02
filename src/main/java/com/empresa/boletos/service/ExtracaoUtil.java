package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ExtracaoUtil {
    // Padrões compartilhados pelas classes extratoras, para manter cada regra em um só lugar.
    static final String DATA = "(\\d{2})/(\\d{2})/(\\d{4})";
    static final Pattern CABECALHO_DAS = Pattern.compile(
            "(?iu)Documento\\s+de\\s+Arrecada\\S*\\s+do\\s+Simples\\s+Nacional");
    static final Pattern CODIGO_DAS = Pattern.compile(
            "(?iu)DAS\\s+(?:de|do)\\s+(?:Parcelamento\\s+)?(PARC[A-Z]+|RELP[A-Z]*)");
    static final Pattern NUMERO_PARCELAMENTO_DAS = Pattern.compile(
            "(?iu)N[uú]mero\\s+do\\s+Parcelamento\\s*:\\s*(\\d+)");
    static final Pattern PARCELA_DAS = Pattern.compile(
            "(?iu)Parcela\\s*:\\s*(\\d{1,3})\\s*/\\s*(\\d{1,3})");
    static final Pattern NUMERO_SISPAR = Pattern.compile("(?iu)SISPAR\\s*:\\s*(\\d{5,})");
    static final Pattern ACORDO_ESTADUAL = Pattern.compile(
            "(?iu)TIPO\\s+14\\s+N[º°o]?\\.?\\s*([0-9][0-9.\\-]{8,30})");
    static final Pattern PARCELA_CAMPO_13 = Pattern.compile("(?m)^\\s*(\\d{1,3})\\s+(\\d{4})\\s+\\*+\\s*$");
    static final Pattern TOTAL_PARCELAS = Pattern.compile(
            "(?iu)Total\\s+de\\s+parcelas\\s*:?\\s*(\\d{1,3})");
    static final Pattern PERIODO_CLASSICO = Pattern.compile(
            "(?iu)per[ií]odo\\s+de\\s+apura[cç][aã]o\\s+" + DATA);
    static final Pattern PERIODO_LAYOUT_NOVO = Pattern.compile(
            "(?iu)per[ií]odo\\s+de\\s+apura[cç][aã]o[^\\r\\n]*[\\r\\n]+\\s*" + DATA + "\\s+" + DATA);
    private static final Pattern VENCIMENTO_DARF = Pattern.compile(
            "(?iu)DATA\\s+DE\\s+VENCIMENTO[^\\r\\n]*?" + DATA);
    private static final Pattern DATA_LIMITE_ACOLHIMENTO = Pattern.compile(
            "(?iu)data\\s+limite\\s+para\\s+acolhimento\\s*:?\\s*(\\d{2})/(\\d{2})/(\\d{4})");
    private static final Pattern VENCIMENTO_CONTEXTO = Pattern.compile(
            "(?iu)vencimento[:\\s]*(\\d{2})[/\\-](\\d{2})[/\\-](\\d{4})");
    private static final Pattern QUALQUER_DATA = Pattern.compile(
            "(\\d{2})[/\\-](\\d{2})[/\\-](\\d{4})");
    private static final Pattern VENCIMENTO_LAYOUT_NOVO = Pattern.compile(
            "(?iu)per[ií]odo\\s+de\\s+apura[cç][aã]o[^\\r\\n]*[\\r\\n]+\\s*(?:"
                    + "\\d{2}/\\d{2}/\\d{4}|[\\p{L}]+/\\d{4})\\s+" + DATA);
    private static final Pattern VENCIMENTO_ESTADUAL = Pattern.compile(DATA + "\\s+\\*{5,}");
    private static final Pattern CNPJ = Pattern.compile(
            "(?<!\\d)\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}(?!\\d)");

    private ExtracaoUtil() { }

    static TipoParcelamento tipoDas(String texto) {
        if (texto == null || !CABECALHO_DAS.matcher(texto).find()) return null;
        Matcher codigo = CODIGO_DAS.matcher(texto);
        if (!codigo.find()) return null;
        String valor = codigo.group(1).toUpperCase(Locale.ROOT);
        if (valor.startsWith("RELP")) return TipoParcelamento.RELP;
        if (valor.equals("PARCMEI")) return TipoParcelamento.MEI;
        return TipoParcelamento.SIMPLES_NACIONAL;
    }

    static String extrairPeriodo(String texto) {
        Matcher classico = PERIODO_CLASSICO.matcher(texto == null ? "" : texto);
        if (classico.find()) return formatarData(classico, 1);
        Matcher novo = PERIODO_LAYOUT_NOVO.matcher(texto == null ? "" : texto);
        return novo.find() ? formatarData(novo, 1) : null;
    }

    static String extrairVencimento(TipoParcelamento tipo, String texto) {
        String t = texto == null ? "" : texto;
        // DARF: primeiro tenta os rótulos e o layout que distinguem vencimento de período.
        Matcher dataLimite = DATA_LIMITE_ACOLHIMENTO.matcher(t);
        if (dataLimite.find()) return formatarData(dataLimite, 1);

        Matcher layoutNovo = PERIODO_LAYOUT_NOVO.matcher(t);
        if (layoutNovo.find()) return formatarData(layoutNovo, 4);

        Matcher darf = VENCIMENTO_DARF.matcher(t);
        if (darf.find()) return formatarData(darf, 1);
        Matcher novo = VENCIMENTO_LAYOUT_NOVO.matcher(t);
        if (novo.find()) return formatarData(novo, 1);
        if (tipo == TipoParcelamento.ESTADUAL) {
            Matcher estadual = VENCIMENTO_ESTADUAL.matcher(t);
            if (estadual.find()) return formatarData(estadual, 1);
        }
        // Último recurso, preservado para layouts antigos sem os rótulos acima.
        Matcher contextual = VENCIMENTO_CONTEXTO.matcher(t);
        if (contextual.find()) return formatarData(contextual, 1);
        Matcher qualquerData = QUALQUER_DATA.matcher(t);
        if (qualquerData.find()) return formatarData(qualquerData, 1);
        return null;
    }

    static List<String> cnpjs(String texto) {
        LinkedHashSet<String> encontrados = new LinkedHashSet<>();
        Matcher matcher = CNPJ.matcher(texto == null ? "" : texto);
        while (matcher.find()) encontrados.add(matcher.group().replaceAll("\\D", ""));
        return new ArrayList<>(encontrados);
    }

    static String grupo(Pattern pattern, String texto, int grupo) {
        Matcher matcher = pattern.matcher(texto == null ? "" : texto);
        return matcher.find() ? matcher.group(grupo) : null;
    }

    static Integer inteiro(String valor) {
        if (valor == null) return null;
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String formatarData(Matcher matcher, int primeiroGrupo) {
        String dia = matcher.group(primeiroGrupo);
        String mes = matcher.group(primeiroGrupo + 1);
        String ano = matcher.group(primeiroGrupo + 2);
        try {
            LocalDate.of(Integer.parseInt(ano), Integer.parseInt(mes), Integer.parseInt(dia));
            return dia + "-" + mes + "-" + ano;
        } catch (DateTimeException | NumberFormatException e) {
            return null;
        }
    }
}
