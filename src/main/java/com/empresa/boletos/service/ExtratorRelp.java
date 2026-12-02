package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

public final class ExtratorRelp extends ExtratorDasBase {
    @Override protected TipoParcelamento tipo() { return TipoParcelamento.RELP; }
}
