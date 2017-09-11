package com.inttra.mercury.cam.contract.service.external;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Optional;

import static com.inttra.mercury.cam.contract.service.external.AuthClient.GET_TOKEN_PATH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class AuthClientTest {

    private static final String AUTH_PATH = "/some/uri";

    @Mock
    private Client client;

    @Mock
    private ServiceLocator serviceLocator;

    private AuthClient authClient;


    @Before
    public void setUp() throws Exception {
        final ServiceDefinition service = new ServiceDefinition("auth", AUTH_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        authClient = new AuthClient(client, serviceLocator);
    }

    @Test
    public void getToken_shouldReturnNewToken_forNullOrInvalidOne() {
        // given
        final Token validToken = createValidToken();

        final WebTarget webTarget = mock(WebTarget.class);
        final Invocation.Builder invocation = mock(Invocation.Builder.class);
        given(client.target(anyString())).willReturn(webTarget);
        given(webTarget.request()).willReturn(invocation);
        given(invocation.header(any(), any())).will(InvocationOnMock::getMock);
        given(invocation.get(eq(Token.class))).willReturn(validToken);

        // when
        final Token resultToken = authClient.getToken();

        // then
        assertThat(resultToken).isNotNull().isEqualTo(validToken);
        verify(client).target(AUTH_PATH + GET_TOKEN_PATH);
    }

    @Test
    public void getToken_shouldReturnTokenIfStillValid() {
        // given
        this.getToken_shouldReturnNewToken_forNullOrInvalidOne();
        
        // when
        final Token resultToken = authClient.getToken();

        // then
        assertThat(resultToken).isNotNull();
        verifyZeroInteractions(client);
    }

    private Token createValidToken() {
        final Token token = new Token();
        token.setTokenTtl(10000);
        token.setTokenExpiryType(Token.FIXED_TIMEOUT);
        token.setTokenGeneratedUtc(Date.from(ZonedDateTime.now().toInstant()));
        return token;
    }

}