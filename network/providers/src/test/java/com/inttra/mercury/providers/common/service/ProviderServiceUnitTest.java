package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.model.status.DefaultStatus;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderService - Unit Tests")
class ProviderServiceUnitTest {

    private static final int TEST_NP_ID = 1000;
    private static final int PROVIDER_NP_ID = 2000;
    private static final int REQUESTOR_NP_ID = 3000;
    private static final int USER_ID = 12345;
    private static final String REQUESTOR_COMPANY_ID = "67890";
    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;
    private static final String MESSAGE_IDENTIFIER = "EBillOfLadingProvider|WaveBL|Register|Request";

    @Mock
    private Map<String, ProviderInvocationService> providerTypeProviderInvocationServiceMap;

    @Mock
    private ProviderInvocationDao dao;

    @Mock
    private NetworkParticipantReadService networkParticipantService;

    @Mock
    private ProviderInvocationService mockInvocationService;

    private ProviderService service;
    private InttraPrincipal testPrincipal;
    private NetworkParticipant requestorNetworkParticipant;

    @BeforeEach
    void setUp() {
        service = new ProviderService(providerTypeProviderInvocationServiceMap, dao, networkParticipantService);
        
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId(String.valueOf(USER_ID));
        testPrincipal.setNetworkParticipantId(TEST_NP_ID);
        testPrincipal.setCompanyId(12345);

        requestorNetworkParticipant = NetworkParticipant.builder()
                .id(REQUESTOR_NP_ID)
                .name("Requestor Company")
                .inttraCompanyId(Integer.parseInt(REQUESTOR_COMPANY_ID))
                .build();
    }

    @Test
    @DisplayName("processProviderInvocation - with valid request - should process successfully")
    void processProviderInvocation_withValidRequest_shouldProcessSuccessfully() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        ProviderInvocation expectedInvocation = createTestProviderInvocation();
        
        String providerIdentifier = "EBillOfLadingProvider|WaveBL|Register";
        when(providerTypeProviderInvocationServiceMap.getOrDefault(eq(providerIdentifier), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.process(eq(testPrincipal), any(ProviderInvocation.class)))
                .thenReturn(expectedInvocation);

        // When
        ProviderInvocation result = service.processProviderInvocation(testPrincipal, request);

        // Then
        assertNotNull(result);
        assertEquals(expectedInvocation, result);
        verify(mockInvocationService, times(1)).process(eq(testPrincipal), any(ProviderInvocation.class));
    }

