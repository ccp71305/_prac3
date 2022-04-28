package com.inttra.mercury.visibility.itv.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportLeg {
    private String id;
    private StartLocation startLocation;
    private EndLocation endLocation;
    private Conveyance conveyance;
}
