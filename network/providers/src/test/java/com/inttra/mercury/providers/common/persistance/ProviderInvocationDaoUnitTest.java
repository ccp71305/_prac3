package com.inttra.mercury.providers.common.persistance;

import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProviderInvocationDao - Unit Tests")
class ProviderInvocationDaoUnitTest {

    @Mock
    private ProviderInvocationMapper mapper;

    @InjectMocks
    private ProviderInvocationDao providerInvocationDao;

    private static final int INVOCATION_ID = 1;
    private static final int PROVIDER_NP_ID = 101;
    private static final int REQUESTOR_NP_ID = 201;
    private static final String REQUEST_ID = "REQ-12345";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final ProviderType TEST_PROVIDER_TYPE = ProviderType.EBillOfLadingProvider;

    @BeforeEach
    void setUp() {
        // Common setup can be added here if needed
    }

    @Test
    @DisplayName("insertProviderInvocation - with valid invocation - should not throw")
    void insertProviderInvocation_withValidInvocation_shouldNotThrow() {
        // Given
        ProviderInvocation invocation = createTestInvocation();

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.insertProviderInvocation(invocation));
        verify(mapper, times(1)).insertProviderInvocation(invocation);
    }

    @Test
    @DisplayName("insertProviderInvocation - with null fields - should not throw")
    void insertProviderInvocation_withNullFields_shouldNotThrow() {
        // Given
        ProviderInvocation invocation = ProviderInvocation.builder().build();

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.insertProviderInvocation(invocation));
        verify(mapper, times(1)).insertProviderInvocation(invocation);
    }

    @Test
    @DisplayName("getProviderInvocationById - with valid id - should return invocation")
    void getProviderInvocationById_withValidId_shouldReturnInvocation() {
        // Given
        ProviderInvocation expectedInvocation = createTestInvocation();
        when(mapper.getProviderInvocationById(INVOCATION_ID)).thenReturn(expectedInvocation);

        // When
        ProviderInvocation result = providerInvocationDao.getProviderInvocationById(INVOCATION_ID);

        // Then
        assertNotNull(result);
        assertEquals(INVOCATION_ID, result.getId());
        verify(mapper, times(1)).getProviderInvocationById(INVOCATION_ID);
    }

    @Test
    @DisplayName("getProviderInvocationById - with non-existing id - should return null")
    void getProviderInvocationById_withNonExistingId_shouldReturnNull() {
        // Given
        when(mapper.getProviderInvocationById(999)).thenReturn(null);

        // When
        ProviderInvocation result = providerInvocationDao.getProviderInvocationById(999);

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).getProviderInvocationById(999);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 100})
    @DisplayName("getProviderInvocationById - parameterized ids - should not throw")
    void getProviderInvocationById_parameterizedIds_shouldNotThrow(int id) {
        // Given
        when(mapper.getProviderInvocationById(id)).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.getProviderInvocationById(id));
        verify(mapper, times(1)).getProviderInvocationById(id);
    }

    @Test
    @DisplayName("updateProviderInvocationResponse - with valid invocation - should not throw")
    void updateProviderInvocationResponse_withValidInvocation_shouldNotThrow() {
        // Given
        ProviderInvocation invocation = createTestInvocation();

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.updateProviderInvocationResponse(invocation));
        verify(mapper, times(1)).updateProviderInvocationResponse(invocation);
    }

    @Test
    @DisplayName("updateProviderInvocationStatus - with valid invocation - should not throw")
    void updateProviderInvocationStatus_withValidInvocation_shouldNotThrow() {
        // Given
        ProviderInvocation invocation = createTestInvocation();

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.updateProviderInvocationStatus(invocation));
        verify(mapper, times(1)).updateProviderInvocationStatus(invocation);
    }

    @Test
    @DisplayName("getProviderInvocations - with valid provider type and requestor id - should return list")
    void getProviderInvocations_withValidProviderTypeAndRequestorId_shouldReturnList() {
        // Given
        List<ProviderInvocation> expectedInvocations = createTestInvocationList();
        when(mapper.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID)).thenReturn(expectedInvocations);

        // When
        List<ProviderInvocation> result = providerInvocationDao
                .getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getProviderInvocations - with valid parameters - should return empty list")
    void getProviderInvocations_withValidParameters_shouldReturnEmptyList() {
        // Given
        when(mapper.getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID)).thenReturn(Collections.emptyList());

        // When
        List<ProviderInvocation> result = providerInvocationDao
                .getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getProviderInvocations(TEST_PROVIDER_TYPE, REQUESTOR_NP_ID);
    }

    @ParameterizedTest
    @EnumSource(ProviderType.class)
    @DisplayName("getProviderInvocations - parameterized provider types - should not throw")
    void getProviderInvocations_parameterizedProviderTypes_shouldNotThrow(ProviderType providerType) {
        // Given
        when(mapper.getProviderInvocations(providerType, REQUESTOR_NP_ID)).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.getProviderInvocations(providerType, REQUESTOR_NP_ID));
        verify(mapper, times(1)).getProviderInvocations(providerType, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getProviderInvocationByPartnership - with valid parameters - should return list")
    void getProviderInvocationByPartnership_withValidParameters_shouldReturnList() {
        // Given
        List<ProviderInvocation> expectedInvocations = createTestInvocationList();
        when(mapper.getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(expectedInvocations);

        // When
        List<ProviderInvocation> result = providerInvocationDao
                .getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper, times(1))
                .getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getProviderInvocationByPartnership - with valid parameters - should return empty list")
    void getProviderInvocationByPartnership_withValidParameters_shouldReturnEmptyList() {
        // Given
        when(mapper.getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(Collections.emptyList());

        // When
        List<ProviderInvocation> result = providerInvocationDao
                .getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1))
                .getProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getLatestProviderInvocationByPartnership - with valid parameters - should return optional with value")
    void getLatestProviderInvocationByPartnership_withValidParameters_shouldReturnOptionalWithValue() {
        // Given
        ProviderInvocation expectedInvocation = createTestInvocation();
        when(mapper.getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(expectedInvocation);

        // When
        Optional<ProviderInvocation> result = providerInvocationDao
                .getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(INVOCATION_ID, result.get().getId());
        verify(mapper, times(1))
                .getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getLatestProviderInvocationByPartnership - with no data - should return empty optional")
    void getLatestProviderInvocationByPartnership_withNoData_shouldReturnEmptyOptional() {
        // Given
        when(mapper.getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(null);

        // When
        Optional<ProviderInvocation> result = providerInvocationDao
                .getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1))
                .getLatestProviderInvocationByPartnership(TEST_PROVIDER_TYPE, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getProviderInvocationByRequestId - with valid request id - should return invocation")
    void getProviderInvocationByRequestId_withValidRequestId_shouldReturnInvocation() {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        ProviderInvocation expectedInvocation = createTestInvocation();
        when(mapper.getProviderInvocationByRequestId(providerType, REQUEST_ID)).thenReturn(expectedInvocation);

        // When
        ProviderInvocation result = providerInvocationDao
                .getProviderInvocationByRequestId(providerType, REQUEST_ID);

        // Then
        assertNotNull(result);
        assertEquals(REQUEST_ID, result.getRequestId());
        verify(mapper, times(1)).getProviderInvocationByRequestId(providerType, REQUEST_ID);
    }

    @Test
    @DisplayName("getProviderInvocationByRequestId - with non-existing request id - should return null")
    void getProviderInvocationByRequestId_withNonExistingRequestId_shouldReturnNull() {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        when(mapper.getProviderInvocationByRequestId(providerType, "NONEXISTENT")).thenReturn(null);

        // When
        ProviderInvocation result = providerInvocationDao
                .getProviderInvocationByRequestId(providerType, "NONEXISTENT");

        // Then
        assertEquals(null, result);
        verify(mapper, times(1)).getProviderInvocationByRequestId(providerType, "NONEXISTENT");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "REQ-001", "null", " "})
    @DisplayName("getProviderInvocationByRequestId - parameterized request ids - should not throw")
    void getProviderInvocationByRequestId_parameterizedRequestIds_shouldNotThrow(String requestId) {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        when(mapper.getProviderInvocationByRequestId(providerType, requestId)).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao.getProviderInvocationByRequestId(providerType, requestId));
        verify(mapper, times(1)).getProviderInvocationByRequestId(providerType, requestId);
    }

    @Test
    @DisplayName("getFirstProviderInvocationForOrganization - with valid parameters - should return optional with value")
    void getFirstProviderInvocationForOrganization_withValidParameters_shouldReturnOptionalWithValue() {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        ProviderInvocation expectedInvocation = createTestInvocation();
        when(mapper.getFirstProviderInvocationForOrganization(
                providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(expectedInvocation);

        // When
        Optional<ProviderInvocation> result = providerInvocationDao
                .getFirstProviderInvocationForOrganization(
                        providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(INVOCATION_ID, result.get().getId());
        verify(mapper, times(1))
                .getFirstProviderInvocationForOrganization(
                        providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @Test
    @DisplayName("getFirstProviderInvocationForOrganization - with no data - should return empty optional")
    void getFirstProviderInvocationForOrganization_withNoData_shouldReturnEmptyOptional() {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        when(mapper.getFirstProviderInvocationForOrganization(
                providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(null);

        // When
        Optional<ProviderInvocation> result = providerInvocationDao
                .getFirstProviderInvocationForOrganization(
                        providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1))
                .getFirstProviderInvocationForOrganization(
                        providerType, STATUS_PENDING, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING", "APPROVED", "REJECTED", "COMPLETED"})
    @DisplayName("getFirstProviderInvocationForOrganization - parameterized statuses - should not throw")
    void getFirstProviderInvocationForOrganization_parameterizedStatuses_shouldNotThrow(String status) {
        // Given
        ProviderType providerType = TEST_PROVIDER_TYPE;
        when(mapper.getFirstProviderInvocationForOrganization(
                providerType, status, PROVIDER_NP_ID, REQUESTOR_NP_ID))
                .thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> providerInvocationDao
                .getFirstProviderInvocationForOrganization(
                        providerType, status, PROVIDER_NP_ID, REQUESTOR_NP_ID));
        verify(mapper, times(1))
                .getFirstProviderInvocationForOrganization(
                        providerType, status, PROVIDER_NP_ID, REQUESTOR_NP_ID);
    }

    // Helper methods
    private ProviderInvocation createTestInvocation() {
        return ProviderInvocation.builder()
                .id(INVOCATION_ID)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId(REQUEST_ID)
                .status(STATUS_PENDING)
                .providerType(TEST_PROVIDER_TYPE)
                .build();
    }

    private List<ProviderInvocation> createTestInvocationList() {
        List<ProviderInvocation> invocations = new ArrayList<>();
        
        ProviderInvocation invocation1 = ProviderInvocation.builder()
                .id(1)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId("REQ-001")
                .status(STATUS_PENDING)
                .providerType(TEST_PROVIDER_TYPE)
                .build();
        
        ProviderInvocation invocation2 = ProviderInvocation.builder()
                .id(2)
                .providerNetworkParticipantId(PROVIDER_NP_ID)
                .requestorNetworkParticipantId(REQUESTOR_NP_ID)
                .requestId("REQ-002")
                .status(STATUS_APPROVED)
                .providerType(TEST_PROVIDER_TYPE)
                .build();
        
        invocations.add(invocation1);
        invocations.add(invocation2);
        
        return invocations;
    }
}
