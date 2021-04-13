package com.inttra.mercury.visibility.common.networkservices.integrationprofile;


import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;

import java.util.List;

@ImplementedBy(IntegrationProfileServiceImpl.class)
public interface IntegrationProfileService {
    IntegrationProfile getIntegrationProfile(String id);

    List<IntegrationProfile> getIntegrationProfiles();
}
