package com.empresa.boletos.service;

import com.empresa.boletos.model.DocumentoExtraido;
import com.empresa.boletos.model.TipoParcelamento;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DocumentParserTest {
    private final DocumentParser parser = new DocumentParser();

    @Test
    void identificaSimplesNacionalSemConfundirComRelp() throws IOException {
        DocumentoExtraido doc = parser.extrair(fixture("simples_nacional.txt"));

        assertEquals(TipoParcelamento.SIMPLES_NACIONAL, doc.tipo());
        assertEquals("5", doc.acordo());
        assertEquals(10, doc.parcelaAtual());
        assertEquals(60, doc.parcelaTotal());
    }

    @Test
    void identificaRelpEExtraiParcelas() throws IOException {
        DocumentoExtraido doc = parser.extrair(fixture("relp.txt"));

        assertEquals(TipoParcelamento.RELP, doc.tipo());
        assertEquals("9131", doc.acordo());
        assertEquals(47, doc.parcelaAtual());
        assertEquals(72, doc.parcelaTotal());
    }

    @Test
    void identificaPgfnPorAssinaturaSisparEUsaPeriodo() {
        DocumentoExtraido doc = parser.extrair("PGFN-SISPAR: SISPAR: 1234564832\n"
                + "Período de Apuração 30/10/2026");

        assertEquals(TipoParcelamento.PGFN, doc.tipo());
        assertEquals("1234564832", doc.acordo());
        assertNull(doc.parcelaAtual());
        assertEquals("30-10-2026", doc.periodoApuracao());
    }

    @Test
    void simplificadoSemAncoraUsaPeriodoERegistraAvisoSemChutarParcela() {
        DocumentoExtraido doc = parser.extrair("DARF\nCÓDIGO DA RECEITA\n1124\n"
                + "02 PERÍODO DE APURAÇÃO\n30/11/2026\n"
                + "Observações: 08 VALOR DA MULTA\n"
                + "02110001200412544162673 09 VALOR DOS JUROS E / OU\n"
                + "10 ENCARGOS DL - 1.025/69");

        assertEquals(TipoParcelamento.SIMPLIFICADO, doc.tipo());
        assertNull(doc.parcelaAtual());
        assertEquals("30-11-2026", doc.periodoApuracao());
        assertTrue(doc.avisos().stream().anyMatch(a -> a.contains("parcela não lida")));
        assertEquals("EMPRESA Parcelamento Simplificado Periodo 30-11-2026.pdf",
                new NomeArquivoBuilder().montar("EMPRESA", doc, null));
    }

    @Test
    void reconheceEstadualSemPeriodoEExtraiVencimento() {
        DocumentoExtraido doc = parser.extrair("ARRECADAÇÃO ESTADUAL\nTIPO 14 N° 12345678901\n"
                + "2 2026 ****\nTotal de parcelas: 6\n23/10/2026 *********");

        assertEquals(TipoParcelamento.ESTADUAL, doc.tipo());
        assertNull(doc.periodoApuracao());
        assertEquals("23-10-2026", doc.vencimento());
        assertEquals(2, doc.parcelaAtual());
        assertEquals(6, doc.parcelaTotal());
    }

    @Test
    void naoReconhecidoNaoInventaTipoOuParcela() {
        DocumentoExtraido doc = parser.extrair("Documento sem assinatura fiscal conhecida");

        assertNull(doc.tipo());
        assertNull(doc.parcelaAtual());
        assertFalse(doc.avisos().isEmpty());
    }

    private String fixture(String nome) throws IOException {
        try (var input = getClass().getResourceAsStream("/fixtures/" + nome)) {
            assertNotNull(input, "fixture não encontrada: " + nome);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
