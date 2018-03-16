package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * An EDIFACT representation of a Location (port)
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactPort implements Serializable{
    private String portTypeId;
    private String unLocCode;
    private String name;
    private List<EdifactDate> dates;
}


