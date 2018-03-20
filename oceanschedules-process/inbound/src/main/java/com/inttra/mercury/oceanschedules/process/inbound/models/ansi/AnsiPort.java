package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * An ANSI representation of a Location (port)
 */
@Getter
@Setter
@NoArgsConstructor
public class AnsiPort implements Serializable{
    private String portTypeId;
    private String unLocCode;
    private String name;
    private String countryCode;
    private List<AnsiDate> dates;
}


