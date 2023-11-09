package com.inttra.mercury.oceanschedules.client.external.swire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import lombok.Data;

import java.util.Map;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SwireRequest {
    private String mode;
    private String delivery;
    private String origin;
    private String fromdate;
    private String todate;
}