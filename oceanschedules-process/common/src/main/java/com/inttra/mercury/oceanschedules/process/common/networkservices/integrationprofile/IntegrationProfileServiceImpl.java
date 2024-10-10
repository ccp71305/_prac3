package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfileList;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * Jersey Client API based service for getting integration profile and integration profile format.
 * <br><br>
 * Sample configuration using HttpClient:
 * <p>
 * <pre>
 * PoolingHttpClientConnectionManager poolingHttpClientConnectionManager = new PoolingHttpClientConnectionManager();
 * poolingHttpClientConnectionManager.setMaxTotal(3);
 * poolingHttpClientConnectionManager.setDefaultMaxPerRoute(3);
 *
 * ClientConfig clientConfig = new ClientConfig();
 * clientConfig.connectorProvider(new ApacheConnectorProvider());
 * clientConfig.property(ApacheClientProperties.CONNECTION_MANAGER, poolingHttpClientConnectionManager);
 *
 * Client client = ClientBuilder.newClient(clientConfig);
 *
 * httpIntegrationProfileService = new JerseyIntegrationProfileService(client, "https://..");
 * </pre>
 * <br>
 * Default configuration:
 * <p>
 * <pre>
 * Client client = ClientBuilder.newClient();
 * httpIntegrationProfileService = new JerseyIntegrationProfileService(client, "https://...");
 * </pre>
 */
@Slf4j
public class IntegrationProfileServiceImpl implements IntegrationProfileService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String path;

    @Inject
    public IntegrationProfileServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.path = this.serviceDefinition.getUri();
    }

    @Override
    public Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) {

        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        if (!Strings.isNullOrEmpty(params.getMtfId())) {
            paramsMap.putSingle("mftId", params.getMtfId());
        }
        if (!Strings.isNullOrEmpty(params.getEdiId())) {
            paramsMap.putSingle("ediId", params.getEdiId());
        }
        if (params.getStatus() != null) {
            paramsMap.putSingle("status", params.getStatus());
        }

        IntegrationProfileList profileList = client.get(path, paramsMap, IntegrationProfileList.class);

        log.debug("got response from the Network service");
        List<IntegrationProfile> profiles = profileList.getIntegrationProfiles();
        if (!profiles.isEmpty()) {
            return Optional.of(profiles.get(0));
        }
        return Optional.empty();
    }

    @Override
    public IntegrationProfile getIntegrationProfileById(String id) {
        return client.get(path + "/" + id, null, IntegrationProfile.class);
    }
}
