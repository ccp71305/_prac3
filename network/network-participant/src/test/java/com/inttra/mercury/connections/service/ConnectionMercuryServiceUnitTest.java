package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConnectionMercuryService Unit Tests")
public class ConnectionMercuryServiceUnitTest {

    @Mock
    private ConnectionInvitationService connectionInvitationService;

    @Mock
    private ConnectionSearchService connectionSearchService;

    @Mock
    private ParticipantAliasMercuryService participantAliasMercuryService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    private ConnectionMercuryService connectionMercuryService;

    private InttraPrincipal testPrincipal;
    private CarrierConnectionRequest testCarrierConnectionRequest;
    private CarrierConnectionDetail testConnectionDetail;

    @BeforeEach
    void setUp() {
        connectionMercuryService = new ConnectionMercuryService(
                connectionInvitationService,
                connectionSearchService,
                participantAliasMercuryService,
                networkParticipantService
        );

        // Setup test principal
        testPrincipal = new InttraPrincipal();
        testPrincipal.setCompanyId(1000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));

        // Setup test carrier connection request
        testCarrierConnectionRequest = CarrierConnectionRequest.builder()
                .carrierNetworkParticipantId(100)
                .carrierInfo(CompanyInfo.builder().networkParticipantId(100).inttraCompanyId(1001).build())
                .customerNetworkParticipantId(200)
                .customerInfo(CompanyInfo.builder().networkParticipantId(200).inttraCompanyId(2001).build())
                .modules(Arrays.asList(ModuleType.Booking, ModuleType.ShippingInstruction))
                .status(ConnectionRequestStatus.builder().type(ConnectionRequestStatusType.PENDING_APPROVAL).build())
                .build();

