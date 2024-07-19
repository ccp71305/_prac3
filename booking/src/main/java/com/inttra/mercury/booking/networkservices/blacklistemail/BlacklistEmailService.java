package com.inttra.mercury.booking.networkservices.blacklistemail;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Slf4j
@Singleton
public class BlacklistEmailService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "blacklist-email";

    @Inject
    public BlacklistEmailService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public List<String> validate(Collection<String> sourceEmailAddressList) {
        if(sourceEmailAddressList == null || sourceEmailAddressList.isEmpty()) {
            return new ArrayList<>();
        }
        String serviceUri = serviceDefinition.getUri() + "/validate";
        try {
            String payLoad = Json.toJsonString(sourceEmailAddressList);
            log.info("Payload: "+ payLoad);
            return client.post(serviceUri, payLoad, new GenericType<List<String>>(){});
        }
        catch (Exception ex) { // in case of any exceptions return the source list.
            return new ArrayList<>(sourceEmailAddressList);
        }

    }
}
