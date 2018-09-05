package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An EDIFACT representation of a voayge (Actually it's a reference)
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactVoyage implements Serializable {

    private String voyageType;
    private String voyageValue;
}
