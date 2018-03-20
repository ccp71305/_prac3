package com.inttra.mercury.cfast.networkclients.participant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

}
