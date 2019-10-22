package com.inttra.mercury.ums.model;

import lombok.Getter;

public enum Format {

    MultiValued("multivalued"),
    SingleValued("singlevalued"),
    String("string");

    @Getter
    private String idValue;

    private Format(String idValue) {
        this.idValue = idValue;
    }


}
