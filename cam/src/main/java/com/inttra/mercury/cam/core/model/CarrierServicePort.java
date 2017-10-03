package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierServicePort {
    private Integer serviceId;
    private Integer locationId;
}
