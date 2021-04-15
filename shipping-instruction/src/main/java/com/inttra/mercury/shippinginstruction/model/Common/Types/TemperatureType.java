package com.inttra.mercury.shippinginstruction.model.Common.Types;

import lombok.Getter;

public enum TemperatureType {
    CEL("Centigrade"),
    FAH("Fahrenheit"),
    C("Centigrade"),
    F("Fahrenheit");

    @Getter
    private String description;

    TemperatureType(String description) {
        this.description = description;
    }
}
