package com.inttra.mercury.booking.dgs.service;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class DGSServiceImpl implements DGSService {

    private static final String NETWORK_SERVICE_KEY = "dangerous-goods";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public DGSServiceImpl(final NetworkServiceClient client,
                          final @Named(NETWORK_SERVICE_KEY) ServiceDefinition serviceDefinition) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    public DGSDetails getDGSDetailsByUndgNumberAndVariant
            (String undgNumber, String variant) {
        String serviceUri =
                serviceDefinition.getUri() + "/undg/" + StringUtils.stripToEmpty(undgNumber) + "?variant=" + StringUtils.stripToEmpty(variant);
        final MultivaluedMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<DGSDetails> dgsDetails = client.get(serviceUri, params, DGSDetails.class);
        return dgsDetails.orElse(null);
    }

    @Override
    public List<DGSDetails> searchDGS(String undgNumber) {
        if (undgNumber == null) {
            return Collections.emptyList();
        } else {
            String serviceUri = serviceDefinition.getUri() + "/search?input=" + StringUtils.stripToEmpty(undgNumber);
            final MultivaluedMap<String, Integer> params = new MultivaluedHashMap<>();
            Optional<List<DGSDetails>> details = client.get(serviceUri, params, new GenericType<List<DGSDetails>>(){});
            return details.orElse(Collections.emptyList());
        }
    }
}
