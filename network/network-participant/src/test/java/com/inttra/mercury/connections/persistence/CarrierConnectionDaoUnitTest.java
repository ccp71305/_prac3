package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CarrierConnectionDao - Unit Tests")
class CarrierConnectionDaoUnitTest {

    @Mock
    private CarrierConnectionMapper mapper;

    @InjectMocks
    private CarrierConnectionDao dao;

    private LOAFile testLoaFile;
    private CarrierConnectionRequest testRequest;
    private NetworkParticipant testParticipant;
    private CompanyInfo testCompanyInfo;

    @BeforeEach
    void setUp() {
        testLoaFile = createTestLoaFile();
        testRequest = createTestCarrierConnectionRequest();
        testParticipant = createTestNetworkParticipant();
        testCompanyInfo = createTestCompanyInfo();
    }

    // ==================== getAvailableCarrier Tests ====================

    @Test
    @DisplayName("getAvailableCarrier - with valid country - should return carrier list")
    void getAvailableCarrier_withValidCountry_shouldReturnCarrierList() {
        // Given
        String country = "USA";
        List<NetworkParticipant> expectedCarriers = List.of(testParticipant);
        when(mapper.getAvailableCarriers(country)).thenReturn(expectedCarriers);

        // When
        List<NetworkParticipant> result = dao.getAvailableCarrier(country);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getAvailableCarriers(country);
    }

