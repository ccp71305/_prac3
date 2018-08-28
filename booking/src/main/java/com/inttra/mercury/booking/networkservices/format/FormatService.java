package com.inttra.mercury.booking.networkservices.format;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class FormatService {
    private final String PATH_KEY = "format-service";

    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public FormatService(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                             final NetworkServiceClient client) {
        this.client = client;
        this.path = serviceDefinition.getUri();
    }

    @ExternalCall
    public Format findFormat(String id) {
        return client.get(path + "/" + id, null, Format.class).orElse(null);
    }
}
