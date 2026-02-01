package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConnectionsAuditTrailDao - Unit Tests")
class ConnectionsAuditTrailDaoUnitTest {

    private static final String TEST_AUDIT_TRAIL_ID = "audit-trail-123";
    private static final String TEST_SEQUENCE = "seq-001";
    private static final String TEST_CREATED_BY = "test-user";

    @Mock
    private DatabaseRepository<ConnectionsAuditTrail, DefaultCompositeKey<String, String>> repository;

    @Captor
    private ArgumentCaptor<QuerySpec> querySpecCaptor;

    @Captor
    private ArgumentCaptor<DefaultCompositeKey<String, String>> compositeKeyCaptor;

    private ConnectionsAuditTrailDao dao;

    @BeforeEach
    void setUp() {
        dao = new ConnectionsAuditTrailDao(repository);
    }

    // ========== Constructor Tests ==========

    @Test
    @DisplayName("constructor - with null repository - should throw IllegalArgumentException")
    void constructor_withNullRepository_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new ConnectionsAuditTrailDao(null)
        );
        
        assertEquals("repository must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("constructor - with valid repository - should create instance")
    void constructor_withValidRepository_shouldCreateInstance() {
        ConnectionsAuditTrailDao newDao = new ConnectionsAuditTrailDao(repository);
        
        assertNotNull(newDao);
    }

    // ========== getConnectionsAuditTrail Tests ==========

    @Test
    @DisplayName("getConnectionsAuditTrail - with null auditTrailId - should throw IllegalArgumentException")
    void getConnectionsAuditTrail_withNullAuditTrailId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.getConnectionsAuditTrail(null, Feature.CONNECTION_RULE_UPDATES)
        );
        
        assertEquals("auditTrailId must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with null feature - should throw IllegalArgumentException")
    void getConnectionsAuditTrail_withNullFeature_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.getConnectionsAuditTrail(TEST_AUDIT_TRAIL_ID, null)
        );
        
        assertEquals("feature must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with valid parameters - should return filtered results")
    void getConnectionsAuditTrail_withValidParameters_shouldReturnFilteredResults() {
        ConnectionsAuditTrail trail1 = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        ConnectionsAuditTrail trail2 = createTestAuditTrail(Feature.CARRIER_CONNECTIONS_UPDATES);
        ConnectionsAuditTrail trail3 = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        
        List<ConnectionsAuditTrail> allResults = Arrays.asList(trail1, trail2, trail3);
        when(repository.query(any(QuerySpec.class))).thenReturn(allResults);
        
        List<ConnectionsAuditTrail> result = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(trail1));
        assertTrue(result.contains(trail3));
        verify(repository, times(1)).query(querySpecCaptor.capture());
        
        QuerySpec capturedSpec = querySpecCaptor.getValue();
        assertNotNull(capturedSpec);
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with no matching feature - should return empty list")
    void getConnectionsAuditTrail_withNoMatchingFeature_shouldReturnEmptyList() {
        ConnectionsAuditTrail trail1 = createTestAuditTrail(Feature.CARRIER_CONNECTIONS_UPDATES);
        ConnectionsAuditTrail trail2 = createTestAuditTrail(Feature.LOA_UPDATES);
        
        List<ConnectionsAuditTrail> allResults = Arrays.asList(trail1, trail2);
        when(repository.query(any(QuerySpec.class))).thenReturn(allResults);
        
        List<ConnectionsAuditTrail> result = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with null results from repository - should return empty list")
    void getConnectionsAuditTrail_withNullResultsFromRepository_shouldReturnEmptyList() {
        when(repository.query(any(QuerySpec.class))).thenReturn(null);
        
        List<ConnectionsAuditTrail> result = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with empty results from repository - should return empty list")
    void getConnectionsAuditTrail_withEmptyResultsFromRepository_shouldReturnEmptyList() {
        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());
        
        List<ConnectionsAuditTrail> result = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with null items in results - should filter them out")
    void getConnectionsAuditTrail_withNullItemsInResults_shouldFilterThemOut() {
        ConnectionsAuditTrail trail1 = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        ConnectionsAuditTrail trail2 = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        
        List<ConnectionsAuditTrail> allResults = Arrays.asList(trail1, null, trail2, null);
        when(repository.query(any(QuerySpec.class))).thenReturn(allResults);
        
        List<ConnectionsAuditTrail> result = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(trail1));
        assertTrue(result.contains(trail2));
    }

    @Test
    @DisplayName("getConnectionsAuditTrail - with all features - should test each feature type")
    void getConnectionsAuditTrail_withAllFeatures_shouldTestEachFeatureType() {
        ConnectionsAuditTrail trail1 = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        ConnectionsAuditTrail trail2 = createTestAuditTrail(Feature.CARRIER_CONNECTIONS_UPDATES);
        ConnectionsAuditTrail trail3 = createTestAuditTrail(Feature.LOA_UPDATES);
        ConnectionsAuditTrail trail4 = createTestAuditTrail(Feature.ENABLE_CONNECTION_RULE);
        
        List<ConnectionsAuditTrail> allResults = Arrays.asList(trail1, trail2, trail3, trail4);
        when(repository.query(any(QuerySpec.class))).thenReturn(allResults);
        
        // Test CONNECTION_RULE_UPDATES
        List<ConnectionsAuditTrail> result1 = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CONNECTION_RULE_UPDATES
        );
        assertEquals(1, result1.size());
        assertEquals(Feature.CONNECTION_RULE_UPDATES, result1.get(0).getFeature());
        
        // Test CARRIER_CONNECTIONS_UPDATES
        List<ConnectionsAuditTrail> result2 = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.CARRIER_CONNECTIONS_UPDATES
        );
        assertEquals(1, result2.size());
        assertEquals(Feature.CARRIER_CONNECTIONS_UPDATES, result2.get(0).getFeature());
        
        // Test LOA_UPDATES
        List<ConnectionsAuditTrail> result3 = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.LOA_UPDATES
        );
        assertEquals(1, result3.size());
        assertEquals(Feature.LOA_UPDATES, result3.get(0).getFeature());
        
        // Test ENABLE_CONNECTION_RULE
        List<ConnectionsAuditTrail> result4 = dao.getConnectionsAuditTrail(
            TEST_AUDIT_TRAIL_ID, 
            Feature.ENABLE_CONNECTION_RULE
        );
        assertEquals(1, result4.size());
        assertEquals(Feature.ENABLE_CONNECTION_RULE, result4.get(0).getFeature());
    }

    // ========== save Tests ==========

    @Test
    @DisplayName("save - with null audit trail - should throw IllegalArgumentException")
    void save_withNullAuditTrail_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.save(null)
        );
        
        assertEquals("connectionsAuditTrail must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("save - with valid audit trail - should save and return")
    void save_withValidAuditTrail_shouldSaveAndReturn() {
        ConnectionsAuditTrail auditTrail = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        when(repository.save(auditTrail)).thenReturn(auditTrail);
        
        ConnectionsAuditTrail result = dao.save(auditTrail);
        
        assertNotNull(result);
        assertEquals(auditTrail, result);
        verify(repository, times(1)).save(auditTrail);
    }

    @Test
    @DisplayName("save - with complete audit trail data - should save all fields")
    void save_withCompleteAuditTrailData_shouldSaveAllFields() {
        ConnectionsAuditTrail auditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId(TEST_AUDIT_TRAIL_ID)
                .sequence(TEST_SEQUENCE)
                .feature(Feature.CONNECTION_RULE_UPDATES)
                .createdDate(OffsetDateTime.now())
                .createdBy(TEST_CREATED_BY)
                .updates(Collections.emptyList())
                .build();
        
        when(repository.save(auditTrail)).thenReturn(auditTrail);
        
        ConnectionsAuditTrail result = dao.save(auditTrail);
        
        assertNotNull(result);
        assertEquals(TEST_AUDIT_TRAIL_ID, result.getAuditTrailId());
        assertEquals(TEST_SEQUENCE, result.getSequence());
        assertEquals(Feature.CONNECTION_RULE_UPDATES, result.getFeature());
        assertEquals(TEST_CREATED_BY, result.getCreatedBy());
        verify(repository, times(1)).save(auditTrail);
    }

    // ========== delete Tests ==========

    @Test
    @DisplayName("delete - with null audit trail - should throw IllegalArgumentException")
    void delete_withNullAuditTrail_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.delete(null)
        );
        
        assertEquals("connectionsAuditTrail must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("delete - with null auditTrailId - should throw IllegalArgumentException")
    void delete_withNullAuditTrailId_shouldThrowIllegalArgumentException() {
        ConnectionsAuditTrail auditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId(null)
                .sequence(TEST_SEQUENCE)
                .feature(Feature.CONNECTION_RULE_UPDATES)
                .build();
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.delete(auditTrail)
        );
        
        assertEquals("auditTrailId and sequence must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("delete - with null sequence - should throw IllegalArgumentException")
    void delete_withNullSequence_shouldThrowIllegalArgumentException() {
        ConnectionsAuditTrail auditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId(TEST_AUDIT_TRAIL_ID)
                .sequence(null)
                .feature(Feature.CONNECTION_RULE_UPDATES)
                .build();
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.delete(auditTrail)
        );
        
        assertEquals("auditTrailId and sequence must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("delete - with both null auditTrailId and sequence - should throw IllegalArgumentException")
    void delete_withBothNullAuditTrailIdAndSequence_shouldThrowIllegalArgumentException() {
        ConnectionsAuditTrail auditTrail = ConnectionsAuditTrail.builder()
                .auditTrailId(null)
                .sequence(null)
                .feature(Feature.CONNECTION_RULE_UPDATES)
                .build();
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.delete(auditTrail)
        );
        
        assertEquals("auditTrailId and sequence must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("delete - with valid audit trail - should delete by composite key")
    void delete_withValidAuditTrail_shouldDeleteByCompositeKey() {
        ConnectionsAuditTrail auditTrail = createTestAuditTrail(Feature.CONNECTION_RULE_UPDATES);
        
        dao.delete(auditTrail);
        
        verify(repository, times(1)).deleteById(compositeKeyCaptor.capture());
        
        DefaultCompositeKey<String, String> capturedKey = compositeKeyCaptor.getValue();
        assertNotNull(capturedKey);
        assertEquals(TEST_AUDIT_TRAIL_ID, capturedKey.getPartitionKey());
        assertEquals(TEST_SEQUENCE, capturedKey.getSortKey());
    }

    @Test
    @DisplayName("delete - with different sequences - should delete with correct keys")
    void delete_withDifferentSequences_shouldDeleteWithCorrectKeys() {
        String sequence1 = "seq-001";
        String sequence2 = "seq-002";
        
        ConnectionsAuditTrail auditTrail1 = ConnectionsAuditTrail.builder()
                .auditTrailId(TEST_AUDIT_TRAIL_ID)
                .sequence(sequence1)
                .feature(Feature.CONNECTION_RULE_UPDATES)
                .build();
        
        ConnectionsAuditTrail auditTrail2 = ConnectionsAuditTrail.builder()
                .auditTrailId(TEST_AUDIT_TRAIL_ID)
                .sequence(sequence2)
                .feature(Feature.CARRIER_CONNECTIONS_UPDATES)
                .build();
        
        dao.delete(auditTrail1);
        dao.delete(auditTrail2);
        
        verify(repository, times(2)).deleteById(compositeKeyCaptor.capture());
        
        List<DefaultCompositeKey<String, String>> capturedKeys = compositeKeyCaptor.getAllValues();
        assertEquals(2, capturedKeys.size());
        assertEquals(sequence1, capturedKeys.get(0).getSortKey());
        assertEquals(sequence2, capturedKeys.get(1).getSortKey());
    }

    // ========== Helper Methods ==========

    private ConnectionsAuditTrail createTestAuditTrail(Feature feature) {
        return ConnectionsAuditTrail.builder()
                .auditTrailId(TEST_AUDIT_TRAIL_ID)
                .sequence(TEST_SEQUENCE)
                .feature(feature)
                .createdDate(OffsetDateTime.now())
                .createdBy(TEST_CREATED_BY)
                .build();
    }
}
