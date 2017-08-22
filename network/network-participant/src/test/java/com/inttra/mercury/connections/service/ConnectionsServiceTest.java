package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.rest.ServiceLocator;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionsServiceTest {

    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final Integer GLOBAL_PARENT_ID = 12345;
    private static final Integer MANAGING_1_ID = 123;
    private static final Integer MANAGING_2_ID = 234;
    private static final Integer CUSTOMER_ID = 789;
    private static final String NAME_PATTERN = "namePattern";
    private static final String AUTH_TOKEN = "Bearer userToken";
    private static final String ALIAS_SERVICE_URL = "/alias/{owner}/{ownerId}/{refType}";
    private static final String GET_METHOD = "GET";
    private static final String ALIAS_FORMAT = "PARTICIPANT-%d-PARTICIPANT-%d";


    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new AliasTestResource())
            .build();

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @Mock
    private ServiceLocator serviceLocator;

    private ConnectionsService connectionsService;

    @Captor
    private ArgumentCaptor<NetworkParticipant> npCaptor;

    private ConnectionDetails cDetails1, cDetails2;

    private NetworkParticipant managing1, managing2, customer;

    private final ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
            CONNECTION_TYPE,
            GLOBAL_PARENT_ID,
            NAME_PATTERN);

    @Before
    public void setUp() throws Exception {
        initMocks();
        connectionsService = new ConnectionsService(
                connectionsDao,
                networkParticipantDao,
                resources.client(),
                serviceLocator);
    }

    private void initMocks() {
        cDetails1 = new ConnectionDetails(MANAGING_1_ID, CUSTOMER_ID);
        cDetails2 = new ConnectionDetails(MANAGING_2_ID, CUSTOMER_ID);

        given(connectionsDao.searchConnectionDetails(any())).willReturn(ImmutableList.of(cDetails1, cDetails2));

        managing1 = createClient(MANAGING_1_ID, null);
        managing2 = createClient(MANAGING_2_ID, null);
        customer = createClient(CUSTOMER_ID, null);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_1_ID)).willReturn(managing1);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_2_ID)).willReturn(managing2);
        given(networkParticipantDao.getNetworkParticipantById(CUSTOMER_ID)).willReturn(customer);

        final ServiceDefinition aliasServiceStub = new ServiceDefinition("alias", GET_METHOD, ALIAS_SERVICE_URL);
        given(serviceLocator.findService(any(), any())).willReturn(Optional.of(aliasServiceStub));
    }

    @Test
    public void searchConnectionsByCriteria_shouldThrowClientNotFoundException() throws Exception {
        // given
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(Collections.emptyList());

        // when
        assertThatThrownBy(() -> connectionsService.searchConnectionsByCriteria(criteria, AUTH_TOKEN))
                .isExactlyInstanceOf(ClientNotFoundException.class)
                .hasMessageStartingWith(ClientNotFoundException.MESSAGE);

        // then
        verifyZeroInteractions(connectionsDao);
        verify(networkParticipantDao, only()).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());
    }

    @Test
    public void searchConnectionsByCriteria_shouldSearchWithClientId() throws Exception {
        // given
        final ConnectionsSearchCriteria expectedSearchCriteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                MANAGING_1_ID,
                NAME_PATTERN);
        final NetworkParticipant client = createClient(MANAGING_1_ID, null);
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(ImmutableList.of(client));


        // when
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(criteria, AUTH_TOKEN);


        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantDao).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());

        verify(connectionsDao).searchConnectionDetails(eq(expectedSearchCriteria));
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantDao).getNetworkParticipantById(CUSTOMER_ID);
    }

    @Test
    public void searchConnectionsByCriteria_shouldSearchWithGlobalParentId() throws Exception {
        // given
        final NetworkParticipant client = createClient(1, GLOBAL_PARENT_ID);
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(ImmutableList.of(client));

        // when
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(criteria, AUTH_TOKEN);


        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantDao).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());

        verify(connectionsDao).searchConnectionDetails(eq(criteria));
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantDao).getNetworkParticipantById(CUSTOMER_ID);
    }

    private NetworkParticipant createClient(final int id, final Integer globalParentId) {
        final NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        networkParticipant.setGlobalParentId(globalParentId);
        return networkParticipant;
    }

    private void assertAliases(final List<Connection> connections) {
        connections.forEach(connection -> assertThat(connection.getAlias()).isEqualTo(String.format(
                ALIAS_FORMAT,
                connection.getManagingParticipant().getId(),
                connection.getParticipant().getId())));
    }

    private void assertIdentifier(final NetworkParticipant networkParticipant) {
        final Identifier<NetworkParticipantIdentifierType> identifier = networkParticipant.getIdentifier().get(0);
        assertThat(identifier.getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
        assertThat(identifier.getValue()).isEqualTo(String.valueOf(GLOBAL_PARENT_ID));
    }

    @Path("/alias")
    public static class AliasTestResource {

        @GET
        @Path("/{owner}/{ownerId}/{refType}")
        public Alias getAlias(@PathParam("owner") String owner,
                              @PathParam("ownerId") String ownerId,
                              @PathParam("refType") String refType,
                              @QueryParam("refId") String refId) {
            return new Alias(Stream.of(owner, ownerId, refType, refId).collect(Collectors.joining("-")));
        }
    }
}