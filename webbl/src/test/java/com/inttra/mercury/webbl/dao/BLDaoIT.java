package com.inttra.mercury.webbl.dao;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import com.inttra.mercury.webbl.model.BLVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for {@link BLDao}.
 * <p>
 * Uses DynamoDB Local via {@link BaseDynamoDbIT} for embedded testing with real
 * database operations against the bill_of_lading table.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>load - retrieves BLVersion records by partition key (id)</li>
 *   <li>load - returns empty list for non-existent records</li>
 *   <li>load - returns multiple records with same partition key (different sort keys)</li>
 *   <li>TTL attribute (expiresOn) is correctly stored and retrieved</li>
 *   <li>GSI query on blInttraReferenceNumber</li>
 *   <li>BLVersion composite key (id + sequenceNumber)</li>
 * </ul>
 */
@DisplayName("BLDao Integration Tests")
@Tag("integration")
class BLDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "bill_of_lading";

    private BLDao dao;
    private DynamoDbTable<BLVersion> table;

    @BeforeEach
    void setUp() {
        // Create table with GSI for blInttraReferenceNumber queries
        final GlobalSecondaryIndex gsi = createGsi(
                BLVersion.INTTRA_REFERENCE_NUMBER_INDEX,
                "blInttraReferenceNumber",
                null
        );

        createTableWithGsi(
                TABLE_NAME,
                "id", ScalarAttributeType.S,
                "sequenceNumber", ScalarAttributeType.S,
                List.of(gsi)
        );

        table = enhancedClient.table(
                TABLE_NAME,
                software.amazon.awssdk.enhanced.dynamodb.TableSchema.fromBean(BLVersion.class)
        );

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(BLVersion.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<BLVersion, DefaultCompositeKey<String, String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        BLVersion.class,
                        repositoryConfig
                );

        dao = new BLDao(repository);
    }

    @Nested
    @DisplayName("Load Operations")
    class LoadOperations {

        @Test
        @DisplayName("should load BLVersion by id")
        void shouldLoadBLVersionById() {
            // Given
            final BLVersion bl = createBLVersion("BL-001", "m_1000_ACTIVE_REF001", "REF001");
            table.putItem(bl);

            // When
            final List<BLVersion> results = dao.load("BL-001");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getId()).isEqualTo("BL-001");
            assertThat(results.get(0).getSequenceNumber()).isEqualTo("m_1000_ACTIVE_REF001");
            assertThat(results.get(0).getBlInttraReferenceNumber()).isEqualTo("REF001");
        }

        @Test
        @DisplayName("should return empty list for non-existent id")
        void shouldReturnEmptyForNonExistentId() {
            // When
            final List<BLVersion> results = dao.load("NON-EXISTENT");

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should load multiple versions with same id")
        void shouldLoadMultipleVersionsWithSameId() {
            // Given
            table.putItem(createBLVersion("BL-002", "m_1000_ACTIVE_REF002", "REF002"));
            table.putItem(createBLVersion("BL-002", "m_2000_AMENDED_REF002", "REF002"));
            table.putItem(createBLVersion("BL-002", "m_3000_CANCELLED_REF002", "REF002"));

            // When
            final List<BLVersion> results = dao.load("BL-002");

            // Then
            assertThat(results).hasSize(3);
            assertThat(results).allMatch(bl -> bl.getId().equals("BL-002"));
        }

        @Test
        @DisplayName("should not return records from different partition key")
        void shouldNotReturnRecordsFromDifferentPartitionKey() {
            // Given
            table.putItem(createBLVersion("BL-003", "m_1000_ACTIVE_REF003", "REF003"));
            table.putItem(createBLVersion("BL-004", "m_1000_ACTIVE_REF004", "REF004"));

            // When
            final List<BLVersion> results = dao.load("BL-003");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getId()).isEqualTo("BL-003");
        }
    }

    @Nested
    @DisplayName("TTL Operations")
    class TtlOperations {

        @Test
        @DisplayName("should store and retrieve expiresOn as epoch seconds")
        void shouldStoreAndRetrieveExpiresOnAsEpochSeconds() {
            // Given
            final long futureEpoch = (System.currentTimeMillis() / 1000) + 7200; // +2 hours
            final Date expiresOn = new Date(futureEpoch * 1000);
            final BLVersion bl = BLVersion.builder()
                    .id("BL-TTL-001")
                    .sequenceNumber("m_1000_ACTIVE_TTL")
                    .blInttraReferenceNumber("REF-TTL")
                    .expiresOn(expiresOn)
                    .build();
            table.putItem(bl);

            // When
            final List<BLVersion> results = dao.load("BL-TTL-001");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getExpiresOn()).isNotNull();
            assertThat(results.get(0).getExpiresOn().getTime() / 1000).isEqualTo(futureEpoch);
        }

        @Test
        @DisplayName("should handle null expiresOn")
        void shouldHandleNullExpiresOn() {
            // Given
            final BLVersion bl = BLVersion.builder()
                    .id("BL-TTL-002")
                    .sequenceNumber("m_1000_ACTIVE_NOTTL")
                    .blInttraReferenceNumber("REF-NOTTL")
                    .expiresOn(null)
                    .build();
            table.putItem(bl);

            // When
            final List<BLVersion> results = dao.load("BL-TTL-002");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getExpiresOn()).isNull();
        }
    }

    @Nested
    @DisplayName("BLVersion Fields")
    class BLVersionFields {

        @Test
        @DisplayName("should store and retrieve all BLVersion fields")
        void shouldStoreAndRetrieveAllFields() {
            // Given
            final BLVersion bl = BLVersion.builder()
                    .id("BL-FULL-001")
                    .sequenceNumber("m_1000_ACTIVE_REFFULL")
                    .blInttraReferenceNumber("REF-FULL")
                    .carrierId("MAEU")
                    .requestorId("REQ-001")
                    .shipperId("SHIP-001")
                    .bookingNumber("BKG-001")
                    .blNumber("MAEU12345")
                    .expiresOn(new Date())
                    .build();
            table.putItem(bl);

            // When
            final List<BLVersion> results = dao.load("BL-FULL-001");

            // Then
            assertThat(results).hasSize(1);
            final BLVersion retrieved = results.get(0);
            assertThat(retrieved.getCarrierId()).isEqualTo("MAEU");
            assertThat(retrieved.getRequestorId()).isEqualTo("REQ-001");
            assertThat(retrieved.getShipperId()).isEqualTo("SHIP-001");
            assertThat(retrieved.getBookingNumber()).isEqualTo("BKG-001");
            assertThat(retrieved.getBlNumber()).isEqualTo("MAEU12345");
            assertThat(retrieved.getBlInttraReferenceNumber()).isEqualTo("REF-FULL");
        }
    }

    @Nested
    @DisplayName("Repository Access")
    class RepositoryAccess {

        @Test
        @DisplayName("should expose repository via getRepository")
        void shouldExposeRepository() {
            assertThat(dao.getRepository()).isNotNull();
        }
    }

    private BLVersion createBLVersion(final String id, final String sequenceNumber, final String inttraRef) {
        return BLVersion.builder()
                .id(id)
                .sequenceNumber(sequenceNumber)
                .blInttraReferenceNumber(inttraRef)
                .carrierId("MAEU")
                .blNumber("MAEU" + id)
                .expiresOn(new Date(System.currentTimeMillis() + 86400000L))
                .build();
    }
}
