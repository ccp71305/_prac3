package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {

    private int id;

    private String name;

    private String inttraCompanyId;

    private Integer globalParentId;

}
