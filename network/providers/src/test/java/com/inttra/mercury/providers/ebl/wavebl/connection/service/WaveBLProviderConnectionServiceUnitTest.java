package com.inttra.mercury.providers.ebl.wavebl.connection.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegratedBusinessUnitDto;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInttraIntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.connection.model.WaveBLInttraConnectRequest;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.providers.common.utils.Constants.PRINCIPAL_TYPE_USER;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.ORGANIZATION_DOMAIN_KEY;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID;
import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CONNECTION_URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("WaveBLProviderConnectionService - Unit Tests")
class WaveBLProviderConnectionServiceUnitTest {

    @Mock
    private ProviderInvocationDao dao;

    @Mock
    private ProviderConfigurationService configurationService;

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    @Mock
    private GeographyService geographyService;

    @InjectMocks
    private WaveBLProviderConnectionService service;

    private InttraPrincipal testPrincipal;
    private User testUser;
    private NetworkParticipant testRequestorParticipant;
    private ProviderInvocation testInvocation;
    private WaveBLInttraConnectRequest testRequest;
    private Map<Integer, List<ProviderConfiguration>> testProviderConfigurations;

    @BeforeEach
    void setUp() {
        // Create test principal - User type
        testUser = new User() {
            @Override
            public String getName() {
                return "Test User";
            }
        };
        testUser.setId("12345");
        testUser.setCompanyId(1000);
        testUser.setEmailAddress("test@example.com");
        testUser.setPrincipalType(PRINCIPAL_TYPE_USER);

        testPrincipal = testUser;

        // Create test network participants
        Address testAddress = Address.builder()
                .country("United States")
                .build();

        testRequestorParticipant = NetworkParticipant.builder()
                .id(100)
                .inttraCompanyId(1000)
                .address(List.of(testAddress))
                .build();

        // Create test request
        testRequest = WaveBLInttraConnectRequest.builder()
                .requestorCompanyId(0)
                .requestorEmailAddress("")
                .build();

        // Create test invocation
        testInvocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .requestType(RequestType.Connect)
                .providerNetworkParticipantId(200)
                .requestorNetworkParticipantId(100)
                .request(testRequest)
                .build();

        // Setup provider configurations
        ProviderConfiguration testConfig = new ProviderConfiguration();
        testConfig.setNetworkParticipantId(200);
        testConfig.setAttributeName(WAVE_BL_ATTRIBUTE_NAME_PROVIDER_ID);
        testConfig.setAttributeValue(WAVE_BL_ATTRIBUTE_VALUE_PROVIDER_ID);

        testProviderConfigurations = new HashMap<>();
        testProviderConfigurations.put(200, List.of(testConfig));

        // Setup common mocks
        lenient().when(networkParticipantReadService.getNetworkParticipantById(100))
                .thenReturn(Optional.of(testRequestorParticipant));

        GeographyIdentifier<CountryIdentifierType> countryIdentifier = new GeographyIdentifier<>();
        countryIdentifier.setType(CountryIdentifierType.ISOAlpha2);
        countryIdentifier.setValue("US");

        Country testCountry = Country.builder()
                .standardName("United States")
                .identifiers(List.of(countryIdentifier))
                .build();

        lenient().when(geographyService.getCountryByName("United States"))
                .thenReturn(Optional.of(testCountry));

        lenient().when(configurationService.getGroupedProviderConfigurations(eq(ProviderType.EBillOfLadingProvider)))
                .thenReturn(testProviderConfigurations);
    }

    // Helper method to create WaveBLInttraIntegrationResponse with organization domain
    private WaveBLInttraIntegrationResponse createConnectedResponse(String organizationDomain) {
        IntegratedBusinessUnitDto businessUnit = IntegratedBusinessUnitDto.builder()
                .thirdPartyId("1000")
                .requestToken("test-token")
                .businessUnitId("business-unit-123")
                .organizationDomain(organizationDomain)
                .build();

        IntegrationResponse integrationResponse = IntegrationResponse.builder()
                .registration(businessUnit)
                .errorCode(0)
                .build();

        return WaveBLInttraIntegrationResponse.newBuilder(integrationResponse)
                .build();
    }

    // ========== preProcess() Tests ==========

