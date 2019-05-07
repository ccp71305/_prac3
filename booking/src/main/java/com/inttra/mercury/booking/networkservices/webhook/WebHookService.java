package com.inttra.mercury.booking.networkservices.webhook;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class WebHookService {

    private final NetworkServiceClient client;

    @Inject
    public WebHookService(final NetworkServiceClient client) {
        this.client = client;
    }

    @ExternalCall
    public List<Map> postToWebHookUrl(String path, Contract inputContract) {
        return client.post(path, inputContract, new GenericType<List<Map>>() {});
    }
}
