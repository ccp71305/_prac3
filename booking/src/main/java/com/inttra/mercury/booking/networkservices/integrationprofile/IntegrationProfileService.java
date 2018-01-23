package com.inttra.mercury.booking.networkservices.integrationprofile;

import com.inttra.mercury.booking.networkservices.NetworkServicesException;

import java.util.Optional;

public interface IntegrationProfileService {
    String PATH_KEY = "integrationProfileServicePath";

    Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) throws NetworkServicesException;

    IntegrationProfile getIntegrationProfileById(String id);

}
