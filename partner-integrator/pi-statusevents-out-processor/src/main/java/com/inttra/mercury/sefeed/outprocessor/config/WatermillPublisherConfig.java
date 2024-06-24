package com.inttra.mercury.sefeed.outprocessor.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class WatermillPublisherConfig {

    @JsonProperty
    @NotNull
    private String queueUrl;

    @JsonProperty
    private String e2openEdiId;

    @JsonProperty
    private int formatId;
}
