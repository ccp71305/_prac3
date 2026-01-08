package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionSearchServiceUnitTest {

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ParticipantAliasMercuryService aliasService;

    private ConnectionSearchService service;

    @BeforeEach
    void setUp() {
        service = new ConnectionSearchService(connectionsDao, networkParticipantService, aliasService);
    }

    @Test
    void testSearch_success() throws ClientNotFoundException {
        NetworkParticipant client = new NetworkParticipant();
        client.setId(1);
        ConnectionDetails details = new ConnectionDetails();
        details.setSourceNetworkParticipantId(1);
        details.setTargetNetworkParticipantId(2);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        target.setName("Target Company");

        when(networkParticipantService.findNetworkParticipant(anyInt())).thenReturn(Optional.of(client));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));
        when(networkParticipantService.getNetworkParticipants(anyList()))
                .thenReturn(List.of(client, target));
        when(aliasService.getAliasBetweenParticipants(anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        List<Connection> result = assertDoesNotThrow(() ->
                service.search(ConnectionType.CUSTOMER, ModuleType.Booking, "test", 1, false, false)
        );

        assertNotNull(result);
        verify(networkParticipantService).findNetworkParticipant(anyInt());
        verify(connectionsDao).searchConnectionDetails(any(ConnectionsSearchCriteria.class));
    }

    @Test
    void testSearch_clientNotFound() {
        when(networkParticipantService.findNetworkParticipant(anyInt())).thenReturn(Optional.empty());

        assertThrows(ClientNotFoundException.class, () ->
                service.search(ConnectionType.CUSTOMER, ModuleType.Booking, "test", 999, false, false)
        );
    }

    @Test
    void testSearch_withGlobalParent() throws ClientNotFoundException {
        NetworkParticipant client = new NetworkParticipant();
        client.setId(1);
        client.setGlobalParentId(10);

        when(networkParticipantService.findNetworkParticipant(anyInt())).thenReturn(Optional.of(client));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());

        List<Connection> result = assertDoesNotThrow(() ->
                service.search(ConnectionType.CUSTOMER, ModuleType.Booking, null, 1, true, false)
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSearch_onlyGlobalCompanies() throws ClientNotFoundException {
        NetworkParticipant client = new NetworkParticipant();
        client.setId(1);

        when(networkParticipantService.findNetworkParticipant(anyInt())).thenReturn(Optional.of(client));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());

        List<Connection> result = assertDoesNotThrow(() ->
                service.search(ConnectionType.CARRIER, ModuleType.Booking, null, 1, false, true)
        );

        assertNotNull(result);
    }

    @Test
    void testSearch_withAliasEnrichment() throws ClientNotFoundException {
        NetworkParticipant client = new NetworkParticipant();
        client.setId(1);
        ConnectionDetails details = new ConnectionDetails();
        details.setSourceNetworkParticipantId(1);
        details.setTargetNetworkParticipantId(2);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        target.setName("Target");
        Alias alias = new Alias();
        alias.setAlias("TestAlias");

        when(networkParticipantService.findNetworkParticipant(anyInt())).thenReturn(Optional.of(client));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));
        when(networkParticipantService.getNetworkParticipants(anyList()))
                .thenReturn(List.of(client, target));
        when(aliasService.getAliasBetweenParticipants(anyInt(), anyInt()))
                .thenReturn(Optional.of(alias));

        List<Connection> result = assertDoesNotThrow(() ->
                service.search(ConnectionType.CUSTOMER, ModuleType.Booking, "test", 1, false, false)
        );

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetConnectedCarriers_success() {
        ConnectionDetails details = new ConnectionDetails();
        details.setSourceNetworkParticipantId(1);
        details.setTargetNetworkParticipantId(2);
        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setId(2);
        carrier.setName("Carrier");

        when(connectionsDao.getConnections(any(ConnectionType.class), anyInt()))
                .thenReturn(List.of(details));
        when(networkParticipantService.getNetworkParticipants(anyList()))
                .thenReturn(List.of(carrier));

        List<NetworkParticipant> result = assertDoesNotThrow(() ->
                service.getConnectedCarriers(1)
        );

        assertNotNull(result);
        verify(connectionsDao).getConnections(ConnectionType.CARRIER, 1);
    }

    @Test
    void testGetConnectedCarriers_emptyResult() {
        when(connectionsDao.getConnections(any(ConnectionType.class), anyInt()))
                .thenReturn(Collections.emptyList());

        List<NetworkParticipant> result = assertDoesNotThrow(() ->
                service.getConnectedCarriers(1)
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetConnectedCarriers_withNestedParticipants() {
        ConnectionDetails details = new ConnectionDetails();
        details.setSourceNetworkParticipantId(1);
        details.setTargetNetworkParticipantId(2);
        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        target.setGlobalParentId(10);
        NetworkParticipant parent = new NetworkParticipant();
        parent.setId(10);

        when(connectionsDao.getConnections(any(ConnectionType.class), anyInt()))
                .thenReturn(List.of(details));
        when(networkParticipantService.getNetworkParticipants(anyList()))
                .thenReturn(List.of(source, target))
                .thenReturn(List.of(parent));

        List<NetworkParticipant> result = assertDoesNotThrow(() ->
                service.getConnectedCarriers(1)
        );

        assertNotNull(result);
    }

    @Test
    void testVerifyConnectionBetweenParticipants_allConnected() {
        ConnectionDetails details1 = new ConnectionDetails();
        details1.setTargetNetworkParticipantId(100);
        ConnectionDetails details2 = new ConnectionDetails();
        details2.setTargetNetworkParticipantId(200);

        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details1, details2));

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                service.verifyConnectionBetweenParticipants(1, 2, ConnectionType.CUSTOMER, ModuleType.Booking, Set.of(100, 200))
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(100));
        assertTrue(result.get(200));
    }

    @Test
    void testVerifyConnectionBetweenParticipants_someNotConnected() {
        ConnectionDetails details = new ConnectionDetails();
        details.setTargetNetworkParticipantId(100);

        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                service.verifyConnectionBetweenParticipants(1, 2, ConnectionType.CUSTOMER, ModuleType.Booking, Set.of(100, 200, 300))
        );

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.get(100));
        assertFalse(result.get(200));
        assertFalse(result.get(300));
    }

    @Test
    void testVerifyConnectionBetweenParticipants_noneConnected() {
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());

        Map<Integer, Boolean> result = assertDoesNotThrow(() ->
                service.verifyConnectionBetweenParticipants(1, 2, ConnectionType.CARRIER, ModuleType.Booking, Set.of(100, 200))
        );

        assertNotNull(result);
        assertEquals(2, result.size());
        assertFalse(result.get(100));
        assertFalse(result.get(200));
    }

    @Test
    void testFoundConnection_byNetworkParticipantId() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setModule(ModuleType.Booking);
        connection.setType(ConnectionType.CUSTOMER);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.foundConnectionInDB(anyString(), any(ConnectionType.class), anyInt(), anyInt()))
                .thenReturn(true);

        boolean result = assertDoesNotThrow(() -> service.foundConnection(connection));

        assertTrue(result);
        verify(connectionsDao).foundConnectionInDB(anyString(), any(ConnectionType.class), anyInt(), anyInt());
    }

    @Test
    void testFoundConnection_byInttraCompanyId() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceINTTRACompanyId(100);
        connection.setTargetINTTRACompanyId(200);
        connection.setModule(ModuleType.Booking);
        connection.setType(ConnectionType.CUSTOMER);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);

        when(networkParticipantService.getNetworkParticipant("100")).thenReturn(source);
        when(networkParticipantService.getNetworkParticipant("200")).thenReturn(target);
        when(connectionsDao.foundConnectionInDB(anyString(), any(ConnectionType.class), anyInt(), anyInt()))
                .thenReturn(false);

        boolean result = assertDoesNotThrow(() -> service.foundConnection(connection));

        assertFalse(result);
    }

    @Test
    void testFoundConnection_participantNotFound() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(999);
        connection.setTargetNetworkParticipantId(2);
        connection.setModule(ModuleType.Booking);
        connection.setType(ConnectionType.CUSTOMER);

        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(ParticipantNotFoundException.class, () ->
                service.foundConnection(connection)
        );
    }

    @Test
    void testFoundConnection_targetNotFound() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetINTTRACompanyId(999);
        connection.setModule(ModuleType.Booking);
        connection.setType(ConnectionType.CUSTOMER);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipant("999")).thenReturn(null);

        assertThrows(ParticipantNotFoundException.class, () ->
                service.foundConnection(connection)
        );
    }
}
