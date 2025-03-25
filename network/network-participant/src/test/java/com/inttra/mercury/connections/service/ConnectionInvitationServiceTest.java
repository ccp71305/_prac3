package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionInvitationServiceTest {
    public static final int INTTRA_COMPANY_ID = 10;
    @Mock
    private ParticipantAliasMercuryService aliasService;
    @Mock
    private ConnectionsDao connectionsDao;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @InjectMocks
    private ConnectionInvitationService connectionInvitationService;
    @Mock
    private InttraPrincipal inttraPrincipal;

    @Test
    public void shouldSaveAndConnectParticipant() {
        // given
        NetworkParticipant carrierParticipant = new NetworkParticipant();
        carrierParticipant.setName("Nike EU");
        carrierParticipant.setId(101);
        carrierParticipant.setGlobalParentId(100);
        given(networkParticipantService.getNetworkParticipantById(101))
                .willReturn(Optional.of(carrierParticipant));

        NetworkParticipant loggedInClient = new NetworkParticipant();
        loggedInClient.setName("Jas EU");
        loggedInClient.setId(2);
        loggedInClient.setGlobalParentId(1);
        given(networkParticipantService.getNetworkParticipantById(2))
                .willReturn(Optional.of(loggedInClient));

        ParticipantConnection participantConnection = new ParticipantConnection();
        participantConnection.setTargetNetworkParticipantId(1011);
        participantConnection.setModule(ModuleType.ContainerAllocationManagement);
        participantConnection.setType(ConnectionType.CARRIER);
        participantConnection.setAlias("blah");
        participantConnection.setActive(true);

        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(2);
        connectionDetails.setTargetNetworkParticipantId(101);
        connectionDetails.setType(ConnectionType.CARRIER);
        connectionDetails.setActive(true);

        Answer participantAliasCreationAnswer = new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Alias alias = (Alias) invocation.getArgument(0);
                return Optional.ofNullable(alias);
            }
        };

        given(aliasService.create(any(Alias.class))).willAnswer(participantAliasCreationAnswer);

        try {
            Optional<Connection> connection = connectionInvitationService.connect(inttraPrincipal, participantConnection);
            Assert.assertTrue(false);
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        participantConnection.setSourceNetworkParticipantId(2);

        try {
            Optional<Connection> connection = connectionInvitationService.connect(inttraPrincipal, participantConnection);
            Assert.assertTrue(false);
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        participantConnection.setTargetNetworkParticipantId(101);


        // when
        Optional<Connection> connection = connectionInvitationService.connect(inttraPrincipal, participantConnection);

        // then
        ArgumentCaptor<ConnectionDetails> detailsCaptor = ArgumentCaptor.forClass(ConnectionDetails.class);
        verify(connectionsDao).insert(detailsCaptor.capture());
        ConnectionDetails savedDetails = detailsCaptor.getValue();

        verify(aliasService, times(1)).create(any(Alias.class));

        assertThat(savedDetails.getSourceNetworkParticipantId()).isEqualTo(loggedInClient.getId());
        int globalParentId = NetworkParticipantService.getGlobalParentId(loggedInClient);
        assertThat(savedDetails.getGlobalNetworkParticipantId()).isEqualTo(globalParentId);
        assertThat(savedDetails.getTargetNetworkParticipantId()).isEqualTo(carrierParticipant.getId());
        assertThat(savedDetails.getType()).isEqualByComparingTo(ConnectionType.CARRIER);
        assertThat(savedDetails.isActive()).isTrue();

        assertThat(connection).isPresent();
        assertThat(connection.get().getManagingParticipant().getId()).isEqualTo(loggedInClient.getId());
        assertThat(connection.get().getParticipant().getId()).isEqualTo(carrierParticipant.getId());
        assertThat(connection.get().getAlias().equals(participantConnection.getAlias()));

        //Connection Already Exists scenario

        //Given
        given(connectionsDao.searchConnectionDetails(new ConnectionsSearchCriteria(ConnectionType.CARRIER,
                ModuleType.ContainerAllocationManagement, null, 2,null, false)))
                .willReturn(Arrays.asList(connectionDetails));
        try {
            //When
            connectionInvitationService.connect(inttraPrincipal, participantConnection);
            Assert.assertTrue(false);
            //Then
        } catch (InputValidationException ive) {
            Assert.assertTrue(true);
        }

    }

    @Test
    public void shouldDeleteConnection() {
        // given
        NetworkParticipant carrierParticipant = new NetworkParticipant();
        carrierParticipant.setName("Nike EU");
        carrierParticipant.setId(100001);
        carrierParticipant.setInttraCompanyId(1010);
        carrierParticipant.setGlobalParentId(100);
//        given(networkParticipantService.getNetworkParticipantById(10001))
//                .willReturn(Optional.of(carrierParticipant));
        given(networkParticipantService.findNetworkParticipant(1010))
                .willReturn(Optional.of(carrierParticipant));


        NetworkParticipant loggedInClient = new NetworkParticipant();
        loggedInClient.setName("Jas EU");
        loggedInClient.setId(100002);
        loggedInClient.setInttraCompanyId(20);
        loggedInClient.setGlobalParentId(1);
//        given(networkParticipantService.getNetworkParticipantById(100002))
//                .willReturn(Optional.of(loggedInClient));
        given(networkParticipantService.findNetworkParticipant(20))
                .willReturn(Optional.of(loggedInClient));
        
        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(100002);
        connectionDetails.setTargetNetworkParticipantId(100001);
        connectionDetails.setType(ConnectionType.CARRIER);
        connectionDetails.setModule(ModuleType.Booking.getCode());
        connectionDetails.setActive(true);

        ConnectionDetails connectionDetails2 = new ConnectionDetails();
        connectionDetails2.setSourceNetworkParticipantId(100002);
        connectionDetails2.setTargetNetworkParticipantId(100001);
        connectionDetails2.setType(ConnectionType.CARRIER);
        connectionDetails2.setModule(ModuleType.Booking.getCode());
        connectionDetails2.setActive(true);

        //Given
        given(connectionsDao.searchConnectionDetails(new ConnectionsSearchCriteria(ConnectionType.CARRIER,
                ModuleType.Booking, null, 100002,null, false)))
                .willReturn(Arrays.asList(connectionDetails, connectionDetails2));
        
        ParticipantConnection participantConnection = new ParticipantConnection();
        participantConnection.setSourceINTTRACompanyId(50);
        participantConnection.setTargetINTTRACompanyId(1010);
        participantConnection.setModule(ModuleType.Booking);
        participantConnection.setType(ConnectionType.CARRIER);
        participantConnection.setActive(true);
        
        try {
            connectionInvitationService.delete(participantConnection);
            Assert.fail();
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        participantConnection.setSourceNetworkParticipantId(50);

        try {
            connectionInvitationService.delete(participantConnection);
            Assert.fail();
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        //given
        participantConnection.setSourceNetworkParticipantId(null);
        participantConnection.setSourceINTTRACompanyId(20);
        
        // when
        connectionInvitationService.delete(participantConnection);

        // then

        ArgumentCaptor<ConnectionDetails> detailsCaptor = ArgumentCaptor.forClass(ConnectionDetails.class);

        verify(connectionsDao, times(2)).delete(detailsCaptor.capture());
        ConnectionDetails savedDetails = detailsCaptor.getValue();

        assertThat(savedDetails.getSourceNetworkParticipantId()).isEqualTo(loggedInClient.getId());
        int globalParentId = NetworkParticipantService.getGlobalParentId(loggedInClient);
        assertThat(savedDetails.getGlobalNetworkParticipantId()).isEqualTo(globalParentId);
        assertThat(savedDetails.getTargetNetworkParticipantId()).isEqualTo(carrierParticipant.getId());
        assertThat(savedDetails.getType()).isEqualByComparingTo(ConnectionType.CARRIER);
        assertThat(savedDetails.isActive()).isTrue();

        //given
        participantConnection.setSourceNetworkParticipantId(100002);
        reset(connectionsDao);
        given(connectionsDao.searchConnectionDetails(new ConnectionsSearchCriteria(ConnectionType.CARRIER,
                ModuleType.Booking, null, 100002,null, false)))
                .willReturn(Arrays.asList(connectionDetails, connectionDetails2));


        // when
        connectionInvitationService.delete(participantConnection);

        // then
        detailsCaptor = ArgumentCaptor.forClass(ConnectionDetails.class);
        verify(connectionsDao, times(2)).delete(detailsCaptor.capture());
        savedDetails = detailsCaptor.getValue();

        assertThat(savedDetails.getSourceNetworkParticipantId()).isEqualTo(loggedInClient.getId());
        globalParentId = NetworkParticipantService.getGlobalParentId(loggedInClient);
        assertThat(savedDetails.getGlobalNetworkParticipantId()).isEqualTo(globalParentId);
        assertThat(savedDetails.getTargetNetworkParticipantId()).isEqualTo(carrierParticipant.getId());
        assertThat(savedDetails.getType()).isEqualByComparingTo(ConnectionType.CARRIER);
        assertThat(savedDetails.isActive()).isTrue();
    }

}
