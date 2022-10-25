package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConnectionManagementService {

    private final ConnectionMercuryService connectionMercuryService;
    private final ConnectionInttraService connectionInttraService;
    private final CarrierConnectionReadService carrierConnectionReadService;

    @Inject
    public ConnectionManagementService(ConnectionMercuryService connectionMercuryService, ConnectionInttraService connectionInttraService,
                                       CarrierConnectionReadService carrierConnectionReadService) {
        this.connectionMercuryService = connectionMercuryService;
        this.connectionInttraService = connectionInttraService;
        this.carrierConnectionReadService = carrierConnectionReadService;
    }



}
