package com.inttra.mercury.webbl.model.subscription;

import lombok.Getter;

public enum ValueType {
    CONTEXT_CODE("Context Code");

    @Getter
    private String description;

    private ValueType(String description){
        this.description = description;
    }
}
