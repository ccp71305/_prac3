package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.Data;

@Data
public class ConnectionsSearchCriteria {
    
    private final ConnectionType connectionType;

    private final ModuleType moduleType;

    private final Integer globalParticipantId;
    
    private final String namePattern;

    private final boolean onlyGlobalCustomers;
}
