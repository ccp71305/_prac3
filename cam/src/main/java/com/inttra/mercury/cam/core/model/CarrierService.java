package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierService {
    private Integer id;
    private String name;
    private Integer carrierParticipantId;

    private List<CarrierServicePort> ports;
}
