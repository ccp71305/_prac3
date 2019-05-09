package com.inttra.mercury.booking.networkservices.webhook;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.Response;

@Slf4j
@Singleton
public class WebHookService {

    private final NetworkServiceClient client;

    @Inject
    public WebHookService(final NetworkServiceClient client) {
        this.client = client;
    }

    @ExternalCall
    public Response postToWebHookUrl(String path, Contract inputContract) {
        return client.post(path, inputContract, Response.class);
    }
}
