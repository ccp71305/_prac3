package com.inttra.mercury.oceanschedules.process.commons.networkservices.format;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.format.model.Format;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class FormatServiceImpl implements FormatService {
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public FormatServiceImpl(@Named(PATH_KEY) final String path,
                             final NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public Format findFormat(String id) {
        return client.get(path + "/" + id, null, Format.class);
    }
}
