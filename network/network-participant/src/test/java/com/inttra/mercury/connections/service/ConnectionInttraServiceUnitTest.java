package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.service.ParticipantAliasInttraService;
import com.inttra.mercury.alias.service.SharedAliasInttraService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerType;
import com.inttra.mercury.connections.persistence.model.inttra.MappingStatusType;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConnectionInttraService Unit Tests")
public class ConnectionInttraServiceUnitTest {

    @Mock
    private ConnectionInttraRepository connectionInttraRepository;

    @Mock
    private SharedAliasInttraService sharedAliasInttraService;

    @Mock
    private ParticipantAliasInttraService participantAliasInttraService;

    @Mock
    private AuditTrailService auditTrailService;

    @InjectMocks
    private ConnectionInttraService connectionInttraService;

    private InttraPrincipal testPrincipal;
    private CarrierConnectionRequest testCarrierConnectionRequest;
    private CarrierConnectionDetail testCarrierConnectionDetail;
    private CustomerConnection testCustomerConnection;
    private BulkApprovalRequest testBulkApprovalRequest;
    private BulkConnectionRequest testBulkConnectionRequest;

    @BeforeEach
    void setUp() {
        // Setup test principal
        testPrincipal = new InttraPrincipal();
        testPrincipal.setLegacyId(100);
        testPrincipal.setNetworkParticipantId(1);

        // Setup test carrier connection request
        CompanyInfo customerInfo = CompanyInfo.builder()
                .inttraCompanyId(1001)
                .build();

        CompanyInfo carrierInfo = CompanyInfo.builder()
                .inttraCompanyId(2001)
                .build();

        List<DataField> fields = new ArrayList<>();
        
        DataField customerCommentsField = DataField.builder()
                .fieldName(DataField.CUSTOMER_COMMENTS.getFieldName())
                .fieldValue("Test comments")
                .build();
        fields.add(customerCommentsField);
        
        DataField govtTaxIdField = DataField.builder()
                .fieldName(DataField.GOVT_TAX_ID.getFieldName())
                .fieldValue("TAX123")
                .build();
        fields.add(govtTaxIdField);
        
        DataField blNumberField = DataField.builder()
                .fieldName(DataField.BILL_OF_LADING_NUMBER.getFieldName())
                .fieldValue("BL123")
                .build();
        fields.add(blNumberField);
        
        DataField bookingNumberField = DataField.builder()
                .fieldName(DataField.BOOKING_NUMBER.getFieldName())
                .fieldValue("BOOK123")
                .build();
        fields.add(bookingNumberField);
        
        DataField customerNumberField = DataField.builder()
                .fieldName(DataField.CUSTOMER_NUMBER.getFieldName())
                .fieldValue("CUST123")
                .build();
        fields.add(customerNumberField);
        
        DataField contractNumberField = DataField.builder()
                .fieldName(DataField.CONTRACT_NUMBER.getFieldName())
                .fieldValue("CONT123")
                .build();
        fields.add(contractNumberField);

        testCarrierConnectionRequest = CarrierConnectionRequest.builder()
                .customerInfo(customerInfo)
                .carrierInfo(carrierInfo)
                .modules(Arrays.asList(ModuleType.Booking))
                .sendNotification(true)
                .status(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.PENDING_APPROVAL).build())
                .fields(fields)
                .build();

        // Setup test carrier connection detail
        testCarrierConnectionDetail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(1)
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .companyAlias("TestAlias")
                .existingSharedAlias("ExistingAlias")
                .newSharedAlias("NewAlias")
                .serviceModules(Arrays.asList(ModuleType.Booking))
                .statusReasonIds(Arrays.asList(1))
                .build();

        // Setup test customer connection
        testCustomerConnection = CustomerConnection.builder()
                .customerInttraCompanyId("1001")
                .carrierInttraCompanyId("2001")
                .companyAlias("TestAlias")
                .build();

        // Setup test bulk approval request
        testBulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingSharedAlias")
                .newSharedAlias("NewSharedAlias")
                .connectionDetails(Arrays.asList(testCarrierConnectionDetail))
                .build();

