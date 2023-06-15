package com.inttra.mercury.manage.geography.model;

import lombok.Getter;

public enum FunctionCode {
    RoadTerminal("roadTerminal"),
    Port("port"),
    Airport("airport"),
    PostExchangeOffice("postExchangeOffice"),
    Seaport("seaport"),
    FixedTransportFunctions("fixedTransportFunctions"),
    MultiModalICD("multiModalICD"),
    RailTerminal("railTerminal");

    @Getter
    private String code;

    private FunctionCode(String code) {
        this.code = code;
    }

    public static FunctionCode fromFunctionCode(String code) {
        switch (code) {
            case "roadTerminal":
                return RoadTerminal;
            case "port":
                return Port;
            case "airport":
                return Airport;
            case "postExchangeOffice":
                return PostExchangeOffice;
            case "seaport":
                return Seaport;
            case "fixedTransportFunctions":
                return FixedTransportFunctions;
            case "multiModalICD":
                return MultiModalICD;
            case "railTerminal":
                return RailTerminal;
            default:
                throw new IllegalArgumentException("Invalid EntityTypeCode");
        }
    }
}
