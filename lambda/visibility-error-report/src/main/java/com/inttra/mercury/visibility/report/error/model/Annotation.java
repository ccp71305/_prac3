package com.inttra.mercury.visibility.report.error.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Annotation {
    String type;
    String code;
    String value;
}
