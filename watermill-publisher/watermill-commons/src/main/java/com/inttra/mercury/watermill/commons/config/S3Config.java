package com.inttra.mercury.watermill.commons.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
@Data
public class S3Config {

    @JsonProperty
    @NotNull
    private String bucket;

}
