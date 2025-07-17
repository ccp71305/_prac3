package com.inttra.mercury.oceanschedules.process.common.model.external.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Voyage {
    private String voyageReference;
    private Service service;
}
