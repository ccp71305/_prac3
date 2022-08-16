package com.inttra.mercury.visibility.inbound.networkservices.integrationprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.networkservices.NetworkServicesUserClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;

/**
 * For migration, results need to be retrieved in real-time.
 * Therefore, caching was not included in this client implementation.
 */
@Slf4j
@Singleton
public class IntegrationProfileClient {
    public enum IP_STATUS {
        Active,
        Inactive;
    }
    public enum IP_ATTRIBUTES {
        status,
        inttraTPId,
        mftId,
        ediId,
        tpCode;
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QueryResponse {
        List<IntegrationProfile> integrationProfiles;
    }
    private static final GenericType<QueryResponse> QUERY_RESPONSE_TYPE = new GenericType<>() {};
    private final String IP_SERVICE_KEY = "integrationProfile";
    private final ServiceDefinition serviceDefinition;
    private final NetworkServicesUserClient client;

    @Inject
    public IntegrationProfileClient(@Named(IP_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                    final NetworkServicesUserClient client) {
        this.serviceDefinition = serviceDefinition;
        this.client = client;
    }

    /**
     * Search for an Integration Profile matching EDI ID and MFT ID without caching results.
     * The User Access Token should have permission to perform queries to Network Services API
     * @param ediId - Trading Partner ID (aka EDI ID)
     * @param mftId - UNIX FTP home folder name for customer (aka FTP ID)
     * @param status - Active status indicator (should be "active')
     * @param userAccessToken - Access token for making a Network Services Request
     * @return IntegrationProfile - if found, returns a single Integration Profile object. Null if not found
     * @throws ValidationException Thrown when invalid inputs are provided or more than one Integration Profile is found
     */
    public IntegrationProfile getIntegrationProfile(String ediId, String mftId, IP_STATUS status, String userAccessToken) throws ValidationException {
        if (Strings.isNullOrEmpty(ediId) ||
                Strings.isNullOrEmpty(mftId) ||
                status == null) {
            throw new ValidationException(String.format("All fields are required: EDI ID: '%s', MFT ID: '%s', Status: '%s'", ediId, mftId, status));
        }

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle(IP_ATTRIBUTES.ediId.name(), ediId);
        params.putSingle(IP_ATTRIBUTES.mftId.name(), mftId);
        params.putSingle(IP_ATTRIBUTES.status.name(), status.name());
        QueryResponse queryResponse = client.get(serviceDefinition.getUri(), params, userAccessToken, QUERY_RESPONSE_TYPE).orElse(null);
        List<IntegrationProfile> integrationProfiles = (queryResponse == null || queryResponse.getIntegrationProfiles() == null )
                    ? Collections.emptyList()
                    : queryResponse.getIntegrationProfiles();

        if (integrationProfiles.size() > 1) {
            throw new ValidationException(String.format("EDI ID '%s' or MFT ID '%s' does not have the correct number of Integration Profiles in AWS - %s, expecting to only find 1", ediId, mftId, integrationProfiles.size()));
        } else if (integrationProfiles.size() == 0 || integrationProfiles.get(0) == null) {
            log.warn("Integration Profile not found for EDI ID: '{}' and MFT ID: '{}'", ediId, mftId);
            return null;
        }
        return integrationProfiles.get(0);
    }

    /**
     * Create an Integration Profile
     * The User Access Token should have permission to perform queries to Network Services API
     * @param integrationProfile - Integration Profile to be added to Network Services
     * @param userAccessToken - Access token for making a Network Services Request
     * @return IntegrationProfile
     */
    public IntegrationProfile createIntegrationProfile(IntegrationProfile integrationProfile,
                                                       String userAccessToken) throws ProcessingException {
        return client.post(serviceDefinition.getUri(), integrationProfile, userAccessToken, IntegrationProfile.class);
    }

}
