package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MediaType;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantByScacServiceClientTest {

    private static final String NP_PATH = "/some/path";
    private static final String SCAC = "SCAC";
    private static final String CLIENT_ID = "clientId";
    private static final String TOKEN_TYPE = "Bearer";

    @Mock
    private Client client;

    @Mock
    private ServiceLocator serviceLocator;

    @Mock
    private AuthClient authClient;

    @Mock
    private Invocation.Builder invocation;

    private NetworkParticipantByScacClient npClient;

    @Before
    public void setUp() throws Exception {
        final ServiceDefinition service = new ServiceDefinition("network-participant", NP_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        npClient = new NetworkParticipantByScacServiceClient(client, serviceLocator, authClient);

        given(authClient.getToken()).willReturn(createToken());
    }

    private Token createToken() {
        final Token token = new Token();
        token.setClientId(CLIENT_ID);
        token.setTokenType(TOKEN_TYPE);
        return token;
    }

    @Test
    @SneakyThrows
    public void getNetworkParticipantByScac_shouldReturnValue_withFirstParticipant() {
        // given
        initJerseyMocks();
        final NetworkParticipant np1 = createNetworkParticipant("SCAC");
        final NetworkParticipant np2 = createNetworkParticipant("CACS");
        given(invocation.get(any(GenericType.class))).willReturn(ImmutableList.of(np1, np2));

        // when
        final NetworkParticipant participant = npClient.getNetworkParticipantByScac(SCAC);

        // then
        assertThat(participant).isEqualTo(np1);
    }

    @Test
    public void getNetworkParticipantByScac_shouldThrowException() {
        // given
        initJerseyMocks();
        given(invocation.get(any(GenericType.class))).willReturn(Collections.emptyList());

        // when/then
        assertThatThrownBy(() -> npClient.getNetworkParticipantByScac(SCAC))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
    }

    private NetworkParticipant createNetworkParticipant(String scac) {
        return NetworkParticipant.builder()
                .scacCode(scac)
                .name("NP" + scac)
                .alias("NP" + scac)
                .build();
    }

    private void initJerseyMocks() {
        final WebTarget webTarget = mock(WebTarget.class);
        given(client.target(anyString())).willReturn(webTarget);
        given(webTarget.queryParam(anyString(), any())).will(InvocationOnMock::getMock);
        given(webTarget.request(ArgumentMatchers.<MediaType>any())).willReturn(invocation);
        given(invocation.header(any(), any())).will(InvocationOnMock::getMock);
    }
}