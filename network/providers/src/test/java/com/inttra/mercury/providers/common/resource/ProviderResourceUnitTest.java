package com.inttra.mercury.providers.common.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.service.ProviderService;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.Address;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderResource - Unit Tests")
class ProviderResourceUnitTest {

    @Mock
    private ProviderService providerService;

    @InjectMocks
    private ProviderResource providerResource;

    @Mock
    private SecurityContext securityContext;

    private InttraPrincipal testPrincipal;

    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;
    private static final int REQUESTOR_NP_ID = 201;
    private static final String REQUESTOR_COMPANY_ID = "1000";
    private static final int PROVIDER_NP_ID = 101;

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setNetworkParticipantId(REQUESTOR_NP_ID);
        testPrincipal.setCompanyId(Integer.parseInt(REQUESTOR_COMPANY_ID));
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    @Test
    @DisplayName("process - with valid provider request - should return provider invocation")
    void process_withValidProviderRequest_shouldReturnProviderInvocation() {
        // Given
        ProviderRequest providerRequest = createTestProviderRequest();
        ProviderInvocation expectedInvocation = createTestProviderInvocation();
        
        when(providerService.processProviderInvocation(any(InttraPrincipal.class), eq(providerRequest)))
                .thenReturn(expectedInvocation);

        // When
        ProviderInvocation result = providerResource.process(securityContext, providerRequest);

        // Then
        assertNotNull(result);
        assertEquals(expectedInvocation.getId(), result.getId());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(providerService, times(1))
                .processProviderInvocation(any(InttraPrincipal.class), eq(providerRequest));
    }

    @Test
    @DisplayName("process - with valid request - should extract principal from security context")
    void process_withValidRequest_shouldExtractPrincipalFromSecurityContext() {
        // Given
        ProviderRequest providerRequest = createTestProviderRequest();
        ProviderInvocation expectedInvocation = createTestProviderInvocation();
        
        when(providerService.processProviderInvocation(testPrincipal, providerRequest))
                .thenReturn(expectedInvocation);

        // When
        providerResource.process(securityContext, providerRequest);

        // Then
        verify(securityContext, times(1)).getUserPrincipal();
        verify(providerService, times(1))
                .processProviderInvocation(testPrincipal, providerRequest);
    }

    @Test
    @DisplayName("process - multiple requests - should process each request")
    void process_multipleRequests_shouldProcessEachRequest() {
        // Given
        ProviderRequest request1 = createTestProviderRequest();
        ProviderRequest request2 = createTestProviderRequest();
        ProviderInvocation invocation = createTestProviderInvocation();
        
        when(providerService.processProviderInvocation(any(InttraPrincipal.class), any(ProviderRequest.class)))
                .thenReturn(invocation);

        // When
        providerResource.process(securityContext, request1);
        providerResource.process(securityContext, request2);

        // Then
        verify(providerService, times(2))
                .processProviderInvocation(any(InttraPrincipal.class), any(ProviderRequest.class));
    }

