package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Format;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormatList;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class IntegrationProfileFormatClient implements NetworkClientInterface {
    private static final String INTEGRATION_PROFILE_FORMAT = "integration-profile-format";

    private final NetworkServiceClient client;
    private final String url;

    @Inject
    public IntegrationProfileFormatClient(NetworkServiceClient client, @Named(INTEGRATION_PROFILE_FORMAT) ServiceDiscoveryConfig serviceDiscoveryConfig) {
        this.client = client;
        this.url = getUrlFromServiceDiscoveryConfig(serviceDiscoveryConfig);
    }

    /**
     * Get all integration profile formats
     * @return List of Integration Profile Formats
     */
    public List<IntegrationProfileFormat> getAllIntegrationProfileFormats() {
        IntegrationProfileFormatList profileFormatList = client.get(url, null, IntegrationProfileFormatList.class);
        if (profileFormatList != null && profileFormatList.getIntegrationProfileFormats() != null) {
            return profileFormatList.getIntegrationProfileFormats();
        }
        return Collections.emptyList();
    }

    /**
     * Get integration profile formats where
     * <li>The format Id of integration profile format matches one of the input format Ids</li>
     * <li>integrationProfileFormat is active</li>
     * @param formatIds - List of format ids used for filtering integration profile format.
     * @return - List of integration profile formats
     */
    public List<IntegrationProfileFormat> getIntegrationProfileFormatsByFormatId(List<Integer> formatIds) {
        List<IntegrationProfileFormat> integrationProfileFormats = getAllIntegrationProfileFormats();
        if (integrationProfileFormats != null) {
            final Set<Integer> formatIdSet = new HashSet<>(formatIds);
            return integrationProfileFormats.stream()
                    .filter(integrationProfileFormat -> (
                            integrationProfileFormat != null
                            && integrationProfileFormat.isActive()
                            && formatIdSet.contains(integrationProfileFormat.getFormatId())))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}
