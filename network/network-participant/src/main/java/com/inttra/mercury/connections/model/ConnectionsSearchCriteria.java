package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
public class ConnectionsSearchCriteria {
    
    private final ConnectionType connectionType;

    private final ModuleType moduleType;

    private final Integer globalParticipantId;

    private final Integer sourceParticipantId;
    
    private final String namePattern;

    private final boolean onlyGlobalCompanies;
}
