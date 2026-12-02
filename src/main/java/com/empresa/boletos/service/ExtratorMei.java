package com.empresa.boletos.service;

import com.empresa.boletos.model.TipoParcelamento;

import java.util.List;

public final class ExtratorMei extends ExtratorDasBase {
    @Override protected TipoParcelamento tipo() { return TipoParcelamento.MEI; }

    @Override protected void avisosEspecificos(String texto, List<String> avisos) {
        avisos.add("MEI reconhecido por regra sem amostra real validada");
    }
}
