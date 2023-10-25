package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantConnection {

    private Integer sourceNetworkParticipantId;

    private Integer targetNetworkParticipantId;
    
    private Integer sourceINTTRACompanyId;
    
    private Integer targetINTTRACompanyId;

    @Valid
    private ModuleType module;

    @Valid
    private ConnectionType type;

    @Size(min=1, max = 35)
    private String alias;

    private boolean active;

}
