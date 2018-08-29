package com.inttra.mercury.booking.networkservices.integrationprofile;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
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
public class IntegrationProfileService {
    private final String PATH_KEY = "integration-profile";
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public IntegrationProfileService(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.path = serviceDefinition.getUri();
    }

    @ExternalCall
    public Optional<IntegrationProfile> getIntegrationProfile(IntegrationProfileRequestParams params) {
        log.debug("before calling the Network service");

        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("mftId", params.getMtfId());
        paramsMap.putSingle("ediId", params.getEdiId());
        paramsMap.putSingle("status", params.getStatus());

        Optional<IntegrationProfileList> profileList = client.get(path, paramsMap, IntegrationProfileList.class);

        return profileList.flatMap(pl -> (pl.getIntegrationProfiles() == null 
                || pl.getIntegrationProfiles().isEmpty() 
                || pl.getIntegrationProfiles().get(0) == null) 
                        ? Optional.empty() : Optional.of(pl.getIntegrationProfiles().get(0)));
    }

    @ExternalCall
    public IntegrationProfile getIntegrationProfileById(String id) {
        return client.get(path + "/" + id, null, IntegrationProfile.class).orElse(null);
    }
}
