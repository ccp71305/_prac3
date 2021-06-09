package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FormatType {
    private String name;
    private String version;
    private String release;
}
