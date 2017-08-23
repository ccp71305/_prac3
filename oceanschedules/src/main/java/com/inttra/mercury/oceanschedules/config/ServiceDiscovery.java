package com.inttra.mercury.oceanschedules.config;

import com.inttra.mercury.config.ParameterStore;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * Object for holding the serviceDiscovery yml config elements Service discovery
 * objects are used to hold restful api information
 */
public class ServiceDiscovery {
    public static final String CLIENT_ID = "client_id";
    public static final String CLIENT_SECRET = "client_secret";

    @Valid
    @NotNull
    @NotEmpty
    private List<ServiceDiscoveryConfig> inttraResources;

    @Valid
    @NotNull
    @NotEmpty
    private List<ServiceDiscoveryConfig> carrierResources;

    public List<ServiceDiscoveryConfig> getInttraResources() {
        return inttraResources;
    }

    public void setInttraResources(List<ServiceDiscoveryConfig> inttraResources) {
        inttraResources.forEach(config -> setUpCredentials(config.getHeaders()));
        this.inttraResources = inttraResources;
    }

    public List<ServiceDiscoveryConfig> getCarrierResources() {
        return carrierResources;
    }

    public void setCarrierResources(List<ServiceDiscoveryConfig> carrierResources) {
        this.carrierResources = carrierResources;
    }

    /**
     * Assuming sensitive data is stored in AWS Parameter Store
     * and client id/password are parameter names (not bare login/passwords).
     *
     * Sensitive data is delivered and decrypted at the moment of application start.
     * Parameter names are replaced with their values single time during Dropwizard configs set-up.
     */
    private void setUpCredentials(Map<String, String> headers) {
        if (headers != null && headers.containsKey(CLIENT_ID) &&  headers.containsKey(CLIENT_SECRET)) {
            final String clientIdKey = headers.get(CLIENT_ID);
            final String clientSecretKey = headers.get(CLIENT_SECRET);
            final ParameterStore parameterStore = new ParameterStore(clientIdKey, clientSecretKey);
            final String clientId = parameterStore.getValue(clientIdKey);
            final String clientSecret = parameterStore.getValue(clientSecretKey);
            headers.put(CLIENT_ID, clientId);
            headers.put(CLIENT_SECRET, clientSecret);
        }
    }
}
