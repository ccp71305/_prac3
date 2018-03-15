package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * An EDIFACT representation of a Location (port)
 */
@Data
@NoArgsConstructor
public class EdifactPort implements Serializable{
    private String portTypeId;
    private String unLocCode;
    private String name;
    private List<EdifactDate> dates;
}


