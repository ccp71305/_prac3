package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ConnectionSearchServiceTest {
    private static final ConnectionType CONNECTION_TYPE = ConnectionType.CUSTOMER;
    private static final ModuleType MODULE_TYPE = ModuleType.ContainerAllocationManagement;
    private static final Integer INTTRA_COMPANY_ID = 12345;
    private static final Integer MANAGING_1_ID = 100;
    private static final Integer MANAGING_1_ID_GLOBAL = 10;
    private static final Integer MANAGING_2_ID = 200;
    private static final Integer CUSTOMER_ID = 700;
    private static final String NAME_PATTERN = "namePattern";
    private static final String SOME_ALIAS = "someAlias";
    private static final int CUSTOMER_GLOBAL_PARENT_ID = 70;

    @Mock
    private ConnectionsDao connectionsDao;
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Mock
    private ParticipantAliasMercuryService aliasServiceMock;
    @Captor
    private ArgumentCaptor<List<Integer>> listCaptor;
    @InjectMocks
    private ConnectionSearchService connectionSearchService;

    private Map<Integer, NetworkParticipant> participantsStore = ImmutableMap.<Integer, NetworkParticipant>builder()
            .put(MANAGING_1_ID, createClient(MANAGING_1_ID, MANAGING_1_ID_GLOBAL))
            .put(MANAGING_2_ID, createClient(MANAGING_2_ID, null))
            .put(CUSTOMER_ID, createClient(CUSTOMER_ID, CUSTOMER_GLOBAL_PARENT_ID))
            .put(CUSTOMER_GLOBAL_PARENT_ID, createClient(CUSTOMER_GLOBAL_PARENT_ID, null))
            .build();

    @Before
    public void setUp() throws Exception {

        given(connectionsDao.searchConnectionDetails(any()))
                .willReturn(ImmutableList.of(
                        new ConnectionDetails(MANAGING_1_ID, CUSTOMER_ID),
                        new ConnectionDetails(MANAGING_2_ID, CUSTOMER_ID)));

        initNetworkParticipantServiceMock();
        initAliasServiceMock();
    }

    @Test
    public void shouldPropagateClientNotFoundException() throws Exception {
        // given
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.empty());

        // when
        assertThatThrownBy(() -> connectionSearchService.search(
                CONNECTION_TYPE, MODULE_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, false,false))
                .isExactlyInstanceOf(ClientNotFoundException.class)
                .hasMessageStartingWith(ClientNotFoundException.MESSAGE);

        // then
        verifyZeroInteractions(connectionsDao);
        verifyZeroInteractions(aliasServiceMock);
    }

    @Test
    public void shouldSearchWithClientId() throws Exception {
        // given
        final ConnectionsSearchCriteria expectedSearchCriteria = new ConnectionsSearchCriteria(
                CONNECTION_TYPE,
                MODULE_TYPE,
                MANAGING_1_ID,
                null,
                NAME_PATTERN,
                false);
        final NetworkParticipant client = createClient(MANAGING_1_ID, null);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(client));

        // when
        final List<Connection> connections = connectionSearchService.search(
                CONNECTION_TYPE, MODULE_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, true,false);

        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(connectionsDao).searchConnectionDetails(eq(expectedSearchCriteria));
        verify(networkParticipantService, times(2)).getNetworkParticipants(listCaptor.capture());

        assertThat(listCaptor.getAllValues().get(0)).containsExactlyInAnyOrder(MANAGING_1_ID, MANAGING_2_ID, CUSTOMER_ID);
        assertThat(listCaptor.getAllValues().get(1)).containsExactly(CUSTOMER_GLOBAL_PARENT_ID);

        verify(aliasServiceMock).getAliasBetweenParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID));
        verify(aliasServiceMock).getAliasBetweenParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID));
    }

    @Test
    public void verifyConnectionBetweenParticipants_shouldReturnProperVerificationMap() {
        // given
        final Integer id1 = 101, id2 = 102, id3 = 103, id4 = 104, id5 = 105;
        final Set<Integer> idList = ImmutableSet.of(id1, id2, id2, id3, id4, id5);
        final List<ConnectionDetails> connectionDetails = Stream.of(id1, id3, id4)
                .map(id -> new ConnectionDetails(CUSTOMER_GLOBAL_PARENT_ID, id))
                .collect(Collectors.toList());
        given(connectionsDao.searchConnectionDetails(any()))
                .willReturn(connectionDetails);

        // when
        final Map<Integer, Boolean> result = connectionSearchService.verifyConnectionBetweenParticipants(
                CUSTOMER_GLOBAL_PARENT_ID,
                null,
                ConnectionType.CARRIER,
                ModuleType.ContainerAllocationManagement,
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
                CONNECTION_TYPE, MODULE_TYPE, NAME_PATTERN, INTTRA_COMPANY_ID, true, false);

        // then
        assertThat(connections).isNotEmpty();
        assertAliases(connections);

        verify(networkParticipantService, times(2)).getNetworkParticipants(listCaptor.capture());

        assertThat(listCaptor.getAllValues().get(0)).containsExactlyInAnyOrder(MANAGING_1_ID, MANAGING_2_ID, CUSTOMER_ID);
        assertThat(listCaptor.getAllValues().get(1)).containsExactly(CUSTOMER_GLOBAL_PARENT_ID);

        verify(aliasServiceMock).getAliasBetweenParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID));
        verify(aliasServiceMock).getAliasBetweenParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID));
    }

    private NetworkParticipant createClient(final int id, final Integer globalParentId) {
        final NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        networkParticipant.setGlobalParentId(globalParentId);
        return networkParticipant;
    }

    private void assertAliases(final List<Connection> connections) {
        final List<String> aliases = connections.stream().map(Connection::getAlias).collect(toList());
        assertThat(aliases).containsExactlyInAnyOrder(SOME_ALIAS, null);
    }

    private void initNetworkParticipantServiceMock() {
        given(networkParticipantService.getNetworkParticipants(anyList()))
                .willAnswer(invocation -> ((List<Integer>) invocation.getArgument(0)).stream()
                        .map(participantsStore::get)
                        .collect(toList()));
    }

    private void initAliasServiceMock() {
        given(aliasServiceMock.getAliasBetweenParticipants(eq(MANAGING_1_ID_GLOBAL), eq(CUSTOMER_ID)))
                .willReturn(Optional.of(new Alias(OwnerEntityType.PARTICIPANT, MANAGING_1_ID_GLOBAL, CUSTOMER_ID, SOME_ALIAS, true, true, false)));
        given(aliasServiceMock.getAliasBetweenParticipants(eq(MANAGING_2_ID), eq(CUSTOMER_ID)))
                .willReturn(Optional.empty());
    }
}
