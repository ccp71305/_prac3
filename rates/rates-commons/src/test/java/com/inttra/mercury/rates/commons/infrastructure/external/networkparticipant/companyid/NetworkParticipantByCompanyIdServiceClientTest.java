package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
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
public class NetworkParticipantByCompanyIdServiceClientTest {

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

    private NetworkParticipantByCompanyIdClient npClient;

    @Before
    public void setUp() {
        final ServiceDefinition service = new ServiceDefinition("network-participant", NP_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        npClient = new NetworkParticipantByCompanyIdServiceClient(client, serviceLocator, authClient);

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
    public void getNetworkParticipantByInttraCompanyId_shouldReturnNonEmptyOptional_withFirstParticipant() {
        // given
        initJerseyMocks();
        final NetworkParticipant np1 = createNetworkParticipant(1);
        final NetworkParticipant np2 = createNetworkParticipant(2);
        given(invocation.get(any(GenericType.class))).willReturn(ImmutableList.of(np1, np2));

        // when
        final NetworkParticipant npOpt = npClient.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID);

        // then
        assertThat(npOpt).isEqualTo(np1);
    }

    @Test
    @SneakyThrows
    public void getNetworkParticipantByInttraCompanyId_shouldReturnEmptyOptional() {
        // given
        initJerseyMocks();
        given(invocation.get(any(GenericType.class))).willReturn(Collections.emptyList());
        // when/then
        assertThatThrownBy(() -> npClient.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID))
                .isInstanceOf(NetworkParticipantNotFoundException.class);
    }

    private NetworkParticipant createNetworkParticipant(final int id) {
        return NetworkParticipant.builder()
                .id(id)
                .globalParentId(id)
                .name("NP" + id)
                .alias("NP" + id)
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