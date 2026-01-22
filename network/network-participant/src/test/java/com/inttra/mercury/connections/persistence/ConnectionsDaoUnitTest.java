package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.persistence.mapper.ConnectionsMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionsDaoUnitTest {

    @Mock
    private ConnectionsMapper connectionsMapper;

    private ConnectionsDao uut;

    @BeforeEach
    void setUp() {
        uut = new ConnectionsDao(connectionsMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withMapper_createsInstance() {
        assertDoesNotThrow(() -> {
            ConnectionsDao dao = new ConnectionsDao(connectionsMapper);
            assertNotNull(dao);
        });
    }

    // ========== Tests for delete() ==========

    @Test
    void delete_withValidConnectionDetails_deletesConnection() {
        ConnectionDetails connectionDetails = new ConnectionDetails(100, 200);
        connectionDetails.setModule("CAM");
        connectionDetails.setType(ConnectionType.CUSTOMER);

        assertDoesNotThrow(() -> uut.delete(connectionDetails));

        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }

    @Test
    void delete_withMinimalConnectionDetails_deletesConnection() {
        ConnectionDetails connectionDetails = new ConnectionDetails(1, 2);

        uut.delete(connectionDetails);

        ArgumentCaptor<ConnectionDetails> captor = ArgumentCaptor.forClass(ConnectionDetails.class);
        verify(connectionsMapper).delete(captor.capture());
        assertEquals(connectionDetails, captor.getValue());
    }

    @Test
    void delete_withFullConnectionDetails_deletesConnection() {
        ConnectionDetails connectionDetails = new ConnectionDetails(100, 200);
        connectionDetails.setModule("Booking");
        connectionDetails.setType(ConnectionType.CARRIER);
        connectionDetails.setGlobalNetworkParticipantId(50);
        connectionDetails.setActive(true);
        connectionDetails.setLastModifiedBy("TestUser");

        uut.delete(connectionDetails);

        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }

    @Test
    void delete_logsConnectionDetails() {
        ConnectionDetails connectionDetails = new ConnectionDetails(100, 200);
        connectionDetails.setModule("Test");

        // Should not throw even with logging
        assertDoesNotThrow(() -> uut.delete(connectionDetails));

        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }

    @Test
    void delete_withNullConnectionDetails_passesToMapper() {
        assertDoesNotThrow(() -> uut.delete(null));

        verify(connectionsMapper, times(1)).delete(null);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 100, 999, -1})
    void delete_withVariousSourceIds_deletesConnection(int sourceId) {
        ConnectionDetails connectionDetails = new ConnectionDetails(sourceId, 200);

        uut.delete(connectionDetails);

        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 100, 999, -1})
    void delete_withVariousTargetIds_deletesConnection(int targetId) {
        ConnectionDetails connectionDetails = new ConnectionDetails(100, targetId);

        uut.delete(connectionDetails);

        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }

    // ========== Tests for foundConnectionInDB() ==========

    @Test
    void foundConnectionInDB_whenConnectionExists_returnsTrue() {
        String module = "CAM";
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @Test
    void foundConnectionInDB_whenConnectionDoesNotExist_returnsFalse() {
        String module = "Booking";
        ConnectionType connectionType = ConnectionType.CARRIER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(0);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertFalse(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @Test
    void foundConnectionInDB_whenMultipleConnectionsExist_returnsTrue() {
        String module = "Shipment";
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(5);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @Test
    void foundConnectionInDB_withNullModule_passesToMapper() {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(null, connectionType, sourceId, targetId))
                .thenReturn(0);

        boolean result = uut.foundConnectionInDB(null, connectionType, sourceId, targetId);

        assertFalse(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(null, connectionType, sourceId, targetId);
    }

    @Test
    void foundConnectionInDB_withEmptyModule_passesToMapper() {
        String module = "";
        ConnectionType connectionType = ConnectionType.CARRIER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(0);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertFalse(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @ParameterizedTest
    @EnumSource(ConnectionType.class)
    void foundConnectionInDB_withAllConnectionTypes_works(ConnectionType connectionType) {
        String module = "Test";
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void foundConnectionInDB_withVariousSourceIds_works(int sourceId) {
        String module = "CAM";
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void foundConnectionInDB_withVariousTargetIds_works(int targetId) {
        String module = "CAM";
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "CAM", "Booking", "Shipment"})
    void foundConnectionInDB_withVariousModules_works(String module) {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertTrue(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    @Test
    void foundConnectionInDB_whenCountIsNegative_returnsFalse() {
        String module = "Test";
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        int targetId = 200;

        when(connectionsMapper.getConnectionsCount(module, connectionType, sourceId, targetId))
                .thenReturn(-1);

        boolean result = uut.foundConnectionInDB(module, connectionType, sourceId, targetId);

        assertFalse(result);
        verify(connectionsMapper, times(1)).getConnectionsCount(module, connectionType, sourceId, targetId);
    }

    // ========== Tests for getConnections() ==========

    @Test
    void getConnections_withValidParameters_returnsConnections() {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        
        ConnectionDetails conn1 = new ConnectionDetails(sourceId, 200);
        ConnectionDetails conn2 = new ConnectionDetails(sourceId, 300);
        List<ConnectionDetails> expectedConnections = Arrays.asList(conn1, conn2);

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(expectedConnections);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedConnections, result);
        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
    }

    @Test
    void getConnections_withCarrierType_convertsToLowercase() {
        ConnectionType connectionType = ConnectionType.CARRIER;
        int sourceId = 100;
        
        List<ConnectionDetails> expectedConnections = Arrays.asList(new ConnectionDetails(sourceId, 200));

        when(connectionsMapper.getConnections("carrier", sourceId))
                .thenReturn(expectedConnections);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(connectionsMapper, times(1)).getConnections("carrier", sourceId);
    }

    @Test
    void getConnections_whenNoConnectionsFound_returnsEmptyList() {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(Collections.emptyList());

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
    }

    @Test
    void getConnections_whenMapperReturnsNull_returnsNull() {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(null);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNull(result);
        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
    }

    @ParameterizedTest
    @EnumSource(ConnectionType.class)
    void getConnections_withAllConnectionTypes_convertsToLowercase(ConnectionType connectionType) {
        int sourceId = 100;
        String expectedTypeName = connectionType.name().toLowerCase();
        
        List<ConnectionDetails> mockConnections = Arrays.asList(new ConnectionDetails(sourceId, 200));

        when(connectionsMapper.getConnections(expectedTypeName, sourceId))
                .thenReturn(mockConnections);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        verify(connectionsMapper, times(1)).getConnections(expectedTypeName, sourceId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getConnections_withVariousSourceIds_works(int sourceId) {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        
        List<ConnectionDetails> mockConnections = Arrays.asList(new ConnectionDetails(sourceId, 200));

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(mockConnections);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
    }

    @Test
    void getConnections_withMultipleConnections_returnsAll() {
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;
        
        ConnectionDetails conn1 = new ConnectionDetails(sourceId, 200);
        ConnectionDetails conn2 = new ConnectionDetails(sourceId, 300);
        ConnectionDetails conn3 = new ConnectionDetails(sourceId, 400);
        List<ConnectionDetails> expectedConnections = Arrays.asList(conn1, conn2, conn3);

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(expectedConnections);

        List<ConnectionDetails> result = uut.getConnections(connectionType, sourceId);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedConnections, result);
        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
    }

    @Test
    void getConnections_ensuresLowercaseConversion() {
        // Verify that ConnectionType.CUSTOMER becomes "customer" not "CUSTOMER"
        ConnectionType connectionType = ConnectionType.CUSTOMER;
        int sourceId = 100;

        when(connectionsMapper.getConnections("customer", sourceId))
                .thenReturn(Collections.emptyList());

        uut.getConnections(connectionType, sourceId);

        verify(connectionsMapper, times(1)).getConnections("customer", sourceId);
        verify(connectionsMapper, never()).getConnections("CUSTOMER", sourceId);
    }

    // ========== Tests for searchConnectionDetails() (existing coverage verification) ==========

    @Test
    void searchConnectionDetails_withBlankNamePattern_doesNotAppendPercent() {
        ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                ConnectionType.CUSTOMER,
                ModuleType.ContainerAllocationManagement,
                100,
                200,
                "",
                false
        );

        when(connectionsMapper.search(anyInt(), anyInt(), anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());

        uut.searchConnectionDetails(criteria);

        verify(connectionsMapper).search(
                eq(100),
                eq(200),
                eq("customer"),
                eq("ContainerAllocationManagement"),
                eq(""),
                eq(false)
        );
    }

    @Test
    void searchConnectionDetails_withNamePattern_appendsPercent() {
        ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                ConnectionType.CUSTOMER,
                ModuleType.ContainerAllocationManagement,
                100,
                200,
                "test",
                false
        );

        when(connectionsMapper.search(anyInt(), anyInt(), anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(Collections.emptyList());

        uut.searchConnectionDetails(criteria);

        verify(connectionsMapper).search(
                eq(100),
                eq(200),
                eq("customer"),
                eq("ContainerAllocationManagement"),
                eq("test%"),
                eq(false)
        );
    }

    @Test
    void searchConnectionDetails_withNullNamePattern_passesNull() {
        ConnectionsSearchCriteria criteria = new ConnectionsSearchCriteria(
                ConnectionType.CUSTOMER,
                ModuleType.ContainerAllocationManagement,
                100,
                200,
                null,
                false
        );

        when(connectionsMapper.search(anyInt(), anyInt(), anyString(), anyString(), isNull(), anyBoolean()))
                .thenReturn(Collections.emptyList());

        uut.searchConnectionDetails(criteria);

        verify(connectionsMapper).search(
                eq(100),
                eq(200),
                eq("customer"),
                eq("ContainerAllocationManagement"),
                isNull(),
                eq(false)
        );
    }

    // ========== Tests for insert() (existing coverage verification) ==========

    @Test
    void insert_withValidConnectionDetails_insertsConnection() {
        ConnectionDetails connectionDetails = new ConnectionDetails(100, 200);
        connectionDetails.setModule("CAM");

        uut.insert(connectionDetails);

        verify(connectionsMapper, times(1)).insert(connectionDetails);
    }

    @Test
    void insert_withNullConnectionDetails_passesToMapper() {
        uut.insert(null);

        verify(connectionsMapper, times(1)).insert(null);
    }

    // ========== Combined integration-style tests ==========

    @Test
    void allMethods_workTogetherInSequence() {
        // Insert
        ConnectionDetails connectionDetails = new ConnectionDetails(100, 200);
        connectionDetails.setModule("CAM");
        connectionDetails.setType(ConnectionType.CUSTOMER);
        
        uut.insert(connectionDetails);

        // Check if exists
        when(connectionsMapper.getConnectionsCount("CAM", ConnectionType.CUSTOMER, 100, 200))
                .thenReturn(1);
        
        boolean exists = uut.foundConnectionInDB("CAM", ConnectionType.CUSTOMER, 100, 200);
        assertTrue(exists);

        // Get connections
        when(connectionsMapper.getConnections("customer", 100))
                .thenReturn(Arrays.asList(connectionDetails));
        
        List<ConnectionDetails> connections = uut.getConnections(ConnectionType.CUSTOMER, 100);
        assertNotNull(connections);
        assertEquals(1, connections.size());

        // Delete
        uut.delete(connectionDetails);

        // Verify all calls
        verify(connectionsMapper, times(1)).insert(connectionDetails);
        verify(connectionsMapper, times(1)).getConnectionsCount("CAM", ConnectionType.CUSTOMER, 100, 200);
        verify(connectionsMapper, times(1)).getConnections("customer", 100);
        verify(connectionsMapper, times(1)).delete(connectionDetails);
    }
}
