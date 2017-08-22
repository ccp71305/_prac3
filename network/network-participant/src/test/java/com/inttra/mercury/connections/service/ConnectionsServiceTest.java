package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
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
    public static final String NAME_PATTERN = "namePattern";

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @Mock
    private AliasesDao aliasesDao;

    @InjectMocks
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
        cDetails1 = new ConnectionDetails(MANAGING_1_ID, CUSTOMER_ID);
        cDetails2 = new ConnectionDetails(MANAGING_2_ID, CUSTOMER_ID);

        given(connectionsDao.searchConnectionDetails(any())).willReturn(ImmutableList.of(cDetails1, cDetails2));

        managing1 = createClient(MANAGING_1_ID, null);
        managing2 = createClient(MANAGING_2_ID, null);
        customer = createClient(CUSTOMER_ID, null);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_1_ID)).willReturn(managing1);
        given(networkParticipantDao.getNetworkParticipantById(MANAGING_2_ID)).willReturn(managing2);
        given(networkParticipantDao.getNetworkParticipantById(CUSTOMER_ID)).willReturn(customer);
    }

    @Test
    public void searchConnectionsByCriteria_shouldThrowClientNotFoundException() throws Exception {
        // given
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(Collections.emptyList());

        // when
        assertThatThrownBy(() -> connectionsService.searchConnectionsByCriteria(criteria))
                .isExactlyInstanceOf(ClientNotFoundException.class)
                .hasMessageStartingWith(ClientNotFoundException.MESSAGE);

        // then
        verifyZeroInteractions(connectionsDao);
        verifyZeroInteractions(aliasesDao);
        verify(networkParticipantDao, only()).getNetworkParticipant(npCaptor.capture());
        assertIdentifier(npCaptor.getValue());
    }

    @Test
    public void searchConnectionsByCriteria_shouldSearchWithClientId() throws Exception {
        // given
        final ConnectionsSearchCriteria expectedSearchCriteria = new ConnectionsSearchCriteria(CONNECTION_TYPE,
                                                                                               MANAGING_1_ID,
                                                                                               NAME_PATTERN);
        final NetworkParticipant client = createClient(MANAGING_1_ID, null);
        given(networkParticipantDao.getNetworkParticipant(any())).willReturn(ImmutableList.of(client));


        // when
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(criteria);


        // then
        assertThat(connections).isNotEmpty();
        
        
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
        final List<Connection> connections = connectionsService.searchConnectionsByCriteria(criteria);


        // then
        assertThat(connections).isNotEmpty();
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

    private void assertIdentifier(final NetworkParticipant networkParticipant) {
        final Identifier<NetworkParticipantIdentifierType> identifier = networkParticipant.getIdentifier().get(0);
        assertThat(identifier.getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
        assertThat(identifier.getValue()).isEqualTo(String.valueOf(GLOBAL_PARENT_ID));
    }
}