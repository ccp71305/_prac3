package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionSearchServiceTest {
    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final Integer INTTRA_COMPANY_ID = 12345;
    private static final Integer MANAGING_1_ID = 100;
    private static final Integer MANAGING_1_ID_GLOBAL = 10;
    private static final Integer MANAGING_2_ID = 200;
    private static final Integer CUSTOMER_ID = 700;
    private static final String NAME_PATTERN = "namePattern";
    private static final String AUTH_TOKEN = "Bearer userToken";
    private static final String SOME_ALIAS = "someAlias";
    private static final int CUSTOMER_GLOBAL_PARENT_ID = 70;

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private AliasServiceClient aliasService;

    @InjectMocks
    private ConnectionSearchService connectionSearchService;


    private ConnectionDetails cDetails1, cDetails2;

    private NetworkParticipant managing1, managing2, customer, customerParent;

    @Before
    public void setUp() throws Exception {
        cDetails1 = new ConnectionDetails(MANAGING_1_ID, CUSTOMER_ID);
        cDetails2 = new ConnectionDetails(MANAGING_2_ID, CUSTOMER_ID);

        given(connectionsDao.searchConnectionDetails(any())).willReturn(ImmutableList.of(cDetails1, cDetails2));

        managing1 = createClient(MANAGING_1_ID, MANAGING_1_ID_GLOBAL);
        managing2 = createClient(MANAGING_2_ID, null);
        customer = createClient(CUSTOMER_ID, CUSTOMER_GLOBAL_PARENT_ID);
        customerParent = createClient(CUSTOMER_GLOBAL_PARENT_ID, null);
        given(networkParticipantService.getNetworkParticipantById(MANAGING_1_ID)).willReturn(managing1);
        given(networkParticipantService.getNetworkParticipantById(MANAGING_2_ID)).willReturn(managing2);
        given(networkParticipantService.getNetworkParticipantById(CUSTOMER_ID)).willReturn(customer);
        given(networkParticipantService.getNetworkParticipantById(CUSTOMER_GLOBAL_PARENT_ID)).willReturn(customerParent);

        given(aliasService.getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID), anyString()))
                .willReturn(Optional.of(new Alias(MANAGING_1_ID_GLOBAL, CUSTOMER_ID, SOME_ALIAS, true, true)));
        given(aliasService.getAliasBetweenNetworkParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID), anyString()))
                .willReturn(Optional.empty());
    }

    @Test
    public void shouldPropagateClientNotFoundException() throws Exception {
        // given
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.empty());

        // when
        assertThatThrownBy(() -> connectionSearchService.search(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, false, AUTH_TOKEN))
                .isExactlyInstanceOf(ClientNotFoundException.class)
                .hasMessageStartingWith(ClientNotFoundException.MESSAGE);

        // then
        verifyZeroInteractions(connectionsDao);
        verifyZeroInteractions(aliasService);
    }

    @Test
    public void shouldSearchWithClientId() throws Exception {
        // given
        final ConnectionsSearchCriteria expectedSearchCriteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                MANAGING_1_ID,
                NAME_PATTERN,
                false);
        final NetworkParticipant client = createClient(MANAGING_1_ID, null);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(client));

        // when
        final List<Connection> connections = connectionSearchService.search(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, false, AUTH_TOKEN);

        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(connectionsDao).searchConnectionDetails(eq(expectedSearchCriteria));
        verify(networkParticipantService).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantService).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantService).getNetworkParticipantById(CUSTOMER_ID);
        verify(networkParticipantService).getNetworkParticipantById(CUSTOMER_GLOBAL_PARENT_ID);

        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID), any());
        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID), any());
    }

    @Test
    public void verifyConnectionBetweenParticipants_shouldReturnProperVerificationMap() {
        // given
        final Integer id1 = 101, id2 = 102, id3 = 103, id4 = 104, id5 = 105;
        final List<Integer> idList = ImmutableList.of(id1, id2, id3, id4, id5);
        final List<ConnectionDetails> connectionDetails = Stream.of(id1, id3, id4)
                .map(id -> new ConnectionDetails(CUSTOMER_GLOBAL_PARENT_ID, id))
                .collect(Collectors.toList());
        given(connectionsDao.searchConnectionDetails(any()))
                .willReturn(connectionDetails);

        // when
        final Map<Integer, Boolean> result = connectionSearchService.verifyConnectionBetweenParticipants(
                CUSTOMER_GLOBAL_PARENT_ID,
                ConnectionType.CARRIER,
                idList);

        // then
        assertThat(result).isNotEmpty().hasSize(idList.size())
                .containsEntry(id1, true)
                .containsEntry(id2, false)
                .containsEntry(id3, true)
                .containsEntry(id4, true)
                .containsEntry(id5, false);
    }

    @Test
    public void shouldSearchWithGlobalParentId() throws Exception {
        // given
        final NetworkParticipant client = createClient(1, INTTRA_COMPANY_ID);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(client));

        // when
        final List<Connection> connections = connectionSearchService.search(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, false, AUTH_TOKEN);

        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantService).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantService).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantService).getNetworkParticipantById(CUSTOMER_ID);
        verify(networkParticipantService).getNetworkParticipantById(CUSTOMER_GLOBAL_PARENT_ID);

        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID), any());
        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID), any());
    }

    private NetworkParticipant createClient(final int id, final Integer globalParentId) {
        final NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        networkParticipant.setGlobalParentId(globalParentId);
        return networkParticipant;
    }

    private void assertAliases(final List<Connection> connections) {
        final List<String> aliases = connections.stream().map(Connection::getAlias).collect(Collectors.toList());
        assertThat(aliases).containsExactlyInAnyOrder(SOME_ALIAS, null);
    }
}