    @Test
    @DisplayName("preProcess - with null providerInvocation - should throw IllegalArgumentException")
    void preProcess_withNullProviderInvocation_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.preProcess(testPrincipal, null);
        });

        assertEquals("Provider Invocation cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with requestor not found - should throw NotFoundException")
    void preProcess_withRequestorNotFound_shouldThrowNotFoundException() {
        when(networkParticipantReadService.getNetworkParticipantById(100))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            service.preProcess(testPrincipal, testInvocation);
        });

        assertEquals("Requestor Network Participant not found.", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with User principal - should set email address")
    void preProcess_withUserPrincipal_shouldSetEmailAddress() {
        // Setup first connected invocation for organization
        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.empty());

        service.preProcess(testUser, testInvocation);

        assertEquals("test@example.com", testRequest.getRequestorEmailAddress());
        assertEquals(1000, testRequest.getRequestorCompanyId());
    }

    @Test
    @DisplayName("preProcess - with non-User principal - should set empty email address")
    void preProcess_withNonUserPrincipal_shouldSetEmptyEmailAddress() {
        InttraPrincipal nonUserPrincipal = new InttraPrincipal() {
            @Override
            public String getName() {
                return "System";
            }
        };
        nonUserPrincipal.setId("system");
        nonUserPrincipal.setCompanyId(1000);
        nonUserPrincipal.setPrincipalType("SYSTEM");

        // Setup first connected invocation for organization
        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.empty());

        service.preProcess(nonUserPrincipal, testInvocation);

        assertEquals("", testRequest.getRequestorEmailAddress());
    }

    @Test
    @DisplayName("preProcess - with invalid request type - should throw IllegalArgumentException")
    void preProcess_withInvalidRequestType_shouldThrowIllegalArgumentException() {
        testInvocation.setRequestType(RequestType.Register);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.preProcess(testPrincipal, testInvocation);
        });

        assertEquals("Request type has to be connect", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with invalid integration type - should throw ForbiddenException")
    void preProcess_withInvalidIntegrationType_shouldThrowForbiddenException() {
        // No first connected invocation for organization, means integration type is Register
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.empty());
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.empty());

        ForbiddenException exception = assertThrows(ForbiddenException.class, () -> {
            service.preProcess(testPrincipal, testInvocation);
        });

        assertEquals("Invalid Integration type, only connection is allowed.", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with missing organization domain - should throw IllegalArgumentException")
    void preProcess_withMissingOrganizationDomain_shouldThrowIllegalArgumentException() {
        // First connected invocation exists but has no organization domain
        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(null)
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.of(ProviderInvocation.builder()
                        .status(WaveBLInvocationStatus.CONNECTED.name())
                        .build()));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.preProcess(testPrincipal, testInvocation);
        });

        assertEquals("Organization Domain missing from the Connected response", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with previous status CONNECTED - should set status to CONNECTED")
    void preProcess_withPreviousStatusConnected_shouldSetStatusToConnected() {
        WaveBLInttraIntegrationResponse previousResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation previousInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(previousResponse)
                .responseId("response-123")
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(previousInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.of(previousInvocation));

        service.preProcess(testPrincipal, testInvocation);

        assertEquals(WaveBLInvocationStatus.CONNECTED.name(), testInvocation.getStatus());
        assertNotNull(testInvocation.getResponse());
        assertEquals("response-123", testInvocation.getResponseId());
        assertNotNull(testInvocation.getRequestId());
    }

    @Test
    @DisplayName("preProcess - with no previous invocation - should set status to CONNECTION_REQUESTED")
    void preProcess_withNoPreviousInvocation_shouldSetStatusToConnectionRequested() {
        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.empty());

        service.preProcess(testPrincipal, testInvocation);

        assertEquals(WaveBLInvocationStatus.CONNECTION_REQUESTED.name(), testInvocation.getStatus());
        assertNotNull(testInvocation.getRequestId());
    }

    // ========== providerSpecificProcess() Tests ==========

    @Test
    @DisplayName("providerSpecificProcess - should do nothing")
    void providerSpecificProcess_shouldDoNothing() {
        // This method is empty (NA), so just verify it doesn't throw
        service.providerSpecificProcess(testPrincipal, testInvocation);

        // No assertions needed, just verify no exception
    }

    // ========== postProcess() Tests ==========

    @Test
    @DisplayName("postProcess - with ERROR status - should throw ProcessingException")
    void postProcess_withErrorStatus_shouldThrowProcessingException() {
        IntegrationResponse errorIntegrationResponse = IntegrationResponse.builder()
                .errorCode(500)
                .errorMessage("Test error message")
                .build();
        
        WaveBLInttraIntegrationResponse errorResponse = WaveBLInttraIntegrationResponse.newBuilder(errorIntegrationResponse)
                .errorText("Test error message")
                .build();

        testInvocation.setStatus(WaveBLInvocationStatus.ERROR.name());
        testInvocation.setResponse(errorResponse);

        ProcessingException exception = assertThrows(ProcessingException.class, () -> {
            service.postProcess(testPrincipal, testInvocation);
        });

        assertEquals("Test error message", exception.getMessage());
    }

    @Test
    @DisplayName("postProcess - with non-ERROR status - should not throw")
    void postProcess_withNonErrorStatus_shouldNotThrow() {
        testInvocation.setStatus(WaveBLInvocationStatus.CONNECTED.name());

        service.postProcess(testPrincipal, testInvocation);

        // No exception should be thrown
    }

    // ========== getProviderSpecificStatus() Tests ==========

    @Test
    @DisplayName("getProviderSpecificStatus - should return all WaveBL statuses")
    void getProviderSpecificStatus_shouldReturnAllWaveBLStatuses() {
        List<Status> statuses = service.getProviderSpecificStatus();

        assertNotNull(statuses);
        assertEquals(5, statuses.size());
        assertTrue(statuses.contains(WaveBLInvocationStatus.NONE));
        assertTrue(statuses.contains(WaveBLInvocationStatus.REGISTRATION_SUBMITTED));
        assertTrue(statuses.contains(WaveBLInvocationStatus.ERROR));
        assertTrue(statuses.contains(WaveBLInvocationStatus.CONNECTION_REQUESTED));
        assertTrue(statuses.contains(WaveBLInvocationStatus.CONNECTED));
    }

    // ========== getProviderInvocation() Tests ==========

    @Test
    @DisplayName("getProviderInvocation - should include dynamic connection URL attribute")
    void getProviderInvocation_shouldIncludeDynamicConnectionUrlAttribute() {
        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .request(testRequest)
                .requestId("test-request-id")
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(firstConnectedInvocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));

        ProviderInvocation result = service.getProviderInvocation(1);

        assertNotNull(result);
        assertNotNull(result.getDynamicAttributes());
        assertTrue(result.getDynamicAttributes().containsKey(WAVE_BL_CONNECTION_URL));

        String connectionUrl = result.getDynamicAttributes().get(WAVE_BL_CONNECTION_URL);
        assertTrue(connectionUrl.contains("testorg.wave-bl.com"));
        assertTrue(connectionUrl.contains("1000"));
        assertTrue(connectionUrl.contains("US"));
        assertTrue(connectionUrl.contains("test-request-id"));
    }

    @Test
    @DisplayName("getProviderInvocation - with requestor not found - should throw NullPointerException")
    void getProviderInvocation_withRequestorNotFound_shouldThrowNullPointerException() {
        when(networkParticipantReadService.getNetworkParticipantById(100))
                .thenReturn(Optional.empty());

        ProviderInvocation invocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .request(testRequest)
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(invocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider), anyString(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            service.getProviderInvocation(1);
        });
    }

    // ========== getNoneStatus() Tests ==========

    @Test
    @DisplayName("getNoneStatus - should return NONE status")
    void getNoneStatus_shouldReturnNoneStatus() {
        Status noneStatus = service.getNoneStatus();

        assertNotNull(noneStatus);
        assertEquals(WaveBLInvocationStatus.NONE, noneStatus);
    }

    // ========== getToStatus() Tests ==========

    @Test
    @DisplayName("getToStatus - with CONNECTED value - should return CONNECTED status")
    void getToStatus_withConnectedValue_shouldReturnConnectedStatus() {
        Status toStatus = service.getToStatus(WaveBLInvocationStatus.CONNECTED.name());

        assertNotNull(toStatus);
        assertEquals(WaveBLInvocationStatus.CONNECTED, toStatus);
    }

    @Test
    @DisplayName("getToStatus - with NONE value - should return CONNECTION_REQUESTED status")
    void getToStatus_withNoneValue_shouldReturnConnectionRequestedStatus() {
        Status toStatus = service.getToStatus(WaveBLInvocationStatus.NONE.name());

        assertNotNull(toStatus);
        assertEquals(WaveBLInvocationStatus.CONNECTION_REQUESTED, toStatus);
    }

    // ========== buildQueryStringForConnectionUrl() Tests (via getProviderInvocation) ==========

    @Test
    @DisplayName("buildQueryStringForConnectionUrl - with null organization domain - should use empty domain")
    void buildQueryStringForConnectionUrl_withNullOrganizationDomain_shouldUseEmptyDomain() {
        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse(null);
        ProviderInvocation previousInvocation = ProviderInvocation.builder()
                .id(998)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .build();

        ProviderInvocation invocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTION_REQUESTED.name())
                .request(testRequest)
                .requestId("test-request-id")
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(invocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(previousInvocation));

        ProviderInvocation result = service.getProviderInvocation(1);

        assertNotNull(result);
        String connectionUrl = result.getDynamicAttributes().get(WAVE_BL_CONNECTION_URL);
        assertTrue(connectionUrl.startsWith("https:///integration"));
    }

    @Test
    @DisplayName("buildQueryStringForConnectionUrl - with null country - should build URL with empty country code")
    void buildQueryStringForConnectionUrl_withNullCountry_shouldBuildUrlWithEmptyCountryCode() {
        when(geographyService.getCountryByName("United States"))
                .thenReturn(Optional.empty());

        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation invocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .request(testRequest)
                .requestId("test-request-id")
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(invocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(invocation));

        ProviderInvocation result = service.getProviderInvocation(1);

        assertNotNull(result);
        String connectionUrl = result.getDynamicAttributes().get(WAVE_BL_CONNECTION_URL);
        assertTrue(connectionUrl.contains("countryCode=&"));
    }

    // ========== Additional coverage tests ==========

    @Test
    @DisplayName("preProcess - with previous status CONNECTED but null response - should set status to CONNECTED")
    void preProcess_withPreviousStatusConnectedNullResponse_shouldSetStatusToConnected() {
        WaveBLInttraIntegrationResponse firstConnectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation firstConnectedInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(firstConnectedResponse)
                .build();

        ProviderInvocation latestInvocation = ProviderInvocation.builder()
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(null)
                .build();

        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(firstConnectedInvocation));
        when(dao.getLatestProviderInvocationByPartnership(eq(ProviderType.EBillOfLadingProvider), eq(200), eq(100)))
                .thenReturn(Optional.of(latestInvocation));

        service.preProcess(testPrincipal, testInvocation);

        assertEquals(WaveBLInvocationStatus.CONNECTED.name(), testInvocation.getStatus());
    }

    @Test
    @DisplayName("getProviderInvocation - with null email - should build URL with empty email")
    void getProviderInvocation_withNullEmail_shouldBuildUrlWithEmptyEmail() {
        testRequest.setRequestorEmailAddress(null);

        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation invocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .request(testRequest)
                .requestId("test-request-id")
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(invocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(invocation));

        ProviderInvocation result = service.getProviderInvocation(1);

        assertNotNull(result);
        String connectionUrl = result.getDynamicAttributes().get(WAVE_BL_CONNECTION_URL);
        assertTrue(connectionUrl.endsWith("&thirdPartyUserIdentifier="));
    }

    @Test
    @DisplayName("setDynamicAttribute - with existing dynamicAttributes - should add to existing map")
    void setDynamicAttribute_withExistingDynamicAttributes_shouldAddToExistingMap() {
        Map<String, String> existingAttributes = new HashMap<>();
        existingAttributes.put("existingKey", "existingValue");

        WaveBLInttraIntegrationResponse connectedResponse = createConnectedResponse("testorg.wave-bl.com");

        ProviderInvocation invocation = ProviderInvocation.builder()
                .id(999)
                .requestorNetworkParticipantId(100)
                .status(WaveBLInvocationStatus.CONNECTED.name())
                .response(connectedResponse)
                .request(testRequest)
                .requestId("test-request-id")
                .dynamicAttributes(existingAttributes)
                .build();

        when(dao.getProviderInvocationById(1)).thenReturn(invocation);
        when(dao.getFirstProviderInvocationForOrganization(eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()), eq(200), eq(100)))
                .thenReturn(Optional.of(invocation));

        ProviderInvocation result = service.getProviderInvocation(1);

        assertNotNull(result.getDynamicAttributes());
        assertTrue(result.getDynamicAttributes().size() >= 2, "Should have at least 2 attributes including existing and new");
        assertTrue(result.getDynamicAttributes().containsKey("existingKey"));
        assertTrue(result.getDynamicAttributes().containsKey(WAVE_BL_CONNECTION_URL));
    }

    @Test
    @DisplayName("getStatusTransitionMap - should return WaveBL transition mapping")
    void getStatusTransitionMap_shouldReturnWaveBLTransitionMapping() {
        assertNotNull(service.getStatusTransitionMap());
    }
}
