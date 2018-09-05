package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An ANSI representation of a Date
 */
@Getter
@Setter
@NoArgsConstructor
public class AnsiDate implements Serializable {

    private String dateType;
    private String dateValue;
}