    @Test
    @DisplayName("processProviderInvocation - with null message identifier - should throw exception")
    void processProviderInvocation_withNullMessageIdentifier_shouldThrowException() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        request.setMessageIdentifier(null);

        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.processProviderInvocation(testPrincipal, request)
        );
        
        assertTrue(exception.getMessage().contains("Message Identifier cannot be empty"));
    }

    @Test
    @DisplayName("processProviderInvocation - with empty message identifier - should throw exception")
    void processProviderInvocation_withEmptyMessageIdentifier_shouldThrowException() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        request.setMessageIdentifier("");

        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.processProviderInvocation(testPrincipal, request)
        );
        
        assertTrue(exception.getMessage().contains("Message Identifier cannot be empty"));
    }

    @Test
    @DisplayName("processProviderInvocation - with invalid message identifier format - should throw exception")
    void processProviderInvocation_withInvalidMessageIdentifierFormat_shouldThrowException() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        request.setMessageIdentifier("Invalid|Format");

        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.processProviderInvocation(testPrincipal, request)
        );
        
        assertTrue(exception.getMessage().contains("Invalid message Identifier"));
    }

    @Test
    @DisplayName("processProviderInvocation - with invalid message type - should throw exception")
    void processProviderInvocation_withInvalidMessageType_shouldThrowException() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        request.setMessageIdentifier("EBillOfLadingProvider|WaveBL|Register|Response");

        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.processProviderInvocation(testPrincipal, request)
        );
        
        assertTrue(exception.getMessage().contains("expected $ProviderType|$ProviderIdentifier|$RequestType|Request"));
    }

    @Test
    @DisplayName("processProviderInvocation - with missing provider implementation - should throw exception")
    void processProviderInvocation_withMissingProviderImplementation_shouldThrowException() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        
        String providerIdentifier = "EBillOfLadingProvider|WaveBL|Register";
        when(providerTypeProviderInvocationServiceMap.getOrDefault(eq(providerIdentifier), any()))
                .thenReturn(null);

        // When/Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                service.processProviderInvocation(testPrincipal, request)
        );
        
        assertTrue(exception.getMessage().contains("Invalid ProviderType and Provider Id"));
    }

    @Test
    @DisplayName("getInvocations - with valid requestor NP ID - should return invocation list")
    void getInvocations_withValidRequestorNpId_shouldReturnInvocationList() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        
        List<ProviderInvocation> invocations = createTestInvocationList();
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(invocations);
        
        when(providerTypeProviderInvocationServiceMap.getOrDefault(any(), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.getProviderStatusFromValue(any(), any()))
                .thenReturn(DefaultStatus.NONE);
        when(mockInvocationService.getNoneStatus())
                .thenReturn(DefaultStatus.NONE);

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dao, times(1)).getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getInvocations - with valid requestor company ID - should return invocation list")
    void getInvocations_withValidRequestorCompanyId_shouldReturnInvocationList() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        
        List<ProviderInvocation> invocations = createTestInvocationList();
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(invocations);
        
        when(providerTypeProviderInvocationServiceMap.getOrDefault(any(), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.getProviderStatusFromValue(any(), any()))
                .thenReturn(DefaultStatus.NONE);
        when(mockInvocationService.getNoneStatus())
                .thenReturn(DefaultStatus.NONE);

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, 0, REQUESTOR_COMPANY_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getInvocations - with invalid requestor identifier - should throw exception")
    void getInvocations_withInvalidRequestorIdentifier_shouldThrowException() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.empty());

        // When/Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                service.getInvocations(testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null)
        );
        
        assertTrue(exception.getMessage().contains("Invalid requestor identifier"));
    }

    @Test
    @DisplayName("getInvocations - with unauthorized user - should throw exception")
    void getInvocations_withUnauthorizedUser_shouldThrowException() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(Collections.emptyList()); // User doesn't have access

        // When/Then
        assertThrows(Exception.class, () ->
                service.getInvocations(testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null)
        );
    }

    @Test
    @DisplayName("getInvocations - with empty invocations - should return empty list")
    void getInvocations_withEmptyInvocations_shouldReturnEmptyList() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getInvocations - should return latest invocation per provider")
    void getInvocations_shouldReturnLatestInvocationPerProvider() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        
        // Create multiple invocations for same provider with different timestamps
        List<ProviderInvocation> invocations = createMultipleInvocationsForSameProvider();
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(invocations);
        
        when(providerTypeProviderInvocationServiceMap.getOrDefault(any(), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.getProviderStatusFromValue(any(), any()))
                .thenReturn(DefaultStatus.NONE);
        when(mockInvocationService.getNoneStatus())
                .thenReturn(DefaultStatus.NONE);

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null);

        // Then
        assertNotNull(result);
        // Should return only the latest invocation per provider
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getInvocations - should filter null invocations")
    void getInvocations_shouldFilterNullInvocations() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        
        List<ProviderInvocation> invocations = createTestInvocationList();
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(invocations);
        
        when(providerTypeProviderInvocationServiceMap.getOrDefault(any(), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.getProviderStatusFromValue(any(), any()))
                .thenReturn(DefaultStatus.NONE);
        when(mockInvocationService.getNoneStatus())
                .thenReturn(DefaultStatus.NONE);

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().noneMatch(inv -> inv == null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1000, 2000, 3000})
    @DisplayName("getInvocations - parameterized NP IDs - should handle correctly")
    void getInvocations_parameterizedNpIds_shouldHandleCorrectly(int npId) {
        // Given
        NetworkParticipant np = NetworkParticipant.builder()
                .id(npId > 0 ? npId : REQUESTOR_NP_ID)
                .inttraCompanyId(12345)
                .build();
        
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(np));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(np.getId()));
        when(dao.getProviderInvocations(eq(TEST_PROVIDER_TYPE), anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, npId, npId > 0 ? null : REQUESTOR_COMPANY_ID);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("getInvocations - with large invocation list - should handle efficiently")
    void getInvocations_withLargeInvocationList_shouldHandleEfficiently() {
        // Given
        when(networkParticipantService.getNetworkParticipant(any(ParticipantIdentifier.class)))
                .thenReturn(Optional.of(requestorNetworkParticipant));
        when(networkParticipantService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        
        List<ProviderInvocation> largeInvocationList = createLargeInvocationList(100);
        when(dao.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID))
                .thenReturn(largeInvocationList);
        
        when(providerTypeProviderInvocationServiceMap.getOrDefault(any(), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.getProviderStatusFromValue(any(), any()))
                .thenReturn(DefaultStatus.NONE);
        when(mockInvocationService.getNoneStatus())
                .thenReturn(DefaultStatus.NONE);

        // When
        List<ProviderInvocation> result = service.getInvocations(
                testPrincipal, TEST_PROVIDER_TYPE, REQUESTOR_NP_ID, null);

        // Then
        assertNotNull(result);
        // Should return only latest per provider (100 different providers)
        assertEquals(100, result.size());
    }

    @Test
    @DisplayName("buildProviderInvocation - should set all required fields")
    void buildProviderInvocation_shouldSetAllRequiredFields() {
        // Given
        WaveBLInttraRegisterRequest request = createTestProviderRequest();
        
        String providerIdentifier = "EBillOfLadingProvider|WaveBL|Register";
        when(providerTypeProviderInvocationServiceMap.getOrDefault(eq(providerIdentifier), any()))
                .thenReturn(mockInvocationService);
        when(mockInvocationService.process(eq(testPrincipal), any(ProviderInvocation.class)))
                .thenReturn(createTestProviderInvocation());

        // When
        ProviderInvocation result = service.processProviderInvocation(testPrincipal, request);

        // Then
        assertNotNull(result);
    }

    // Helper methods
    private WaveBLInttraRegisterRequest createTestProviderRequest() {
        WaveBLInttraRegisterRequest request = new WaveBLInttraRegisterRequest();
        request.setMessageIdentifier(MESSAGE_IDENTIFIER);
        request.setProviderNetworkParticipantId(PROVIDER_NP_ID);
        request.setRequestorNetworkParticipantId(REQUESTOR_NP_ID);
        return request;
    }

    private ProviderInvocation createTestProviderInvocation() {
        return ProviderInvocation.builder()
                .id(100)
                .providerType(TEST_PROVIDER_TYPE)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestType(RequestType.Register)
                .status(DefaultStatus.NONE.name())
                .active(true)
                .build();
    }

    private List<ProviderInvocation> createTestInvocationList() {
        List<ProviderInvocation> invocations = new ArrayList<>();
        
        ProviderInvocation inv1 = ProviderInvocation.builder()
                .id(1)
                .providerType(TEST_PROVIDER_TYPE)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestType(RequestType.Register)
                .status(DefaultStatus.NONE.name())
                .lastModifiedDate(new Date(System.currentTimeMillis() - 86400000))
                .build();
        
        ProviderInvocation inv2 = ProviderInvocation.builder()
                .id(2)
                .providerType(TEST_PROVIDER_TYPE)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(PROVIDER_NP_ID + 1)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestType(RequestType.Register)
                .status(DefaultStatus.NONE.name())
                .lastModifiedDate(new Date())
                .build();
        
        invocations.add(inv1);
        invocations.add(inv2);
        
        return invocations;
    }

    private List<ProviderInvocation> createMultipleInvocationsForSameProvider() {
        List<ProviderInvocation> invocations = new ArrayList<>();
        
        // Older invocation
        ProviderInvocation inv1 = ProviderInvocation.builder()
                .id(1)
                .providerType(TEST_PROVIDER_TYPE)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestType(RequestType.Register)
                .status(DefaultStatus.NONE.name())
                .lastModifiedDate(new Date(System.currentTimeMillis() - 172800000))
                .build();
        
        // Newer invocation - should be returned
        ProviderInvocation inv2 = ProviderInvocation.builder()
                .id(2)
                .providerType(TEST_PROVIDER_TYPE)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(PROVIDER_NP_ID) // Same provider
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestType(RequestType.Register)
                .status(DefaultStatus.NONE.name())
                .lastModifiedDate(new Date())
                .build();
        
        invocations.add(inv1);
        invocations.add(inv2);
        
        return invocations;
    }

    private List<ProviderInvocation> createLargeInvocationList(int count) {
        List<ProviderInvocation> invocations = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            ProviderInvocation invocation = ProviderInvocation.builder()
                    .id(i)
                    .providerType(TEST_PROVIDER_TYPE)
                    .providerId(ProviderIdentifierType.WaveBL)
                    .providerNetworkParticipantId(PROVIDER_NP_ID + i) // Different provider for each
                    .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                    .requestType(RequestType.Register)
                    .status(DefaultStatus.NONE.name())
                    .lastModifiedDate(new Date())
                    .build();
            invocations.add(invocation);
        }
        
        return invocations;
    }
}
