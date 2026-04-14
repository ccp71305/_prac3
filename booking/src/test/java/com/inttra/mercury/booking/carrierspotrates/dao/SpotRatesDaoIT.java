package com.inttra.mercury.booking.carrierspotrates.dao;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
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
 * Integration tests for {@link SpotRatesDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("SpotRatesDao Integration Tests")
@Tag("integration")
class SpotRatesDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "SpotRatesDetail";

    private SpotRatesDao dao;
    private EnhancedDynamoRepository<SpotRatesDetail, DefaultPartitionKey<String>> repository;

    @BeforeEach
    void setUp() {
        final GlobalSecondaryIndex spotRateIdGsi = createGsi(
                SpotRatesDetail.SPOT_RATE_ID_INDEX, "spotRateId", null);

        createTableWithGsi(
                TABLE_NAME,
                "spotRateKey", ScalarAttributeType.S,
                null, null,
                List.of(spotRateIdGsi)
        );

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(SpotRatesDetail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                SpotRatesDetail.class,
                repositoryConfig
        );

        dao = new SpotRatesDao(repository);
    }

    private String randomKey() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date futureExpiresOn() {
        return Date.from(OffsetDateTime.now(ZoneOffset.UTC).plusDays(400).toInstant());
    }

    private SpotRatesDetail buildDetail(String spotRateKey, String spotRateId, String carrierId) {
        SpotRatesDetail detail = new SpotRatesDetail(spotRateKey, spotRateId, futureExpiresOn());
        detail.setCarrierId(carrierId);
        detail.setCarrierResponse("sample-response");
        return detail;
    }

    private Audit buildAudit() {
        return Audit.builder()
                .createdBy("test-user")
                .createdDateUtc(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    @Nested
    @DisplayName("Save and Find by Offer Key")
    class FindByOfferKeyTests {

        @Test
        @DisplayName("should save and find by offer key with consistent read")
        void shouldSaveAndFindByOfferKey() {
            String key = randomKey();
            SpotRatesDetail detail = buildDetail(key, "RATE-001", "CARRIER-1");

            dao.save(detail);

            List<SpotRatesDetail> results = dao.findByOfferKey(key);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getSpotRateKey()).isEqualTo(key);
            assertThat(results.get(0).getSpotRateId()).isEqualTo("RATE-001");
            assertThat(results.get(0).getCarrierId()).isEqualTo("CARRIER-1");
        }

        @Test
        @DisplayName("should return empty list for non-existent offer key")
        void shouldReturnEmptyForNonExistentKey() {
            List<SpotRatesDetail> results = dao.findByOfferKey("non-existent-key");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find by Spot Rate ID (GSI)")
    class FindBySpotRateIdTests {

        @Test
        @DisplayName("should find by spot rate ID via GSI and return all for same offer key")
        void shouldFindBySpotRateIdViaGsi() {
            String offerKey = randomKey();
            SpotRatesDetail detail = buildDetail(offerKey, "GSID-001", "CARRIER-2");
            dao.save(detail);

            List<SpotRatesDetail> results = dao.findBySpotRateId("GSID-001");

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getSpotRateKey()).isEqualTo(offerKey);
            assertThat(results.get(0).getSpotRateId()).isEqualTo("GSID-001");
        }

        @Test
        @DisplayName("should return empty list for non-existent spot rate ID")
        void shouldReturnEmptyForNonExistentSpotRateId() {
            List<SpotRatesDetail> results = dao.findBySpotRateId("non-existent-rate-id");
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("SaveSpotRates method")
    class SaveSpotRatesTests {

        @Test
        @DisplayName("should save via saveSpotRates and be retrievable by spot rate ID")
        void shouldSaveAndRetrieveViaSpotRateId() {
            Audit audit = buildAudit();
            String spotRateId = "SR-" + randomKey();

            dao.saveSpotRates("COMPANY-1", audit, "carrier-response-json", null, spotRateId);

            List<SpotRatesDetail> results = dao.findBySpotRateId(spotRateId);
            assertThat(results).hasSize(1);

            SpotRatesDetail found = results.get(0);
            assertThat(found.getCarrierId()).isEqualTo("COMPANY-1");
            assertThat(found.getCarrierResponse()).isEqualTo("carrier-response-json");
            assertThat(found.getSpotRateId()).isEqualTo(spotRateId);
            assertThat(found.getExpiresOn()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Direct Save")
    class DirectSaveTests {

        @Test
        @DisplayName("should save entity and return it")
        void shouldSaveAndReturnEntity() {
            String key = randomKey();
            SpotRatesDetail detail = buildDetail(key, "DIRECT-001", "CARRIER-D");

            SpotRatesDetail saved = dao.save(detail);

            assertThat(saved).isNotNull();
            assertThat(saved.getSpotRateKey()).isEqualTo(key);

            List<SpotRatesDetail> found = dao.findByOfferKey(key);
            assertThat(found).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Key Generation and Audit Round-Trip")
    class KeyGenerationAndAuditTests {

        /**
         * Verifies that calcRandomUUID() in the DAO generates a valid 32-char hex key
         * and that saveSpotRates() persists audit data correctly as native Map.
         * This replaces the @DynamoDBAutoGeneratedKey annotation from SDK 1.x.
         */
        @Test
        @DisplayName("should auto-generate key via saveSpotRates and round-trip audit")
        void shouldAutoGenerateKeyAndRoundTripAudit() {
            Audit audit = Audit.builder()
                    .createdBy("sr-user")
                    .createdById("sr-uid-123")
                    .createdByType("API")
                    .createdByFullName("Spot Rate User")
                    .createdByChannel("WEB")
                    .createdDateUtc(OffsetDateTime.now(ZoneOffset.UTC))
                    .lastModifiedBy("sr-modifier")
                    .build();

            String spotRateId = "SR-" + randomKey();

            dao.saveSpotRates("COMPANY-AUDIT", audit, "carrier-json", null, spotRateId);

            List<SpotRatesDetail> results = dao.findBySpotRateId(spotRateId);
            assertThat(results).hasSize(1);

            SpotRatesDetail found = results.get(0);
            // Verify auto-generated key format (32-char hex, no dashes)
            assertThat(found.getSpotRateKey()).isNotNull();
            assertThat(found.getSpotRateKey()).hasSize(32).matches("[a-f0-9]{32}");

            // Verify audit round-trip
            assertThat(found.getAudit()).isNotNull();
            assertThat(found.getAudit().getCreatedBy()).isEqualTo("sr-user");
            assertThat(found.getAudit().getCreatedById()).isEqualTo("sr-uid-123");
            assertThat(found.getAudit().getCreatedByType()).isEqualTo("API");
            assertThat(found.getAudit().getCreatedByFullName()).isEqualTo("Spot Rate User");
            assertThat(found.getAudit().getCreatedByChannel()).isEqualTo("WEB");
            assertThat(found.getAudit().getLastModifiedBy()).isEqualTo("sr-modifier");
        }

        @Test
        @DisplayName("should generate unique keys for multiple saves")
        void shouldGenerateUniqueKeysForMultipleSaves() {
            Audit audit = buildAudit();

            String spotRateId1 = "SR-MULTI-1-" + randomKey();
            String spotRateId2 = "SR-MULTI-2-" + randomKey();

            dao.saveSpotRates("COMPANY-MULTI", audit, "resp-1", null, spotRateId1);
            dao.saveSpotRates("COMPANY-MULTI", audit, "resp-2", null, spotRateId2);

            List<SpotRatesDetail> r1 = dao.findBySpotRateId(spotRateId1);
            List<SpotRatesDetail> r2 = dao.findBySpotRateId(spotRateId2);

            assertThat(r1).hasSize(1);
            assertThat(r2).hasSize(1);
            // Keys should be different (auto-generated independently)
            assertThat(r1.get(0).getSpotRateKey()).isNotEqualTo(r2.get(0).getSpotRateKey());
        }
    }
}
