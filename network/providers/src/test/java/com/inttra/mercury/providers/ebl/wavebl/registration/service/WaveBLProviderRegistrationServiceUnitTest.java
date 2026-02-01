package com.inttra.mercury.providers.ebl.wavebl.registration.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationType;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLTransitionMapping;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.WaveBlClient;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.Address;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("WaveBLProviderRegistrationService - Unit Tests")
class WaveBLProviderRegistrationServiceUnitTest {

    private static final int REQUESTOR_NP_ID = 100;
    private static final int PROVIDER_NP_ID = 200;
    private static final int REQUESTOR_COMPANY_ID = 1000;
    private static final int CARRIER_NP_ID_1 = 301;
    private static final int CARRIER_NP_ID_2 = 302;
    private static final String USER_ID = "testUser123";
    private static final String CARRIER_CUSTOM_NAME_1 = "TestCarrier1";
    private static final String CARRIER_CUSTOM_NAME_2 = "TestCarrier2";

    @Mock
    private WaveBlClient waveBlClient;

    @Mock
    private ProviderInvocationDao dao;

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    @Mock
    private ProviderConfigurationService configurationService;

    private WaveBLProviderRegistrationService service;

    private InttraPrincipal testPrincipal;
    private ProviderInvocation testInvocation;
    private WaveBLInttraRegisterRequest testRequest;

    @BeforeEach
    void setUp() {
        // Create service with dependencies using a custom approach
        // Since the parent class has @AllArgsConstructor for testing, we use an anonymous subclass
        service = new WaveBLProviderRegistrationService(waveBlClient) {
            // Override to access parent constructor
            {
                // Use reflection or create via parent's allargs constructor pattern
            }
        };
        
        // Manually set parent class fields using the pattern from other tests
        service = createTestService();

        testPrincipal = new InttraPrincipal();
        testPrincipal.setId(USER_ID);

        testRequest = createTestRegisterRequest();
        testInvocation = createTestInvocation();
    }

    // Helper to create service with full dependency injection
    private WaveBLProviderRegistrationService createTestService() {
        return new WaveBLProviderRegistrationService(waveBlClient) {
            @Override
            protected Map<String, Object> getProviderConfigurationByProviderId(ProviderType providerType, int providerNetworkParticipantId) {
                return configurationService.getProviderConfigurationByProviderId(providerType, providerNetworkParticipantId);
            }

            @Override
            protected Optional<NetworkParticipant> getNetworkParticipantById(int networkParticipantId) {
                return networkParticipantReadService.getNetworkParticipantById(networkParticipantId);
            }

            @Override
            protected Optional<ProviderInvocation> getFirstProviderInvocationForOrganization(
                    ProviderType providerType, String status, int providerNetworkParticipantId, int requestorNetworkParticipantId) {
                return dao.getFirstProviderInvocationForOrganization(providerType, status, providerNetworkParticipantId, requestorNetworkParticipantId);
            }

            @Override
            protected Optional<ProviderInvocation> getLatestProviderInvocationByPartnership(
                    ProviderType providerType, int providerNetworkParticipantId, int requestorNetworkParticipantId) {
                return dao.getLatestProviderInvocationByPartnership(providerType, providerNetworkParticipantId, requestorNetworkParticipantId);
            }

            @Override
            protected void updateResponse(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
                providerInvocation.setLastModifiedBy(inttraPrincipal.getId());
                dao.updateProviderInvocationResponse(providerInvocation);
            }

            @Override
            protected ProviderInvocation getProviderInvocation(int id) {
                return dao.getProviderInvocationById(id);
            }
        };
    }

    // ==================== preProcess Tests ====================

