package com.inttra.mercury.sefeed.outprocessor.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WatermillPublisherConfig {

    @JsonProperty
    @NotNull
    private String queueUrl;

    @JsonProperty
    private String e2openMftId;

    @JsonProperty
    private int formatId;
}