    @Test
    @DisplayName("getAvailableCarrier - with null country - should not throw")
    void getAvailableCarrier_withNullCountry_shouldNotThrow() {
        when(mapper.getAvailableCarriers(null)).thenReturn(Collections.emptyList());

        List<NetworkParticipant> result = assertDoesNotThrow(() -> dao.getAvailableCarrier(null));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "USA", "China", "Germany"})
    @DisplayName("getAvailableCarrier - parameterized countries")
    void getAvailableCarrier_parameterizedCountries(String country) {
        when(mapper.getAvailableCarriers(country)).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> dao.getAvailableCarrier(country));
        verify(mapper, times(1)).getAvailableCarriers(country);
    }

    // ==================== getLoaFile Tests ====================

    @Test
    @DisplayName("getLoaFile - existing file - should return present optional")
    void getLoaFile_existingFile_shouldReturnPresentOptional() {
        // Given
        int fileId = 1;
        when(mapper.getLOAFile(fileId)).thenReturn(testLoaFile);

        // When
        Optional<LOAFile> result = dao.getLoaFile(fileId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testLoaFile, result.get());
        verify(mapper, times(1)).getLOAFile(fileId);
    }

    @Test
    @DisplayName("getLoaFile - non-existing file - should return empty optional")
    void getLoaFile_nonExistingFile_shouldReturnEmptyOptional() {
        // Given
        int fileId = 999;
        when(mapper.getLOAFile(fileId)).thenReturn(null);

        // When
        Optional<LOAFile> result = dao.getLoaFile(fileId);

        // Then
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getLOAFile(fileId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    @DisplayName("getLoaFile - parameterized file IDs")
    void getLoaFile_parameterizedFileIds(int fileId) {
        when(mapper.getLOAFile(fileId)).thenReturn(null);

        Optional<LOAFile> result = assertDoesNotThrow(() -> dao.getLoaFile(fileId));

        assertNotNull(result);
    }

    // ==================== addLoaFile Tests ====================

    @Test
    @DisplayName("addLoaFile - with valid file - should insert and return file")
    void addLoaFile_withValidFile_shouldInsertAndReturnFile() {
        // Given
        LOAFile newFile = createTestLoaFile();
        newFile.setId(1);
        when(mapper.insertLoaFile(newFile)).thenReturn(1);
        when(mapper.getLOAFile(newFile.getId())).thenReturn(newFile);

        // When
        LOAFile result = dao.addLoaFile(newFile);

        // Then
        assertNotNull(result);
        assertEquals(newFile.getId(), result.getId());
        verify(mapper, times(1)).insertLoaFile(newFile);
        verify(mapper, times(1)).getLOAFile(newFile.getId());
    }

    @Test
    @DisplayName("addLoaFile - with null fields - should not throw")
    void addLoaFile_withNullFields_shouldNotThrow() {
        LOAFile file = new LOAFile();
        file.setId(1);
        when(mapper.insertLoaFile(file)).thenReturn(1);
        when(mapper.getLOAFile(1)).thenReturn(file);

        assertDoesNotThrow(() -> dao.addLoaFile(file));
    }

    // ==================== updateLoaFile Tests ====================

    @Test
    @DisplayName("updateLoaFile - existing file - should update and return")
    void updateLoaFile_existingFile_shouldUpdateAndReturn() {
        // Given
        LOAFile existingFile = createTestLoaFile();
        existingFile.setId(1);
        when(mapper.getLOAFile(existingFile.getId())).thenReturn(existingFile);
        doNothing().when(mapper).updateLoaFile(existingFile);

        // When
        LOAFile result = dao.updateLoaFile(existingFile);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).updateLoaFile(existingFile);
        verify(mapper, times(2)).getLOAFile(existingFile.getId());
    }

    @Test
    @DisplayName("updateLoaFile - non-existing file - should throw NotFoundException")
    void updateLoaFile_nonExistingFile_shouldThrowNotFoundException() {
        // Given
        LOAFile file = createTestLoaFile();
        file.setId(999);
        when(mapper.getLOAFile(file.getId())).thenReturn(null);

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () -> 
            dao.updateLoaFile(file)
        );

        assertTrue(exception.getMessage().contains("No LOA file found for ID: 999"));
        verify(mapper, never()).updateLoaFile(any());
    }

    // ==================== deleteLoaFile Tests ====================

    @Test
    @DisplayName("deleteLoaFile - existing file - should delete")
    void deleteLoaFile_existingFile_shouldDelete() {
        // Given
        int fileId = 1;
        when(mapper.getLOAFile(fileId)).thenReturn(testLoaFile);
        doNothing().when(mapper).deleteLoaFile(fileId);

        // When
        assertDoesNotThrow(() -> dao.deleteLoaFile(fileId));

        // Then
        verify(mapper, times(1)).deleteLoaFile(fileId);
    }

    @Test
    @DisplayName("deleteLoaFile - non-existing file - should throw NotFoundException")
    void deleteLoaFile_nonExistingFile_shouldThrowNotFoundException() {
        // Given
        int fileId = 999;
        when(mapper.getLOAFile(fileId)).thenReturn(null);

        // When & Then
        NotFoundException exception = assertThrows(NotFoundException.class, () -> 
            dao.deleteLoaFile(fileId)
        );

        assertTrue(exception.getMessage().contains("No LOA file found for ID: 999"));
        verify(mapper, never()).deleteLoaFile(anyInt());
    }

    // ==================== getCarrierConnectionRequestsByCustomer Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestsByCustomer - with valid parameters - should return list")
    void getCarrierConnectionRequestsByCustomer_withValidParameters_shouldReturnList() {
        // Given
        List<Integer> customerIds = List.of(1, 2);
        List<Integer> carrierIds = List.of(3, 4);
        List<String> sortFields = List.of("id");
        String carrierName = "TestCarrier";
        String status = "PENDING";
        String loaStatus = "APPROVED";
        String sortOrder = "ASC";
        int offset = 0;
        int batchSize = 10;
        
        List<CarrierConnectionRequest> expectedResults = List.of(testRequest);
        when(mapper.getCarrierConnectionRequestsByCustomer(
            customerIds, carrierIds, sortFields, carrierName, status, loaStatus, sortOrder, offset, batchSize
        )).thenReturn(expectedResults);

        // When
        List<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestsByCustomer(
            customerIds, carrierIds, sortFields, carrierName, status, loaStatus, sortOrder, offset, batchSize
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getCarrierConnectionRequestsByCustomer(
            customerIds, carrierIds, sortFields, carrierName, status, loaStatus, sortOrder, offset, batchSize
        );
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsByCustomer - with empty lists - should not throw")
    void getCarrierConnectionRequestsByCustomer_withEmptyLists_shouldNotThrow() {
        when(mapper.getCarrierConnectionRequestsByCustomer(
            anyList(), anyList(), anyList(), anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()
        )).thenReturn(Collections.emptyList());

        List<CarrierConnectionRequest> result = assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestsByCustomer(
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), 
                "", "", "", "ASC", 0, 10
            )
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsByCustomer - with null values - should not throw")
    void getCarrierConnectionRequestsByCustomer_withNullValues_shouldNotThrow() {
        when(mapper.getCarrierConnectionRequestsByCustomer(
            null, null, null, null, null, null, null, 0, 10
        )).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestsByCustomer(null, null, null, null, null, null, null, 0, 10)
        );
    }

    // ==================== getCarrierConnectionRequestsCountByCustomer Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestsCountByCustomer - with valid parameters - should return count")
    void getCarrierConnectionRequestsCountByCustomer_withValidParameters_shouldReturnCount() {
        // Given
        List<Integer> customerIds = List.of(1, 2);
        List<Integer> carrierIds = List.of(3, 4);
        String carrierName = "TestCarrier";
        String status = "PENDING";
        String loaStatus = "APPROVED";
        when(mapper.getCarrierConnectionRequestsCountByCustomer(
            customerIds, carrierIds, carrierName, status, loaStatus
        )).thenReturn(5);

        // When
        int result = dao.getCarrierConnectionRequestsCountByCustomer(
            customerIds, carrierIds, carrierName, status, loaStatus
        );

        // Then
        assertEquals(5, result);
        verify(mapper, times(1)).getCarrierConnectionRequestsCountByCustomer(
            customerIds, carrierIds, carrierName, status, loaStatus
        );
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsCountByCustomer - with empty lists - should return zero")
    void getCarrierConnectionRequestsCountByCustomer_withEmptyLists_shouldReturnZero() {
        when(mapper.getCarrierConnectionRequestsCountByCustomer(
            anyList(), anyList(), anyString(), anyString(), anyString()
        )).thenReturn(0);

        int result = dao.getCarrierConnectionRequestsCountByCustomer(
            Collections.emptyList(), Collections.emptyList(), "", "", ""
        );

        assertEquals(0, result);
    }

    // ==================== getCarrierConnectionRequestsCountByCarrier Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestsCountByCarrier - with valid parameters - should return count")
    void getCarrierConnectionRequestsCountByCarrier_withValidParameters_shouldReturnCount() {
        // Given
        List<Integer> carrierIds = List.of(1, 2);
        List<Integer> customerIds = List.of(3, 4);
        String status = "APPROVED";
        LocalDate fromDate = LocalDate.of(2026, 1, 1);
        LocalDate toDate = LocalDate.of(2026, 12, 31);
        String customerCountryName = "USA";
        when(mapper.getCarrierConnectionRequestsCountByCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName
        )).thenReturn(10);

        // When
        int result = dao.getCarrierConnectionRequestsCountByCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName
        );

        // Then
        assertEquals(10, result);
        verify(mapper, times(1)).getCarrierConnectionRequestsCountByCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName
        );
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsCountByCarrier - with null dates - should not throw")
    void getCarrierConnectionRequestsCountByCarrier_withNullDates_shouldNotThrow() {
        when(mapper.getCarrierConnectionRequestsCountByCarrier(
            anyList(), anyList(), anyString(), any(), any(), anyString()
        )).thenReturn(0);

        int result = assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestsCountByCarrier(
                List.of(1), List.of(2), "PENDING", null, null, "USA"
            )
        );

        assertEquals(0, result);
    }

    // ==================== getCarrierConnectionRequestsByCarrier Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestsByCarrier - with valid parameters - should return list")
    void getCarrierConnectionRequestsByCarrier_withValidParameters_shouldReturnList() {
        // Given
        List<Integer> carrierIds = List.of(1, 2);
        List<Integer> customerIds = List.of(3, 4);
        String status = "PENDING";
        LocalDate fromDate = LocalDate.of(2026, 1, 1);
        LocalDate toDate = LocalDate.of(2026, 12, 31);
        String customerCountryName = "USA";
        List<String> sortFields = List.of("id");
        String sortOrder = "ASC";
        int offset = 0;
        int batchSize = 10;
        
        List<CarrierConnectionRequest> expectedResults = List.of(testRequest);
        when(mapper.getCarrierConnectionRequestsCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName, 
            sortFields, sortOrder, offset, batchSize
        )).thenReturn(expectedResults);

        // When
        List<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestsByCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName, 
            sortFields, sortOrder, offset, batchSize
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getCarrierConnectionRequestsCarrier(
            carrierIds, customerIds, status, fromDate, toDate, customerCountryName, 
            sortFields, sortOrder, offset, batchSize
        );
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsByCarrier - with null parameters - should not throw")
    void getCarrierConnectionRequestsByCarrier_withNullParameters_shouldNotThrow() {
        when(mapper.getCarrierConnectionRequestsCarrier(
            any(), any(), any(), any(), any(), any(), any(), any(), anyInt(), anyInt()
        )).thenReturn(Collections.emptyList());

        List<CarrierConnectionRequest> result = assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestsByCarrier(
                null, null, null, null, null, null, null, null, 0, 10
            )
        );

        assertNotNull(result);
    }

    // ==================== getCarrierConnectionRequestById Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestById - existing request - should return present optional")
    void getCarrierConnectionRequestById_existingRequest_shouldReturnPresentOptional() {
        // Given
        int requestId = 1;
        when(mapper.getCarrierConnectionRequestById(requestId)).thenReturn(testRequest);

        // When
        Optional<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestById(requestId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRequest, result.get());
        verify(mapper, times(1)).getCarrierConnectionRequestById(requestId);
    }

    @Test
    @DisplayName("getCarrierConnectionRequestById - non-existing request - should return empty optional")
    void getCarrierConnectionRequestById_nonExistingRequest_shouldReturnEmptyOptional() {
        // Given
        int requestId = 999;
        when(mapper.getCarrierConnectionRequestById(requestId)).thenReturn(null);

        // When
        Optional<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestById(requestId);

        // Then
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getCarrierConnectionRequestById(requestId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100})
    @DisplayName("getCarrierConnectionRequestById - parameterized IDs")
    void getCarrierConnectionRequestById_parameterizedIds(int requestId) {
        when(mapper.getCarrierConnectionRequestById(requestId)).thenReturn(null);

        Optional<CarrierConnectionRequest> result = assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestById(requestId)
        );

        assertNotNull(result);
    }

    // ==================== getCarrierConnectionRequestByPartnership Tests ====================

    @Test
    @DisplayName("getCarrierConnectionRequestByPartnership - existing partnership - should return present optional")
    void getCarrierConnectionRequestByPartnership_existingPartnership_shouldReturnPresentOptional() {
        // Given
        int customerId = 1;
        int carrierId = 2;
        when(mapper.getCarrierConnectionRequestByPartnership(customerId, carrierId))
            .thenReturn(testRequest);

        // When
        Optional<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestByPartnership(
            customerId, carrierId
        );

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRequest, result.get());
        verify(mapper, times(1)).getCarrierConnectionRequestByPartnership(customerId, carrierId);
    }

    @Test
    @DisplayName("getCarrierConnectionRequestByPartnership - non-existing partnership - should return empty optional")
    void getCarrierConnectionRequestByPartnership_nonExistingPartnership_shouldReturnEmptyOptional() {
        // Given
        int customerId = 999;
        int carrierId = 888;
        when(mapper.getCarrierConnectionRequestByPartnership(customerId, carrierId))
            .thenReturn(null);

        // When
        Optional<CarrierConnectionRequest> result = dao.getCarrierConnectionRequestByPartnership(
            customerId, carrierId
        );

        // Then
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getCarrierConnectionRequestByPartnership(customerId, carrierId);
    }

    @Test
    @DisplayName("getCarrierConnectionRequestByPartnership - with zero IDs - should not throw")
    void getCarrierConnectionRequestByPartnership_withZeroIds_shouldNotThrow() {
        when(mapper.getCarrierConnectionRequestByPartnership(0, 0)).thenReturn(null);

        Optional<CarrierConnectionRequest> result = assertDoesNotThrow(() -> 
            dao.getCarrierConnectionRequestByPartnership(0, 0)
        );

        assertNotNull(result);
    }

    // ==================== addCarrierConnectionRequest Tests ====================

    @Test
    @DisplayName("addCarrierConnectionRequest - with valid request - should insert and return")
    void addCarrierConnectionRequest_withValidRequest_shouldInsertAndReturn() {
        // Given
        CarrierConnectionRequest newRequest = createTestCarrierConnectionRequest();
        newRequest.setId(1);
        when(mapper.insertCarrierConnectionRequest(newRequest)).thenReturn(1);
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(newRequest);
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(newRequest);
        when(mapper.getCarrierConnectionRequestById(newRequest.getId())).thenReturn(newRequest);

        // When
        CarrierConnectionRequest result = dao.addCarrierConnectionRequest(newRequest);

        // Then
        assertNotNull(result);
        assertEquals(newRequest.getId(), result.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequest(newRequest);
        verify(mapper, times(1)).insertCarrierConnectionRequestDataFields(newRequest);
        verify(mapper, times(1)).insertCarrierConnectionRequestServiceModules(newRequest);
        verify(mapper, times(1)).getCarrierConnectionRequestById(newRequest.getId());
    }

    @Test
    @DisplayName("addCarrierConnectionRequest - with empty fields - should not throw")
    void addCarrierConnectionRequest_withEmptyFields_shouldNotThrow() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setFields(Collections.emptyList());
        request.setId(1);
        when(mapper.insertCarrierConnectionRequest(request)).thenReturn(1);
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(request);
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(request);
        when(mapper.getCarrierConnectionRequestById(1)).thenReturn(request);

        assertDoesNotThrow(() -> dao.addCarrierConnectionRequest(request));
    }

    // ==================== updateCarrierConnectionRequest Tests ====================

    @Test
    @DisplayName("updateCarrierConnectionRequest - with valid request - should update and return")
    void updateCarrierConnectionRequest_withValidRequest_shouldUpdateAndReturn() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).updateCarrierConnectionRequest(request);
        doNothing().when(mapper).deleteDataFieldsForRequest(request.getId());
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(request);
        doNothing().when(mapper).deleteServiceModuleForRequest(request.getId());
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(request);
        when(mapper.getCarrierConnectionRequestById(request.getId())).thenReturn(request);

        // When
        CarrierConnectionRequest result = dao.updateCarrierConnectionRequest(request);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).updateCarrierConnectionRequest(request);
        verify(mapper, times(1)).deleteDataFieldsForRequest(request.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequestDataFields(request);
        verify(mapper, times(1)).deleteServiceModuleForRequest(request.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequestServiceModules(request);
        verify(mapper, times(1)).getCarrierConnectionRequestById(request.getId());
    }

    @Test
    @DisplayName("updateCarrierConnectionRequest - refreshes data fields and service modules")
    void updateCarrierConnectionRequest_refreshesDataFieldsAndServiceModules() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).updateCarrierConnectionRequest(any());
        doNothing().when(mapper).deleteDataFieldsForRequest(anyInt());
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(any());
        doNothing().when(mapper).deleteServiceModuleForRequest(anyInt());
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(any());
        when(mapper.getCarrierConnectionRequestById(anyInt())).thenReturn(request);

        dao.updateCarrierConnectionRequest(request);

        verify(mapper, times(1)).deleteDataFieldsForRequest(request.getId());
        verify(mapper, times(1)).deleteServiceModuleForRequest(request.getId());
    }

    // ==================== refreshServiceModules Tests ====================

    @Test
    @DisplayName("refreshServiceModules - with valid request - should delete and insert")
    void refreshServiceModules_withValidRequest_shouldDeleteAndInsert() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).deleteServiceModuleForRequest(request.getId());
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(request);

        // When
        assertDoesNotThrow(() -> dao.refreshServiceModules(request));

        // Then
        verify(mapper, times(1)).deleteServiceModuleForRequest(request.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequestServiceModules(request);
    }

    @Test
    @DisplayName("refreshServiceModules - with request ID zero - should not throw")
    void refreshServiceModules_withRequestIdZero_shouldNotThrow() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(0);
        doNothing().when(mapper).deleteServiceModuleForRequest(0);
        doNothing().when(mapper).insertCarrierConnectionRequestServiceModules(request);

        assertDoesNotThrow(() -> dao.refreshServiceModules(request));
    }

    // ==================== refreshDataFields Tests ====================

    @Test
    @DisplayName("refreshDataFields - with valid request - should delete and insert")
    void refreshDataFields_withValidRequest_shouldDeleteAndInsert() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).deleteDataFieldsForRequest(request.getId());
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(request);

        // When
        assertDoesNotThrow(() -> dao.refreshDataFields(request));

        // Then
        verify(mapper, times(1)).deleteDataFieldsForRequest(request.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequestDataFields(request);
    }

    @Test
    @DisplayName("refreshDataFields - with empty fields - should not throw")
    void refreshDataFields_withEmptyFields_shouldNotThrow() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.setFields(Collections.emptyList());
        doNothing().when(mapper).deleteDataFieldsForRequest(1);
        doNothing().when(mapper).insertCarrierConnectionRequestDataFields(request);

        assertDoesNotThrow(() -> dao.refreshDataFields(request));
    }

    // ==================== updateCarrierConnectionStatus Tests ====================

    @Test
    @DisplayName("updateCarrierConnectionStatus - with status and reasons - should update")
    void updateCarrierConnectionStatus_withStatusAndReasons_shouldUpdate() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.getStatus().setType(ConnectionRequestStatusType.DECLINED);
        request.setReasonIds(List.of(1, 2));
        doNothing().when(mapper).updateCarrierConnectionRequestStatus(request.getId(), 
            request.getStatus().getType());
        doNothing().when(mapper).deleteStatusReasonForRequest(request.getId());
        doNothing().when(mapper).insertCarrierConnectionRequestStatusReasons(request);

        // When
        assertDoesNotThrow(() -> dao.updateCarrierConnectionStatus(request));

        // Then
        verify(mapper, times(1)).updateCarrierConnectionRequestStatus(
            request.getId(), request.getStatus().getType()
        );
        verify(mapper, times(1)).deleteStatusReasonForRequest(request.getId());
        verify(mapper, times(1)).insertCarrierConnectionRequestStatusReasons(request);
    }

    @Test
    @DisplayName("updateCarrierConnectionStatus - with status without reasons - should not insert reasons")
    void updateCarrierConnectionStatus_withStatusWithoutReasons_shouldNotInsertReasons() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setReasonIds(null);
        doNothing().when(mapper).updateCarrierConnectionRequestStatus(request.getId(), 
            request.getStatus().getType());
        doNothing().when(mapper).deleteStatusReasonForRequest(request.getId());

        // When
        assertDoesNotThrow(() -> dao.updateCarrierConnectionStatus(request));

        // Then
        verify(mapper, times(1)).updateCarrierConnectionRequestStatus(
            request.getId(), request.getStatus().getType()
        );
        verify(mapper, times(1)).deleteStatusReasonForRequest(request.getId());
        verify(mapper, never()).insertCarrierConnectionRequestStatusReasons(any());
    }

    @Test
    @DisplayName("updateCarrierConnectionStatus - with empty reason list - should not insert reasons")
    void updateCarrierConnectionStatus_withEmptyReasonList_shouldNotInsertReasons() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.getStatus().setType(ConnectionRequestStatusType.DECLINED);
        request.setReasonIds(Collections.emptyList());
        doNothing().when(mapper).updateCarrierConnectionRequestStatus(anyInt(), any());
        doNothing().when(mapper).deleteStatusReasonForRequest(anyInt());

        dao.updateCarrierConnectionStatus(request);

        verify(mapper, never()).insertCarrierConnectionRequestStatusReasons(any());
    }

    // ==================== getCompanyInfo Tests ====================

    @Test
    @DisplayName("getCompanyInfo - existing participant - should return present optional")
    void getCompanyInfo_existingParticipant_shouldReturnPresentOptional() {
        // Given
        int participantId = 1;
        when(mapper.getCompanyInfo(participantId)).thenReturn(testCompanyInfo);

        // When
        Optional<CompanyInfo> result = dao.getCompanyInfo(participantId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompanyInfo, result.get());
        verify(mapper, times(1)).getCompanyInfo(participantId);
    }

    @Test
    @DisplayName("getCompanyInfo - non-existing participant - should return empty optional")
    void getCompanyInfo_nonExistingParticipant_shouldReturnEmptyOptional() {
        // Given
        int participantId = 999;
        when(mapper.getCompanyInfo(participantId)).thenReturn(null);

        // When
        Optional<CompanyInfo> result = dao.getCompanyInfo(participantId);

        // Then
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getCompanyInfo(participantId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100})
    @DisplayName("getCompanyInfo - parameterized participant IDs")
    void getCompanyInfo_parameterizedParticipantIds(int participantId) {
        when(mapper.getCompanyInfo(participantId)).thenReturn(null);

        Optional<CompanyInfo> result = assertDoesNotThrow(() -> dao.getCompanyInfo(participantId));

        assertNotNull(result);
    }

    // ==================== getStatusReasonList Tests ====================

    @Test
    @DisplayName("getStatusReasonList - with valid status type - should return reason list")
    void getStatusReasonList_withValidStatusType_shouldReturnReasonList() {
        // Given
        ConnectionRequestStatusType statusType = ConnectionRequestStatusType.DECLINED;
        List<StatusReason> expectedReasons = List.of(createTestStatusReason());
        when(mapper.getStatusReasonList(statusType.name())).thenReturn(expectedReasons);

        // When
        List<StatusReason> result = dao.getStatusReasonList(statusType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).getStatusReasonList(statusType.name());
    }

    @Test
    @DisplayName("getStatusReasonList - with PENDING status - should return empty list")
    void getStatusReasonList_withPendingStatus_shouldReturnEmptyList() {
        ConnectionRequestStatusType statusType = ConnectionRequestStatusType.PENDING_APPROVAL;
        when(mapper.getStatusReasonList(statusType.name())).thenReturn(Collections.emptyList());

        List<StatusReason> result = dao.getStatusReasonList(statusType);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getStatusReasonList - with all status types - should not throw")
    void getStatusReasonList_withAllStatusTypes_shouldNotThrow() {
        for (ConnectionRequestStatusType statusType : ConnectionRequestStatusType.values()) {
            when(mapper.getStatusReasonList(statusType.name())).thenReturn(Collections.emptyList());

            assertDoesNotThrow(() -> dao.getStatusReasonList(statusType));
        }
    }

    // ==================== getExistingAssociatedCarrierNpIdList Tests ====================

    @Test
    @DisplayName("getExistingAssociatedCarrierNpIdList - with existing associations - should return list")
    void getExistingAssociatedCarrierNpIdList_withExistingAssociations_shouldReturnList() {
        // Given
        int customerParticipantId = 1;
        List<Integer> expectedIds = List.of(10, 20, 30);
        when(mapper.getExistingAssociatedCarrierNpIdList(customerParticipantId))
            .thenReturn(expectedIds);

        // When
        List<Integer> result = dao.getExistingAssociatedCarrierNpIdList(customerParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).getExistingAssociatedCarrierNpIdList(customerParticipantId);
    }

    @Test
    @DisplayName("getExistingAssociatedCarrierNpIdList - with no associations - should return empty list")
    void getExistingAssociatedCarrierNpIdList_withNoAssociations_shouldReturnEmptyList() {
        int customerParticipantId = 999;
        when(mapper.getExistingAssociatedCarrierNpIdList(customerParticipantId))
            .thenReturn(Collections.emptyList());

        List<Integer> result = dao.getExistingAssociatedCarrierNpIdList(customerParticipantId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100})
    @DisplayName("getExistingAssociatedCarrierNpIdList - parameterized participant IDs")
    void getExistingAssociatedCarrierNpIdList_parameterizedParticipantIds(int participantId) {
        when(mapper.getExistingAssociatedCarrierNpIdList(participantId))
            .thenReturn(Collections.emptyList());

        List<Integer> result = assertDoesNotThrow(() -> 
            dao.getExistingAssociatedCarrierNpIdList(participantId)
        );

        assertNotNull(result);
    }

    // ==================== updateAudit Tests ====================

    @Test
    @DisplayName("updateAudit - with valid request - should update audit")
    void updateAudit_withValidRequest_shouldUpdateAudit() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).updateAudit(request);

        // When
        assertDoesNotThrow(() -> dao.updateAudit(request));

        // Then
        verify(mapper, times(1)).updateAudit(request);
    }

    @Test
    @DisplayName("updateAudit - with request ID zero - should not throw")
    void updateAudit_withRequestIdZero_shouldNotThrow() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(0);
        doNothing().when(mapper).updateAudit(request);

        assertDoesNotThrow(() -> dao.updateAudit(request));
    }

    @Test
    @DisplayName("updateAudit - with null audit fields - should not throw")
    void updateAudit_withNullAuditFields_shouldNotThrow() {
        CarrierConnectionRequest request = new CarrierConnectionRequest();
        request.setId(1);
        doNothing().when(mapper).updateAudit(request);

        assertDoesNotThrow(() -> dao.updateAudit(request));
    }

    // ==================== deleteConnectionRequest Tests ====================

    @Test
    @DisplayName("deleteConnectionRequest - with valid request and LOA - should delete all")
    void deleteConnectionRequest_withValidRequestAndLoa_shouldDeleteAll() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.setLoaId(100);
        doNothing().when(mapper).deleteConnectionStatusReason(request.getId());
        doNothing().when(mapper).deleteConnectionServices(request.getId());
        doNothing().when(mapper).deleteConnectionDataFields(request.getId());
        doNothing().when(mapper).deleteConnectionLOA(request.getLoaId().intValue());
        doNothing().when(mapper).deleteConnectionRequest(request.getId());

        // When
        assertDoesNotThrow(() -> dao.deleteConnectionRequest(request));

        // Then
        verify(mapper, times(1)).deleteConnectionStatusReason(request.getId());
        verify(mapper, times(1)).deleteConnectionServices(request.getId());
        verify(mapper, times(1)).deleteConnectionDataFields(request.getId());
        verify(mapper, times(1)).deleteConnectionLOA(request.getLoaId().intValue());
        verify(mapper, times(1)).deleteConnectionRequest(request.getId());
    }

    @Test
    @DisplayName("deleteConnectionRequest - without LOA - should not delete LOA")
    void deleteConnectionRequest_withoutLoa_shouldNotDeleteLoa() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.setLoaId(null);
        doNothing().when(mapper).deleteConnectionStatusReason(request.getId());
        doNothing().when(mapper).deleteConnectionServices(request.getId());
        doNothing().when(mapper).deleteConnectionDataFields(request.getId());
        doNothing().when(mapper).deleteConnectionRequest(request.getId());

        // When
        assertDoesNotThrow(() -> dao.deleteConnectionRequest(request));

        // Then
        verify(mapper, times(1)).deleteConnectionStatusReason(request.getId());
        verify(mapper, times(1)).deleteConnectionServices(request.getId());
        verify(mapper, times(1)).deleteConnectionDataFields(request.getId());
        verify(mapper, never()).deleteConnectionLOA(anyInt());
        verify(mapper, times(1)).deleteConnectionRequest(request.getId());
    }

    @Test
    @DisplayName("deleteConnectionRequest - with LOA ID zero - should not delete LOA")
    void deleteConnectionRequest_withLoaIdZero_shouldNotDeleteLoa() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(1);
        request.setLoaId(0);
        doNothing().when(mapper).deleteConnectionStatusReason(anyInt());
        doNothing().when(mapper).deleteConnectionServices(anyInt());
        doNothing().when(mapper).deleteConnectionDataFields(anyInt());
        doNothing().when(mapper).deleteConnectionRequest(anyInt());

        dao.deleteConnectionRequest(request);

        verify(mapper, never()).deleteConnectionLOA(anyInt());
    }

    @Test
    @DisplayName("deleteConnectionRequest - with request ID zero - should not delete")
    void deleteConnectionRequest_withRequestIdZero_shouldNotDelete() {
        // Given
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(0);

        // When
        assertDoesNotThrow(() -> dao.deleteConnectionRequest(request));

        // Then
        verify(mapper, never()).deleteConnectionStatusReason(anyInt());
        verify(mapper, never()).deleteConnectionServices(anyInt());
        verify(mapper, never()).deleteConnectionDataFields(anyInt());
        verify(mapper, never()).deleteConnectionLOA(anyInt());
        verify(mapper, never()).deleteConnectionRequest(anyInt());
    }

    @Test
    @DisplayName("deleteConnectionRequest - with negative request ID - should not delete")
    void deleteConnectionRequest_withNegativeRequestId_shouldNotDelete() {
        CarrierConnectionRequest request = createTestCarrierConnectionRequest();
        request.setId(-1);

        dao.deleteConnectionRequest(request);

        verify(mapper, never()).deleteConnectionStatusReason(anyInt());
        verify(mapper, never()).deleteConnectionRequest(anyInt());
    }

    // ==================== Helper Methods ====================

    private LOAFile createTestLoaFile() {
        LOAFile file = new LOAFile();
        file.setId(1);
        file.setFileName("test-loa.pdf");
        file.setFile(new byte[]{1, 2, 3});
        return file;
    }

    private CarrierConnectionRequest createTestCarrierConnectionRequest() {
        CarrierConnectionRequest request = new CarrierConnectionRequest();
        request.setId(1);
        request.setCustomerNetworkParticipantId(100);
        request.setCarrierNetworkParticipantId(200);
        
        ConnectionRequestStatus status = new ConnectionRequestStatus();
        status.setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setStatus(status);
        
        List<DataField> fields = new ArrayList<>();
        DataField field = new DataField();
        field.setFieldName("testField");
        field.setFieldValue("testValue");
        fields.add(field);
        request.setFields(fields);
        
        request.setReasonIds(new ArrayList<>());
        
        return request;
    }

    private NetworkParticipant createTestNetworkParticipant() {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(1000);
        participant.setName("Test Carrier");
        return participant;
    }

    private CompanyInfo createTestCompanyInfo() {
        CompanyInfo info = new CompanyInfo();
        info.setNetworkParticipantId(1);
        info.setCompanyName("Test Company");
        info.setCountryName("USA");
        return info;
    }

    private StatusReason createTestStatusReason() {
        StatusReason reason = new StatusReason();
        reason.setReasonId(1);
        reason.setReasonDescription("Test Reason");
        reason.setMappingStatus(ConnectionRequestStatusType.DECLINED);
        return reason;
    }
}
