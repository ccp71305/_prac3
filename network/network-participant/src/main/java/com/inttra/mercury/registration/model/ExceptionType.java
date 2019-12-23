
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ExceptionType {

    @JsonProperty(value = "Code")
    private String code;
    @JsonProperty(value = "Description")
    protected String description;
    @JsonProperty(value = "Severity")
    private SeverityValue severity;
    @JsonProperty(value = "Detail")
    private String detail;
}
