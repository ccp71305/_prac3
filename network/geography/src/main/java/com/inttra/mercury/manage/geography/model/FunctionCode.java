package com.inttra.mercury.manage.geography.model;

import lombok.Getter;

public enum FunctionCode {
    RoadTerminal("roadTerminal"),
    Port("port"),
    Airport("airport"),
    PostExchangeOffice("postExchangeOffice"),
    Seaport("seaport");

    @Getter
    private String code;

    private FunctionCode(String code) {
        this.code = code;
    }
}
