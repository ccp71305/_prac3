package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequests;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.ServiceModule;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CarrierConnectionService - Unit Tests")
class CarrierConnectionServiceUnitTests {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ConnectionRulesReadService connRulesService;

    @Mock
    private ConnectionInttraRepository connInttraDao;

    @Mock
    private CarrierConnectionDao carrierConnectionDao;

    @Mock
    private GeographyService geographyService;

    @Mock
    private ConnectionsAuditTrailService connAuditTrailService;

    @Mock
    private EmailSender emailSender;

    @Mock
    private PaymentProviderFactoryService paymentProviderFactoryService;

    @InjectMocks
    private CarrierConnectionService service;

    private InttraPrincipal inttraAdminPrincipal;
    private InttraPrincipal customerAdminPrincipal;
    private InttraPrincipal carrierAdminPrincipal;
    private NetworkParticipant customerNp;
    private NetworkParticipant carrierNp;
    private CarrierConnectionRequest testRequest;
    private CompanyInfo customerInfo;
    private CompanyInfo carrierInfo;

    @BeforeEach
    void setUp() {
        inttraAdminPrincipal = User.builder()
                .roles(Collections.singleton("NETWORK_ADMIN"))
                .companyId(CommonConstants.INTTRA_COMPANY_ID_INTEGER)
                .networkParticipantId(999)
                .firstName("inttra-admin")
                .build();

        customerAdminPrincipal = User.builder()
                .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                .companyId(1000)
                .networkParticipantId(1)
                .firstName("customer-admin")
                .build();

        carrierAdminPrincipal = User.builder()
                .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                .companyId(2000)
                .networkParticipantId(2)
                .firstName("carrier-admin")
                .build();

        customerNp = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(1000)
                .status("active")
                .address(Arrays.asList(Address.builder().country("United States").build()))
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Shipper).active(true).build()
                ))
                .build();

        carrierNp = NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(2000)
                .status("active")
                .address(Arrays.asList(Address.builder().country("United States").build()))
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build()
                ))
                .build();

        customerInfo = CompanyInfo.builder()
                .networkParticipantId(1)
                .inttraCompanyId(1000)
                .companyName("Customer Company")
                .countryName("United States")
                .build();

        carrierInfo = CompanyInfo.builder()
                .networkParticipantId(2)
                .inttraCompanyId(2000)
                .companyName("Carrier Company")
                .countryName("United States")
                .build();

        testRequest = CarrierConnectionRequest.builder()
                .id(100)
                .customerNetworkParticipantId(1)
                .carrierNetworkParticipantId(2)
                .status(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.PENDING_APPROVAL).build())
                .active(true)
                .auditTrailId("123")
                .fields(new ArrayList<>())
                .modules(new ArrayList<>())
                .customerInfo(customerInfo)
                .carrierInfo(carrierInfo)
                .build();

        lenient().when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(customerNp));
        lenient().when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(carrierNp));
        lenient().when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.of(
                NetworkParticipant.builder()
                        .id(999)
                        .inttraCompanyId(CommonConstants.INTTRA_COMPANY_ID_INTEGER)
                        .status("active")
                        .build()
        ));
        lenient().when(networkParticipantService.getChildrenNetworkParticipantIds(anyInt())).thenReturn(new ArrayList<>());
        lenient().when(carrierConnectionDao.getCompanyInfo(anyInt())).thenReturn(Optional.of(customerInfo));
        lenient().when(carrierConnectionDao.getCompanyInfo(1)).thenReturn(Optional.of(customerInfo));
        lenient().when(carrierConnectionDao.getCompanyInfo(2)).thenReturn(Optional.of(carrierInfo));
    }

    @Test
    @DisplayName("getAvailableCarriers - with INTTRA admin - should return available carriers")
    void getAvailableCarriers_withInttraAdmin_shouldReturnAvailableCarriers() {
        when(carrierConnectionDao.getExistingAssociatedCarrierNpIdList(1)).thenReturn(Collections.emptyList());
        when(carrierConnectionDao.getAvailableCarrier("United States")).thenReturn(Arrays.asList(carrierNp));

        List<NetworkParticipant> result = service.getAvailableCarriers(inttraAdminPrincipal, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getId());
    }

    @Test
    @DisplayName("getAvailableCarriers - filters out existing carriers")
    void getAvailableCarriers_filtersOutExistingCarriers() {
        NetworkParticipant carrier3 = NetworkParticipant.builder().id(3).build();
        when(carrierConnectionDao.getExistingAssociatedCarrierNpIdList(1)).thenReturn(Arrays.asList(2));
        when(carrierConnectionDao.getAvailableCarrier("United States")).thenReturn(Arrays.asList(carrierNp, carrier3));

        List<NetworkParticipant> result = service.getAvailableCarriers(inttraAdminPrincipal, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getId());
    }

    @Test
    @DisplayName("getModules - with enabled modules - should return service modules")
    void getModules_withEnabledModules_shouldReturnServiceModules() {
        when(connInttraDao.getServiceCode(1000, 2000)).thenReturn(Arrays.asList(ModuleType.Booking.getLegacyCode()));

        List<ServiceModule> result = service.getModules(inttraAdminPrincipal, 1, 2);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(sm -> sm.getModule() == ModuleType.Booking && sm.isEnabled()));
    }

    @Test
    @DisplayName("getModules - with no modules - should return default modules disabled")
    void getModules_withNoModules_shouldReturnDefaultModulesDisabled() {
        when(connInttraDao.getServiceCode(1000, 2000)).thenReturn(Collections.emptyList());

        List<ServiceModule> result = service.getModules(inttraAdminPrincipal, 1, 2);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().allMatch(sm -> !sm.isEnabled()));
    }

    @Test
    @DisplayName("getDataFields - with rules enabled - should return data fields")
    void getDataFields_withRulesEnabled_shouldReturnDataFields() {
        ParticipantConnectionRulesStatus rulesStatus = ParticipantConnectionRulesStatus.builder().status(true).build();
        ConnectionRule rule = ConnectionRule.builder()
                .ruleId("rule-123")
                .networkParticipantId(2)
                .fields(DataField.getDefaultDataFieldsForSelection())
                .build();
        Country country = Country.builder().standardName("United States").build();

        when(connRulesService.getParticipantConnectionRulesStatus(2)).thenReturn(rulesStatus);
        when(connRulesService.findConnectionRulesByNetworkParticipantId(2)).thenReturn(Arrays.asList(rule));
        when(geographyService.getCountry(any(Country.class))).thenReturn(country);

        List<DataField> result = service.getDataFields(inttraAdminPrincipal, 1, 2);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("addLoaFile - with valid data - should add file")
    void addLoaFile_withValidData_shouldAddFile() {
        byte[] fileData = "test file content".getBytes();
        String fileName = "test.pdf";
        LOAFile expectedFile = LOAFile.builder().id(1).file(fileData).fileName(fileName).build();

        when(carrierConnectionDao.addLoaFile(any(LOAFile.class))).thenReturn(expectedFile);

        LOAFile result = service.addLoaFile(inttraAdminPrincipal, fileData, fileName);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(carrierConnectionDao).addLoaFile(any(LOAFile.class));
    }

    @Test
    @DisplayName("getLOAFile - with valid file id - should return file")
    void getLOAFile_withValidFileId_shouldReturnFile() {
        LOAFile expectedFile = LOAFile.builder().id(1).fileName("test.pdf").build();
        when(carrierConnectionDao.getLoaFile(1)).thenReturn(Optional.of(expectedFile));

        LOAFile result = service.getLOAFile(inttraAdminPrincipal, 1);

        assertNotNull(result);
        assertEquals(1, result.getId());
    }

    @Test
    @DisplayName("getLOAFile - with invalid file id - should throw NotFoundException")
    void getLOAFile_withInvalidFileId_shouldThrowNotFoundException() {
        when(carrierConnectionDao.getLoaFile(999)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getLOAFile(inttraAdminPrincipal, 999));
    }

    @Test
    @DisplayName("updateLOAFile - with valid data - should update file")
    void updateLOAFile_withValidData_shouldUpdateFile() {
        byte[] newFileData = "updated content".getBytes();
        String newFileName = "updated.pdf";
        LOAFile existingFile = LOAFile.builder().id(1).fileName("old.pdf").build();
        LOAFile updatedFile = LOAFile.builder().id(1).fileName(newFileName).build();

        when(carrierConnectionDao.getLoaFile(1)).thenReturn(Optional.of(existingFile));
        when(carrierConnectionDao.updateLoaFile(any(LOAFile.class))).thenReturn(updatedFile);

        LOAFile result = service.updateLOAFile(inttraAdminPrincipal, newFileData, newFileName, 1);

        assertNotNull(result);
        assertEquals(newFileName, result.getFileName());
    }

    @Test
    @DisplayName("deleteLoaFile - with valid file id - should delete file")
    void deleteLoaFile_withValidFileId_shouldDeleteFile() {
        assertDoesNotThrow(() -> service.deleteLoaFile(inttraAdminPrincipal, 1));
        verify(carrierConnectionDao).deleteLoaFile(1);
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsForCustomer - with results - should return requests")
    void getCarrierConnectionRequestsForCustomer_withResults_shouldReturnRequests() {
        List<CarrierConnectionRequest> requests = Arrays.asList(testRequest);
        // Service adds customerNetworkParticipantId to the children list
        List<Integer> expectedCustomerIds = Arrays.asList(1);
        when(carrierConnectionDao.getCarrierConnectionRequestsCountByCustomer(
                eq(expectedCustomerIds), eq(null), eq(null), eq(null), eq(null))).thenReturn(1);
        when(carrierConnectionDao.getCarrierConnectionRequestsByCustomer(
                eq(expectedCustomerIds), eq(null), eq(null), eq(null), eq(null), eq(null), eq(null), eq(0), eq(10)))
                .thenReturn(requests);

        CarrierConnectionRequests result = service.getCarrierConnectionRequestsForCustomer(
                inttraAdminPrincipal, 1, null, null, null, null, null, null, null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRequests().size());
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsForCustomer - with no results - should return empty")
    void getCarrierConnectionRequestsForCustomer_withNoResults_shouldReturnEmpty() {
        when(carrierConnectionDao.getCarrierConnectionRequestsCountByCustomer(
                anyList(), anyList(), anyString(), anyString(), anyString())).thenReturn(0);

        CarrierConnectionRequests result = service.getCarrierConnectionRequestsForCustomer(
                inttraAdminPrincipal, 1, null, null, null, null, null, null, null, 0, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getRequests().isEmpty());
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsForCustomer - with invalid customer filter - should throw ForbiddenException")
    void getCarrierConnectionRequestsForCustomer_withInvalidCustomerFilter_shouldThrowForbiddenException() {
        List<Integer> invalidFilter = Arrays.asList(999);

        assertThrows(ForbiddenException.class, () -> 
            service.getCarrierConnectionRequestsForCustomer(
                    inttraAdminPrincipal, 1, invalidFilter, null, null, null, null, null, null, 0, 10)
        );
    }

    @Test
    @DisplayName("getCarrierConnectionRequestsForCarrier - with results - should return requests")
    void getCarrierConnectionRequestsForCarrier_withResults_shouldReturnRequests() {
        List<CarrierConnectionRequest> requests = Arrays.asList(testRequest);
        // Service adds carrierNetworkParticipantId to the children list
        List<Integer> expectedCarrierIds = Arrays.asList(2);
        when(carrierConnectionDao.getCarrierConnectionRequestsCountByCarrier(
                eq(expectedCarrierIds), eq(null), eq(null), eq(null), eq(null), eq(null))).thenReturn(1);
        when(carrierConnectionDao.getCarrierConnectionRequestsByCarrier(
                eq(expectedCarrierIds), eq(null), eq(null), eq(null), eq(null), eq(null), eq(null), eq(null), eq(0), eq(10)))
                .thenReturn(requests);

        CarrierConnectionRequests result = service.getCarrierConnectionRequestsForCarrier(
                carrierAdminPrincipal, 2, null, null, null, null, null, null, null, null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRequests().size());
    }

    @Test
    @DisplayName("getCarrierConnectionRequestById - with valid id - should return request")
    void getCarrierConnectionRequestById_withValidId_shouldReturnRequest() {
        when(carrierConnectionDao.getCarrierConnectionRequestById(100)).thenReturn(Optional.of(testRequest));
        when(carrierConnectionDao.getCompanyInfo(1)).thenReturn(Optional.of(customerInfo));
        when(carrierConnectionDao.getCompanyInfo(2)).thenReturn(Optional.of(carrierInfo));

        CarrierConnectionRequest result = service.getCarrierConnectionRequestById(inttraAdminPrincipal, 100);

        assertNotNull(result);
        assertEquals(100, result.getId());
    }

    @Test
    @DisplayName("getCarrierConnectionRequestById - with invalid id - should throw NotFoundException")
    void getCarrierConnectionRequestById_withInvalidId_shouldThrowNotFoundException() {
        when(carrierConnectionDao.getCarrierConnectionRequestById(999)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getCarrierConnectionRequestById(999));
    }

    @Test
    @DisplayName("updateCarrierConnectionStatus - with status update - should update status")
    void updateCarrierConnectionStatus_withStatusUpdate_shouldUpdateStatus() {
        CarrierConnectionRequest updatedRequest = CarrierConnectionRequest.builder()
                .id(100)
                .status(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build())
                .modules(testRequest.getModules())
                .fields(testRequest.getFields())
                .auditTrailId("123")
                .sendNotification(false)
                .build();

        when(carrierConnectionDao.getCarrierConnectionRequestById(100)).thenReturn(Optional.of(testRequest));
        when(carrierConnectionDao.getCompanyInfo(1)).thenReturn(Optional.of(customerInfo));
        when(carrierConnectionDao.getCompanyInfo(2)).thenReturn(Optional.of(carrierInfo));

        assertDoesNotThrow(() -> service.updateCarrierConnectionStatus(inttraAdminPrincipal, updatedRequest));

        verify(carrierConnectionDao).updateCarrierConnectionStatus(updatedRequest);
        verify(connAuditTrailService).save(anyString(), any(InttraPrincipal.class), any(Feature.class), anyList());
    }

    @Test
    @DisplayName("updateCarrierConnectionStatus - with service list changed - should refresh modules")
    void updateCarrierConnectionStatus_withServiceListChanged_shouldRefreshModules() {
        List<ModuleType> newModules = Arrays.asList(ModuleType.Booking, ModuleType.OceanSchedule);
        CarrierConnectionRequest updatedRequest = CarrierConnectionRequest.builder()
                .id(100)
                .status(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build())
                .modules(newModules)
                .fields(testRequest.getFields())
                .auditTrailId("123")
                .sendNotification(false)
                .build();

        when(carrierConnectionDao.getCarrierConnectionRequestById(100)).thenReturn(Optional.of(testRequest));
        when(carrierConnectionDao.getCompanyInfo(1)).thenReturn(Optional.of(customerInfo));
        when(carrierConnectionDao.getCompanyInfo(2)).thenReturn(Optional.of(carrierInfo));

        assertDoesNotThrow(() -> service.updateCarrierConnectionStatus(inttraAdminPrincipal, updatedRequest));

        verify(carrierConnectionDao).refreshServiceModules(updatedRequest);
    }

    @Test
    @DisplayName("getStatusReasonList - with valid status type - should return reasons")
    void getStatusReasonList_withValidStatusType_shouldReturnReasons() {
        List<StatusReason> reasons = Arrays.asList(
                StatusReason.builder()
                        .mappingStatus(ConnectionRequestStatusType.APPROVED)
                        .mappingStatusId(1)
                        .reasonId(1)
                        .reasonDescription("Reason 1")
                        .build(),
                StatusReason.builder()
                        .mappingStatus(ConnectionRequestStatusType.APPROVED)
                        .mappingStatusId(1)
                        .reasonId(2)
                        .reasonDescription("Reason 2")
                        .build()
        );
        when(carrierConnectionDao.getStatusReasonList(ConnectionRequestStatusType.APPROVED)).thenReturn(reasons);

        List<StatusReason> result = service.getStatusReasonList(ConnectionRequestStatusType.APPROVED);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("upsertCarrierConnectionRequest - with inactive customer - should throw IllegalArgumentException")
    void upsertCarrierConnectionRequest_withInactiveCustomer_shouldThrowIllegalArgumentException() {
        NetworkParticipant inactiveCustomer = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(1000)
                .status("inactive")
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Shipper).active(true).build()
                ))
                .build();

        CarrierConnectionRequest newRequest = CarrierConnectionRequest.builder()
                .id(0)
                .customerNetworkParticipantId(1)
                .carrierNetworkParticipantId(2)
                .build();

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(inactiveCustomer));

        assertThrows(IllegalArgumentException.class, () -> 
            service.upsertCarrierConnectionRequest(inttraAdminPrincipal, newRequest)
        );
    }
}
