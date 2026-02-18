package com.inttra.mercury.booking.networkservices.participantaddon;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileList;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileRequestParams;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ParticipantAddOnServiceImpl implements ParticipantAddOnService {


    private final String PATH_KEY = "participant-addon";
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public ParticipantAddOnServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                     final NetworkServiceClient client) {
        this.client = client;
        this.path = serviceDefinition.getUri();
    }

    @ExternalCall
    public List<ParticipantAddOn> getParticipantAddOn(Integer inttraCompanyId,String addOnType) {
        log.debug("Actual - before calling the Participant Add-On API");

        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();

        params.putSingle("addOnType", addOnType);
        params.putSingle("inttraCompanyId", inttraCompanyId);

        return client.get(path,params,new GenericType<List<ParticipantAddOn>>(){}).orElse(Collections.emptyList());
    }
}
