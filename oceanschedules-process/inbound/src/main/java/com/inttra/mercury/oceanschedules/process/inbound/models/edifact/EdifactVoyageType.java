package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * An EDIFACT representation of a voayge (Actually it's a reference)
 */
@Data
@NoArgsConstructor
public class EdifactVoyageType implements Serializable {
    private String voyageType;
    private String voyageValue;
}

