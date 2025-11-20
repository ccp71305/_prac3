package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ConnectionsAuditTrailDao Integration Tests")
@Tag("integration")
class ConnectionsAuditTrailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "connections_auditTrail";

    private ConnectionsAuditTrailDao dao;
    private DynamoDbTable<ConnectionsAuditTrail> table;

    @BeforeEach
    void setUp() {
        table = createTable(TABLE_NAME, ConnectionsAuditTrail.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(ConnectionsAuditTrail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<ConnectionsAuditTrail, DefaultCompositeKey<String, String>> repository =
                new EnhancedDynamoRepository<>(dynamoDbClient, enhancedClient, TABLE_NAME, ConnectionsAuditTrail.class, repositoryConfig);

        dao = new ConnectionsAuditTrailDao(repository);
    }

    @Nested
    class CrudOperations {

        @Test
        void shouldSaveAndQuery() {
            final ConnectionsAuditTrail entry = createTestEntry("audit1", "seq1", Feature.CONNECTION_RULE_UPDATES);
            final ConnectionsAuditTrail saved = dao.save(entry);

            assertThat(saved).isNotNull();

            final List<ConnectionsAuditTrail> found = dao.getConnectionsAuditTrail("audit1", Feature.CONNECTION_RULE_UPDATES);
            assertThat(found).isNotEmpty();
            assertThat(found.get(0).getAuditTrailId()).isEqualTo("audit1");
        }

        @Test
        void shouldDeleteSuccessfully() {
            final ConnectionsAuditTrail entry = createTestEntry("audit2", "seq2", Feature.CONNECTION_RULE_UPDATES);
            final ConnectionsAuditTrail saved = dao.save(entry);
            
            List<ConnectionsAuditTrail> found = dao.getConnectionsAuditTrail("audit2", Feature.CONNECTION_RULE_UPDATES);
            assertThat(found).isNotEmpty();

            dao.delete(saved);
            found = dao.getConnectionsAuditTrail("audit2", Feature.CONNECTION_RULE_UPDATES);
            assertThat(found).isEmpty();
        }
    }

    private ConnectionsAuditTrail createTestEntry(final String auditTrailId, final String sequence, final Feature feature) {
        return ConnectionsAuditTrail.builder()
                .auditTrailId(auditTrailId)
                .sequence(sequence)
                .feature(feature)
                .createdDate(OffsetDateTime.now())
                .createdBy("test")
                .build();
    }
}
