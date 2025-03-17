package com.inttra.mercury.registration.networkservices.uiconfiguration;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Map;

@Slf4j
public class UIConfigurationService {

    private final ServiceClient client;
    private final String SERVICE_NAME = "ui-configuration";
    private final String CARRIER_CONNECTIONS_V2_CONFIG_END_POINT = "/carrierconnections-v2-config";
    private ServiceDefinition serviceDefinition;

    @Inject
    public UIConfigurationService(@Named(SERVICE_NAME) ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.client = serviceClient;
    }

    public boolean getCarrierConnectionsV2Configuration() {
        Map<String, String> result = client.get(serviceDefinition.getUri() + CARRIER_CONNECTIONS_V2_CONFIG_END_POINT, null, Map.class).orElse(null);
        return result == null ? false : Boolean.parseBoolean(result.getOrDefault("carrierConnectionsV2Enabled", "false"));
    }

    public boolean getE2ProxyFlagEnabled() {
        String uri = serviceDefinition.getUri() + "?name=e2ProxyEnabled";
        Map<String, String> result = client.get(uri, null, Map.class).orElse(Collections.emptyMap());
        return Boolean.parseBoolean(result.getOrDefault("e2ProxyEnabled", "false"));
    }
}
