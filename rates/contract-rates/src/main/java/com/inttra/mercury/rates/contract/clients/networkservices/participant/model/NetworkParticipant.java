package com.inttra.mercury.rates.contract.clients.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class NetworkParticipant implements Serializable {
    private int id;
    private String name;
    private boolean registered;
    private boolean headquarter;
    private Integer globalParentId;
    private List<ParticipantIdentifier> identifier;
    private String status;
    private Integer inttraCompanyId;
    private String scacCode;
}
