package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FormatType {
    private String name;
    private String version;
    private String release;
}
