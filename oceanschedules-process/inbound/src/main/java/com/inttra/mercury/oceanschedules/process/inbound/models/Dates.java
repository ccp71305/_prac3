package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Holds a Date Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class Dates implements Serializable {
    private String dateFormatId;
    private String dateType;
    private String dateValue;
}