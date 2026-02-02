package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.status.DefaultStatus;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderInvocationService - Unit Tests")
class ProviderInvocationServiceUnitTest {

    private static final int TEST_NP_ID = 1000;
    private static final int PROVIDER_NP_ID = 2000;
    private static final int REQUESTOR_NP_ID = 3000;
    private static final int INVOCATION_ID = 100;
    private static final int USER_ID = 12345;
    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;

    @Mock
    private ProviderInvocationDao dao;

    @Mock
    private ProviderConfigurationService configurationService;

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    private TestProviderInvocationService service;
    private InttraPrincipal testPrincipal;
    private ProviderInvocation testInvocation;

    @BeforeEach
    void setUp() {
        service = new TestProviderInvocationService(dao, configurationService, networkParticipantReadService);
        
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId(String.valueOf(USER_ID));
        testPrincipal.setNetworkParticipantId(TEST_NP_ID);
        testPrincipal.setCompanyId(12345);

        testInvocation = createTestInvocation();
    }

    @Test
    @DisplayName("process - with valid invocation - should complete successfully")
    void process_withValidInvocation_shouldCompleteSuccessfully() {
        // Given
        when(networkParticipantReadService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        when(dao.getLatestProviderInvocationByPartnership(any(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        doNothing().when(dao).insertProviderInvocation(any());
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(testInvocation);

        // When
        ProviderInvocation result = service.process(testPrincipal, testInvocation);

        // Then
        assertNotNull(result);
        verify(dao, times(1)).insertProviderInvocation(any());
        verify(dao, times(1)).getProviderInvocationById(INVOCATION_ID);
        assertTrue(service.preProcessCalled);
        assertTrue(service.providerSpecificProcessCalled);
        assertTrue(service.postProcessCalled);
    }

    @Test
    @DisplayName("process - should set created and modified by fields")
    void process_shouldSetCreatedAndModifiedByFields() {
        // Given
        ArgumentCaptor<ProviderInvocation> invocationCaptor = ArgumentCaptor.forClass(ProviderInvocation.class);
        
        when(networkParticipantReadService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        when(dao.getLatestProviderInvocationByPartnership(any(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        doNothing().when(dao).insertProviderInvocation(invocationCaptor.capture());
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(testInvocation);

        // When
        service.process(testPrincipal, testInvocation);

        // Then
        ProviderInvocation capturedInvocation = invocationCaptor.getValue();
        assertEquals(String.valueOf(USER_ID), capturedInvocation.getCreatedBy());
        assertEquals(String.valueOf(USER_ID), capturedInvocation.getLastModifiedBy());
        assertTrue(capturedInvocation.isActive());
    }

    @Test
    @DisplayName("process - with unauthorized user - should throw exception")
    void process_withUnauthorizedUser_shouldThrowException() {
        // Given
        when(networkParticipantReadService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(Collections.emptyList()); // User doesn't have access

        // When/Then
        assertThrows(Exception.class, () ->
                service.process(testPrincipal, testInvocation)
        );
        
        verify(dao, never()).insertProviderInvocation(any());
    }

    @Test
    @DisplayName("process - with invalid state transition - should throw IllegalArgumentException")
    void process_withInvalidStateTransition_shouldThrowIllegalArgumentException() {
        // Given
        testInvocation.setStatus("INVALID_STATUS");
        
        when(networkParticipantReadService.getChildrenNetworkParticipantIds(TEST_NP_ID))
                .thenReturn(List.of(REQUESTOR_NP_ID));
        when(dao.getLatestProviderInvocationByPartnership(any(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                service.process(testPrincipal, testInvocation)
        );
    }

    @Test
    @DisplayName("getProviderInvocation - with valid ID - should return invocation with display value")
    void getProviderInvocation_withValidId_shouldReturnInvocationWithDisplayValue() {
        // Given
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(testInvocation);

        // When
        ProviderInvocation result = service.getProviderInvocation(INVOCATION_ID);

        // Then
        assertNotNull(result);
        assertEquals(INVOCATION_ID, result.getId());
        assertNotNull(result.getStatusDisplayValue());
        assertEquals("None", result.getStatusDisplayValue());
    }

    @Test
    @DisplayName("getProviderInvocation - with null result from DAO - should return null")
    void getProviderInvocation_withNullResultFromDao_shouldReturnNull() {
        // Given
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(null);

        // When
        ProviderInvocation result = service.getProviderInvocation(INVOCATION_ID);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("updateResponse - with valid invocation - should update successfully")
    void updateResponse_withValidInvocation_shouldUpdateSuccessfully() {
        // Given
        ProviderInvocation existingInvocation = createTestInvocation();
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(existingInvocation);
        doNothing().when(dao).updateProviderInvocationResponse(any());

        // When
        service.updateResponse(testPrincipal, testInvocation);

        // Then
        ArgumentCaptor<ProviderInvocation> captor = ArgumentCaptor.forClass(ProviderInvocation.class);
        verify(dao, times(1)).updateProviderInvocationResponse(captor.capture());
        assertEquals(String.valueOf(USER_ID), captor.getValue().getLastModifiedBy());
    }

    @Test
    @DisplayName("updateResponse - with non-existing invocation - should throw NotFoundException")
    void updateResponse_withNonExistingInvocation_shouldThrowNotFoundException() {
        // Given
        when(dao.getProviderInvocationById(INVOCATION_ID))
                .thenReturn(null);

        // When/Then
        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                service.updateResponse(testPrincipal, testInvocation)
        );
        
        assertTrue(exception.getMessage().contains("Invocation Details not found"));
        verify(dao, never()).updateProviderInvocationResponse(any());
    }

    @Test
    @DisplayName("updateInvocationStatus - with valid invocation - should update successfully")
    void updateInvocationStatus_withValidInvocation_shouldUpdateSuccessfully() {
        // Given
        doNothing().when(dao).updateProviderInvocationStatus(any());

        // When
        service.updateInvocationStatus(testPrincipal, testInvocation);

        // Then
        ArgumentCaptor<ProviderInvocation> captor = ArgumentCaptor.forClass(ProviderInvocation.class);
        verify(dao, times(1)).updateProviderInvocationStatus(captor.capture());
        assertEquals(String.valueOf(USER_ID), captor.getValue().getLastModifiedBy());
    }

    @Test
    @DisplayName("getLatestProviderInvocationByPartnership - with existing invocation - should return invocation")
    void getLatestProviderInvocationByPartnership_withExistingInvocation_shouldReturnInvocation() {
        // Given
        when(dao.getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(Optional.of(testInvocation));

        // When
        Optional<ProviderInvocation> result = service.getLatestProviderInvocationByPartnership(
                TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testInvocation, result.get());
    }

    @Test
    @DisplayName("getLatestProviderInvocationByPartnership - with no invocation - should return empty")
    void getLatestProviderInvocationByPartnership_withNoInvocation_shouldReturnEmpty() {
        // Given
        when(dao.getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(Optional.empty());

        // When
        Optional<ProviderInvocation> result = service.getLatestProviderInvocationByPartnership(
                TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("getProviderConfigurationByProviderId - with valid provider ID - should return configuration")
    void getProviderConfigurationByProviderId_withValidProviderId_shouldReturnConfiguration() {
        // Given
        Map<String, Object> expectedConfig = new HashMap<>();
        expectedConfig.put("key", "value");
        when(configurationService.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID))
                .thenReturn(expectedConfig);

        // When
        Map<String, Object> result = service.getProviderConfigurationByProviderId(TEST_PROVIDER_TYPE, PROVIDER_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(expectedConfig, result);
    }

    @Test
    @DisplayName("getNetworkParticipantById - with valid ID - should return network participant")
    void getNetworkParticipantById_withValidId_shouldReturnNetworkParticipant() {
        // Given
        NetworkParticipant expectedNp = NetworkParticipant.builder()
                .id(TEST_NP_ID)
                .name("Test NP")
                .build();
        when(networkParticipantReadService.getNetworkParticipantById(TEST_NP_ID))
                .thenReturn(Optional.of(expectedNp));

        // When
        Optional<NetworkParticipant> result = service.getNetworkParticipantById(TEST_NP_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(expectedNp, result.get());
    }

    @Test
    @DisplayName("getNetworkParticipantById - with invalid ID - should return empty")
    void getNetworkParticipantById_withInvalidId_shouldReturnEmpty() {
        // Given
        when(networkParticipantReadService.getNetworkParticipantById(999))
                .thenReturn(Optional.empty());

        // When
        Optional<NetworkParticipant> result = service.getNetworkParticipantById(999);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("getNetworkParticipantByINTTRACompanyId - with valid company ID - should return network participant")
    void getNetworkParticipantByINTTRACompanyId_withValidCompanyId_shouldReturnNetworkParticipant() {
        // Given
        int companyId = 12345;
        NetworkParticipant expectedNp = NetworkParticipant.builder()
                .id(TEST_NP_ID)
                .inttraCompanyId(companyId)
                .build();
        when(networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(companyId))
                .thenReturn(Optional.of(expectedNp));

        // When
        Optional<NetworkParticipant> result = service.getNetworkParticipantByINTTRACompanyId(companyId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(expectedNp, result.get());
    }

    @Test
    @DisplayName("getGroupedProviderConfigurations - with valid provider type - should return grouped configurations")
    void getGroupedProviderConfigurations_withValidProviderType_shouldReturnGroupedConfigurations() {
        // Given
        Map<Integer, List<ProviderConfiguration>> expectedMap = new HashMap<>();
        expectedMap.put(PROVIDER_NP_ID, createTestConfigurationList());
        when(configurationService.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(expectedMap);

        // When
        Map<Integer, List<ProviderConfiguration>> result = service.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE);

        // Then
        assertNotNull(result);
        assertEquals(expectedMap, result);
    }

    @Test
    @DisplayName("getFirstProviderInvocationForOrganization - with matching invocation - should return invocation")
    void getFirstProviderInvocationForOrganization_withMatchingInvocation_shouldReturnInvocation() {
        // Given
        when(dao.getFirstProviderInvocationForOrganization(TEST_PROVIDER_TYPE, "NONE", PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(Optional.of(testInvocation));

        // When
        Optional<ProviderInvocation> result = service.getFirstProviderInvocationForOrganization(
                TEST_PROVIDER_TYPE, "NONE", PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testInvocation, result.get());
    }

    @Test
    @DisplayName("getFirstProviderInvocationForOrganization - with no matching invocation - should return empty")
    void getFirstProviderInvocationForOrganization_withNoMatchingInvocation_shouldReturnEmpty() {
        // Given
        when(dao.getFirstProviderInvocationForOrganization(TEST_PROVIDER_TYPE, "NONE", PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(Optional.empty());

        // When
        Optional<ProviderInvocation> result = service.getFirstProviderInvocationForOrganization(
                TEST_PROVIDER_TYPE, "NONE", PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("getProviderInvocationByRequestId - with valid request ID - should return invocation")
    void getProviderInvocationByRequestId_withValidRequestId_shouldReturnInvocation() {
        // Given
        String requestId = "REQ-12345";
        when(dao.getProviderInvocationByRequestId(TEST_PROVIDER_TYPE, requestId))
                .thenReturn(testInvocation);

        // When
        ProviderInvocation result = service.getProviderInvocationByRequestId(TEST_PROVIDER_TYPE, requestId);

        // Then
        assertNotNull(result);
        assertEquals(testInvocation, result);
    }

    @Test
    @DisplayName("getProviderInvocationByRequestId - with invalid request ID - should return null")
    void getProviderInvocationByRequestId_withInvalidRequestId_shouldReturnNull() {
        // Given
        String requestId = "INVALID";
        when(dao.getProviderInvocationByRequestId(TEST_PROVIDER_TYPE, requestId))
                .thenReturn(null);

        // When
        ProviderInvocation result = service.getProviderInvocationByRequestId(TEST_PROVIDER_TYPE, requestId);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getProviderNetworkParticipantId - with matching configuration - should return NP ID")
    void getProviderNetworkParticipantId_withMatchingConfiguration_shouldReturnNpId() {
        // Given
        Map<Integer, List<ProviderConfiguration>> configMap = new HashMap<>();
        List<ProviderConfiguration> configs = new ArrayList<>();
        configs.add(ProviderConfiguration.builder()
                .networkParticipantId(PROVIDER_NP_ID)
                .attributeName("testAttribute")
                .attributeValue("testValue")
                .build());
        configMap.put(PROVIDER_NP_ID, configs);
        
        when(configurationService.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(configMap);

        // When
        int result = service.getProviderNetworkParticipantId(TEST_PROVIDER_TYPE, "testAttribute", "testValue");

        // Then
        assertEquals(PROVIDER_NP_ID, result);
    }

    @Test
    @DisplayName("getProviderNetworkParticipantId - with no matching configuration - should throw exception")
    void getProviderNetworkParticipantId_withNoMatchingConfiguration_shouldThrowException() {
        // Given
        when(configurationService.getGroupedProviderConfigurations(TEST_PROVIDER_TYPE))
                .thenReturn(Collections.emptyMap());

        // When/Then
        assertThrows(IllegalStateException.class, () ->
                service.getProviderNetworkParticipantId(TEST_PROVIDER_TYPE, "testAttribute", "testValue")
        );
    }

    @Test
    @DisplayName("getProviderStatusFromValue - with valid status - should return status")
    void getProviderStatusFromValue_withValidStatus_shouldReturnStatus() {
        // Given
        String statusValue = "NONE";

        // When
        Status result = service.getProviderStatusFromValue(statusValue, DefaultStatus.NONE);

        // Then
        assertNotNull(result);
        assertEquals(DefaultStatus.NONE, result);
    }

    @Test
    @DisplayName("getProviderStatusFromValue - with invalid status and default - should return default")
    void getProviderStatusFromValue_withInvalidStatusAndDefault_shouldReturnDefault() {
        // Given
        String statusValue = "INVALID";

        // When
        Status result = service.getProviderStatusFromValue(statusValue, DefaultStatus.NONE);

        // Then
        assertNotNull(result);
        assertEquals(DefaultStatus.NONE, result);
    }

    @Test
    @DisplayName("getProviderStatusFromValue - with invalid status no default - should throw exception")
    void getProviderStatusFromValue_withInvalidStatusNoDefault_shouldThrowException() {
        // Given
        String statusValue = "INVALID";

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                service.getProviderStatusFromValue(statusValue)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"NONE", "none", "None"})
    @DisplayName("getProviderStatusFromValue - case insensitive status values - should return status")
    void getProviderStatusFromValue_caseInsensitiveStatusValues_shouldReturnStatus(String statusValue) {
        // When
        Status result = service.getProviderStatusFromValue(statusValue, DefaultStatus.NONE);

        // Then
        assertNotNull(result);
        assertEquals(DefaultStatus.NONE, result);
    }

    // Helper methods
    private ProviderInvocation createTestInvocation() {
        return ProviderInvocation.builder()
                .id(INVOCATION_ID)
                .providerType(TEST_PROVIDER_TYPE)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .status(DefaultStatus.NONE.name())
                .active(true)
                .build();
    }

    private List<ProviderConfiguration> createTestConfigurationList() {
        List<ProviderConfiguration> configs = new ArrayList<>();
        configs.add(ProviderConfiguration.builder()
                .networkParticipantId(PROVIDER_NP_ID)
                .attributeName("testAttribute")
                .attributeValue("testValue")
                .build());
        return configs;
    }

    // Concrete test implementation of abstract ProviderInvocationService
    private static class TestProviderInvocationService extends ProviderInvocationService {
        
        boolean preProcessCalled = false;
        boolean providerSpecificProcessCalled = false;
        boolean postProcessCalled = false;

        public TestProviderInvocationService(ProviderInvocationDao dao, 
                                            ProviderConfigurationService configurationService,
                                            NetworkParticipantReadService networkParticipantReadService) {
            super(dao, configurationService, networkParticipantReadService);
        }

        @Override
        protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
            preProcessCalled = true;
        }

        @Override
        protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
            providerSpecificProcessCalled = true;
        }

        @Override
        protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
            postProcessCalled = true;
        }

        @Override
        protected List<Status> getProviderSpecificStatus() {
            List<Status> statuses = new ArrayList<>();
            statuses.add(DefaultStatus.NONE);
            return statuses;
        }

        @Override
        protected Map<Transition, TransitionResult> getStatusTransitionMap() {
            Map<Transition, TransitionResult> map = new HashMap<>();
            Transition transition = new Transition(Optional.of(DefaultStatus.NONE), DefaultStatus.NONE);
            map.put(transition, new TransitionResult() {
                @Override
                public Optional<Status> calcStatus() {
                    return Optional.of(DefaultStatus.NONE);
                }
            });
            return map;
        }

        @Override
        protected Status getNoneStatus() {
            return DefaultStatus.NONE;
        }

        @Override
        protected Status getToStatus(String statusValue) {
            if ("NONE".equalsIgnoreCase(statusValue)) {
                return DefaultStatus.NONE;
            }
            throw new IllegalArgumentException("Invalid status: " + statusValue);
        }
    }
}
