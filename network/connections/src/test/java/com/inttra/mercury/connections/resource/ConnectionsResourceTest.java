package com.inttra.mercury.connections.resource;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.security.Principal;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.aliases.model.OwnerEntityType.*;
import static com.inttra.mercury.connections.model.ConnectionType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionsResourceTest {

    @Mock
    private ConnectionsDao connectionsDao;
    @Mock
    private NetworkParticipantDao networkParticipantDao;
    @Mock
    private AliasesDao aliasesDao;

    @InjectMocks
    private ConnectionsResource resource;

    @Test
    public void shouldReturnConnectionsByType() {
        // given
        final int managingId = 2;
        final int globalParentId = 1;
        final int clientId = 10;


        final NetworkParticipant networkParticipant = createParticipant(managingId, globalParentId, "managing name");
        final NetworkParticipant clientParticipant = createParticipant(clientId, null, "client name");
        given(networkParticipantDao.getNetworkParticipant(any()))
                .willReturn(ImmutableList.of(networkParticipant));

        final Connection connection = new Connection();
        connection.setManagingParticipant(networkParticipant);
        connection.setParticipant(clientParticipant);
        given(connectionsDao.searchConnections(globalParentId, CUSTOMER, null))
                .willReturn((ImmutableList.of(connection)));

        final Alias alias = new Alias();
        alias.setAlias("Favourite customer");
        given(aliasesDao.getPrimaryAlias(PARTICIPANT, managingId, ReferencedEntityType.PARTICIPANT, clientId))
                .willReturn(alias);
        // when
        final List<Connection> connections = resource.searchConnections(securityContext, CUSTOMER, null);

        // then
        assertThat(connections).isNotNull().hasSize(1);
        final Connection result = connections.get(0);
        assertThat(result.getManagingParticipant()).isEqualTo(networkParticipant);
        assertThat(result.getAlias()).isEqualTo(alias.getAlias());
        assertThat(result.getParticipant()).isEqualTo(clientParticipant);
        verify(networkParticipantDao).getNetworkParticipant(any());
        verify(connectionsDao).searchConnections(eq(globalParentId), eq(CUSTOMER), eq(null));
        verify(aliasesDao).getPrimaryAlias(eq(PARTICIPANT), eq(managingId),
                                           eq(ReferencedEntityType.PARTICIPANT), eq(clientId));
    }

    @Test
    public void shouldThrowBadRequestException_forUnsupportedConnectionType() {
        // given

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, null, null))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("Connection type not supported");
    }

    @Test
    public void shouldThrowNotFoundException_whenNoSuchClient() {
        // given
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(Collections.emptyList());

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, CUSTOMER, null))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client");
    }

    private NetworkParticipant createParticipant(final Integer id, final Integer globalId, final String name) {
        final NetworkParticipant clientParticipant = new NetworkParticipant();
        clientParticipant.setId(id);
        clientParticipant.setGlobalParentId(globalId);
        clientParticipant.setName(name);
        return clientParticipant;
    }

    private static final SecurityContext securityContext = new SecurityContext() {
        @Override
        public Principal getUserPrincipal() {
            return User.builder().companyId(1).build();
        }

        @Override
        public boolean isUserInRole(String role) {
            return false;
        }

        @Override
        public boolean isSecure() {
            return false;
        }

        @Override
        public String getAuthenticationScheme() {
            return null;
        }
    };
}