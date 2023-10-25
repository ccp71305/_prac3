package com.inttra.mercury.connections.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeMapRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionServiceTest {

    @Mock
    private ConnectionMercuryService connectionMercuryService;
    @Mock
    private ConnectionInttraService connectionInttraService;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Mock
    private CarrierConnectionService carrierConnectionService;
    @Mock
    private SecurityContext securityContext;

    private ConnectionService connectionService;

    @Before
    public void setUp() throws Exception {
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin")
                .legacyUserId(1234)
                .networkParticipantId(119).build());
        connectionService = new ConnectionService(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
        when(carrierConnectionService.getStatusReasonList(eq(ConnectionRequestStatusType.DECLINED)))
                .thenReturn(ResourceHelper.getJsonResource("connections/carrierconnections/status_reasons_declined.json", new TypeReference<List<StatusReason>>() {}));
        when(carrierConnectionService.getStatusReasonList(eq(ConnectionRequestStatusType.DE_MAPPED)))
                .thenReturn(ResourceHelper.getJsonResource("connections/carrierconnections/status_reasons_demapped.json", new TypeReference<List<StatusReason>>() {}));
        when(carrierConnectionService.getStatusReasonList(eq(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO)))
                .thenReturn(ResourceHelper.getJsonResource("connections/carrierconnections/status_reasons_pendingaddinfo.json", new TypeReference<List<StatusReason>>() {}));
    }

    @Test
    public void approveConnectionsInBulk() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingAlias")
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.APPROVED, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        connectionService.approveConnectionsInBulk(inttraPrincipal, bulkApprovalRequest);
        verify(connectionMercuryService, times(1)).validateBulkApproveConnections(eq(inttraPrincipal), any(BulkApprovalRequest.class));
        verify(connectionInttraService, times(1)).validateBulkApprovalConnections(any(BulkApprovalRequest.class));
        verify(connectionMercuryService, times(1)).bulkApproveConnections(eq(inttraPrincipal), any(BulkApprovalRequest.class));
        verify(connectionInttraService, times(1)).bulkApproveConnections(eq(inttraPrincipal), any(BulkApprovalRequest.class));
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(connectionInttraService, times(1)).createOrUpdateBusinessPartnership(eq(inttraPrincipal), eq(carrierConnectionRequest));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test(expected = ForbiddenException.class)
    public void testApproveConnectionsInBulkWithUser_NoLegacyAccount() {
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin").networkParticipantId(119).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        connectionService.approveConnectionsInBulk(inttraPrincipal, BulkApprovalRequest.builder().build());
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateStatusAllowedForApproval() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingAlias")
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();
        connectionService.approveConnectionsInBulk(inttraPrincipal, bulkApprovalRequest);
    }

    @Test
    public void declineConnectionsInBulk() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        BulkDeclineRequest bulkDeclineRequest = BulkDeclineRequest.builder()
                .declineReasonIds(Arrays.asList(1, 2, 3))
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.DECLINED, inputParam.getStatus().getType());
                Assert.assertEquals(Arrays.asList(1, 2, 3), inputParam.getReasonIds());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        connectionService.declineConnectionsInBulk(inttraPrincipal, bulkDeclineRequest);
        verify(connectionMercuryService, times(1)).validateBulkDeclineConnections(eq(inttraPrincipal), any(BulkDeclineRequest.class));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verify(carrierConnectionService, times(1)).getStatusReasonList(eq(ConnectionRequestStatusType.DECLINED));
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBulkDeclineRequestWithNoReasonId() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        BulkDeclineRequest bulkDeclineRequest = BulkDeclineRequest.builder()
                .declineReasonIds(Collections.emptyList())
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();
        connectionService.declineConnectionsInBulk(inttraPrincipal, bulkDeclineRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBulkDeclineRequestWithInvalidReasonId() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        BulkDeclineRequest bulkDeclineRequest = BulkDeclineRequest.builder()
                .declineReasonIds(Arrays.asList(100))
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();
        connectionService.declineConnectionsInBulk(inttraPrincipal, bulkDeclineRequest);
    }

    @Test
    public void manageConnections_Approve() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        when(carrierConnectionService.getStatusReasonList(eq(ConnectionRequestStatusType.APPROVED))).thenReturn(Collections.emptyList());
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.APPROVED)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.APPROVED, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
        verify(carrierConnectionService, times(1)).getStatusReasonList(ConnectionRequestStatusType.APPROVED);
        verify(connectionMercuryService, times(1)).validateManageConnections(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verify(connectionInttraService, times(1)).validateApproveConnection(any(CarrierConnectionDetail.class));
        verify(connectionMercuryService, times(1)).approveConnection(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verify(connectionInttraService, times(1)).approveConnection(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(connectionInttraService, times(1)).createOrUpdateBusinessPartnership(eq(inttraPrincipal), eq(carrierConnectionRequest));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test
    public void manageConnections_RequestForAdditionalInfo() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .statusReasonIds(Arrays.asList(9, 10))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));

        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
        verify(carrierConnectionService, times(1)).getStatusReasonList(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO);
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verify(connectionMercuryService, times(1)).validateManageConnections(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test
    public void manageConnections_Decline() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.DECLINED)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .statusReasonIds(Arrays.asList(2, 3, 4))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.DECLINED, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));

        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
        verify(carrierConnectionService, times(1)).getStatusReasonList(ConnectionRequestStatusType.DECLINED);
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verify(connectionMercuryService, times(1)).validateManageConnections(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }


    @Test(expected = IllegalArgumentException.class)
    public void manageConnections_RequiresReasonId() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .build();
        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void manageConnections_InvalidStatusReasonId() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .statusReasonIds(Arrays.asList(100))
                .build();
        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
    }

    @Test
    public void manageConnections_Demap() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.APPROVED);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(123)
                .status(ConnectionRequestStatusType.DE_MAPPED)
                .serviceModules(Arrays.asList(ModuleType.Booking, ModuleType.ContainerEvent))
                .statusReasonIds(Arrays.asList(20, 21))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.DE_MAPPED, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        connectionService.manageConnections(inttraPrincipal, manageConnectionRequest);
        verify(carrierConnectionService, times(1)).getStatusReasonList(ConnectionRequestStatusType.DE_MAPPED);
        verify(connectionMercuryService, times(1)).deMapConnections(any(CarrierConnectionDetail.class));
        verify(connectionInttraService, times(1)).deMapConnection(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test
    public void bulkdemap() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.APPROVED);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        BulkDeMapRequest bulkDeMapRequest = BulkDeMapRequest.builder()
                .demapReasonIds(Arrays.asList(20, 21))
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                CarrierConnectionRequest inputParam = invocation.getArgument(1);
                Assert.assertNotNull(inputParam);
                Assert.assertEquals(ConnectionRequestStatusType.DE_MAPPED, inputParam.getStatus().getType());
                return null;
            }
        }).when(carrierConnectionService).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        connectionService.deMapConnectionsInBulk(inttraPrincipal, bulkDeMapRequest);
        verify(carrierConnectionService, times(1)).getStatusReasonList(ConnectionRequestStatusType.DE_MAPPED);
        verify(connectionMercuryService, times(1)).deMapConnections(any(CarrierConnectionDetail.class));
        verify(connectionInttraService, times(1)).deMapConnection(eq(inttraPrincipal), any(CarrierConnectionDetail.class));
        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(123));
        verify(carrierConnectionService, times(1)).updateCarrierConnectionStatus(eq(inttraPrincipal), any(CarrierConnectionRequest.class));
        verifyNoMoreInteractions(connectionMercuryService, connectionInttraService, networkParticipantService, carrierConnectionService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bulkdemapValidationDelineNotAllowedForStatus() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(carrierConnectionRequest);
        BulkDeMapRequest bulkDeMapRequest = BulkDeMapRequest.builder()
                .demapReasonIds(Arrays.asList(20, 21))
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();
        connectionService.deMapConnectionsInBulk(inttraPrincipal, bulkDeMapRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void bulkdemapValidationInvalidDemapReasons() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        CarrierConnectionRequest carrierConnectionRequest = getSampleCarrierConnectionRequest();
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.APPROVED);
        BulkDeMapRequest bulkDeMapRequest = BulkDeMapRequest.builder()
                .demapReasonIds(Arrays.asList(1,2,3))
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .build()))
                .build();
        connectionService.deMapConnectionsInBulk(inttraPrincipal, bulkDeMapRequest);
    }

    private CarrierConnectionRequest getSampleCarrierConnectionRequest() {
        return ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
    }
}
