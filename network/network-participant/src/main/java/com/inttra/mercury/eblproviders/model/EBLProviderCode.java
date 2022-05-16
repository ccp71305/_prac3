package com.inttra.mercury.eblproviders.model;

public enum EBLProviderCode {
    TRADELENS("TRADELENS", "TR"),
    WAVE_BL("WAVE BL", "WL"),
    CARGO_X("CargoX", "CX"),
    ESSDOCS("essDOCS", "ED"),
    BOLERO("Bolero", "BO");

    private String name;
    private String code;

    EBLProviderCode(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }
}
