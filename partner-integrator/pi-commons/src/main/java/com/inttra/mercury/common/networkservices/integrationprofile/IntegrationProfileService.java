package com.inttra.mercury.common.networkservices.integrationprofile;

import com.inttra.mercury.common.networkservices.NetworkServicesException;

import java.util.Optional;

public interface IntegrationProfileService {
    String PATH_KEY = "integration-profile";

    Optional<IntegrationProfileList> getIntegrationProfile(IntegrationProfileRequestParams params) throws NetworkServicesException;
}
