package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.*;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionInvitationServiceTest {
    public static final int INTTRA_COMPANY_ID = 10;
    @Mock
    private ParticipantAliasService aliasService;
    @Mock
    private ConnectionsDao connectionsDao;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Captor
    private ArgumentCaptor<ConnectionDetails> detailsCaptor;

    @InjectMocks
    private ConnectionInvitationService connectionInvitationService;

    @Test
    public void shouldSaveAndConnectParticipant() throws ClientNotFoundException, ParticipantNotFoundException {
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

        try {
            Optional<Connection> connection = connectionInvitationService.connect(participantConnection);
            Assert.assertTrue(false);
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        participantConnection.setSourceNetworkParticipantId(2);

        try {
            Optional<Connection> connection = connectionInvitationService.connect(participantConnection);
            Assert.assertTrue(false);
        } catch (ParticipantNotFoundException e) {
            Assert.assertTrue(true);
        }

        participantConnection.setTargetNetworkParticipantId(101);


        // when
        Optional<Connection> connection = connectionInvitationService.connect(participantConnection);

        // then
        verify(connectionsDao).insert(detailsCaptor.capture());
        ConnectionDetails savedDetails = detailsCaptor.getValue();

        assertThat(savedDetails.getSourceNetworkParticipantId()).isEqualTo(loggedInClient.getId());
        int globalParentId = NetworkParticipantService.getGlobalParentId(loggedInClient);
        assertThat(savedDetails.getGlobalNetworkParticipantId()).isEqualTo(globalParentId);
        assertThat(savedDetails.getTargetNetworkParticipantId()).isEqualTo(carrierParticipant.getId());
        assertThat(savedDetails.getType()).isEqualByComparingTo(ConnectionType.CARRIER);
        assertThat(savedDetails.isActive()).isTrue();

        assertThat(connection).isPresent();
        assertThat(connection.get().getManagingParticipant().getId()).isEqualTo(loggedInClient.getId());
        assertThat(connection.get().getParticipant().getId()).isEqualTo(carrierParticipant.getId());

        //Connection Already Exists scenario

        //Given
        given(connectionsDao.searchConnectionDetails(new ConnectionsSearchCriteria(ConnectionType.CARRIER,
                ModuleType.ContainerAllocationManagement, null, 2,null, false)))
                .willReturn(Arrays.asList(connectionDetails));
        try {
            //When
            connectionInvitationService.connect(participantConnection);
            Assert.assertTrue(false);
            //Then
        } catch (InputValidationException ive) {
            Assert.assertTrue(true);
        }

    }
}