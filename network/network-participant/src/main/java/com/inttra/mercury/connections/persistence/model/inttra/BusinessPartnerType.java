package com.inttra.mercury.connections.persistence.model.inttra;

import lombok.Getter;

public enum BusinessPartnerType {
    Default(1),
    Merger(2);

    @Getter
    private int code;

    private BusinessPartnerType(int code) {
        this.code = code;
    }
}
