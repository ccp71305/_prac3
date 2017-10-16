package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionInvitationServiceTest {
    public static final int INTTRA_COMPANY_ID = 10;
    @Mock
    private ParticipantAliasService participantAliasService;
    @Mock
    private ConnectionsDao connectionsDao;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Captor
    private ArgumentCaptor<ConnectionDetails> detailsCaptor;

    @InjectMocks
    private ConnectionInvitationService connectionInvitationService;

    @Test
    public void shouldSaveAndConnectInvitedParticipant() throws ClientNotFoundException {
        // given
        NetworkParticipant invitedParticipant = new NetworkParticipant();
        invitedParticipant.setName("Nike EU");
        invitedParticipant.setId(101);
        invitedParticipant.setGlobalParentId(100);
        given(networkParticipantService.addNetworkParticipant(any()))
                .willReturn(invitedParticipant);

        NetworkParticipant loggedInClient = new NetworkParticipant();
        loggedInClient.setName("Jas EU");
        loggedInClient.setId(2);
        loggedInClient.setGlobalParentId(1);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(loggedInClient));

        NetworkParticipant managingParticipant = new NetworkParticipant();
        managingParticipant.setId(1);
        managingParticipant.setName("Jas Global");
        given(networkParticipantService.getNetworkParticipantById(1))
                .willReturn(managingParticipant);

        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setName("Nike EU");
        Address address = new Address();
        address.setStreet1("Colosseum 1");
        address.setStreet2("1213 NL");
        address.setCity("Hilversum");
        address.setCountry("The Netherlands");
        invitation.setAddress(address);
        invitation.setGlobalParticipantId(100);
        invitation.setManagingParticipantId(1);
        invitation.setAlias("Nike European Headquarters");

        // when
        Optional<Connection> connection = connectionInvitationService.invite(INTTRA_COMPANY_ID, invitation, "token");

        // then
        verify(connectionsDao).insert(detailsCaptor.capture());
        ConnectionDetails savedDetails = detailsCaptor.getValue();

        assertThat(savedDetails.getSourceNetworkParticipantId()).isEqualTo(invitation.getManagingParticipantId());
        int globalParentId = NetworkParticipantService.getGlobalParentId(loggedInClient);
        assertThat(savedDetails.getGlobalNetworkParticipantId()).isEqualTo(globalParentId);
        assertThat(savedDetails.getTargetNetworkParticipantId()).isEqualTo(invitedParticipant.getId());
        assertThat(savedDetails.getType()).isEqualByComparingTo(ConnectionType.CUSTOMER);
        assertThat(savedDetails.isActive()).isTrue();

        assertThat(connection).isPresent();
        assertThat(connection.get().getManagingParticipant().getId()).isEqualTo(managingParticipant.getId());
        assertThat(connection.get().getParticipant().getId()).isEqualTo(invitedParticipant.getId());
    }
}
