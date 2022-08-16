package com.inttra.mercury.visibility.inbound.networkservices.integrationprofileformat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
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
public class IntegrationProfileFormatClient  {
    public enum IPF_ATTRIBUTES {
        integrationProfileId,
        formatId,
        active
    }
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QueryResponse {
        List<IntegrationProfileFormat> integrationProfileFormats;
    }

    protected static final GenericType<QueryResponse> QUERY_RESPONSE_TYPE = new GenericType<>() {};

    private final String IPF_SERVICE_KEY = "integrationProfileFormat";
    private final ServiceDefinition serviceDefinition;
    private final NetworkServicesUserClient client;

    @Inject
    public IntegrationProfileFormatClient(@Named(IPF_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                          final NetworkServicesUserClient client) {
        this.serviceDefinition = serviceDefinition;
        this.client = client;
    }

    /**
     * Search for an Integration Profile Format matching IP ID, Format ID, and Active (status), without caching results.
     * The User Access Token should have permission to perform queries to Network Services API
     * @param integrationProfileId - Integration Profile IO
     * @param formatId - Format ID for transaction type
     * @param active - Active flag
     * @param userAccessToken - Access token for making a Network Services Request
     * @return IntegrationProfileFormat - if found, returns a single Integration Profile Format object. Null if not found
     * @throws ValidationException Thrown when invalid inputs are provided or more than one Integration Profile Format is found
     */
    public IntegrationProfileFormat getIntegrationProfileFormat(Integer integrationProfileId,
                                                                Integer formatId,
                                                                Boolean active,
                                                                String userAccessToken)  throws ValidationException {
        if (integrationProfileId == null || formatId == null || active == null) {
            throw new ValidationException(String.format("Integration Profile Id '%s', or Format Id '%s', or Active '%s' is null", integrationProfileId, formatId, active));
        }

        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle(IPF_ATTRIBUTES.integrationProfileId.name(), integrationProfileId.toString());
        params.putSingle(IPF_ATTRIBUTES.formatId.name(), formatId.toString());
        params.putSingle(IPF_ATTRIBUTES.active.name(), active.toString());
        QueryResponse queryResponse = client.get(serviceDefinition.getUri(), params, userAccessToken, QUERY_RESPONSE_TYPE).orElse(null);
        List<IntegrationProfileFormat> integrationProfileFormats = (queryResponse == null || queryResponse.getIntegrationProfileFormats() == null )
                    ? Collections.emptyList()
                    : queryResponse.getIntegrationProfileFormats();

        if (integrationProfileFormats.size() > 1) {
            throw new ValidationException(String.format("Integration Profile Id: '%s', Format Id: '%s', Active: '%s' does not have the correct number of Integration Profile Formats in AWS - %s, expecting to only find 1", integrationProfileId, formatId, active, integrationProfileFormats.size()));
        } else if (integrationProfileFormats.size() == 0 || integrationProfileFormats.get(0) == null) {
            log.warn("Integration Profile Format not found for Integration Profile Id: '{}', Format Id: '{}', Active: '{}'", integrationProfileId, formatId, active);
            return null;
        }
        return integrationProfileFormats.get(0);
    }

    /**
     * Create an Integration Profile Format
     * The User Access Token should have permission to Add/Update (POST/PUT) to Network Services API
     * @param integrationProfileFormat - Integration Profile Format to be added to Network Services
     * @param userAccessToken - Access token for making a Network Services Request
     * @return IntegrationProfileFormat
     */
    public IntegrationProfileFormat createIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat,
                                                                   String userAccessToken)  {
        return client.post(serviceDefinition.getUri(), integrationProfileFormat, userAccessToken, IntegrationProfileFormat.class);
    }
}
