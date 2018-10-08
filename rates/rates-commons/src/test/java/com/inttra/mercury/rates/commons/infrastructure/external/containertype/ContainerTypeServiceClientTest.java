package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class ContainerTypeServiceClientTest {

    private static final String AUTH_PATH = "/some/uri";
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

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    private ContainerTypeClient containerClient;

    @Before
    public void setUp() {
        final ServiceDefinition service = new ServiceDefinition("auth", AUTH_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        containerClient = new ContainerTypeServiceClient(client, serviceLocator, authClient);
        given(authClient.getToken()).willReturn(createToken());

        //Jersey mocks
        final WebTarget webTarget = mock(WebTarget.class);
        given(client.target(anyString())).willReturn(webTarget);
        given(webTarget.queryParam(anyString(), any())).will(InvocationOnMock::getMock);
        given(webTarget.request(ArgumentMatchers.<MediaType>any())).willReturn(invocation);
        given(invocation.header(any(), any())).will(InvocationOnMock::getMock);
    }

    @Test
    @SneakyThrows
    public void shouldReturnValidContainerType() {
        // given
        final ContainerType ct1 = createContainerType(1, "20G1");
        final ContainerType ct2 = createContainerType(2, "20G2");
        given(invocation.get(any(GenericType.class))).willReturn(ImmutableList.of(ct1, ct2));

        // when
        final ContainerType ctOpt = containerClient.getContainerType("20G1");

        // then
        Assertions.assertThat(ctOpt).isEqualTo(ct1);
    }

    @Test
    public void shouldReturnEmptyContainerType() {
        given(invocation.get(any(GenericType.class))).willReturn(Collections.emptyList());

        // when/then
        assertThatThrownBy(() -> containerClient.getContainerType("20G1"))
                .isInstanceOf(ContainerTypeNotFoundException.class);
    }

    @Test
    public void shouldReThrowToContainerNotFoundException() {
        // given
        given(invocation.get(any(GenericType.class))).willThrow(NotFoundException.class);

        //when//then
        assertThatThrownBy(() -> containerClient.getContainerType("20G1"))
                .isInstanceOf(NotFoundException.class);
    }

    private Token createToken() {
        final Token token = new Token();
        token.setClientId(CLIENT_ID);
        token.setTokenType(TOKEN_TYPE);
        return token;
    }

    private ContainerType createContainerType(int id, String typeCode) {
        return ContainerType.builder()
                .id(id)
                .typeCode(typeCode)
                .groupCode(typeCode)
                .shortDescription("Description: " + typeCode)
                .build();
    }
}