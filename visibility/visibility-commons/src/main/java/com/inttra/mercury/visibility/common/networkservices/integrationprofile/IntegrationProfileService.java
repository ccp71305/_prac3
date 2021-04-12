package com.inttra.mercury.visibility.common.networkservices.integrationprofile;


import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;

import java.util.List;

public interface IntegrationProfileService {
    IntegrationProfile getIntegrationProfile(String id);

    List<IntegrationProfile> getIntegrationProfiles();
}
