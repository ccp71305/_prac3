package com.inttra.mercury.rates.contract.clients.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationAssociation implements Serializable {
    private int id;
    private String type;
    private String value;
    private boolean active;
}
