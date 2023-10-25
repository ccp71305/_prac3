package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionMercuryServiceTest {

    @Mock
    private ConnectionInvitationService connectionInvitationService;
    @Mock
    private ConnectionSearchService connectionSearchService;
    @Mock
    private ParticipantAliasMercuryService participantAliasMercuryService;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Mock
    private SecurityContext securityContext;

    private ConnectionMercuryService connectionMercuryService;
    @Before
    public void setUp() {
        connectionMercuryService = new ConnectionMercuryService(connectionInvitationService, connectionSearchService, participantAliasMercuryService, networkParticipantService);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin").build());
    }

    @Test
    public void createSharedAliasWhenFound() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        when(participantAliasMercuryService.findIfAliasExists(eq(128), eq(200), eq("ExistingAlias"))).thenReturn(Collections.singletonList(Alias.builder()
                .id(101).ownerId(128).refId(200).alias("ExistingAlias").active(true)
                .build()));
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .existingSharedAlias("ExistingAlias")
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .carrierConnectionRequest(carrierConnectionRequest)
                        .build()))
                .build();

        connectionMercuryService.createSharedAlias(inttraPrincipal, bulkApprovalRequest);
        verify(participantAliasMercuryService, times(1)).findIfAliasExists(eq(128), eq(200), eq("ExistingAlias"));
        verify(participantAliasMercuryService, times(1)).updateAliasAsShared(any(Alias.class));
        verifyNoMoreInteractions(participantAliasMercuryService);
    }

    @Test
    public void createSharedAliasWhenNotPresent() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        when(participantAliasMercuryService.findIfAliasExists(eq(128), eq(200), eq("NewSharedAlias"))).thenReturn(Collections.emptyList());
        when(participantAliasMercuryService.create(any(Alias.class))).thenReturn(Optional.of(Alias.builder().build()));
        BulkApprovalRequest bulkApprovalRequest = BulkApprovalRequest.builder()
                .newSharedAlias("NewSharedAlias")
                .connectionDetails(Arrays.asList(CarrierConnectionDetail.builder()
                        .carrierConnectionRequestId(123)
                        .carrierConnectionRequest(carrierConnectionRequest)
                        .build()))
                .build();

        connectionMercuryService.createSharedAlias(inttraPrincipal, bulkApprovalRequest);
        verify(participantAliasMercuryService, times(1)).findIfAliasExists(eq(128), eq(200), eq("NewSharedAlias"));
        verify(participantAliasMercuryService, times(1)).create(any(Alias.class));
        verify(participantAliasMercuryService, times(1)).updateAliasAsShared(any(Alias.class));
        verifyNoMoreInteractions(participantAliasMercuryService);
    }

    @Test
    public void testManageCarrierConnection() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        int carrierConnectionRequestId = 123;
        List<ModuleType> serviceModules = Arrays.asList(ModuleType.Booking, ModuleType.ShippingInstruction);
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.getStatus().setType(ConnectionRequestStatusType.PENDING_APPROVAL);
        carrierConnectionRequest.setModules(serviceModules);

        when(participantAliasMercuryService.findIfAliasExists(eq(128), eq(200), eq("ExistingAlias02"))).thenReturn(Collections.singletonList(Alias.builder()
                .id(101).ownerId(128).refId(200).alias("ExistingAlias02").active(true)
                .build()));
        when(connectionSearchService.foundConnection(any(ParticipantConnection.class))).thenReturn(false);
        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                ParticipantConnection participantConnection = invocation.getArgument(1);
                assertNotNull(participantConnection);
                assertEquals(128L, (long) participantConnection.getTargetNetworkParticipantId());
                assertEquals(200L, (long) participantConnection.getSourceNetworkParticipantId());
                assertEquals("CompAlias01", participantConnection.getAlias());
                return null;
            }
        }).when(connectionInvitationService).addConnection(eq(inttraPrincipal), any(ParticipantConnection.class));

        CarrierConnectionDetail manageConnectionRequest =  CarrierConnectionDetail.builder()
                .carrierConnectionRequestId(carrierConnectionRequestId)
                .companyAlias("CompAlias01")
                .existingSharedAlias("ExistingAlias02")
                .status(ConnectionRequestStatusType.APPROVED)
                .serviceModules(serviceModules)
                .carrierConnectionRequest(carrierConnectionRequest)
                .build();

        connectionMercuryService.approveConnection(inttraPrincipal, manageConnectionRequest);
        verify(participantAliasMercuryService, times(1)).findIfAliasExists(eq(128), eq(200), eq("ExistingAlias02"));
        verify(participantAliasMercuryService, times(1)).updateAliasAsShared(any(Alias.class));
        verify(connectionSearchService, times(2)).foundConnection(any(ParticipantConnection.class));
        verify(connectionInvitationService, times(2)).addConnection(eq(inttraPrincipal), any(ParticipantConnection.class));

        verifyNoMoreInteractions(participantAliasMercuryService, connectionInvitationService, connectionSearchService, networkParticipantService);
    }
}