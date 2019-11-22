package com.inttra.mercury.rates.contract.clients.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ParticipantIdentifier implements Serializable{
    private String type;
    private String value;
}
