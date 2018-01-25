package com.inttra.mercury.booking.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyService {
    private final String GEO_SERVICE_KEY = "geography";
    private final String GEO_ALIAS_SERVICE_KEY = "geography-alias";


    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition geoAliasDefinition;

    @Inject
    public GeographyService(@Named(GEO_SERVICE_KEY) final ServiceDefinition geoDefinition,
                            @Named(GEO_ALIAS_SERVICE_KEY) final ServiceDefinition geoAliasDefinition,
                            final NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geoAliasDefinition = geoAliasDefinition;
    }

    @ExternalCall
    public Optional<Geography> getByLocationCode(String code) {
        final List<Geography> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});

        if (geography == null || geography.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.ofNullable(geography.get(0));
        }
    }

    @ExternalCall
    public Optional<Alias> getByAlias(String alias, int ownerId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        final Alias al = client.get(geoAliasDefinition.getUri() + "/aliases/" + alias,  params , Alias.class);
        return Optional.ofNullable(al);
    }

    @ExternalCall
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final List<Geography> geographies = client.get(geoDefinition.getUri() + "/codes", params, new GenericType<List<Geography>>() {
        });

        return Optional.ofNullable(geographies).orElse(Collections.emptyList());
    }
}
