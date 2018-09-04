package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormatList;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;

public class IntegrationProfileFormatClient implements NetworkClientInterface {
    private static final String INTEGRATION_PROFILE_FORMAT = "integration-profile-format";

    private final NetworkServiceClient client;
    private final String url;

    @Inject
    public IntegrationProfileFormatClient(NetworkServiceClient client, @Named(INTEGRATION_PROFILE_FORMAT) ServiceDiscoveryConfig serviceDiscoveryConfig) {
        this.client = client;
        this.url = getUrlFromServiceDiscoveryConfig(serviceDiscoveryConfig);
    }

    public List<IntegrationProfileFormat> getIntegrationProfileFormatList() {
        IntegrationProfileFormatList profileFormatList = client.get(url, null, IntegrationProfileFormatList.class);
        if (profileFormatList != null && profileFormatList.getIntegrationProfileFormats() != null) {
            return profileFormatList.getIntegrationProfileFormats();
        }
        return Collections.emptyList();
    }

    public List<IntegrationProfileFormat> getOSInboundIntegrationProfileFormatList() {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("archiveFormatType", "323_IFTSAI");

        IntegrationProfileFormatList profileFormatList = client.get(url, paramsMap, IntegrationProfileFormatList.class);
        if (profileFormatList != null) {
            return profileFormatList.getIntegrationProfileFormats();
        }
        return Collections.emptyList();
    }
}
