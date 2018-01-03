package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantConnection {

    private Integer targetNetworkParticipantId;
    private Integer managingParticipantId;
    private String module;
    private ConnectionType type;
    private String alias;
    private boolean active;

}
