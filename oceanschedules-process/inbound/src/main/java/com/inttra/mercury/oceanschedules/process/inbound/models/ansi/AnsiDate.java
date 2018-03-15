package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * An ANSI representation of a Date
 */
@Data
@NoArgsConstructor
public class AnsiDate implements Serializable {
    private String dateType;
    private String dateValue;
}