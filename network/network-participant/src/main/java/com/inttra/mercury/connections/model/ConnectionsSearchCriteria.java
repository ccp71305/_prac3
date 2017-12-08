package com.inttra.mercury.connections.model;

import lombok.Data;

@Data
public class ConnectionsSearchCriteria {
    
    private final ConnectionType connectionType;
    
    private final Integer globalParticipantId;
    
    private final String namePattern;

    private final boolean onlyGlobalCustomers;
}
