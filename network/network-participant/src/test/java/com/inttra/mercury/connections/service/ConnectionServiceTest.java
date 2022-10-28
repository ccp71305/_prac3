package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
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

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;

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

}