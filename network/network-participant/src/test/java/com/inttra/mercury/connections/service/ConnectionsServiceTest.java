package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableList;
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
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionsServiceTest {

    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final Integer INTTRA_COMPANY_ID = 12345;
    private static final Integer MANAGING_1_ID = 123;
    private static final Integer MANAGING_2_ID = 234;
    private static final Integer CUSTOMER_ID = 789;
    private static final String NAME_PATTERN = "namePattern";
    private static final String AUTH_TOKEN = "Bearer userToken";
    private static final String SOME_ALIAS = "someAlias";

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @Mock
    private AliasServiceClient aliasService;

    @InjectMocks
    private ConnectionsService connectionsService;

    @Captor
    private ArgumentCaptor<NetworkParticipant> npCaptor;

    private ConnectionDetails cDetails1, cDetails2;

    private NetworkParticipant managing1, managing2, customer;

    @Before
    public void setUp() throws Exception {
        cDetails1 = new ConnectionDetails(MANAGING_1_ID, CUSTOMER_ID);
        cDetails2 = new ConnectionDetails(MANAGING_2_ID, CUSTOMER_ID);

        given(connectionsDao.searchConnectionDetails(any())).willReturn(ImmutableList.of(cDetails1, cDetails2));

        managing1 = createClient(MANAGING_1_ID, null);
        managing2 = createClient(MANAGING_2_ID, null);
        customer = createClient(CUSTOMER_ID, null);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_1_ID)).willReturn(managing1);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_2_ID)).willReturn(managing2);
        given(networkParticipantDao.getNetworkParticipantById(CUSTOMER_ID)).willReturn(customer);

        given(aliasService.getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID), eq(CUSTOMER_ID), anyString()))
                .willReturn(Optional.of(new Alias(SOME_ALIAS)));
        given(aliasService.getAliasBetweenNetworkParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID), anyString()))
                .willReturn(Optional.empty());
    }

    @Test
    public void searchConnectionsByCriteria_shouldThrowClientNotFoundException() throws Exception {
        // given
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(Collections.emptyList());

        // when
        assertThatThrownBy(() -> connectionsService.searchConnectionsByCriteria(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, AUTH_TOKEN))
                .isExactlyInstanceOf(ClientNotFoundException.class)
                .hasMessageStartingWith(ClientNotFoundException.MESSAGE);

        // then
        verifyZeroInteractions(connectionsDao);
        verifyZeroInteractions(aliasService);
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
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, AUTH_TOKEN);


        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantDao).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());

        verify(connectionsDao).searchConnectionDetails(eq(expectedSearchCriteria));
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantDao).getNetworkParticipantById(CUSTOMER_ID);

        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID), eq(CUSTOMER_ID), any());
        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID), any());
    }

    @Test
    public void searchConnectionsByCriteria_shouldSearchWithGlobalParentId() throws Exception {
        // given
        final NetworkParticipant client = createClient(1, INTTRA_COMPANY_ID);
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(ImmutableList.of(client));

        // when
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(
                CONNECTION_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, AUTH_TOKEN);


        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantDao).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());

        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_1_ID);
        verify(networkParticipantDao).getNetworkParticipantById(MANAGING_2_ID);
        verify(networkParticipantDao).getNetworkParticipantById(CUSTOMER_ID);

        verify(aliasService).getAliasBetweenNetworkParticipants(eq(MANAGING_1_ID), eq(CUSTOMER_ID), any());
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

    private void assertIdentifier(final NetworkParticipant networkParticipant) {
        final Identifier<NetworkParticipantIdentifierType> identifier = networkParticipant.getIdentifier().get(0);
        assertThat(identifier.getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
        assertThat(identifier.getValue()).isEqualTo(String.valueOf(INTTRA_COMPANY_ID));
    }
}