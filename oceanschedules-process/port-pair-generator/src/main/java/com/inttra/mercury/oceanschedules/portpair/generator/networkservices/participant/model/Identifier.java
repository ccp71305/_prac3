package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
public class Identifier implements Serializable{
    private String type;
    private String value;
}