    @Test
    @DisplayName("getInvocations - with valid parameters - should return list of invocations")
    void getInvocations_withValidParameters_shouldReturnListOfInvocations() {
        // Given
        List<ProviderInvocation> expectedInvocations = createTestInvocationList();
        
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(TEST_PROVIDER_TYPE), 
                eq(REQUESTOR_NP_ID), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(expectedInvocations);

        // When
        List<ProviderInvocation> result = providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                REQUESTOR_NP_ID, 
                REQUESTOR_COMPANY_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(TEST_PROVIDER_TYPE), 
                        eq(REQUESTOR_NP_ID), eq(REQUESTOR_COMPANY_ID));
    }

    @Test
    @DisplayName("getInvocations - with valid parameters - should return empty list")
    void getInvocations_withValidParameters_shouldReturnEmptyList() {
        // Given
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(TEST_PROVIDER_TYPE), 
                eq(REQUESTOR_NP_ID), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderInvocation> result = providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                REQUESTOR_NP_ID, 
                REQUESTOR_COMPANY_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(TEST_PROVIDER_TYPE), 
                        eq(REQUESTOR_NP_ID), eq(REQUESTOR_COMPANY_ID));
    }

    @ParameterizedTest
    @EnumSource(ProviderType.class)
    @DisplayName("getInvocations - parameterized provider types - should not throw")
    void getInvocations_parameterizedProviderTypes_shouldNotThrow(ProviderType providerType) {
        // Given
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(providerType), 
                eq(REQUESTOR_NP_ID), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> providerResource.getInvocations(
                securityContext, 
                providerType, 
                REQUESTOR_NP_ID, 
                REQUESTOR_COMPANY_ID));
        
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(providerType), 
                        eq(REQUESTOR_NP_ID), eq(REQUESTOR_COMPANY_ID));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 100, 200, 999})
    @DisplayName("getInvocations - parameterized requestor network participant ids - should not throw")
    void getInvocations_parameterizedRequestorNpIds_shouldNotThrow(int requestorNpId) {
        // Given
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(TEST_PROVIDER_TYPE), 
                eq(requestorNpId), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                requestorNpId, 
                REQUESTOR_COMPANY_ID));
        
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(TEST_PROVIDER_TYPE), 
                        eq(requestorNpId), eq(REQUESTOR_COMPANY_ID));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1000", "2000", "9999"})
    @DisplayName("getInvocations - parameterized requestor company ids - should not throw")
    void getInvocations_parameterizedRequestorCompanyIds_shouldNotThrow(String companyId) {
        // Given
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(TEST_PROVIDER_TYPE), 
                eq(REQUESTOR_NP_ID), 
                eq(companyId)))
                .thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                REQUESTOR_NP_ID, 
                companyId));
        
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(TEST_PROVIDER_TYPE), 
                        eq(REQUESTOR_NP_ID), eq(companyId));
    }

    @Test
    @DisplayName("getInvocations - should extract principal from security context")
    void getInvocations_shouldExtractPrincipalFromSecurityContext() {
        // Given
        when(providerService.getInvocations(
                eq(testPrincipal), 
                eq(TEST_PROVIDER_TYPE), 
                eq(REQUESTOR_NP_ID), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(Collections.emptyList());

        // When
        providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                REQUESTOR_NP_ID, 
                REQUESTOR_COMPANY_ID);

        // Then
        verify(securityContext, times(1)).getUserPrincipal();
        verify(providerService, times(1))
                .getInvocations(eq(testPrincipal), eq(TEST_PROVIDER_TYPE), 
                        eq(REQUESTOR_NP_ID), eq(REQUESTOR_COMPANY_ID));
    }

    @Test
    @DisplayName("getInvocations - with large result set - should return all invocations")
    void getInvocations_withLargeResultSet_shouldReturnAllInvocations() {
        // Given
        List<ProviderInvocation> largeInvocationList = createLargeInvocationList(50);
        when(providerService.getInvocations(
                any(InttraPrincipal.class), 
                eq(TEST_PROVIDER_TYPE), 
                eq(REQUESTOR_NP_ID), 
                eq(REQUESTOR_COMPANY_ID)))
                .thenReturn(largeInvocationList);

        // When
        List<ProviderInvocation> result = providerResource.getInvocations(
                securityContext, 
                TEST_PROVIDER_TYPE, 
                REQUESTOR_NP_ID, 
                REQUESTOR_COMPANY_ID);

        // Then
        assertNotNull(result);
        assertEquals(50, result.size());
        verify(providerService, times(1))
                .getInvocations(any(InttraPrincipal.class), eq(TEST_PROVIDER_TYPE), 
                        eq(REQUESTOR_NP_ID), eq(REQUESTOR_COMPANY_ID));
    }

    // Helper methods
    private ProviderRequest createTestProviderRequest() {
        Address address = Address.builder()
                .city("New York")
                .country("USA")
                .postalCode("10001")
                .street1("123 Main St")
                .build();
        
        WaveBLInttraRegisterRequest request = WaveBLInttraRegisterRequest.builder()
                .requestorCompanyId(Integer.parseInt(REQUESTOR_COMPANY_ID))
                .industry("Shipping")
                .companyName("Test Company")
                .address(address)
                .firstName("John")
                .lastName("Doe")
                .emailAddress("john.doe@test.com")
                .phoneNumber("+1234567890")
                .associatedCarriers(Collections.emptyList())
                .termAndConditionsAccepted(true)
                .build();
        
        request.setProviderNetworkParticipantId(PROVIDER_NP_ID);
        request.setRequestorNetworkParticipantId(REQUESTOR_NP_ID);
        request.setMessageIdentifier("EBillOfLadingProvider|WaveBL|Register|Request");
        return request;
    }

    private ProviderInvocation createTestProviderInvocation() {
        return ProviderInvocation.builder()
                .id(1)
                .providerType(TEST_PROVIDER_TYPE)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId("REQ-12345")
                .status("PENDING")
                .build();
    }

    private List<ProviderInvocation> createTestInvocationList() {
        List<ProviderInvocation> invocations = new ArrayList<>();
        
        ProviderInvocation invocation1 = ProviderInvocation.builder()
                .id(1)
                .providerType(TEST_PROVIDER_TYPE)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId("REQ-001")
                .status("PENDING")
                .build();
        
        ProviderInvocation invocation2 = ProviderInvocation.builder()
                .id(2)
                .providerType(TEST_PROVIDER_TYPE)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId("REQ-002")
                .status("APPROVED")
                .build();
        
        invocations.add(invocation1);
        invocations.add(invocation2);
        
        return invocations;
    }

    private List<ProviderInvocation> createLargeInvocationList(int size) {
        List<ProviderInvocation> invocations = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ProviderInvocation invocation = ProviderInvocation.builder()
                    .id(i + 1)
                    .providerType(TEST_PROVIDER_TYPE)
                    .providerNetworkParticipantId(PROVIDER_NP_ID)
                    .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                    .requestId("REQ-" + (i + 1))
                    .status("PENDING")
                    .build();
            invocations.add(invocation);
        }
        return invocations;
    }
}