        // Setup test bulk connection request
        testBulkConnectionRequest = BulkConnectionRequest.builder()
                .existingAlias("ExistingAlias")
                .newAlias("NewAlias")
                .loggedInUserId(100L)
                .loggedInUserName("testUser")
                .connections(Arrays.asList(testCustomerConnection))
                .declineReasonId(1)
                .build();
    }

    @Test
    @DisplayName("toString does not throw")
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(connectionInttraService));
    }

    @Test
    @DisplayName("bulkApproveConnections with InttraPrincipal and BulkApprovalRequest - happy path")
    void bulkApproveConnections_withInttraPrincipalAndBulkApprovalRequest_returnsOrDoesNotThrow() {
        // Given
        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkApproveConnections(testPrincipal, testBulkApprovalRequest));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("validateBulkApprovalConnections - happy path")
    void validateBulkApprovalConnections_returnsOrDoesNotThrow() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(false);

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.validateBulkApprovalConnections(testBulkApprovalRequest));
    }

    @Test
    @DisplayName("validateBulkApprovalConnections - throws when connection request not loaded")
    void validateBulkApprovalConnections_throwsWhenConnectionRequestNotLoaded() {
        // Given
        CarrierConnectionDetail detailWithoutRequest = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(1)
                .carrierConnectionRequest(null)
                .build();
        BulkApprovalRequest request = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detailWithoutRequest))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.validateBulkApprovalConnections(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Carrier Connection Request not set.");
    }

    @Test
    @DisplayName("validateBulkApprovalConnections - throws on duplicate company alias")
    void validateBulkApprovalConnections_throwsOnDuplicateCompanyAlias() {
        // Given
        CarrierConnectionDetail detail1 = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(1)
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .companyAlias("DuplicateAlias")
                .build();
        CarrierConnectionDetail detail2 = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(2)
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .companyAlias("DuplicateAlias")
                .build();
        BulkApprovalRequest request = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detail1, detail2))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.validateBulkApprovalConnections(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Duplicate alias request is not allowed.");
    }

    @Test
    @DisplayName("validateBulkApprovalConnections - throws when alias already exists")
    void validateBulkApprovalConnections_throwsWhenAliasAlreadyExists() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.validateBulkApprovalConnections(testBulkApprovalRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Company Alias");
    }

    @Test
    @DisplayName("validateApproveConnection - happy path")
    void validateApproveConnection_returnsOrDoesNotThrow() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(false);

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.validateApproveConnection(testCarrierConnectionDetail));
    }

    @Test
    @DisplayName("validateApproveConnection - throws when alias exists")
    void validateApproveConnection_throwsWhenAliasExists() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.validateApproveConnection(testCarrierConnectionDetail))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Company Alias");
    }

    @Test
    @DisplayName("bulkApproveConnections with BulkConnectionRequest - with existing alias")
    void bulkApproveConnections_withExistingAlias_doesNotThrow() {
        // Given
        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkApproveConnections(testBulkConnectionRequest));
        verify(sharedAliasInttraService, times(1)).saveSharedAlias(anyString(), eq(true), anyString(), anyString(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("bulkApproveConnections with BulkConnectionRequest - with new alias")
    void bulkApproveConnections_withNewAlias_doesNotThrow() {
        // Given
        BulkConnectionRequest request = BulkConnectionRequest.builder()
                .newAlias("NewAlias")
                .existingAlias(null)
                .loggedInUserId(100L)
                .loggedInUserName("testUser")
                .connections(Arrays.asList(testCustomerConnection))
                .build();

        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkApproveConnections(request));
        verify(sharedAliasInttraService, times(1)).saveSharedAlias(eq("NewAlias"), eq(true), anyString(), anyString(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("bulkDeclineConnections - happy path")
    void bulkDeclineConnections_returnsOrDoesNotThrow() {
        // Given
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkDeclineConnections(testBulkConnectionRequest));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("bulkDeclineConnections - with empty connections")
    void bulkDeclineConnections_withEmptyConnections_doesNotThrow() {
        // Given
        BulkConnectionRequest request = BulkConnectionRequest.builder()
                .connections(Collections.emptyList())
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkDeclineConnections(request));
        verify(connectionInttraRepository, never()).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("approveConnection - happy path")
    void approveConnection_returnsOrDoesNotThrow() {
        // Given
        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(null);
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));
        doNothing().when(auditTrailService).updateBusinessPartnerAudit(anyString(), anyString(), any(BigDecimal.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.approveConnection(testPrincipal, testCarrierConnectionDetail));
    }

    @Test
    @DisplayName("deMapConnection - happy path")
    void deMapConnection_returnsOrDoesNotThrow() {
        // Given
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build());
        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(null);
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));
        doNothing().when(auditTrailService).updateBusinessPartnerAudit(anyString(), anyString(), any(BigDecimal.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.deMapConnection(testPrincipal, testCarrierConnectionDetail));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - happy path")
    void createOrUpdateBusinessPartnership_returnsOrDoesNotThrow() {
        // Given
        BusinessPartner mockBusinessPartner = BusinessPartner.builder()
                .businessPartnerId(1L)
                .companyId(1001)
                .partnerCompanyId(2001)
                .build();

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(null);
        when(connectionInttraRepository.getBusinessPartnerService(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(connectionInttraRepository.getServiceSubscriptionOfCompanyByServiceId(anyInt(), anyInt())).thenReturn(100L);
        when(connectionInttraRepository.getBusinessPartnerDetail(any())).thenReturn(null);
        doNothing().when(connectionInttraRepository).upsertBusinessPartner(any(BusinessPartner.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerService(any(BusinessPartnerService.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));
        doNothing().when(connectionInttraRepository).deletePartnerRequestConnectionDetail(anyInt(), anyInt());
        doNothing().when(connectionInttraRepository).insertPartnerRequestConnectionDetail(any());
        doNothing().when(connectionInttraRepository).updateCompanyGovernmentTaxId(anyInt(), anyString());

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest));
        verify(connectionInttraRepository, times(2)).upsertBusinessPartner(any(BusinessPartner.class));
        verify(connectionInttraRepository, times(2)).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));
        verify(connectionInttraRepository, times(1)).updateCompanyGovernmentTaxId(anyInt(), anyString());
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - throws when customer info is null")
    void createOrUpdateBusinessPartnership_throwsWhenCustomerInfoNull() {
        // Given
        testCarrierConnectionRequest.setCustomerInfo(null);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Customer Info not set");
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - throws when carrier info is null")
    void createOrUpdateBusinessPartnership_throwsWhenCarrierInfoNull() {
        // Given
        testCarrierConnectionRequest.setCarrierInfo(null);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Carrier Info not set");
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - throws when invalid service module")
    void createOrUpdateBusinessPartnership_throwsWhenInvalidServiceModule() {
        // Given
        ModuleType invalidModule = ModuleType.Network; // Network has null legacy service ID
        testCarrierConnectionRequest.setModules(Arrays.asList(invalidModule));

        BusinessPartner mockBusinessPartner = BusinessPartner.builder()
                .businessPartnerId(1L)
                .build();

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid Service for Carrier Connection");
    }

    @Test
    @DisplayName("getModuleTypesForLegacyModules - happy path")
    void getModuleTypesForLegacyModules_returnsOrDoesNotThrow() {
        // Given
        List<Service> services = Arrays.asList(
                Service.builder().serviceId(20).serviceCode("BOOKING").build(),
                Service.builder().serviceId(2).serviceCode("SI").build()
        );
        when(connectionInttraRepository.getConnectionServices(anyString(), anyString())).thenReturn(services);

        // When & Then
        assertDoesNotThrow(() -> {
            var result = connectionInttraService.getModuleTypesForLegacyModules(testCustomerConnection);
            assertNotNull(result);
            assertThat(result).isNotEmpty();
        });
    }

    @Test
    @DisplayName("getModuleTypesForLegacyModules - throws when no services found")
    void getModuleTypesForLegacyModules_throwsWhenNoServices() {
        // Given
        when(connectionInttraRepository.getConnectionServices(anyString(), anyString())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.getModuleTypesForLegacyModules(testCustomerConnection))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Atleast one module is required");
    }

    @Test
    @DisplayName("getModuleTypesForLegacyServices - happy path")
    void getModuleTypesForLegacyServices_returnsOrDoesNotThrow() {
        // Given
        ConnectionRequest connectionRequest = ConnectionRequest.builder()
                .busServiceCheckBox("20,2")
                .build();
        List<Service> services = Arrays.asList(
                Service.builder().serviceId(20).serviceCode("BOOKING").build(),
                Service.builder().serviceId(2).serviceCode("SI").build()
        );
        when(connectionInttraRepository.getConnectionServices(anyList())).thenReturn(services);

        // When & Then
        assertDoesNotThrow(() -> {
            var result = connectionInttraService.getModuleTypesForLegacyServices(connectionRequest);
            assertNotNull(result);
            assertThat(result).isNotEmpty();
        });
    }

    @Test
    @DisplayName("getModuleTypesForLegacyServices - throws when service IDs invalid")
    void getModuleTypesForLegacyServices_throwsWhenServiceIdsInvalid() {
        // Given
        ConnectionRequest connectionRequest = ConnectionRequest.builder()
                .busServiceCheckBox("20,2")
                .build();
        when(connectionInttraRepository.getConnectionServices(anyList())).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> connectionInttraService.getModuleTypesForLegacyServices(connectionRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Atleast one module is required");
    }

    @Test
    @DisplayName("aliasMappingExists - returns true when alias exists")
    void aliasMappingExists_returnsTrueWhenExists() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(true);

        // When
        boolean result = connectionInttraService.aliasMappingExists(testCustomerConnection);

        // Then
        assertTrue(result);
        verify(participantAliasInttraService, times(1)).esAliasPresentInDB(any(ESAlias.class));
    }

    @Test
    @DisplayName("aliasMappingExists - returns false when alias does not exist")
    void aliasMappingExists_returnsFalseWhenNotExists() {
        // Given
        when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(false);

        // When
        boolean result = connectionInttraService.aliasMappingExists(testCustomerConnection);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("companyHasSharedAlias - returns true when shared alias exists")
    void companyHasSharedAlias_returnsTrueWhenExists() {
        // Given
        when(sharedAliasInttraService.companyHasSharedAlias(anyString(), anyString())).thenReturn(true);

        // When
        boolean result = connectionInttraService.companyHasSharedAlias("1001", "SharedAlias");

        // Then
        assertTrue(result);
        verify(sharedAliasInttraService, times(1)).companyHasSharedAlias(anyString(), anyString());
    }

    @Test
    @DisplayName("companyHasSharedAlias - returns false when shared alias does not exist")
    void companyHasSharedAlias_returnsFalseWhenNotExists() {
        // Given
        when(sharedAliasInttraService.companyHasSharedAlias(anyString(), anyString())).thenReturn(false);

        // When
        boolean result = connectionInttraService.companyHasSharedAlias("1001", "SharedAlias");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("prepConnectionRequest - trims and normalizes all fields")
    void prepConnectionRequest_trimsAllFields() {
        // Given
        ConnectionRequest connectionRequest = ConnectionRequest.builder()
                .carrierId("  1001  ")
                .userId("  100  ")
                .userLoginName("  testUser  ")
                .partnerCompanyId("  2001  ")
                .existingSharedAlias("  ExistingAlias  ")
                .newSharedAlias("  NewAlias  ")
                .newCompanyAlias("  CompanyAlias  ")
                .currentCompanyAlias("  CurrentAlias  ")
                .defaultSharedAlias("  DefaultAlias  ")
                .nonDefaultSharedAlias("  NonDefaultAlias  ")
                .currentMappingStatus("  approved  ")
                .sharedAliasOperation("  Default  ")
                .approvalAction("  approved  ")
                .businessPartnerId("  123  ")
                .rejectReason("  Rejected  ")
                .reasonStatusInfoVal("  1  ")
                .reasonStatusInfoValStr("  Info  ")
                .busServiceCheckBox("  20,2  ")
                .reasonStatusDeclinedVal("  2  ")
                .reasonStatusDeclinedValStr("  Declined  ")
                .build();

        // When
        connectionInttraService.prepConnectionRequest(connectionRequest);

        // Then
        assertEquals("1001", connectionRequest.getCarrierId());
        assertEquals("100", connectionRequest.getUserId());
        assertEquals("testUser", connectionRequest.getUserLoginName());
        assertEquals("2001", connectionRequest.getPartnerCompanyId());
    }

    @Test
    @DisplayName("prepConnectionRequest - handles null connection request")
    void prepConnectionRequest_handlesNullRequest() {
        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.prepConnectionRequest(null));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    @DisplayName("aliasMappingExists - with various alias values")
    void aliasMappingExists_stringBranch(String val) {
        // Given
        testCustomerConnection.setCompanyAlias(val);
        lenient().when(participantAliasInttraService.esAliasPresentInDB(any(ESAlias.class))).thenReturn(false);

        // When & Then
        assertDoesNotThrow(() -> {
            var result = connectionInttraService.aliasMappingExists(testCustomerConnection);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "SharedAlias", " ", "null" })
    @DisplayName("companyHasSharedAlias - with various shared alias values")
    void companyHasSharedAlias_stringBranch(String val) {
        // Given
        lenient().when(sharedAliasInttraService.companyHasSharedAlias(anyString(), anyString())).thenReturn(false);

        // When & Then
        assertDoesNotThrow(() -> {
            var result = connectionInttraService.companyHasSharedAlias("1001", val);
        });
    }

    @Test
    @DisplayName("bulkApproveConnections - with multiple connections")
    void bulkApproveConnections_withMultipleConnections_doesNotThrow() {
        // Given
        CustomerConnection connection2 = CustomerConnection.builder()
                .customerInttraCompanyId("1002")
                .carrierInttraCompanyId("2002")
                .companyAlias("TestAlias2")
                .build();
        BulkConnectionRequest request = BulkConnectionRequest.builder()
                .existingAlias("ExistingAlias")
                .loggedInUserId(100L)
                .loggedInUserName("testUser")
                .connections(Arrays.asList(testCustomerConnection, connection2))
                .build();

        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkApproveConnections(request));
        verify(connectionInttraRepository, times(2)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("bulkDeclineConnections - with multiple connections")
    void bulkDeclineConnections_withMultipleConnections_doesNotThrow() {
        // Given
        CustomerConnection connection2 = CustomerConnection.builder()
                .customerInttraCompanyId("1002")
                .carrierInttraCompanyId("2002")
                .build();
        BulkConnectionRequest request = BulkConnectionRequest.builder()
                .loggedInUserId(100L)
                .loggedInUserName("testUser")
                .connections(Arrays.asList(testCustomerConnection, connection2))
                .declineReasonId(1)
                .build();

        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.bulkDeclineConnections(request));
        verify(connectionInttraRepository, times(2)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - updates existing business partner")
    void createOrUpdateBusinessPartnership_updatesExistingBusinessPartner() {
        // Given
        BusinessPartner existingPartner = BusinessPartner.builder()
                .businessPartnerId(10L)
                .companyId(1001)
                .partnerCompanyId(2001)
                .active(1)
                .mappingStatusId(MappingStatusType.Approved.getCode())
                .build();

        BusinessPartnerDetail existingDetail = BusinessPartnerDetail.builder()
                .businessPartnerId(10L)
                .notifyCarrierResponse(0)
                .customerComments("Old comments")
                .active(1)
                .build();

        BusinessPartnerService existingService = BusinessPartnerService.builder()
                .businessPartnerId(10L)
                .serviceId(20)
                .active(0)
                .build();

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(existingPartner);
        when(connectionInttraRepository.getBusinessPartnerDetail(any())).thenReturn(existingDetail);
        when(connectionInttraRepository.getBusinessPartnerService(anyInt(), anyInt(), anyInt())).thenReturn(existingService);
        doNothing().when(connectionInttraRepository).upsertBusinessPartner(any(BusinessPartner.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerService(any(BusinessPartnerService.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));
        doNothing().when(connectionInttraRepository).deletePartnerRequestConnectionDetail(anyInt(), anyInt());
        doNothing().when(connectionInttraRepository).insertPartnerRequestConnectionDetail(any());
        doNothing().when(connectionInttraRepository).updateCompanyGovernmentTaxId(anyInt(), anyString());

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest));
        verify(connectionInttraRepository, times(2)).upsertBusinessPartner(any(BusinessPartner.class));
        verify(connectionInttraRepository, times(2)).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));
    }

    @Test
    @DisplayName("approveConnection - with existing business partner")
    void approveConnection_withExistingBusinessPartner_doesNotThrow() {
        // Given
        BusinessPartner existingPartner = BusinessPartner.builder()
                .businessPartnerId(10L)
                .companyId(2001)
                .partnerCompanyId(1001)
                .build();

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(existingPartner);
        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));
        doNothing().when(auditTrailService).updateBusinessPartnerAudit(anyString(), anyString(), any(BigDecimal.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.approveConnection(testPrincipal, testCarrierConnectionDetail));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("deMapConnection - with existing business partner and status reason")
    void deMapConnection_withExistingBusinessPartnerAndStatusReason_doesNotThrow() {
        // Given
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build());
        testCarrierConnectionDetail.setStatusReasonIds(Arrays.asList(5, 10));

        BusinessPartner existingPartner = BusinessPartner.builder()
                .businessPartnerId(10L)
                .companyId(2001)
                .partnerCompanyId(1001)
                .build();

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(existingPartner);
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));
        doNothing().when(auditTrailService).updateBusinessPartnerAudit(anyString(), anyString(), any(BigDecimal.class));

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.deMapConnection(testPrincipal, testCarrierConnectionDetail));
        verify(connectionInttraRepository, times(1)).updatePartnerMapping(any(PartnerMapping.class));
    }

    @Test
    @DisplayName("validateBulkApprovalConnections - with null company alias")
    void validateBulkApprovalConnections_withNullCompanyAlias_doesNotThrow() {
        // Given
        CarrierConnectionDetail detailWithoutAlias = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(1)
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .companyAlias(null)
                .build();
        BulkApprovalRequest request = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detailWithoutAlias))
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.validateBulkApprovalConnections(request));
        verify(participantAliasInttraService, never()).esAliasPresentInDB(any(ESAlias.class));
    }

    @Test
    @DisplayName("validateApproveConnection - with null company alias")
    void validateApproveConnection_withNullCompanyAlias_doesNotThrow() {
        // Given
        testCarrierConnectionDetail.setCompanyAlias(null);

        // When & Then
        assertDoesNotThrow(() -> connectionInttraService.validateApproveConnection(testCarrierConnectionDetail));
        verify(participantAliasInttraService, never()).esAliasPresentInDB(any(ESAlias.class));
    }

    @Test
    @DisplayName("getModuleTypesForLegacyModules - filters Network module")
    void getModuleTypesForLegacyModules_filtersNetworkModule() {
        // Given
        List<Service> services = Arrays.asList(
                Service.builder().serviceId(20).serviceCode("BOOKING").build(),
                Service.builder().serviceId(1).serviceCode("NETWORK").build()
        );
        when(connectionInttraRepository.getConnectionServices(anyString(), anyString())).thenReturn(services);

        // When
        List<ModuleType> result = connectionInttraService.getModuleTypesForLegacyModules(testCustomerConnection);

        // Then
        assertThat(result).doesNotContain(ModuleType.Network);
        assertThat(result).hasSize(1);
        assertThat(result).contains(ModuleType.Booking);
    }

    @Test
    @DisplayName("bulkApproveConnections - with comma separated shared alias")
    void bulkApproveConnections_withCommaSeparatedSharedAlias_usesFirstAlias() {
        // Given
        BulkConnectionRequest request = BulkConnectionRequest.builder()
                .existingAlias("Alias1, Alias2, Alias3")
                .loggedInUserId(100L)
                .loggedInUserName("testUser")
                .connections(Arrays.asList(testCustomerConnection))
                .build();

        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When
        connectionInttraService.bulkApproveConnections(request);

        // Then
        ArgumentCaptor<String> aliasCaptor = ArgumentCaptor.forClass(String.class);
        verify(sharedAliasInttraService).saveSharedAlias(aliasCaptor.capture(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        assertThat(aliasCaptor.getValue()).isEqualTo("Alias1");
    }

    @Test
    @DisplayName("createOrUpdateBusinessPartnership - without government tax ID")
    void createOrUpdateBusinessPartnership_withoutGovernmentTaxId_doesNotUpdateTaxId() {
        // Given
        testCarrierConnectionRequest.getFields().removeIf(field -> field.getFieldName().equals(DataField.GOVT_TAX_ID.getFieldName()));

        when(connectionInttraRepository.getBusinessPartner(anyInt(), anyInt())).thenReturn(null);
        when(connectionInttraRepository.getBusinessPartnerService(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(connectionInttraRepository.getServiceSubscriptionOfCompanyByServiceId(anyInt(), anyInt())).thenReturn(100L);
        when(connectionInttraRepository.getBusinessPartnerDetail(any())).thenReturn(null);
        doNothing().when(connectionInttraRepository).upsertBusinessPartner(any(BusinessPartner.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerService(any(BusinessPartnerService.class));
        doNothing().when(connectionInttraRepository).upsertBusinessPartnerDetail(any(BusinessPartnerDetail.class));
        doNothing().when(connectionInttraRepository).deletePartnerRequestConnectionDetail(anyInt(), anyInt());
        doNothing().when(connectionInttraRepository).insertPartnerRequestConnectionDetail(any());

        // When
        connectionInttraService.createOrUpdateBusinessPartnership(testPrincipal, testCarrierConnectionRequest);

        // Then
        verify(connectionInttraRepository, never()).updateCompanyGovernmentTaxId(anyInt(), anyString());
    }

    @Test
    @DisplayName("bulkApproveConnections - verifies partner mapping status is set to mapped")
    void bulkApproveConnections_verifiesPartnerMappingStatus() {
        // Given
        when(participantAliasInttraService.getESAliasPrefix()).thenReturn("ES_");
        when(participantAliasInttraService.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(participantAliasInttraService).updateEDIFlagForAllESAlias(any(ESAlias.class));
        doNothing().when(participantAliasInttraService).addESAlias(any(ESAlias.class));
        doNothing().when(sharedAliasInttraService).saveSharedAlias(anyString(), any(Boolean.class), anyString(), anyString(), any(BigDecimal.class));
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When
        connectionInttraService.bulkApproveConnections(testBulkConnectionRequest);

        // Then
        ArgumentCaptor<PartnerMapping> partnerMappingCaptor = ArgumentCaptor.forClass(PartnerMapping.class);
        verify(connectionInttraRepository).updatePartnerMapping(partnerMappingCaptor.capture());
        PartnerMapping capturedMapping = partnerMappingCaptor.getValue();
        assertThat(capturedMapping.getMappingStatus()).isEqualTo(1); // MAPPING_STATUS_REQ_ACCESS_MAPPED
    }

    @Test
    @DisplayName("bulkDeclineConnections - verifies partner mapping status is set to demapped")
    void bulkDeclineConnections_verifiesPartnerMappingStatus() {
        // Given
        doNothing().when(connectionInttraRepository).updatePartnerMapping(any(PartnerMapping.class));

        // When
        connectionInttraService.bulkDeclineConnections(testBulkConnectionRequest);

        // Then
        ArgumentCaptor<PartnerMapping> partnerMappingCaptor = ArgumentCaptor.forClass(PartnerMapping.class);
        verify(connectionInttraRepository).updatePartnerMapping(partnerMappingCaptor.capture());
        PartnerMapping capturedMapping = partnerMappingCaptor.getValue();
        assertThat(capturedMapping.getMappingStatus()).isEqualTo(2); // MAPPING_STATUS_REQ_ACCESS_DEMAPPED
    }
}
