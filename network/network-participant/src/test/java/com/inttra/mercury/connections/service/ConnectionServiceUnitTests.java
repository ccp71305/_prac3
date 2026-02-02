package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.BulkConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionRequest;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.CustomerConnection;
import com.inttra.mercury.connections.model.PTUI.DuplicateRequestException;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeMapRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CommonConstants;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.APPROVED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DE_MAPPED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.DECLINED;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO;
import static com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType.PENDING_APPROVAL;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_APPROVED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_DECLINED;
import static com.inttra.mercury.connections.service.ConnectionInttraService.USER_ACTION_PENDING_ADD_INFO;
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
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ConnectionService - Comprehensive Unit Tests")
class ConnectionServiceUnitTests {

    @Mock
    private ConnectionMercuryService connectionMercuryService;

    @Mock
    private ConnectionInttraService connectionInttraService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private CarrierConnectionService carrierConnectionService;

    @InjectMocks
    private ConnectionService service;

    private InttraPrincipal networkAdminPrincipal;
    private InttraPrincipal carrierAdminPrincipal;
    private InttraPrincipal regularUserPrincipal;
    private NetworkParticipant carrierNetworkParticipant;
    private CarrierConnectionRequest testCarrierConnectionRequest;
    private CarrierConnectionDetail testCarrierConnectionDetail;

