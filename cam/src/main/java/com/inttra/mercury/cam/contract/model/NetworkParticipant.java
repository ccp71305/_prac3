package com.inttra.mercury.cam.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NetworkParticipant {

    private int id;

    private String name;

    private String inttraCompanyId;

    private Integer globalParentId;
}
