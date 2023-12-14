package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.User;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class ConnectionsResourceEndpointTest {

    private ConnectionsResource connectionsResource = new ConnectionsResource(null, null, null, null, null);

    @Test
    public void shouldNotAllowNullConnectionType() throws Exception {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(10000).build());
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> connectionsResource.searchConnections(securityContext, null, null, null, false, false));
    }
}
