package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NetworkParticipantFunction {
    public static final String SHIPPER = "Shipper";

    private String functionCode;
}
