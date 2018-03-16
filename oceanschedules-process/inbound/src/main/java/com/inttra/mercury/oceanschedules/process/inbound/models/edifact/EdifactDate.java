package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * An EDIFACT representation of a Date
 */
@Getter
@Setter
@NoArgsConstructor
public class EdifactDate implements Serializable {
    private String dateFormatId;
    private String dateType;
    private String dateValue;
}