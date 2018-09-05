package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.Status;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileList;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    /**
     * Get all integration profiles
     * @return List of integration profile
     */
    public List<IntegrationProfile> getAllIntegrationProfiles() {
        IntegrationProfileList profileList = client.get(url, null, IntegrationProfileList.class);
        if (profileList != null && profileList.getIntegrationProfiles() != null ) {
            return profileList.getIntegrationProfiles();
        }
        return Collections.emptyList();
    }

    /**
     * Get integration profiles where
     * <li>The integrationProfileId matches one of the input integrationProfileId</li>
     * <li>integrationProfile status is active</li>
     * @param integrationProfileIds - List of integrationProfileId to be matched
     * @return List of integrationProfiles
     */
    public List<IntegrationProfile> getIntegrationProfileFilteredByIntegrationProfileId(List<Integer> integrationProfileIds) {
        List<IntegrationProfile> integrationProfiles = getAllIntegrationProfiles();
        if (integrationProfiles != null) {
            final Set<Integer> integrationProfileIdSet = new HashSet<>(integrationProfileIds);
            return integrationProfiles.stream()
                    .filter(integrationProfile -> (
                            integrationProfile != null
                            && Status.Active.equals(integrationProfile.getStatus())
                            && integrationProfileIdSet.contains(integrationProfile.getIntegrationProfileId())))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
