package com.inttra.mercury.booking.carrierspotrates.dao;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link SpotRatesToInttraRefDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("SpotRatesToInttraRefDao Integration Tests")
@Tag("integration")
class SpotRatesToInttraRefDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "SpotRatesToInttraRefDetail";

    private SpotRatesToInttraRefDao dao;
    private EnhancedDynamoRepository<SpotRatesToInttraRefDetail, DefaultPartitionKey<String>> repository;

    @BeforeEach
    void setUp() {
        final GlobalSecondaryIndex spotRateIdGsi = createGsi(
                SpotRatesToInttraRefDetail.SPOT_RATE_ID_INDEX, "spotRateId", null);
        final GlobalSecondaryIndex inttraRefGsi = createGsi(
                SpotRatesToInttraRefDetail.INTTRA_REFERENCE_INDEX, "inttraReference", null);

        createTableWithGsi(
                TABLE_NAME,
                "spotRateLinkKey", ScalarAttributeType.S,
                null, null,
                List.of(spotRateIdGsi, inttraRefGsi)
        );

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(SpotRatesToInttraRefDetail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                SpotRatesToInttraRefDetail.class,
                repositoryConfig
        );

        dao = new SpotRatesToInttraRefDao(repository);
    }

    private String randomKey() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date futureExpiresOn() {
        return Date.from(OffsetDateTime.now(ZoneOffset.UTC).plusDays(400).toInstant());
    }

    private SpotRatesToInttraRefDetail buildDetail(String linkKey, String spotRateId,
                                                    String inttraRef, String carrierId) {
        return SpotRatesToInttraRefDetail.builder()
                .spotRateLinkKey(linkKey)
                .spotRateId(spotRateId)
                .inttraReference(inttraRef)
                .carrierId(carrierId)
                .priceId("PRICE-001")
                .expiresOn(futureExpiresOn())
                .build();
    }

    private Audit buildAudit() {
        return Audit.builder()
                .createdBy("test-user")
                .createdDateUtc(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    @Nested
    @DisplayName("Save and Find by Hash Key")
    class FindByHashKeyTests {

        @Test
        @DisplayName("should save and find by hash key with consistent read")
        void shouldSaveAndFindByHashKey() {
            String linkKey = randomKey();
            SpotRatesToInttraRefDetail detail = buildDetail(linkKey, "SR-001", "REF-001", "CARRIER-1");

            dao.save(detail);

            List<SpotRatesToInttraRefDetail> results = dao.findByHashKey(linkKey);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getSpotRateLinkKey()).isEqualTo(linkKey);
            assertThat(results.get(0).getSpotRateId()).isEqualTo("SR-001");
            assertThat(results.get(0).getInttraReference()).isEqualTo("REF-001");
        }

        @Test
        @DisplayName("should return empty list for non-existent key")
        void shouldReturnEmptyForNonExistentKey() {
            List<SpotRatesToInttraRefDetail> results = dao.findByHashKey("non-existent");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by INTTRA Reference (GSI)")
    class FindByInttraReferenceTests {

        @Test
        @DisplayName("should find by INTTRA reference via GSI and return all for same link key")
        void shouldFindByInttraReference() {
            String linkKey = randomKey();
            SpotRatesToInttraRefDetail detail = buildDetail(linkKey, "SR-002", "INTTRA-REF-001", "CARRIER-2");
            dao.save(detail);

            List<SpotRatesToInttraRefDetail> results = dao.findByInttraReference("INTTRA-REF-001");

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getSpotRateLinkKey()).isEqualTo(linkKey);
            assertThat(results.get(0).getInttraReference()).isEqualTo("INTTRA-REF-001");
        }

        @Test
        @DisplayName("should return empty list for non-existent INTTRA reference")
        void shouldReturnEmptyForNonExistentRef() {
            List<SpotRatesToInttraRefDetail> results = dao.findByInttraReference("NO-SUCH-REF");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("SaveSpotRatesToInttraRef method")
    class SaveSpotRatesToInttraRefTests {

        @Test
        @DisplayName("should save via saveSpotRatesToInttraRef and be retrievable by INTTRA reference")
        void shouldSaveAndRetrieveByInttraRef() {
            Audit audit = buildAudit();
            String inttraRef = "REF-" + randomKey();
            String spotRateId = "SR-" + randomKey();

            dao.saveSpotRatesToInttraRef(inttraRef, audit, spotRateId, "CARRIER-3", "PRICE-X");

            List<SpotRatesToInttraRefDetail> results = dao.findByInttraReference(inttraRef);
            assertThat(results).hasSize(1);

            SpotRatesToInttraRefDetail found = results.get(0);
            assertThat(found.getInttraReference()).isEqualTo(inttraRef);
            assertThat(found.getSpotRateId()).isEqualTo(spotRateId);
            assertThat(found.getCarrierId()).isEqualTo("CARRIER-3");
            assertThat(found.getPriceId()).isEqualTo("PRICE-X");
            assertThat(found.getExpiresOn()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Direct Save")
    class DirectSaveTests {

        @Test
        @DisplayName("should save entity and return it")
        void shouldSaveAndReturnEntity() {
            String linkKey = randomKey();
            SpotRatesToInttraRefDetail detail = buildDetail(linkKey, "SR-D", "REF-D", "CARRIER-D");

            SpotRatesToInttraRefDetail saved = dao.save(detail);

            assertThat(saved).isNotNull();
            assertThat(saved.getSpotRateLinkKey()).isEqualTo(linkKey);

            List<SpotRatesToInttraRefDetail> found = dao.findByHashKey(linkKey);
            assertThat(found).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Key Generation and Audit Round-Trip")
    class KeyGenerationAndAuditTests {

        /**
         * Verifies that calcRandomUUID() in the DAO generates a valid 32-char hex key
         * and that saveSpotRatesToInttraRef() persists audit data correctly as native Map.
         * This replaces the @DynamoDBAutoGeneratedKey annotation from SDK 1.x.
         */
        @Test
        @DisplayName("should auto-generate key via saveSpotRatesToInttraRef and round-trip audit")
        void shouldAutoGenerateKeyAndRoundTripAudit() {
            Audit audit = Audit.builder()
                    .createdBy("link-user")
                    .createdById("link-uid-456")
                    .createdByType("API")
                    .createdByFullName("Link User Full")
                    .createdByChannel("PORTAL")
                    .createdDateUtc(OffsetDateTime.now(ZoneOffset.UTC))
                    .build();

            String inttraRef = "REF-AUTO-" + randomKey();
            String spotRateId = "SR-AUTO-" + randomKey();

            dao.saveSpotRatesToInttraRef(inttraRef, audit, spotRateId, "CARRIER-AUTO", "PRICE-AUTO");

            List<SpotRatesToInttraRefDetail> results = dao.findByInttraReference(inttraRef);
            assertThat(results).hasSize(1);

            SpotRatesToInttraRefDetail found = results.get(0);
            // Verify auto-generated key format (32-char hex, no dashes)
            assertThat(found.getSpotRateLinkKey()).isNotNull();
            assertThat(found.getSpotRateLinkKey()).hasSize(32).matches("[a-f0-9]{32}");

            // Verify audit round-trip
            assertThat(found.getAudit()).isNotNull();
            assertThat(found.getAudit().getCreatedBy()).isEqualTo("link-user");
            assertThat(found.getAudit().getCreatedById()).isEqualTo("link-uid-456");
            assertThat(found.getAudit().getCreatedByType()).isEqualTo("API");
            assertThat(found.getAudit().getCreatedByFullName()).isEqualTo("Link User Full");
            assertThat(found.getAudit().getCreatedByChannel()).isEqualTo("PORTAL");
        }

        @Test
        @DisplayName("should generate unique keys for multiple saves")
        void shouldGenerateUniqueKeysForMultipleSaves() {
            Audit audit = buildAudit();

            String inttraRef1 = "REF-UNQ-1-" + randomKey();
            String inttraRef2 = "REF-UNQ-2-" + randomKey();

            dao.saveSpotRatesToInttraRef(inttraRef1, audit, "SR-1", "CARRIER-UNQ", "PRICE-1");
            dao.saveSpotRatesToInttraRef(inttraRef2, audit, "SR-2", "CARRIER-UNQ", "PRICE-2");

            List<SpotRatesToInttraRefDetail> r1 = dao.findByInttraReference(inttraRef1);
            List<SpotRatesToInttraRefDetail> r2 = dao.findByInttraReference(inttraRef2);

            assertThat(r1).hasSize(1);
            assertThat(r2).hasSize(1);
            // Keys should be different (auto-generated independently)
            assertThat(r1.get(0).getSpotRateLinkKey()).isNotEqualTo(r2.get(0).getSpotRateLinkKey());
        }
    }
}
