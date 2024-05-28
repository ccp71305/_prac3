package com.inttra.mercury.visibility.common.networkservices.integrationprofile;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.StringUtil;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class IntegrationProfileServiceImpl implements IntegrationProfileService {
    private final String IP_SERVICE_KEY = "integrationProfile";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public IntegrationProfileServiceImpl(@Named(IP_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_ALL_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 60, enableMetrics = true)
    public List<IntegrationProfile> getIntegrationProfiles()  {
        Optional<List<IntegrationProfile>> integrationProfileFormatList = client.get(serviceDefinition.getUri(), null, new GenericType<List<IntegrationProfile>>(){});
        return integrationProfileFormatList.orElse(Collections.emptyList());
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_BY_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 60, enableMetrics = true)
    public IntegrationProfile getIntegrationProfile(String id) {
        if (StringUtil.isBlank(id)) {
            log.warn("Integration Profile ID cannot be blank");
            return null;
        }
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfile.class).orElse(null);
    }
}