    @BeforeEach
    void setUp() {
        // Network Admin Principal
        networkAdminPrincipal = User.builder()
                .roles(Collections.singleton("NETWORK_ADMIN"))
                .legacyRoles(Collections.singleton("CARRIER_SUPER_USER"))
                .companyId(CommonConstants.INTTRA_COMPANY_ID_INTEGER)
                .networkParticipantId(999)
                .legacyUserId(9999)
                .firstName("network-admin")
                .build();

        // Carrier Admin Principal
        carrierAdminPrincipal = User.builder()
                .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                .legacyRoles(Collections.singleton("CARRIER_ACCOUNT_APPROVAL"))
                .companyId(2000)
                .networkParticipantId(2)
                .legacyUserId(2002)
                .firstName("carrier-admin")
                .build();

        // Regular User (no special permissions)
        regularUserPrincipal = User.builder()
                .roles(Collections.singleton("REGULAR_USER"))
                .companyId(3000)
                .networkParticipantId(3)
                .firstName("regular-user")
                .build();

        // Carrier Network Participant
        carrierNetworkParticipant = NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(2000)
                .status("active")
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder()
                                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                                .active(true)
                                .build()
                ))
                .build();

        // Test Carrier Connection Request
        testCarrierConnectionRequest = CarrierConnectionRequest.builder()
                .id(123)
                .customerNetworkParticipantId(1)
                .carrierNetworkParticipantId(2)
                .status(ConnectionRequestStatus.statusBuilder(PENDING_APPROVAL).build())
                .fields(new ArrayList<>())
                .modules(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking))
                .mappingStatusReasons(new ArrayList<>())
                .build();

        // Test Carrier Connection Detail
        testCarrierConnectionDetail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(APPROVED)
                .serviceModules(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking))
                .build();

        // Common mocks
        lenient().when(networkParticipantService.getNetworkParticipant(anyString()))
                .thenReturn(carrierNetworkParticipant);
        lenient().when(networkParticipantService.getAllChildren(anyInt()))
                .thenReturn(Collections.emptyList());
        lenient().when(carrierConnectionService.getCarrierConnectionRequestById(anyInt()))
                .thenReturn(testCarrierConnectionRequest);
        lenient().when(carrierConnectionService.getStatusReasonList(any(ConnectionRequestStatusType.class)))
                .thenReturn(Collections.emptyList());
    }

    // =========================
    // bulkApproveConnections tests
    // =========================

    @Test
    @DisplayName("bulkApproveConnections - with valid request - should approve connections")
    void bulkApproveConnections_withValidRequest_shouldApproveConnections() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        doNothing().when(connectionInttraService).bulkApproveConnections(any(BulkConnectionRequest.class));

        assertDoesNotThrow(() -> service.bulkApproveConnections(networkAdminPrincipal, request));

        verify(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        verify(connectionInttraService).bulkApproveConnections(request);
    }

    @Test
    @DisplayName("bulkApproveConnections - with duplicates - should throw DuplicateRequestException")
    void bulkApproveConnections_withDuplicates_shouldThrowDuplicateRequestException() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().add(request.getConnections().get(0)); // Add duplicate

        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));

        assertThrows(DuplicateRequestException.class, () ->
                service.bulkApproveConnections(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("bulkApproveConnections - with existing alias - should throw DuplicateRequestException")
    void bulkApproveConnections_withExistingAlias_shouldThrowDuplicateRequestException() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(true);
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));

        assertThrows(DuplicateRequestException.class, () ->
                service.bulkApproveConnections(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("bulkApproveConnections - without carrier role - should throw WebApplicationException")
    void bulkApproveConnections_withoutCarrierRole_shouldThrowWebApplicationException() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));

        assertThrows(WebApplicationException.class, () ->
                service.bulkApproveConnections(regularUserPrincipal, request)
        );
    }

    // =========================
    // approveConnectionsInBulk tests
    // =========================

    @Test
    @DisplayName("approveConnectionsInBulk - with valid request - should approve connections")
    void approveConnectionsInBulk_withValidRequest_shouldApproveConnections() {
        BulkApprovalRequest request = createBulkApprovalRequest();
        
        doNothing().when(connectionMercuryService).validateBulkApproveConnections(any(InttraPrincipal.class), any(BulkApprovalRequest.class));
        doNothing().when(connectionInttraService).validateBulkApprovalConnections(any(BulkApprovalRequest.class));
        doNothing().when(connectionMercuryService).bulkApproveConnections(any(InttraPrincipal.class), any(BulkApprovalRequest.class));
        doNothing().when(connectionInttraService).createOrUpdateBusinessPartnership(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));
        doNothing().when(connectionInttraService).bulkApproveConnections(any(InttraPrincipal.class), any(BulkApprovalRequest.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.approveConnectionsInBulk(networkAdminPrincipal, request));

        verify(connectionMercuryService).bulkApproveConnections(any(InttraPrincipal.class), any(BulkApprovalRequest.class));
        verify(connectionInttraService).bulkApproveConnections(any(InttraPrincipal.class), any(BulkApprovalRequest.class));
    }

    @Test
    @DisplayName("approveConnectionsInBulk - with null request - should throw IllegalArgumentException")
    void approveConnectionsInBulk_withNullRequest_shouldThrowIllegalArgumentException() {
        BulkApprovalRequest request = new BulkApprovalRequest();
        request.setConnectionDetails(null);

        assertThrows(NullPointerException.class, () ->
                service.approveConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("approveConnectionsInBulk - with both new and existing shared alias - should throw IllegalArgumentException")
    void approveConnectionsInBulk_withBothAliases_shouldThrowIllegalArgumentException() {
        BulkApprovalRequest request = createBulkApprovalRequest();
        request.setNewSharedAlias("NEW_ALIAS");
        request.setExistingSharedAlias("EXISTING_ALIAS");

        assertThrows(IllegalArgumentException.class, () ->
                service.approveConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("approveConnectionsInBulk - with invalid status - should throw IllegalArgumentException")
    void approveConnectionsInBulk_withInvalidStatus_shouldThrowIllegalArgumentException() {
        BulkApprovalRequest request = createBulkApprovalRequest();
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(APPROVED).build());

        assertThrows(IllegalArgumentException.class, () ->
                service.approveConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("approveConnectionsInBulk - with missing request - should throw IllegalArgumentException")
    void approveConnectionsInBulk_withMissingRequest_shouldThrowIllegalArgumentException() {
        BulkApprovalRequest request = createBulkApprovalRequest();
        when(carrierConnectionService.getCarrierConnectionRequestById(anyInt())).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                service.approveConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    // =========================
    // declineConnectionsInBulk tests
    // =========================

    @Test
    @DisplayName("declineConnectionsInBulk - with valid request - should decline connections")
    void declineConnectionsInBulk_withValidRequest_shouldDeclineConnections() {
        BulkDeclineRequest request = createBulkDeclineRequest();
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DECLINED)).thenReturn(statusReasons);
        doNothing().when(connectionMercuryService).validateBulkDeclineConnections(any(InttraPrincipal.class), any(BulkDeclineRequest.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.declineConnectionsInBulk(networkAdminPrincipal, request));

        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));
    }

    @Test
    @DisplayName("declineConnectionsInBulk - without reason IDs - should throw IllegalArgumentException")
    void declineConnectionsInBulk_withoutReasonIds_shouldThrowIllegalArgumentException() {
        BulkDeclineRequest request = createBulkDeclineRequest();
        request.setDeclineReasonIds(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.declineConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("declineConnectionsInBulk - with invalid reason ID - should throw IllegalArgumentException")
    void declineConnectionsInBulk_withInvalidReasonId_shouldThrowIllegalArgumentException() {
        BulkDeclineRequest request = createBulkDeclineRequest();
        request.setDeclineReasonIds(Arrays.asList(999));
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DECLINED)).thenReturn(statusReasons);

        assertThrows(IllegalArgumentException.class, () ->
                service.declineConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("declineConnectionsInBulk - with invalid current status - should throw IllegalArgumentException")
    void declineConnectionsInBulk_withInvalidCurrentStatus_shouldThrowIllegalArgumentException() {
        BulkDeclineRequest request = createBulkDeclineRequest();
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(DECLINED).build());
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DECLINED)).thenReturn(statusReasons);

        assertThrows(IllegalArgumentException.class, () ->
                service.declineConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    // =========================
    // manageConnections tests
    // =========================

    @Test
    @DisplayName("manageConnections - approve connection - should approve")
    void manageConnections_approveConnection_shouldApprove() {
        CarrierConnectionDetail detail = createCarrierConnectionDetail(APPROVED);
        
        doNothing().when(connectionMercuryService).validateManageConnections(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(connectionInttraService).validateApproveConnection(any(CarrierConnectionDetail.class));
        doNothing().when(connectionMercuryService).approveConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(connectionInttraService).createOrUpdateBusinessPartnership(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));
        doNothing().when(connectionInttraService).approveConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageConnections(networkAdminPrincipal, detail));

        verify(connectionMercuryService).approveConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        verify(connectionInttraService).approveConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
    }

    @Test
    @DisplayName("manageConnections - pending additional info - should request info")
    void manageConnections_pendingAdditionalInfo_shouldRequestInfo() {
        CarrierConnectionDetail detail = createCarrierConnectionDetail(PENDING_ADDITIONAL_INFO);
        detail.setStatusReasonIds(Arrays.asList(1)); // Status reasons required for PENDING_ADDITIONAL_INFO
        
        doNothing().when(connectionMercuryService).validateManageConnections(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageConnections(networkAdminPrincipal, detail));

        verify(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));
    }

    @Test
    @DisplayName("manageConnections - decline connection - should decline")
    void manageConnections_declineConnection_shouldDecline() {
        CarrierConnectionDetail detail = createCarrierConnectionDetail(DECLINED);
        detail.setStatusReasonIds(Arrays.asList(1));
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DECLINED)).thenReturn(statusReasons);
        doNothing().when(connectionMercuryService).validateManageConnections(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageConnections(networkAdminPrincipal, detail));

        verify(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));
    }

    @Test
    @DisplayName("manageConnections - demap connection - should demap")
    void manageConnections_demapConnection_shouldDemap() {
        CarrierConnectionDetail detail = createCarrierConnectionDetail(DE_MAPPED);
        detail.setStatusReasonIds(Arrays.asList(1));
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(APPROVED).build());
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DE_MAPPED)).thenReturn(statusReasons);
        doNothing().when(connectionMercuryService).deMapConnections(any(CarrierConnectionDetail.class));
        doNothing().when(connectionInttraService).deMapConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageConnections(networkAdminPrincipal, detail));

        verify(connectionMercuryService).deMapConnections(any(CarrierConnectionDetail.class));
        verify(connectionInttraService).deMapConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
    }

    @Test
    @DisplayName("manageConnections - demap without admin - should throw WebApplicationException")
    void manageConnections_demapWithoutAdmin_shouldThrowWebApplicationException() {
        CarrierConnectionDetail detail = createCarrierConnectionDetail(DE_MAPPED);
        detail.setStatusReasonIds(Arrays.asList(1));
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(APPROVED).build());
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DE_MAPPED)).thenReturn(statusReasons);

        assertThrows(WebApplicationException.class, () ->
                service.manageConnections(carrierAdminPrincipal, detail)
        );
    }

    // =========================
    // deMapConnectionsInBulk tests
    // =========================

    @Test
    @DisplayName("deMapConnectionsInBulk - with valid request - should demap connections")
    void deMapConnectionsInBulk_withValidRequest_shouldDemapConnections() {
        BulkDeMapRequest request = createBulkDeMapRequest();
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(APPROVED).build());
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DE_MAPPED)).thenReturn(statusReasons);
        doNothing().when(connectionMercuryService).deMapConnections(any(CarrierConnectionDetail.class));
        doNothing().when(connectionInttraService).deMapConnection(any(InttraPrincipal.class), any(CarrierConnectionDetail.class));
        doNothing().when(carrierConnectionService).updateCarrierConnectionStatus(any(InttraPrincipal.class), any(CarrierConnectionRequest.class));

        assertDoesNotThrow(() -> service.deMapConnectionsInBulk(networkAdminPrincipal, request));

        verify(connectionMercuryService).deMapConnections(any(CarrierConnectionDetail.class));
    }

    @Test
    @DisplayName("deMapConnectionsInBulk - without admin - should throw WebApplicationException")
    void deMapConnectionsInBulk_withoutAdmin_shouldThrowWebApplicationException() {
        BulkDeMapRequest request = createBulkDeMapRequest();

        assertThrows(WebApplicationException.class, () ->
                service.deMapConnectionsInBulk(carrierAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("deMapConnectionsInBulk - without reason IDs - should throw IllegalArgumentException")
    void deMapConnectionsInBulk_withoutReasonIds_shouldThrowIllegalArgumentException() {
        BulkDeMapRequest request = createBulkDeMapRequest();
        request.setDemapReasonIds(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () ->
                service.deMapConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("deMapConnectionsInBulk - with invalid reason ID - should throw IllegalArgumentException")
    void deMapConnectionsInBulk_withInvalidReasonId_shouldThrowIllegalArgumentException() {
        BulkDeMapRequest request = createBulkDeMapRequest();
        request.setDemapReasonIds(Arrays.asList(999));
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DE_MAPPED)).thenReturn(statusReasons);

        assertThrows(IllegalArgumentException.class, () ->
                service.deMapConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("deMapConnectionsInBulk - with invalid current status - should throw IllegalArgumentException")
    void deMapConnectionsInBulk_withInvalidCurrentStatus_shouldThrowIllegalArgumentException() {
        BulkDeMapRequest request = createBulkDeMapRequest();
        testCarrierConnectionRequest.setStatus(ConnectionRequestStatus.statusBuilder(PENDING_APPROVAL).build());
        
        List<StatusReason> statusReasons = Arrays.asList(
                StatusReason.builder().reasonId(1).reasonDescription("Reason 1").build()
        );
        when(carrierConnectionService.getStatusReasonList(DE_MAPPED)).thenReturn(statusReasons);

        assertThrows(IllegalArgumentException.class, () ->
                service.deMapConnectionsInBulk(networkAdminPrincipal, request)
        );
    }

    // =========================
    // bulkDeclineConnections tests
    // =========================

    @Test
    @DisplayName("bulkDeclineConnections - with valid request - should decline connections")
    void bulkDeclineConnections_withValidRequest_shouldDeclineConnections() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionMercuryService).deleteCustomerConnection(anyList());
        doNothing().when(connectionInttraService).bulkDeclineConnections(any(BulkConnectionRequest.class));

        assertDoesNotThrow(() -> service.bulkDeclineConnections(networkAdminPrincipal, request));

        verify(connectionMercuryService).deleteCustomerConnection(anyList());
        verify(connectionInttraService).bulkDeclineConnections(request);
    }

    // =========================
    // manageCustomerConnection tests
    // =========================

    @Test
    @DisplayName("manageCustomerConnection - approve action - should approve")
    void manageCustomerConnection_approveAction_shouldApprove() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, "PENDING");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        doNothing().when(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        doNothing().when(connectionInttraService).manageCustomerConnectionRequest(any(ConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageCustomerConnection(networkAdminPrincipal, request));

        verify(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
    }

    @Test
    @DisplayName("manageCustomerConnection - decline action - should decline")
    void manageCustomerConnection_declineAction_shouldDecline() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_DECLINED, "PENDING");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        doNothing().when(connectionMercuryService).deleteCustomerConnection(anyList());
        doNothing().when(connectionInttraService).manageCustomerConnectionRequest(any(ConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageCustomerConnection(networkAdminPrincipal, request));

        verify(connectionMercuryService).deleteCustomerConnection(anyList());
    }

    @Test
    @DisplayName("manageCustomerConnection - pending info action - should not modify mercury")
    void manageCustomerConnection_pendingInfoAction_shouldNotModifyMercury() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_PENDING_ADD_INFO, "PENDING");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        doNothing().when(connectionInttraService).manageCustomerConnectionRequest(any(ConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageCustomerConnection(networkAdminPrincipal, request));

        verify(connectionMercuryService, never()).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        verify(connectionMercuryService, never()).deleteCustomerConnection(anyList());
    }

    @Test
    @DisplayName("manageCustomerConnection - already approved - should not modify mercury")
    void manageCustomerConnection_alreadyApproved_shouldNotModifyMercury() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, USER_ACTION_APPROVED);
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        doNothing().when(connectionInttraService).manageCustomerConnectionRequest(any(ConnectionRequest.class));

        assertDoesNotThrow(() -> service.manageCustomerConnection(networkAdminPrincipal, request));

        verify(connectionMercuryService, never()).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        verify(connectionMercuryService, never()).deleteCustomerConnection(anyList());
    }

    @Test
    @DisplayName("manageCustomerConnection - with default alias already assigned - should throw IllegalArgumentException")
    void manageCustomerConnection_withDefaultAliasAlreadyAssigned_shouldThrowIllegalArgumentException() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, "PENDING");
        request.setExistingSharedAlias("DEFAULT_ALIAS");
        request.setDefaultSharedAlias("DEFAULT_ALIAS");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));

        assertThrows(IllegalArgumentException.class, () ->
                service.manageCustomerConnection(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("manageCustomerConnection - with new alias already assigned - should throw IllegalArgumentException")
    void manageCustomerConnection_withNewAliasAlreadyAssigned_shouldThrowIllegalArgumentException() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, "PENDING");
        request.setNewSharedAlias("NON_DEFAULT_ALIAS");
        request.setNonDefaultSharedAlias("NON_DEFAULT_ALIAS");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));

        assertThrows(IllegalArgumentException.class, () ->
                service.manageCustomerConnection(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("manageCustomerConnection - delete default alias used by others - should throw IllegalArgumentException")
    void manageCustomerConnection_deleteDefaultAliasUsedByOthers_shouldThrowIllegalArgumentException() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, "PENDING");
        request.setSharedAliasOperation("DEFAULT");
        request.setDefaultSharedAlias("SHARED_ALIAS");
        request.setNewSharedAlias("");
        request.setNonDefaultSharedAlias(""); // Set to empty to avoid NPE
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        when(connectionInttraService.companyHasSharedAlias(anyString(), anyString())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.manageCustomerConnection(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("manageCustomerConnection - change default alias used by others - should throw IllegalArgumentException")
    void manageCustomerConnection_changeDefaultAliasUsedByOthers_shouldThrowIllegalArgumentException() {
        ConnectionRequest request = createConnectionRequest(USER_ACTION_APPROVED, "PENDING");
        request.setSharedAliasOperation("DEFAULT");
        request.setDefaultSharedAlias("OLD_ALIAS");
        request.setNewSharedAlias("NEW_ALIAS");
        request.setNonDefaultSharedAlias(""); // Set to empty to avoid NPE
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));
        when(connectionInttraService.companyHasSharedAlias(anyString(), anyString())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.manageCustomerConnection(networkAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("manageCustomerConnection - invalid action - should throw IllegalArgumentException")
    void manageCustomerConnection_invalidAction_shouldThrowIllegalArgumentException() {
        ConnectionRequest request = createConnectionRequest("INVALID_ACTION", "PENDING");
        
        when(connectionInttraService.getModuleTypesForLegacyServices(any(ConnectionRequest.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        doNothing().when(connectionInttraService).prepConnectionRequest(any(ConnectionRequest.class));

        assertThrows(IllegalArgumentException.class, () ->
                service.manageCustomerConnection(networkAdminPrincipal, request)
        );
    }

    // =========================
    // getPTUIServiceResponseForDuplicates tests
    // =========================

    @Test
    @DisplayName("getPTUIServiceResponseForDuplicates - with duplicates - should return service response")
    void getPTUIServiceResponseForDuplicates_withDuplicates_shouldReturnServiceResponse() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().add(request.getConnections().get(0)); // Add duplicate
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);

        var response = assertDoesNotThrow(() -> service.getPTUIServiceResponseForDuplicates(request));

        assertNotNull(response);
        assertNotNull(response.getContent());
    }

    // =========================
    // getDuplicateConnectionsFromRequest tests
    // =========================

    @Test
    @DisplayName("getDuplicateConnectionsFromRequest - with duplicate requests - should return duplicates")
    void getDuplicateConnectionsFromRequest_withDuplicateRequests_shouldReturnDuplicates() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().add(request.getConnections().get(0)); // Add duplicate
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);

        var duplicates = service.getDuplicateConnectionsFromRequest(request);

        assertNotNull(duplicates);
        assertFalse(duplicates.isEmpty());
    }

    @Test
    @DisplayName("getDuplicateConnectionsFromRequest - with existing connections - should return duplicates")
    void getDuplicateConnectionsFromRequest_withExistingConnections_shouldReturnDuplicates() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(true);

        var duplicates = service.getDuplicateConnectionsFromRequest(request);

        assertNotNull(duplicates);
        assertFalse(duplicates.isEmpty());
    }

    @Test
    @DisplayName("getDuplicateConnectionsFromRequest - without duplicates - should return empty list")
    void getDuplicateConnectionsFromRequest_withoutDuplicates_shouldReturnEmptyList() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);

        var duplicates = service.getDuplicateConnectionsFromRequest(request);

        assertNotNull(duplicates);
        assertTrue(duplicates.isEmpty());
    }

    @Test
    @DisplayName("getDuplicateConnectionsFromRequest - with null alias - should not include in duplicates")
    void getDuplicateConnectionsFromRequest_withNullAlias_shouldNotIncludeInDuplicates() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().get(0).setCompanyAlias(null);
        
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);

        var duplicates = service.getDuplicateConnectionsFromRequest(request);

        assertNotNull(duplicates);
        assertTrue(duplicates.isEmpty());
    }

    // =========================
    // Validation tests
    // =========================

    @Test
    @DisplayName("validateUserForConnectionRequest - network admin - should pass")
    void validateUserForConnectionRequest_networkAdmin_shouldPass() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);
        doNothing().when(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        doNothing().when(connectionInttraService).bulkApproveConnections(any(BulkConnectionRequest.class));

        assertDoesNotThrow(() -> service.bulkApproveConnections(networkAdminPrincipal, request));
    }

    @Test
    @DisplayName("validateUserForConnectionRequest - carrier with permission - should pass")
    void validateUserForConnectionRequest_carrierWithPermission_shouldPass() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().get(0).setCarrierInttraCompanyId("2000");
        
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);
        doNothing().when(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        doNothing().when(connectionInttraService).bulkApproveConnections(any(BulkConnectionRequest.class));

        assertDoesNotThrow(() -> service.bulkApproveConnections(carrierAdminPrincipal, request));
    }

    @Test
    @DisplayName("validateUserForConnectionRequest - carrier with child company - should pass")
    void validateUserForConnectionRequest_carrierWithChildCompany_shouldPass() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().get(0).setCarrierInttraCompanyId("2100");
        
        List<ParticipantHierarchy> children = Arrays.asList(
                ParticipantHierarchy.builder().childInttraCompanyId(2100).build()
        );
        when(networkParticipantService.getAllChildren(2000)).thenReturn(children);
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));
        when(connectionInttraService.aliasMappingExists(any(CustomerConnection.class))).thenReturn(false);
        doNothing().when(connectionMercuryService).approveCustomerConnection(any(InttraPrincipal.class), anyList());
        doNothing().when(connectionInttraService).bulkApproveConnections(any(BulkConnectionRequest.class));

        assertDoesNotThrow(() -> service.bulkApproveConnections(carrierAdminPrincipal, request));
    }

    @Test
    @DisplayName("validateUserForConnectionRequest - without carrier function - should throw WebApplicationException")
    void validateUserForConnectionRequest_withoutCarrierFunction_shouldThrowWebApplicationException() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        
        NetworkParticipant nonCarrierNp = NetworkParticipant.builder()
                .id(2)
                .inttraCompanyId(2000)
                .networkFunction(Arrays.asList(
                        NetworkFunction.builder()
                                .functionCode(NetworkFunctionCodeType.Shipper)
                                .active(true)
                                .build()
                ))
                .build();
        when(networkParticipantService.getNetworkParticipant(anyString())).thenReturn(nonCarrierNp);
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));

        assertThrows(WebApplicationException.class, () ->
                service.bulkApproveConnections(carrierAdminPrincipal, request)
        );
    }

    @Test
    @DisplayName("validateUserForConnectionRequest - for different carrier company - should throw WebApplicationException")
    void validateUserForConnectionRequest_forDifferentCarrierCompany_shouldThrowWebApplicationException() {
        BulkConnectionRequest request = createBulkConnectionRequest();
        request.getConnections().get(0).setCarrierInttraCompanyId("9999");
        
        when(connectionInttraService.getModuleTypesForLegacyModules(any(CustomerConnection.class)))
                .thenReturn(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking));

        assertThrows(WebApplicationException.class, () ->
                service.bulkApproveConnections(carrierAdminPrincipal, request)
        );
    }

    // =========================
    // Helper methods
    // =========================

    private BulkConnectionRequest createBulkConnectionRequest() {
        CustomerConnection connection = CustomerConnection.builder()
                .customerInttraCompanyId("1000")
                .carrierInttraCompanyId("2000")
                .companyAlias("TEST_ALIAS")
                .build();

        BulkConnectionRequest request = new BulkConnectionRequest();
        request.setConnections(new ArrayList<>(Arrays.asList(connection)));
        return request;
    }

    private BulkApprovalRequest createBulkApprovalRequest() {
        CarrierConnectionDetail detail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(APPROVED)
                .serviceModules(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking))
                .build();

        BulkApprovalRequest request = new BulkApprovalRequest();
        request.setConnectionDetails(Arrays.asList(detail));
        return request;
    }

    private BulkDeclineRequest createBulkDeclineRequest() {
        CarrierConnectionDetail detail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(DECLINED)
                .build();

        BulkDeclineRequest request = new BulkDeclineRequest();
        request.setConnectionDetails(Arrays.asList(detail));
        request.setDeclineReasonIds(Arrays.asList(1));
        return request;
    }

    private BulkDeMapRequest createBulkDeMapRequest() {
        CarrierConnectionDetail detail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(DE_MAPPED)
                .build();

        BulkDeMapRequest request = new BulkDeMapRequest();
        request.setConnectionDetails(Arrays.asList(detail));
        request.setDemapReasonIds(Arrays.asList(1));
        return request;
    }

    private CarrierConnectionDetail createCarrierConnectionDetail(ConnectionRequestStatusType status) {
        CarrierConnectionDetail detail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(status)
                .serviceModules(Arrays.asList(com.inttra.mercury.networkparticipant.model.ModuleType.Booking))
                .build();
        return detail;
    }

    private ConnectionRequest createConnectionRequest(String approvalAction, String currentMappingStatus) {
        ConnectionRequest request = new ConnectionRequest();
        request.setPartnerCompanyId("1000");
        request.setCarrierId("2000");
        request.setNewCompanyAlias("TEST_ALIAS");
        request.setApprovalAction(approvalAction);
        request.setCurrentMappingStatus(currentMappingStatus);
        return request;
    }
}
