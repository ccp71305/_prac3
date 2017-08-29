package com.inttra.mercury.connections.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.security.Principal;

import static com.inttra.mercury.connections.model.ConnectionType.CUSTOMER;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionsResourceTest {

    private static final int COMPANY_ID = 1;
    private static final String AUTH_TOKEN = "Bearer user";

    @Mock
    private ConnectionSearchService connectionSearchService;

    @InjectMocks
    private ConnectionsResource resource;


    @Test
    public void shouldThrowBadRequestException_forUnsupportedConnectionType() {
        // given

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, null, null))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("Connection type not supported");
    }

    @Test
    public void shouldThrowNotFoundException_whenNoSuchClient() throws Exception {
        // given
        given(connectionSearchService.search(any(ConnectionType.class), any(), any(), any()))
                .willThrow(new ClientNotFoundException())
                .willThrow(new ClientNotFoundException(12345));

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER, null))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client");
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER, null))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client: 12345");
    }

    private static final SecurityContext securityContext = new SecurityContext() {
        @Override
        public Principal getUserPrincipal() {
            return User.builder().companyId(COMPANY_ID).build();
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