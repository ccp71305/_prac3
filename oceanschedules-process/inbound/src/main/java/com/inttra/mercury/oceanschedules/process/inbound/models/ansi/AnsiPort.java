package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * An ANSI representation of a Location (port)
 */
@Data
@NoArgsConstructor
public class AnsiPort implements Serializable{
    private String portTypeId;
    private String unLocCode;
    private String name;
    private String countryCode;
    private List<AnsiDate> dates;
}


