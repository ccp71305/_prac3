package com.inttra.mercury.booking.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceImpl implements GeographyService {
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public GeographyServiceImpl(@Named(PATH_KEY) final String path,
                                final NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public Optional<Geography> getByLocationCode(String code) {
        final Geography geography = client.get(path + "/" + code, null, Geography.class);
        return Optional.ofNullable(geography);
    }

    @Override
    @ExternalCall
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final List<Geography> geographies = client.get(path + "/codes", params, new GenericType<List<Geography>>() {
        });

        return Optional.ofNullable(geographies).orElse(Collections.emptyList());
    }
}
