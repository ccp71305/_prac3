package com.inttra.mercury.oceanschedules.process.inbound.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Holds a Voyage Numbers Object POJO
 */
@Getter
@Setter
@NoArgsConstructor
public class VoyageNumbers implements Serializable {
    private String voyageType;
    private String voyageValue;
}

