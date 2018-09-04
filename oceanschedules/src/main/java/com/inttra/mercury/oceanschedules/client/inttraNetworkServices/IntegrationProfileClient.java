package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileList;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@Slf4j
public class IntegrationProfileClient implements NetworkClientInterface {
    private static final String INTEGRATION_PROFILE = "integration-profile";

    private final NetworkServiceClient client;
    private final String url;

    @Inject
    public IntegrationProfileClient(NetworkServiceClient client, @Named(INTEGRATION_PROFILE) ServiceDiscoveryConfig serviceDiscoveryConfig) {
        this.client = client;
        this.url = getUrlFromServiceDiscoveryConfig(serviceDiscoveryConfig);
    }

    public List<IntegrationProfile> getIntegrationProfileList() {
        IntegrationProfileList profileList = client.get(url, null, IntegrationProfileList.class);
        if (profileList != null ) {
            return profileList.getIntegrationProfiles();
        }
        return Collections.emptyList();
    }

}
