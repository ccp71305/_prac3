package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile;

import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServicesException;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfile;

import java.util.Optional;

public interface IntegrationProfileService {
    String PATH_KEY = "integrationProfile";

    Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) throws NetworkServicesException;

    IntegrationProfile getIntegrationProfileById(String id);

}
