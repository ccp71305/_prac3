package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Holds a Document Date Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class DocumentDate implements Serializable {
    private String dateFormatId;
    private String dateValue;
}


