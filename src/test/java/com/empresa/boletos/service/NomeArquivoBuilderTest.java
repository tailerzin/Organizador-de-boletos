package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.TipoParcelamento;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NomeArquivoBuilderTest {
    private final NomeArquivoBuilder builder = new NomeArquivoBuilder();

    @Test
    void incluiVencimentoApenasQuandoPedidoPorColisao() {
        DocumentoExtraido doc = doc(TipoParcelamento.SIMPLES_NACIONAL, "", 10, 60,
                null, "30-10-2026");

        assertEquals("EMPRESA Parcelamento Simples Nacional Parcela 10 de 60.pdf",
                builder.montar("EMPRESA", doc, null));
        assertEquals("EMPRESA Parcelamento Simples Nacional Parcela 10 de 60 Venc 30-10-2026.pdf",
                builder.montar("EMPRESA", doc, null, true));
    }

    @Test
    void usaPeriodoComoFallbackEAcrescentaFinalDoAcordo() {
        DocumentoExtraido doc = doc(TipoParcelamento.PGFN, "1234564832", null, null,
                "30-10-2026", "30-10-2026");

        assertEquals("EMPRESA Parcelamento PGFN Periodo 30-10-2026 4832.pdf",
                builder.montar("EMPRESA", doc, null));
    }

    @Test
    void usaVencimentoQuandoNaoHaParcelaNemPeriodo() {
        DocumentoExtraido doc = doc(TipoParcelamento.PGFN, null, null, null,
                null, "23-10-2026");

        assertEquals("EMPRESA Parcelamento PGFN Venc 23-10-2026.pdf",
                builder.montar("EMPRESA", doc, null));
    }

    private DocumentoExtraido doc(TipoParcelamento tipo, String acordo, Integer atual,
                                  Integer total, String periodo, String vencimento) {
        return new DocumentoExtraido(tipo, acordo, atual, total, periodo, vencimento,
                List.of(), List.of());
    }
}
