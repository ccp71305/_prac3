package com.inttra.mercury.connections.resource;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Ignore;
import org.junit.Test;

import javax.ws.rs.core.SecurityContext;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ConnectionsResourceTest {
    private final ConnectionsDao connectionsDao = mock(ConnectionsDao.class);
    private final NetworkParticipantDao networkParticipantDao = mock(NetworkParticipantDao.class);
    private final AliasesDao aliasesDao = mock(AliasesDao.class);
    private final ConnectionsResource resource = new ConnectionsResource(connectionsDao, networkParticipantDao, aliasesDao);

    @Ignore
    @Test
    public void shouldReturnConnectionsByType() {
        Alias alias = new Alias();
        alias.setAlias("Favourite customer");
        given(aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2))
                .willReturn(alias);

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(2);
        networkParticipant.setGlobalParentId(1);
        given(networkParticipantDao.getNetworkParticipant(any()))
                .willReturn(Arrays.asList(networkParticipant));

        Connection connection = new Connection();
        connection.setManagingParticipant(networkParticipant);
        given(connectionsDao.searchConnections(1, ConnectionType.CUSTOMER, null))
                .willReturn(Arrays.asList(connection));

        // when
        List<Connection> connections = resource.searchConnections(securityContext, ConnectionType.CUSTOMER, null);

        // then
        assertThat(connections).isNotNull().isNotEmpty();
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