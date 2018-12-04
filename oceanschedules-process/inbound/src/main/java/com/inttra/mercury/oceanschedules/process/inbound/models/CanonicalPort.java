package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds a CanonicalPort Object POJO
 */
@Data
@NoArgsConstructor
public class CanonicalPort implements Serializable{
    private String portType;
    private String unLocCode;
    private Integer locationId;
    private String name;
    private LocalDateTime departureDate;
    private Boolean actualDepartureIndicator;
    private LocalDateTime arrivalDate;
    private Boolean actualArrivalIndicator;
    private List<String> errors = new ArrayList<>();

    public void addError(String error) {
        errors.add(error);
    }
}


