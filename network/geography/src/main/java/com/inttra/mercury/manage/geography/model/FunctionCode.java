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
            case "RoadTerminal":
                return RoadTerminal;
            case "port":
            case "Port":
                return Port;
            case "airport":
            case "Airport":
                return Airport;
            case "postExchangeOffice":
            case "PostExchangeOffice":
                return PostExchangeOffice;
            case "seaport":
            case "Seaport":
                return Seaport;
            case "fixedTransportFunctions":
            case "FixedTransportFunctions":
                return FixedTransportFunctions;
            case "multiModalICD":
            case "MultiModalICD":
                return MultiModalICD;
            case "railTerminal":
            case "RailTerminal":
                return RailTerminal;
            default:
                return null;
        }
    }
}
