package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class Annotation {

    private String type;

    private String code;

    private String value;

    @JsonCreator
    public Annotation(@JsonProperty("type") String type,
                      @JsonProperty("code") String code,
                      @JsonProperty("value") String value) {
        this.type = type;
        this.code = code;
        this.value = value;
    }

    public String getType() {
        return type;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

}
