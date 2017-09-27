package com.inttra.mercury.connections.resource;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.model.ConnectionType;
import static com.inttra.mercury.connections.model.ConnectionType.CUSTOMER;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.service.ConnectionInvitationService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.connections.service.InvitationValidationService;
import java.security.Principal;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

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
    public void shouldThrowNotFoundException_whenNoSuchClient() throws Exception {
        // given
        given(connectionSearchService.search(any(ConnectionType.class), any(), any(), anyBoolean(),
                any()))
                .willThrow(new ClientNotFoundException())
                .willThrow(new ClientNotFoundException(12345));

        // when/then
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER,
                null, false))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client");
        assertThatThrownBy(() -> resource.searchConnections(securityContext, AUTH_TOKEN, CUSTOMER,
                null, false))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("Cannot find specific client: 12345");
    }

    @Test
    public void shouldThrowValidationException() {
        given(invitationValidationService.validate(anyInt(), any(), any())).willReturn(ImmutableSet.
                of("Field invalid"));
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