        // Setup test connection detail
        testConnectionDetail = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("TestAlias")
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .build();
    }

    @Test
    @DisplayName("toString - does not throw")
    void toString_doesNotThrow() {
        // When & Then
        assertDoesNotThrow(() -> String.valueOf(connectionMercuryService));
    }

    @Test
    @DisplayName("createSharedAlias with BulkApprovalRequest - with existing shared alias")
    void createSharedAlias_withExistingSharedAlias_createsAlias() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingAlias")
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        List<Alias> existingAliases = Collections.singletonList(
                Alias.builder()
                        .id(1)
                        .alias("ExistingAlias")
                        .build()
        );

        when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(existingAliases);
        doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));

        // When
        assertDoesNotThrow(() -> connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest));

        // Then
        verify(participantAliasMercuryService, times(1)).updateAliasAsShared(any(Alias.class));
    }

    @Test
    @DisplayName("createSharedAlias with BulkApprovalRequest - with new shared alias")
    void createSharedAlias_withNewSharedAlias_createsAlias() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .newSharedAlias("NewAlias")
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        Alias newAlias = Alias.builder().id(1).build();

        when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(participantAliasMercuryService.create(any(Alias.class)))
                .thenReturn(Optional.of(newAlias));
        doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));

        // When
        assertDoesNotThrow(() -> connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest));

        // Then
        verify(participantAliasMercuryService, times(1)).create(any(Alias.class));
        verify(participantAliasMercuryService, times(1)).updateAliasAsShared(any(Alias.class));
    }

    @Test
    @DisplayName("createSharedAlias with BulkApprovalRequest - without shared alias")
    void createSharedAlias_withoutSharedAlias_doesNothing() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        // When
        assertDoesNotThrow(() -> connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest));

        // Then
        verify(participantAliasMercuryService, never()).findIfAliasExists(anyInt(), anyInt(), anyString());
    }

    @Test
    @DisplayName("createSharedAlias with BulkApprovalRequest - throws when carrier connection request is null")
    void createSharedAlias_withNullCarrierConnectionRequest_throwsException() {
        // Given
        CarrierConnectionDetail detailWithoutRequest = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .build();

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("TestAlias")
                .connectionDetails(Collections.singletonList(detailWithoutRequest))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing carrier connection request details");
    }

    @Test
    @DisplayName("bulkApproveConnections - happy path with shared alias")
    void bulkApproveConnections_withSharedAlias_approves() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("SharedAlias")
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        List<Alias> existingAliases = Collections.singletonList(
                Alias.builder().id(1).build()
        );

        lenient().when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(existingAliases);
        lenient().doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.bulkApproveConnections(testPrincipal, bulkApprovalRequest));

        // Then
        verify(connectionInvitationService, times(2)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("bulkApproveConnections - without shared alias")
    void bulkApproveConnections_withoutSharedAlias_approves() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.bulkApproveConnections(testPrincipal, bulkApprovalRequest));

        // Then
        verify(connectionInvitationService, times(2)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("approveConnection - creates shared alias and approves")
    void approveConnection_withSharedAlias_approvesConnection() {
        // Given
        testConnectionDetail.setExistingSharedAlias("SharedAlias");

        List<Alias> existingAliases = Collections.singletonList(
                Alias.builder().id(1).build()
        );

        lenient().when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(existingAliases);
        lenient().doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.approveConnection(testPrincipal, testConnectionDetail));

        // Then
        verify(connectionInvitationService, times(2)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("approveConnection - without shared alias")
    void approveConnection_withoutSharedAlias_approvesConnection() {
        // Given
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);


        // When
        assertDoesNotThrow(() -> connectionMercuryService.approveConnection(testPrincipal, testConnectionDetail));

        // Then
        verify(connectionInvitationService, times(2)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("approveCustomerConnection - adds new connection when not found")
    void approveCustomerConnection_whenNotFound_addsConnection() {
        // Given
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(200)
                .targetNetworkParticipantId(100)
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.approveCustomerConnection(testPrincipal, Collections.singletonList(participantConnection)));

        // Then
        verify(connectionInvitationService, times(1)).addConnection(eq(testPrincipal), eq(participantConnection));
    }

    @Test
    @DisplayName("approveCustomerConnection - skips when connection exists")
    void approveCustomerConnection_whenExists_skipsConnection() {
        // Given
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(200)
                .targetNetworkParticipantId(100)
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(true);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.approveCustomerConnection(testPrincipal, Collections.singletonList(participantConnection)));

        // Then
        verify(connectionInvitationService, never()).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("deleteCustomerConnection - deletes existing connections")
    void deleteCustomerConnection_whenExists_deletesConnection() {
        // Given
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(200)
                .targetNetworkParticipantId(100)
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(true);
        doNothing().when(connectionInvitationService).delete(any(ParticipantConnection.class));

        // When
        assertDoesNotThrow(() -> connectionMercuryService.deleteCustomerConnection(Collections.singletonList(participantConnection)));

        // Then
        verify(connectionInvitationService, times(1)).delete(eq(participantConnection));
    }

    @Test
    @DisplayName("deleteCustomerConnection - skips when connection not found")
    void deleteCustomerConnection_whenNotFound_skipsConnection() {
        // Given
        ParticipantConnection participantConnection = ParticipantConnection.builder()
                .sourceNetworkParticipantId(200)
                .targetNetworkParticipantId(100)
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.deleteCustomerConnection(Collections.singletonList(participantConnection)));

        // Then
        verify(connectionInvitationService, never()).delete(any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("deMapConnections - deletes customer connections")
    void deMapConnections_deletesConnections() {
        // Given
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(true);
        doNothing().when(connectionInvitationService).delete(any(ParticipantConnection.class));

        // When
        assertDoesNotThrow(() -> connectionMercuryService.deMapConnections(testConnectionDetail));

        // Then
        verify(connectionInvitationService, times(2)).delete(any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("validateBulkApproveConnections - validates as network admin")
    void validateBulkApproveConnections_asNetworkAdmin_passes() {
        // Given
        testPrincipal.setCompanyId(1000);
        
        // Create connection details with carrier INTTRA company IDs 1001 and 1002
        CarrierConnectionDetail detail1 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(1001).build())
                        .build())
                .build();
        
        CarrierConnectionDetail detail2 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(1002).build())
                        .build())
                .build();
        
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detail1, detail2))
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest));
    }

    @Test
    @DisplayName("validateBulkApproveConnections - validates as carrier user")
    void validateBulkApproveConnections_asCarrierUser_passes() {
        // Given
        testPrincipal.setCompanyId(2000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("3034"))); // CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()
        ));

        ParticipantHierarchy hierarchy = new ParticipantHierarchy();
        hierarchy.setChildInttraCompanyId(2001);

        lenient().when(networkParticipantService.getNetworkParticipant(anyString())).thenReturn(networkParticipant);
        lenient().when(networkParticipantService.getAllChildren(anyInt())).thenReturn(Collections.singletonList(hierarchy));

        CarrierConnectionDetail detail1 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(2000).build())
                        .build())
                .build();
        
        CarrierConnectionDetail detail2 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(2001).build())
                        .build())
                .build();

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detail1, detail2))
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest));
    }

    @Test
    @DisplayName("validateBulkApproveConnections - throws when carrier list is empty")
    void validateBulkApproveConnections_withEmptyCarrierList_throwsException() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.emptyList())
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Atleast one carrier INTTRA CompanyId is required");
    }

    @Test
    @DisplayName("validateBulkApproveConnections - throws when user lacks required role")
    void validateBulkApproveConnections_withoutRequiredRole_throwsException() {
        // Given
        testPrincipal.setCompanyId(2000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("SOME_OTHER_ROLE")));

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(CarrierConnectionDetail.builder().carrierConnectionRequest(CarrierConnectionRequest.builder().carrierInfo(CompanyInfo.builder().inttraCompanyId(2000).build()).build()).build()))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Missing role");
    }

    @Test
    @DisplayName("validateBulkApproveConnections - throws when user lacks carrier function")
    void validateBulkApproveConnections_withoutCarrierFunction_throwsException() {
        // Given
        testPrincipal.setCompanyId(2000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("3034"))); // CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Forwarder).build()
        ));

        when(networkParticipantService.getNetworkParticipant(anyString())).thenReturn(networkParticipant);

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(CarrierConnectionDetail.builder().carrierConnectionRequest(CarrierConnectionRequest.builder().carrierInfo(CompanyInfo.builder().inttraCompanyId(2000).build()).build()).build()))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Missing Company Function");
    }

    @Test
    @DisplayName("validateBulkApproveConnections - throws when user not authorized for carrier")
    void validateBulkApproveConnections_notAuthorizedForCarrier_throwsException() {
        // Given
        testPrincipal.setCompanyId(2000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("3034"))); // CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()
        ));

        when(networkParticipantService.getNetworkParticipant(anyString())).thenReturn(networkParticipant);
        when(networkParticipantService.getAllChildren(anyInt())).thenReturn(Collections.emptyList());

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(CarrierConnectionDetail.builder().carrierConnectionRequest(CarrierConnectionRequest.builder().carrierInfo(CompanyInfo.builder().inttraCompanyId(3000).build()).build()).build()))
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Parent missing");
    }

    @Test
    @DisplayName("validateManageConnections - validates successfully")
    void validateManageConnections_validRequest_passes() {
        // Given
        testPrincipal.setCompanyId(1000);

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.validateManageConnections(testPrincipal, testConnectionDetail));
    }

    @Test
    @DisplayName("validateBulkDeclineConnections - validates successfully")
    void validateBulkDeclineConnections_validRequest_passes() {
        // Given
        testPrincipal.setCompanyId(1000);
        
        CarrierConnectionDetail detail1 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(1001).build())
                        .build())
                .build();
        
        CarrierConnectionDetail detail2 = CarrierConnectionDetail.builder()
                .carrierConnectionRequest(CarrierConnectionRequest.builder()
                        .carrierInfo(CompanyInfo.builder().inttraCompanyId(1002).build())
                        .build())
                .build();
        
        BulkDeclineRequest bulkDeclineRequest = BulkDeclineRequest.builder()
                .connectionDetails(Arrays.asList(detail1, detail2))
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.validateBulkDeclineConnections(testPrincipal, bulkDeclineRequest));
    }

    @Test
    @DisplayName("validateBulkDeclineConnections - throws when carrier list is null")
    void validateBulkDeclineConnections_withNullCarrierList_throwsException() {
        // Given
        BulkDeclineRequest bulkDeclineRequest = BulkDeclineRequest.builder().build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.validateBulkDeclineConnections(testPrincipal, bulkDeclineRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Atleast one carrier INTTRA CompanyId is required");
    }

    @Test
    @DisplayName("bulkApproveConnections - handles multiple connection details")
    void bulkApproveConnections_withMultipleDetails_approvesAll() {
        // Given
        CarrierConnectionDetail detail1 = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("Alias1")
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .build();

        CarrierConnectionDetail detail2 = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(124)
                .companyAlias("Alias2")
                .carrierConnectionRequest(testCarrierConnectionRequest)
                .build();

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(detail1, detail2))
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.bulkApproveConnections(testPrincipal, bulkApprovalRequest));

        // Then
        verify(connectionInvitationService, times(4)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("bulkApproveConnections - handles null connection details list")
    void bulkApproveConnections_withNullConnectionDetails_doesNotThrow() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(null)
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.bulkApproveConnections(testPrincipal, bulkApprovalRequest));
    }

    @Test
    @DisplayName("bulkApproveConnections - filters null connection details")
    void bulkApproveConnections_withNullDetailsInList_filtersNulls() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Arrays.asList(testConnectionDetail, null))
                .build();

        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        assertDoesNotThrow(() -> connectionMercuryService.bulkApproveConnections(testPrincipal, bulkApprovalRequest));

        // Then
        verify(connectionInvitationService, times(2)).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("approveConnection - verifies participant connection structure")
    void approveConnection_verifiesParticipantConnectionStructure() {
        // Given
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);

        // When
        connectionMercuryService.approveConnection(testPrincipal, testConnectionDetail);

        // Then
        ArgumentCaptor<ParticipantConnection> connectionCaptor = ArgumentCaptor.forClass(ParticipantConnection.class);
        verify(connectionInvitationService, times(2)).addConnection(eq(testPrincipal), connectionCaptor.capture());

        List<ParticipantConnection> capturedConnections = connectionCaptor.getAllValues();
        assertThat(capturedConnections).hasSize(2);
        assertThat(capturedConnections.get(0).getSourceNetworkParticipantId()).isEqualTo(200);
        assertThat(capturedConnections.get(0).getTargetNetworkParticipantId()).isEqualTo(100);
        assertThat(capturedConnections.get(0).getSourceINTTRACompanyId()).isEqualTo(2001);
        assertThat(capturedConnections.get(0).getTargetINTTRACompanyId()).isEqualTo(1001);
        assertThat(capturedConnections.get(0).getAlias()).isEqualTo("TestAlias");
        assertThat(capturedConnections.get(0).getModule()).isIn(ModuleType.Booking, ModuleType.ShippingInstruction);
        assertThat(capturedConnections.get(0).getType()).isEqualTo(ConnectionType.CARRIER);
        assertThat(capturedConnections.get(0).isActive()).isTrue();
    }

    @Test
    @DisplayName("deleteCustomerConnection - handles empty list")
    void deleteCustomerConnection_withEmptyList_doesNothing() {
        // When
        assertDoesNotThrow(() -> connectionMercuryService.deleteCustomerConnection(Collections.emptyList()));

        // Then
        verify(connectionInvitationService, never()).delete(any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("approveCustomerConnection - handles empty list")
    void approveCustomerConnection_withEmptyList_doesNothing() {
        // When
        assertDoesNotThrow(() -> connectionMercuryService.approveCustomerConnection(testPrincipal, Collections.emptyList()));

        // Then
        verify(connectionInvitationService, never()).addConnection(any(InttraPrincipal.class), any(ParticipantConnection.class));
    }

    @Test
    @DisplayName("createSharedAlias - verifies alias builder parameters")
    void createSharedAlias_verifiesAliasBuilderParameters() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .newSharedAlias("NewAlias")
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        Alias newAlias = Alias.builder().id(1).build();

        when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());
        when(participantAliasMercuryService.create(any(Alias.class)))
                .thenReturn(Optional.of(newAlias));
        doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));

        // When
        connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest);

        // Then
        ArgumentCaptor<Alias> aliasCaptor = ArgumentCaptor.forClass(Alias.class);
        verify(participantAliasMercuryService, times(1)).create(aliasCaptor.capture());

        Alias capturedAlias = aliasCaptor.getValue();
        assertThat(capturedAlias.getOwnerType()).isEqualTo(OwnerEntityType.PARTICIPANT);
        assertThat(capturedAlias.getOwnerId()).isEqualTo(100);
        assertThat(capturedAlias.getRefId()).isEqualTo(200);
        assertThat(capturedAlias.getAlias()).isEqualTo("NewAlias");
        assertThat(capturedAlias.isActive()).isTrue();
        assertThat(capturedAlias.isDefaultCompany()).isFalse();
        assertThat(capturedAlias.isPrime()).isFalse();
        assertThat(capturedAlias.getLastModifiedBy()).isNull();
    }

    @Test
    @DisplayName("createSharedAlias - handles multiple existing aliases")
    void createSharedAlias_withMultipleExistingAliases_updatesAll() {
        // Given
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingAlias")
                .connectionDetails(Collections.singletonList(testConnectionDetail))
                .build();

        List<Alias> existingAliases = Arrays.asList(
                Alias.builder().id(1).build(),
                Alias.builder().id(2).build()
        );

        when(participantAliasMercuryService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(existingAliases);
        doNothing().when(participantAliasMercuryService).updateAliasAsShared(any(Alias.class));

        // When
        connectionMercuryService.createSharedAlias(testPrincipal, bulkApprovalRequest);

        // Then
        verify(participantAliasMercuryService, times(2)).updateAliasAsShared(any(Alias.class));
    }

    @Test
    @DisplayName("validateBulkApproveConnections - with NVO carrier function")
    void validateBulkApproveConnections_withNVOCarrierFunction_passes() {
        // Given
        testPrincipal.setCompanyId(2000);
        testPrincipal.setRoles(new HashSet<>(Arrays.asList("3034"))); // CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_NVO).build()
        ));

        lenient().when(networkParticipantService.getNetworkParticipant(anyString())).thenReturn(networkParticipant);
        lenient().when(networkParticipantService.getAllChildren(anyInt())).thenReturn(Collections.emptyList());

        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .connectionDetails(Collections.singletonList(CarrierConnectionDetail.builder().carrierConnectionRequest(CarrierConnectionRequest.builder().carrierInfo(CompanyInfo.builder().inttraCompanyId(2000).build()).build()).build()))
                .build();

        // When & Then
        assertDoesNotThrow(() -> connectionMercuryService.validateBulkApproveConnections(testPrincipal, bulkApprovalRequest));
    }

    @Test
    @DisplayName("deMapConnections - throws when carrier connection request is null")
    void deMapConnections_withNullCarrierConnectionRequest_throwsException() {
        // Given
        CarrierConnectionDetail detailWithoutRequest = CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .build();

        // When & Then
        assertThatThrownBy(() -> connectionMercuryService.deMapConnections(detailWithoutRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing carrier connection request details");
    }
}
