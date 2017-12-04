package com.inttra.mercury.cam.core.model;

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

    private Integer inttraCompanyId;

    private String scacCode;

    private Integer globalParentId;

}
