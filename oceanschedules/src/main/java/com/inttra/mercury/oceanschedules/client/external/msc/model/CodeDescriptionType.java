package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CodeDescriptionType {
    @JsonProperty("Code")
    private String code;

    @JsonProperty("Description")
    private String description;
}
