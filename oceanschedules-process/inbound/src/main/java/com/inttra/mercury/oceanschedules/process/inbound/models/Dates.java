package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Holds a Date Object POJO
 */
@Data
@NoArgsConstructor
public class Dates implements Serializable {
    private String dateFormatId;
    private String dateType;
    private String dateValue;
}