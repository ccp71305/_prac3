package com.inttra.mercury.oceanschedules.process.commons.networkservices.integrationprofile;

import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServicesException;

import java.util.Optional;

public interface IntegrationProfileService {
    String PATH_KEY = "integrationProfileServicePath";

    Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) throws NetworkServicesException;

    IntegrationProfile getIntegrationProfileById(String id);

}
