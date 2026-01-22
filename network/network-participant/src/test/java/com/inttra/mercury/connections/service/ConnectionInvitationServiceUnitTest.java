package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.InputValidationException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionInvitationServiceUnitTest {

    @Mock
    private ConnectionsDao connectionsDao;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ParticipantAliasMercuryService aliasService;

    private ConnectionInvitationService service;

    @BeforeEach
    void setUp() {
        service = new ConnectionInvitationService(connectionsDao, networkParticipantService, aliasService);
    }

    @Test
    void testConnect_success() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.connect(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
        verify(connectionsDao).insert(any(ConnectionDetails.class));
    }

    @Test
    void testConnect_withAlias() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);
        connection.setAlias("TestAlias");

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        Alias alias = new Alias();
        alias.setAlias("TestAlias");

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        when(aliasService.findIfAliasExists(anyInt(), anyInt(), anyString())).thenReturn(Collections.emptyList());
        when(aliasService.create(any(Alias.class))).thenReturn(Optional.of(alias));
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.connect(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
        verify(aliasService).create(any(Alias.class));
    }

    @Test
    void testConnect_sourceNotFound() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(999);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(ParticipantNotFoundException.class, () -> service.connect(principal, connection));
    }

    @Test
    void testConnect_targetNotFound() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(999);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(ParticipantNotFoundException.class, () -> service.connect(principal, connection));
    }

    @Test
    void testConnect_connectionAlreadyExists() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        ConnectionDetails existing = new ConnectionDetails();
        existing.setTargetNetworkParticipantId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(existing));

        assertThrows(InputValidationException.class, () -> service.connect(principal, connection));
    }

    @Test
    void testConnect_withInttraCompanyIds() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceINTTRACompanyId(100);
        connection.setTargetINTTRACompanyId(200);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);

        when(networkParticipantService.getNetworkParticipant("100")).thenReturn(source);
        when(networkParticipantService.getNetworkParticipant("200")).thenReturn(target);
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.connect(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
    }

    @Test
    void testConnect_carrierConnectionType() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CARRIER);
        connection.setModule(ModuleType.Booking);
        connection.setAlias("CarrierAlias");

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        Alias alias = new Alias();
        alias.setAlias("CarrierAlias");

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        when(aliasService.findIfAliasExists(anyInt(), anyInt(), anyString())).thenReturn(Collections.emptyList());
        when(aliasService.create(any(Alias.class))).thenReturn(Optional.of(alias));
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.connect(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
    }

    @Test
    void testConnect_aliasAlreadyExists() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);
        connection.setAlias("ExistingAlias");

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        Alias existingAlias = new Alias();

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        when(aliasService.findIfAliasExists(anyInt(), anyInt(), anyString()))
                .thenReturn(List.of(existingAlias));
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.connect(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
    }

    @Test
    void testDelete_success() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        ConnectionDetails details = new ConnectionDetails();
        details.setTargetNetworkParticipantId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));
        doNothing().when(connectionsDao).delete(any(ConnectionDetails.class));

        assertDoesNotThrow(() -> service.delete(connection));

        verify(connectionsDao).delete(any(ConnectionDetails.class));
    }

    @Test
    void testDelete_connectionNotFound() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());

        assertThrows(InputValidationException.class, () -> service.delete(connection));
    }

    @Test
    void testDelete_participantNotFound() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(999);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        when(networkParticipantService.getNetworkParticipantById(999)).thenReturn(Optional.empty());

        assertThrows(ParticipantNotFoundException.class, () -> service.delete(connection));
    }

    @Test
    void testDelete_byInttraCompanyId() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceINTTRACompanyId(100);
        connection.setTargetINTTRACompanyId(200);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);
        ConnectionDetails details = new ConnectionDetails();
        details.setTargetNetworkParticipantId(2);

        when(networkParticipantService.findNetworkParticipant(100)).thenReturn(Optional.of(source));
        when(networkParticipantService.findNetworkParticipant(200)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));
        doNothing().when(connectionsDao).delete(any(ConnectionDetails.class));

        assertDoesNotThrow(() -> service.delete(connection));

        verify(connectionsDao).delete(any(ConnectionDetails.class));
    }

    @Test
    void testDelete_targetMismatch() {
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(3);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        ConnectionDetails details = new ConnectionDetails();
        details.setTargetNetworkParticipantId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(List.of(details));

        assertThrows(InputValidationException.class, () -> service.delete(connection));
    }

    @Test
    void testAddConnection_withGlobalParent() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        ParticipantConnection connection = new ParticipantConnection();
        connection.setSourceNetworkParticipantId(1);
        connection.setTargetNetworkParticipantId(2);
        connection.setType(ConnectionType.CUSTOMER);
        connection.setModule(ModuleType.Booking);

        NetworkParticipant source = new NetworkParticipant();
        source.setId(1);
        source.setGlobalParentId(10);
        NetworkParticipant target = new NetworkParticipant();
        target.setId(2);

        when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.of(source));
        when(networkParticipantService.getNetworkParticipantById(2)).thenReturn(Optional.of(target));
        when(connectionsDao.searchConnectionDetails(any(ConnectionsSearchCriteria.class)))
                .thenReturn(Collections.emptyList());
        doNothing().when(connectionsDao).insert(any(ConnectionDetails.class));

        Optional<Connection> result = assertDoesNotThrow(() -> service.addConnection(principal, connection));

        assertNotNull(result);
        assertTrue(result.isPresent());
    }
}
