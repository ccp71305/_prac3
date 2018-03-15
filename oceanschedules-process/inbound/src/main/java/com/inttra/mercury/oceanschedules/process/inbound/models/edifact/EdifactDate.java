package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * An EDIFACT representation of a Date
 */
@Data
@NoArgsConstructor
public class EdifactDate implements Serializable {
    private String dateFormatId;
    private String dateType;
    private String dateValue;
}