package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An EDIFACT representation of a Location (port)
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactPort implements Serializable {

    private String portType;
    private String unLocCode;
    private String name;
    private List<EdifactDate> dates;
    private String locResponsibleAgencyCode;
}
