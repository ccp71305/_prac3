package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class MaerskClient implements PortPairRequestBuilder {
    private final MaerskLocationClient maerskLocationClient;
    @Inject
    public MaerskClient(MaerskLocationClient maerskLocationClient) {
        this.maerskLocationClient = maerskLocationClient;
    }

    @Override
    public String buildRequestAsJson(PortPair portPair) {

    }

}
