package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NetworkParticipant {

    private int id;

    private String name;

    private Integer inttraCompanyId;

    private String scacCode;

    private Integer globalParentId;

    private List<NetworkParticipantFunction> networkFunction;
}
