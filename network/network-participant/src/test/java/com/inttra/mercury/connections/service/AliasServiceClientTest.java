package com.inttra.mercury.connections.service;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.rest.ServiceLocator;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AliasServiceClientTest {

    private static final String ALIAS_SERVICE_URL = "/alias/{owner}/{ownerId}/{refType}";
    private static final String GET_METHOD = "GET";
    private static final String ALIAS_FORMAT = "PARTICIPANT-%d-PARTICIPANT-%d";
    private static final String EMPTY_OWNER = "0";

    @Mock
    private ServiceLocator serviceLocator;

    private AliasServiceClient aliasServiceClient;

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new AliasTestResource())
            .build();


    @Path("/alias")
    public static class AliasTestResource {

        @GET
        @Path("/{owner}/{ownerId}/{refType}")
        public Alias getAlias(@PathParam("owner") String owner,
                              @PathParam("ownerId") String ownerId,
                              @PathParam("refType") String refType,
                              @QueryParam("refId") String refId) {
            if (ownerId.equals(EMPTY_OWNER)) {
                return null;
            }
            String alias = Stream.of(owner, ownerId, refType, refId).collect(Collectors.joining("-"));
            return new Alias(1, 1, alias, true, true);
        }
    }

    @Before
    public void setUp() throws Exception {
        final ServiceDefinition aliasServiceStub = new ServiceDefinition("alias", GET_METHOD, ALIAS_SERVICE_URL);
        given(serviceLocator.findService(any(), any())).willReturn(Optional.of(aliasServiceStub));

        aliasServiceClient = new AliasServiceClient(resources.client(), serviceLocator);
    }

    @Test
    public void getAliasBetweenNetworkParticipants_shouldReturnProperAlias() {
        // given
        final int ownerId = 12;
        final int refId = 15;

        // when
        final Optional<Alias> aliasOpt = aliasServiceClient.getAliasBetweenNetworkParticipants(ownerId, refId, null);

        // then
        assertThat(aliasOpt.isPresent()).isTrue();
        assertThat(aliasOpt.get().getAlias()).isEqualTo(String.format(ALIAS_FORMAT, ownerId, refId));
    }

    @Test
    public void getAliasBetweenNetworkParticipants_shouldReturnEmptyOptional() {
        // given
        final int ownerId = Integer.parseInt(EMPTY_OWNER);
        final int refId = 15;

        // when
        final Optional<Alias> aliasOpt = aliasServiceClient.getAliasBetweenNetworkParticipants(ownerId, refId, null);

        // then
        assertThat(aliasOpt.isPresent()).isFalse();
    }
}