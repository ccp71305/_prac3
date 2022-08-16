package com.inttra.mercury.visibility.inbound.networkservices.integrationprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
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

    public IntegrationProfile createIntegrationProfileFromCore(CoreContainerEventSubscription coreContainerEventSubscription,
                                                               NetworkParticipant networkParticipant,
                                                               String userAccessToken) throws ProcessingException {
        String ediId = coreContainerEventSubscription.getEdiId();
        String mftId = coreContainerEventSubscription.getFtpId();
        String inttraTpId = coreContainerEventSubscription.getInttraTpId().toString();
        String tpCode = coreContainerEventSubscription.getTpCode();
        int networkParticipantId = networkParticipant.getId();
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setName(coreContainerEventSubscription.getInttraTpName());
        integrationProfile.setNetworkParticipantId(networkParticipantId);
        integrationProfile.setStatus(IP_STATUS.Active.name());
        integrationProfile.setIntegrationProfileAttributes(List.of(
                IntegrationProfileAttribute.builder()
                        .code(IP_ATTRIBUTES.inttraTPId.name())
                        .value(inttraTpId)
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IP_ATTRIBUTES.mftId.name())
                        .value(mftId)
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IP_ATTRIBUTES.ediId.name())
                        .value(ediId)
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IP_ATTRIBUTES.tpCode.name())
                        .value(tpCode)
                        .build()
        ));
        return client.post(serviceDefinition.getUri(), integrationProfile, userAccessToken, IntegrationProfile.class);
    }

}
