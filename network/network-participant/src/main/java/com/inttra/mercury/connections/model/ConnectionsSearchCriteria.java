package com.inttra.mercury.connections.model;

import lombok.Data;

@Data
public class ConnectionsSearchCriteria {
    
    private final ConnectionType connectionType;
    
    private final Integer inttraCompanyId;
    
    private final String namePattern;
    
}