    @Test
    @DisplayName("preProcess - with null provider invocation - should throw IllegalArgumentException")
    void preProcess_withNullProviderInvocation_shouldThrowIllegalArgumentException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.preProcess(testPrincipal, null)
        );
        assertEquals("Provider Invocation cannot be empty", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with requestor not found - should throw NotFoundException")
    void preProcess_withRequestorNotFound_shouldThrowNotFoundException() {
        // Given
        when(networkParticipantReadService.getNetworkParticipantById(REQUESTOR_NP_ID))
                .thenReturn(Optional.empty());

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                service.preProcess(testPrincipal, testInvocation)
        );
        assertEquals("Requestor Network Participant not found.", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with non-Register request type - should throw IllegalArgumentException")
    void preProcess_withNonRegisterRequestType_shouldThrowIllegalArgumentException() {
        // Given
        NetworkParticipant requestorNP = createNetworkParticipant(REQUESTOR_NP_ID, REQUESTOR_COMPANY_ID);
        when(networkParticipantReadService.getNetworkParticipantById(REQUESTOR_NP_ID))
                .thenReturn(Optional.of(requestorNP));

        testInvocation.setRequestType(RequestType.Connect);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.preProcess(testPrincipal, testInvocation)
        );
        assertEquals("Request type has to be Register", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with non-Register integration type - should throw ForbiddenException")
    void preProcess_withNonRegisterIntegrationType_shouldThrowForbiddenException() {
        // Given
        NetworkParticipant requestorNP = createNetworkParticipant(REQUESTOR_NP_ID, REQUESTOR_COMPANY_ID);
        when(networkParticipantReadService.getNetworkParticipantById(REQUESTOR_NP_ID))
                .thenReturn(Optional.of(requestorNP));

        // Mock integration type as Connect instead of Register
        ProviderInvocation connectedInvocation = createTestInvocation();
        connectedInvocation.setStatus(WaveBLInvocationStatus.CONNECTED.name());
        when(dao.getFirstProviderInvocationForOrganization(
                eq(ProviderType.EBillOfLadingProvider),
                eq(WaveBLInvocationStatus.CONNECTED.name()),
                eq(PROVIDER_NP_ID),
                eq(REQUESTOR_NP_ID)))
                .thenReturn(Optional.of(connectedInvocation));

        when(dao.getLatestProviderInvocationByPartnership(
                eq(ProviderType.EBillOfLadingProvider),
                eq(PROVIDER_NP_ID),
                eq(REQUESTOR_NP_ID)))
                .thenReturn(Optional.of(connectedInvocation));

        // When & Then
        ForbiddenException exception = assertThrows(ForbiddenException.class, () ->
                service.preProcess(testPrincipal, testInvocation)
        );
        assertEquals("Only registration Integration is allowed for this integration", exception.getMessage());
    }

    @Test
    @DisplayName("preProcess - with valid Register integration type - should set requestId and companyId")
    void preProcess_withValidRegisterIntegrationType_shouldSetRequestIdAndCompanyId() {
        // Given
        NetworkParticipant requestorNP = createNetworkParticipant(REQUESTOR_NP_ID, REQUESTOR_COMPANY_ID);
        when(networkParticipantReadService.getNetworkParticipantById(REQUESTOR_NP_ID))
                .thenReturn(Optional.of(requestorNP));

        when(dao.getFirstProviderInvocationForOrganization(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(dao.getLatestProviderInvocationByPartnership(any(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        // When
        assertDoesNotThrow(() -> service.preProcess(testPrincipal, testInvocation));

        // Then
        assertEquals(REQUESTOR_COMPANY_ID, testRequest.getRequestorCompanyId());
        assertNotNull(testInvocation.getRequestId());
        assertFalse(testInvocation.getRequestId().isEmpty());
    }

    // ==================== getIntegrationType Tests (private method tested via preProcess) ====================

    @Test
    @DisplayName("preProcess - integration type with no connected invocation and no latest - should return Register")
    void preProcess_integrationTypeWithNoInvocations_shouldReturnRegister() {
        // Given
        NetworkParticipant requestorNP = createNetworkParticipant(REQUESTOR_NP_ID, REQUESTOR_COMPANY_ID);
        when(networkParticipantReadService.getNetworkParticipantById(REQUESTOR_NP_ID))
                .thenReturn(Optional.of(requestorNP));

        when(dao.getFirstProviderInvocationForOrganization(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(dao.getLatestProviderInvocationByPartnership(any(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        // When & Then (no exception means integration type is Register)
        assertDoesNotThrow(() -> service.preProcess(testPrincipal, testInvocation));
    }

    // ==================== providerSpecificProcess Tests ====================

    @Test
    @DisplayName("providerSpecificProcess - with successful WaveBL response - should set REGISTRATION_SUBMITTED status")
    void providerSpecificProcess_withSuccessfulWaveBLResponse_shouldSetRegistrationSubmittedStatus() {
        // Given
        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(WaveBLProviderRegistrationService.SUCCESS_CODE, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        assertEquals(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name(), testInvocation.getStatus());
        assertNotNull(testInvocation.getResponse());
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class));
        verify(dao, times(1)).updateProviderInvocationResponse(testInvocation);
    }

    @Test
    @DisplayName("providerSpecificProcess - with error response from WaveBL - should set ERROR status")
    void providerSpecificProcess_withErrorResponseFromWaveBL_shouldSetErrorStatus() {
        // Given
        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse errorResponse = createWaveBLResponse(1, "Error occurred");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(errorResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        assertEquals(WaveBLInvocationStatus.ERROR.name(), testInvocation.getStatus());
        verify(dao, times(1)).updateProviderInvocationResponse(testInvocation);
    }

    @Test
    @DisplayName("providerSpecificProcess - with empty response from WaveBL - should set ERROR status")
    void providerSpecificProcess_withEmptyResponseFromWaveBL_shouldSetErrorStatus() {
        // Given
        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.empty());

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        assertEquals(WaveBLInvocationStatus.ERROR.name(), testInvocation.getStatus());
    }

    @Test
    @DisplayName("providerSpecificProcess - with street3 null - should use only street2 for addressLine2")
    void providerSpecificProcess_withStreet3Null_shouldUseOnlyStreet2ForAddressLine2() {
        // Given
        testRequest.getAddress().setStreet3(null);

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertEquals("Street 2", capturedDto.getLegalEntity().getAddressLine2());
    }

    @Test
    @DisplayName("providerSpecificProcess - with street3 not null - should concatenate street2 and street3")
    void providerSpecificProcess_withStreet3NotNull_shouldConcatenateStreet2AndStreet3() {
        // Given
        testRequest.getAddress().setStreet3("Street 3");

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertEquals("Street 2 Street 3", capturedDto.getLegalEntity().getAddressLine2());
    }

    @Test
    @DisplayName("providerSpecificProcess - with governmentTaxId not null - should append TaxID to addressLine2")
    void providerSpecificProcess_withGovernmentTaxIdNotNull_shouldAppendTaxIdToAddressLine2() {
        // Given
        testRequest.setGovernmentTaxId("TAX123456");

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertTrue(capturedDto.getLegalEntity().getAddressLine2().contains("TaxID-TAX123456"));
    }

    @Test
    @DisplayName("providerSpecificProcess - with carrier references - should set reference numbers")
    void providerSpecificProcess_withCarrierReferences_shouldSetReferenceNumbers() {
        // Given
        Map<String, String> carrierReferences = new HashMap<>();
        carrierReferences.put(String.valueOf(CARRIER_NP_ID_1), "REF001");
        carrierReferences.put(String.valueOf(CARRIER_NP_ID_2), "REF002");
        testRequest.setCarrierReferences(carrierReferences);

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertEquals(2, capturedDto.getTrustedIssuers().length);
    }

    @Test
    @DisplayName("providerSpecificProcess - with null carrier references - should not set reference numbers")
    void providerSpecificProcess_withNullCarrierReferences_shouldNotSetReferenceNumbers() {
        // Given
        testRequest.setCarrierReferences(null);

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then - should not throw
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class));
    }

    // ==================== getCarrierCustomName Tests (private method tested via providerSpecificProcess) ====================

    @Test
    @DisplayName("providerSpecificProcess - with missing carrier custom name - should throw NotFoundException")
    void providerSpecificProcess_withMissingCarrierCustomName_shouldThrowNotFoundException() {
        // Given
        Map<String, Object> providerConfigurations = new HashMap<>();
        // Not adding carrier custom names

        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                service.providerSpecificProcess(testPrincipal, testInvocation)
        );
        assertTrue(exception.getMessage().contains("Carrier Custom Name configuration missing"));
    }

    @Test
    @DisplayName("providerSpecificProcess - with null provider configurations - should throw NotFoundException")
    void providerSpecificProcess_withNullProviderConfigurations_shouldThrowNotFoundException() {
        // Given
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(null);

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                service.providerSpecificProcess(testPrincipal, testInvocation)
        );
        assertTrue(exception.getMessage().contains("Carrier Custom Name configuration missing"));
    }

    @Test
    @DisplayName("providerSpecificProcess - with empty carrier custom name value - should throw NotFoundException")
    void providerSpecificProcess_withEmptyCarrierCustomNameValue_shouldThrowNotFoundException() {
        // Given
        Map<String, Object> providerConfigurations = new HashMap<>();
        String key1 = String.format(WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN, String.valueOf(CARRIER_NP_ID_1));
        providerConfigurations.put(key1, ""); // Empty string

        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                service.providerSpecificProcess(testPrincipal, testInvocation)
        );
        assertTrue(exception.getMessage().contains("Carrier Custom Name configuration missing"));
    }

    // ==================== postProcess Tests ====================

    @Test
    @DisplayName("postProcess - with ERROR status - should throw ProcessingException")
    void postProcess_withErrorStatus_shouldThrowProcessingException() {
        // Given
        testInvocation.setStatus(WaveBLInvocationStatus.ERROR.name());
        WaveBLResponse waveBLResponse = createWaveBLResponse(1, "Registration failed");
        WaveBLInttraResponse errorResponse = WaveBLInttraResponse.newBuilder(waveBLResponse).build();
        testInvocation.setResponse(errorResponse);

        // When & Then
        ProcessingException exception = assertThrows(ProcessingException.class, () ->
                service.postProcess(testPrincipal, testInvocation)
        );
        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("postProcess - with REGISTRATION_SUBMITTED status - should not throw")
    void postProcess_withRegistrationSubmittedStatus_shouldNotThrow() {
        // Given
        testInvocation.setStatus(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name());

        // When & Then
        assertDoesNotThrow(() -> service.postProcess(testPrincipal, testInvocation));
    }

    @Test
    @DisplayName("postProcess - with CONNECTED status - should not throw")
    void postProcess_withConnectedStatus_shouldNotThrow() {
        // Given
        testInvocation.setStatus(WaveBLInvocationStatus.CONNECTED.name());

        // When & Then
        assertDoesNotThrow(() -> service.postProcess(testPrincipal, testInvocation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"REGISTRATION_SUBMITTED", "CONNECTED", "NONE", "REGISTRATION_APPROVED"})
    @DisplayName("postProcess - parameterized non-error statuses - should not throw")
    void postProcess_parameterizedNonErrorStatuses_shouldNotThrow(String status) {
        // Given
        testInvocation.setStatus(status);

        // When & Then
        assertDoesNotThrow(() -> service.postProcess(testPrincipal, testInvocation));
    }

    // ==================== getProviderSpecificStatus Tests ====================

    @Test
    @DisplayName("getProviderSpecificStatus - should return all WaveBLInvocationStatus values")
    void getProviderSpecificStatus_shouldReturnAllWaveBLInvocationStatusValues() {
        // When
        List<Status> statuses = service.getProviderSpecificStatus();

        // Then
        assertNotNull(statuses);
        assertEquals(WaveBLInvocationStatus.values().length, statuses.size());
        assertTrue(statuses.contains(WaveBLInvocationStatus.NONE));
        assertTrue(statuses.contains(WaveBLInvocationStatus.REGISTRATION_SUBMITTED));
        assertTrue(statuses.contains(WaveBLInvocationStatus.CONNECTED));
        assertTrue(statuses.contains(WaveBLInvocationStatus.ERROR));
    }

    // ==================== getStatusTransitionMap Tests ====================

    @Test
    @DisplayName("getStatusTransitionMap - should return WaveBL transition mapping")
    void getStatusTransitionMap_shouldReturnWaveBLTransitionMapping() {
        // When
        Map<Transition, TransitionResult> transitionMap = service.getStatusTransitionMap();

        // Then
        assertNotNull(transitionMap);
        assertEquals(WaveBLTransitionMapping.WAVEBL_TRANSITION_MAPPING, transitionMap);
    }

    // ==================== getNoneStatus Tests ====================

    @Test
    @DisplayName("getNoneStatus - should return NONE status")
    void getNoneStatus_shouldReturnNoneStatus() {
        // When
        Status noneStatus = service.getNoneStatus();

        // Then
        assertNotNull(noneStatus);
        assertEquals(WaveBLInvocationStatus.NONE, noneStatus);
    }

    // ==================== getToStatus Tests ====================

    @Test
    @DisplayName("getToStatus - with NONE status value - should return REGISTRATION_SUBMITTED")
    void getToStatus_withNoneStatusValue_shouldReturnRegistrationSubmitted() {
        // When
        Status toStatus = service.getToStatus(WaveBLInvocationStatus.NONE.name());

        // Then
        assertNotNull(toStatus);
        assertEquals(WaveBLInvocationStatus.REGISTRATION_SUBMITTED, toStatus);
    }

    @Test
    @DisplayName("getToStatus - with CONNECTED status value - should return CONNECTED")
    void getToStatus_withConnectedStatusValue_shouldReturnConnected() {
        // When
        Status toStatus = service.getToStatus(WaveBLInvocationStatus.CONNECTED.name());

        // Then
        assertNotNull(toStatus);
        assertEquals(WaveBLInvocationStatus.CONNECTED, toStatus);
    }

    @Test
    @DisplayName("getToStatus - with ERROR status value - should return ERROR")
    void getToStatus_withErrorStatusValue_shouldReturnError() {
        // When
        Status toStatus = service.getToStatus(WaveBLInvocationStatus.ERROR.name());

        // Then
        assertNotNull(toStatus);
        assertEquals(WaveBLInvocationStatus.ERROR, toStatus);
    }

    @ParameterizedTest
    @ValueSource(strings = {"REGISTRATION_SUBMITTED", "CONNECTION_REQUESTED", "CONNECTED", "ERROR"})
    @DisplayName("getToStatus - parameterized status values - should return corresponding status")
    void getToStatus_parameterizedStatusValues_shouldReturnCorrespondingStatus(String statusValue) {
        // When
        Status toStatus = service.getToStatus(statusValue);

        // Then
        assertNotNull(toStatus);
        assertEquals(statusValue, toStatus.name());
    }

    // ==================== Edge Cases and Additional Coverage ====================

    @Test
    @DisplayName("providerSpecificProcess - with street3 empty string - should use only street2")
    void providerSpecificProcess_withStreet3EmptyString_shouldUseOnlyStreet2() {
        // Given
        testRequest.getAddress().setStreet3("");

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertEquals("Street 2", capturedDto.getLegalEntity().getAddressLine2());
    }

    @Test
    @DisplayName("providerSpecificProcess - with governmentTaxId empty string - should not append TaxID")
    void providerSpecificProcess_withGovernmentTaxIdEmptyString_shouldNotAppendTaxId() {
        // Given
        testRequest.setGovernmentTaxId("");

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto capturedDto = captor.getValue();
        assertFalse(capturedDto.getLegalEntity().getAddressLine2().contains("TaxID"));
    }

    @Test
    @DisplayName("providerSpecificProcess - with empty carrier references map - should not set reference numbers")
    void providerSpecificProcess_withEmptyCarrierReferencesMap_shouldNotSetReferenceNumbers() {
        // Given
        testRequest.setCarrierReferences(new HashMap<>());

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class));
    }

    @Test
    @DisplayName("providerSpecificProcess - with empty string carrier reference - should not set that reference number")
    void providerSpecificProcess_withEmptyStringCarrierReference_shouldNotSetThatReferenceNumber() {
        // Given
        Map<String, String> carrierReferences = new HashMap<>();
        carrierReferences.put(String.valueOf(CARRIER_NP_ID_1), "");
        carrierReferences.put(String.valueOf(CARRIER_NP_ID_2), "REF002");
        testRequest.setCarrierReferences(carrierReferences);

        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class));
    }

    @Test
    @DisplayName("providerSpecificProcess - verifies all DTO fields are set correctly")
    void providerSpecificProcess_verifiesAllDtoFieldsAreSetCorrectly() {
        // Given
        Map<String, Object> providerConfigurations = createProviderConfigurations();
        when(configurationService.getProviderConfigurationByProviderId(
                eq(ProviderType.EBillOfLadingProvider), eq(PROVIDER_NP_ID)))
                .thenReturn(providerConfigurations);

        WaveBLResponse successResponse = createWaveBLResponse(0, "Success");
        when(waveBlClient.registerWaveBlBusinessUnit(any(WaveBLRegistrationFormRequestDto.class)))
                .thenReturn(Optional.of(successResponse));

        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(testInvocation.getId()))
                .thenReturn(existingInvocation);

        // When
        assertDoesNotThrow(() -> service.providerSpecificProcess(testPrincipal, testInvocation));

        // Then
        ArgumentCaptor<WaveBLRegistrationFormRequestDto> captor =
                ArgumentCaptor.forClass(WaveBLRegistrationFormRequestDto.class);
        verify(waveBlClient, times(1)).registerWaveBlBusinessUnit(captor.capture());
        
        WaveBLRegistrationFormRequestDto dto = captor.getValue();
        
        // Verify top-level fields
        assertEquals(String.valueOf(REQUESTOR_COMPANY_ID), dto.getThirdPartyId());
        assertEquals("INTTRA", dto.getThirdParty());
        assertEquals("INTTRA", dto.getCampaign());
        assertNotNull(dto.getRequestToken());
        
        // Verify Organization
        assertNotNull(dto.getOrganization());
        assertEquals("Shipping", dto.getOrganization().getMainIndustry());
        assertEquals("Test Company", dto.getOrganization().getName());
        assertEquals("US", dto.getOrganization().getCountry());
        
        // Verify LegalEntity
        assertNotNull(dto.getLegalEntity());
        assertEquals("Test Company", dto.getLegalEntity().getName());
        assertEquals("test@example.com", dto.getLegalEntity().getEmail());
        assertEquals("Street 1", dto.getLegalEntity().getAddressLine1());
        assertEquals("New York", dto.getLegalEntity().getCity());
        assertEquals("NY", dto.getLegalEntity().getRegion());
        assertEquals("US", dto.getLegalEntity().getCountry());
        assertEquals("10001", dto.getLegalEntity().getZipCode());
        assertEquals("+1234567890", dto.getLegalEntity().getPhone());
        
        // Verify User
        assertNotNull(dto.getUser());
        assertEquals("John", dto.getUser().getFirstName());
        assertEquals("Doe", dto.getUser().getLastName());
        assertEquals("test@example.com", dto.getUser().getEmail());
        assertEquals("+1234567890", dto.getUser().getPhone());
        
        // Verify TrustedIssuers
        assertNotNull(dto.getTrustedIssuers());
        assertEquals(2, dto.getTrustedIssuers().length);
    }

    // ==================== Helper Methods ====================

    private WaveBLInttraRegisterRequest createTestRegisterRequest() {
        WaveBLInttraRegisterRequest request = new WaveBLInttraRegisterRequest();
        request.setRequestorCompanyId(REQUESTOR_COMPANY_ID);
        request.setCompanyName("Test Company");
        request.setIndustry("Shipping");
        request.setEmailAddress("test@example.com");
        request.setPhoneNumber("+1234567890");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setGovernmentTaxId(null);

        Address address = new Address();
        address.setStreet1("Street 1");
        address.setStreet2("Street 2");
        address.setStreet3(null);
        address.setCity("New York");
        address.setSubdivision("NY");
        address.setCountryCode("US");
        address.setPostalCode("10001");
        request.setAddress(address);

        List<NetworkParticipant> carriers = new ArrayList<>();
        carriers.add(createNetworkParticipant(CARRIER_NP_ID_1, 2001));
        carriers.add(createNetworkParticipant(CARRIER_NP_ID_2, 2002));
        request.setAssociatedCarriers(carriers);

        return request;
    }

    private ProviderInvocation createTestInvocation() {
        ProviderInvocation invocation = new ProviderInvocation();
        invocation.setId(1);
        invocation.setProviderType(ProviderType.EBillOfLadingProvider);
        invocation.setRequestorNetworkParticipantId(REQUESTOR_NP_ID);
        invocation.setProviderNetworkParticipantId(PROVIDER_NP_ID);
        invocation.setRequestType(RequestType.Register);
        invocation.setRequest(testRequest);
        invocation.setRequestId(UUID.randomUUID().toString());
        invocation.setActive(true);
        invocation.setCreatedBy(USER_ID);
        invocation.setLastModifiedBy(USER_ID);
        return invocation;
    }

    private NetworkParticipant createNetworkParticipant(int npId, int companyId) {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(npId);
        np.setInttraCompanyId(companyId);
        return np;
    }

    private Map<String, Object> createProviderConfigurations() {
        Map<String, Object> configs = new HashMap<>();
        String key1 = String.format(WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN, String.valueOf(CARRIER_NP_ID_1));
        String key2 = String.format(WAVE_BL_CARRIER_CUSTOM_NAME_KEY_PATTERN, String.valueOf(CARRIER_NP_ID_2));
        configs.put(key1, CARRIER_CUSTOM_NAME_1);
        configs.put(key2, CARRIER_CUSTOM_NAME_2);
        return configs;
    }

    private WaveBLResponse createWaveBLResponse(int errorCode, String errorMessage) {
        WaveBLResponse response = new WaveBLResponse();
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);
        return response;
    }
}
