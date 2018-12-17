package com.inttra.atlantida.network.networkparticipant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleNetworkParticipant implements NetworkParticipant {
    private int id;

    private Integer globalParentId;

    private String name;

    private Integer inttraCompanyId;

    private String alias;

    private String scacCode;
}
