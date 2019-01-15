package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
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

    @Inject
    public IntegrationProfileServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @ExternalCall
    public Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) {
        log.debug("before calling the Network service");

        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("mftId", params.getMtfId());
        paramsMap.putSingle("ediId", params.getEdiId());
        paramsMap.putSingle("status", params.getStatus());

        IntegrationProfileList profileList = client.get(serviceDefinition.getUri(), paramsMap, IntegrationProfileList.class);

        log.debug("got response from the Network service");
        List<IntegrationProfile> profiles = profileList.getIntegrationProfiles();
        if (!profiles.isEmpty()) {
            return Optional.of(profiles.get(0));
        }
        return Optional.empty();
    }

    @Override
    @ExternalCall
    public IntegrationProfile getIntegrationProfileById(String id) {
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfile.class);
    }
}
