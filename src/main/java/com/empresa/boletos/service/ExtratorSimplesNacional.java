package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

public final class ExtratorSimplesNacional extends ExtratorDasBase {
    @Override protected TipoParcelamento tipo() { return TipoParcelamento.SIMPLES_NACIONAL; }
}
