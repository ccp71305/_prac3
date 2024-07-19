package com.inttra.mercury.booking.networkservices.partnerships;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class PartnershipServiceImpl implements PartnershipService{
    
    private static final String NETWORK_SERVICE_KEY = "partnerships-verify";
    
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    
    @Inject
    public PartnershipServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) { 
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }
    
    @Override
    @ExternalCall
    public List<NetworkParticipant> getPartnershipParticipants(Integer sourceParticipantId) {
        final Optional<List<NetworkParticipant>> participants = client.get(serviceDefinition.getUri() + "/verify/" +sourceParticipantId, null,
            new GenericType<List<NetworkParticipant>>() {
            });
        return participants.orElse(Collections.emptyList());        
    }
}
