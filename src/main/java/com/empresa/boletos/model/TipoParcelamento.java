package com.empresa.boletos.model;

public enum TipoParcelamento {
    SIMPLES_NACIONAL("Simples Nacional"),
    RELP("RELP"),
    MEI("MEI"),
    PGFN("PGFN"),
    SIMPLIFICADO("Simplificado"),
    ESTADUAL("Estadual");

    private final String rotulo;

    TipoParcelamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
