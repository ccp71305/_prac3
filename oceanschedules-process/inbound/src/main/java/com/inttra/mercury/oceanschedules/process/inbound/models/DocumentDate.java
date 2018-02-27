package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Holds a Document Date Object POJO
 */
@Data
@NoArgsConstructor
public class DocumentDate implements Serializable {
    private String dateFormatId;
    private String dateValue;
}


