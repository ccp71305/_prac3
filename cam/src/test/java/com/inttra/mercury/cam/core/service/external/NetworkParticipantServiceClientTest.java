package com.inttra.mercury.cam.core.service.external;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MediaType;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantServiceClientTest {

    private static final String NP_PATH = "/some/path";
    private static final Integer INTTRA_COMPANY_ID = 12345;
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

    private NetworkParticipantServiceClient npClient;

    @Before
    public void setUp() throws Exception {
        final ServiceDefinition service = new ServiceDefinition("network-participant", NP_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        npClient = new NetworkParticipantServiceClient(client, serviceLocator, authClient);

        given(authClient.getToken()).willReturn(createToken());
    }

    private Token createToken() {
        final Token token = new Token();
        token.setClientId(CLIENT_ID);
        token.setTokenType(TOKEN_TYPE);
        return token;
    }

    @Test
    public void getNetworkParticipantByInttraCompanyId_shouldReturnNonEmptyOptional_withFirstParticipant() {
        // given
        initJerseyMocks();
        final NetworkParticipant np1 = createNetworkParticipant(1);
        final NetworkParticipant np2 = createNetworkParticipant(2);
        given(invocation.get(any(GenericType.class))).willReturn(ImmutableList.of(np1, np2));

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt.isPresent()).isTrue();
        assertThat(npOpt.get()).isEqualTo(np1);
    }

    @Test
    public void getNetworkParticipantByInttraCompanyId_shouldReturnEmptyOptional() {
        // given
        initJerseyMocks();
        given(invocation.get(any(GenericType.class))).willThrow(NotFoundException.class);

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt.isPresent()).isFalse();
    }

    @Test
    public void getNetworkParticipantById_shouldReturnNonEmptyOptional_ifFound() {
        // given
        initJerseyMocks();
        final NetworkParticipant np = createNetworkParticipant(1);
        given(invocation.get(NetworkParticipant.class)).willReturn(np);

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantById(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt.isPresent()).isTrue();
        assertThat(npOpt.get()).isEqualTo(np);
    }

    @Test
    public void getNetworkParticipantById_shouldReturnEmptyOptional_ifNotFound() {
        // given
        initJerseyMocks();
        given(invocation.get(NetworkParticipant.class)).willReturn(null);

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantById(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt.isPresent()).isFalse();
    }

    @Test
    public void getNetworkParticipantById_shouldReturnEmptyOptional_ifErrorOccurred() {
        // given
        initJerseyMocks();
        given(invocation.get(NetworkParticipant.class)).willThrow(NotFoundException.class);

        // when
        final Optional<NetworkParticipant> npOpt = npClient.getNetworkParticipantById(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt.isPresent()).isFalse();
    }

    private NetworkParticipant createNetworkParticipant(final int id) {
        return new NetworkParticipant(id, "NP" + id, id, null, 0, Collections.emptyList());
    }

    private void initJerseyMocks() {
        final WebTarget webTarget = mock(WebTarget.class);
        given(client.target(anyString())).willReturn(webTarget);
        given(webTarget.queryParam(anyString(), any())).will(InvocationOnMock::getMock);
        given(webTarget.resolveTemplate(anyString(), any())).will(InvocationOnMock::getMock);
        given(webTarget.request(ArgumentMatchers.<MediaType>any())).willReturn(invocation);
        given(invocation.header(any(), any())).will(InvocationOnMock::getMock);
    }
}