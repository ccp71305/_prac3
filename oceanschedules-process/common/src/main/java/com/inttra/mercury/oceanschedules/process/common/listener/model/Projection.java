package com.inttra.mercury.oceanschedules.process.common.listener.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Projection {

    private String formatId;
    private String scac;
    private String ediId;
    private String documentControlNumber;
    private String interchangeControlReferenceNumber;
    private String canonicalJson;
}
