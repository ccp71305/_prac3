package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Holds a Voyage Numbers Object POJO
 */
@Data
@NoArgsConstructor
public class VoyageNumbers implements Serializable {
    private String voyageType;
    private String voyageValue;
}

