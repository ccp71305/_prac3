package com.inttra.mercury.connections.resource;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.connections.service.InvitationValidationService;
import com.inttra.mercury.connections.validation.InputValidationException;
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
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionsResourceTest {

    private static final int COMPANY_ID = 1;
    private static final String AUTH_TOKEN = "Bearer user";

    @Mock
    private ConnectionSearchService connectionSearchService;
    @Mock
    private ConnectionInvitationService connectionInvitationService;
    @Mock
    private InvitationValidationService invitationValidationService;


    @InjectMocks
    private ConnectionsResource resource;

    @Test
    public void shouldThrowBadRequestException_forUnsupportedConnectionType() {
        // given

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, null, null, false))
                .isExactlyInstanceOf(BadRequestException.class)
                .hasMessage("Connection type not supported");
    }

    @Test
    public void shouldThrowNotFoundException_whenNoSuchClient() throws Exception {
        // given
        given(connectionSearchService.search(any(ConnectionType.class), any(), any(), anyBoolean(), any()))
                .willThrow(new ClientNotFoundException())
                .willThrow(new ClientNotFoundException(12345));

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER, null, false))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client");
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER, null, false))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client: 12345");
    }

    @Test
    public void shouldThrowValidationException() {
        given(invitationValidationService.validate(anyInt(), any(), any())).willReturn(ImmutableSet.of("Field invalid"));
        // when/then
        ParticipantInvitation invitation = new ParticipantInvitation();

        assertThatThrownBy(() -> resource.inviteCustomer(securityContext, AUTH_TOKEN, invitation))
                .isExactlyInstanceOf(InputValidationException.class)
                .hasMessage("[Field invalid]");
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