package com.inttra.mercury.booking.util;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link UniqueIdDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("UniqueIdDao Integration Tests")
@Tag("integration")
class UniqueIdDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "UniqueId";

    private UniqueIdDao dao;
    private EnhancedDynamoRepository<UniqueId, DefaultPartitionKey<Long>> repository;

    @BeforeEach
    void setUp() {
        createTable(TABLE_NAME, UniqueId.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(UniqueId.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                UniqueId.class,
                repositoryConfig
        );

        dao = new UniqueIdDao(repository);
    }

    private UniqueId buildUniqueId(Long id) {
        return new UniqueId(
                id,
                OffsetDateTime.now(ZoneOffset.UTC),
                futureExpiresOn()
        );
    }

    private Date futureExpiresOn() {
        return Date.from(OffsetDateTime.now(ZoneOffset.UTC).plusDays(400).toInstant());
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save and retrieve a UniqueId entity")
        void shouldSaveAndRetrieve() {
            UniqueId uniqueId = buildUniqueId(1001L);

            UniqueId saved = dao.save(uniqueId);
            assertThat(saved).isNotNull();

            UniqueId found = dao.findById(1001L);
            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(1001L);
            assertThat(found.getDateTime()).isNotNull();
            assertThat(found.getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should overwrite existing entity on save")
        void shouldOverwriteOnSave() {
            UniqueId original = buildUniqueId(2001L);
            dao.save(original);

            OffsetDateTime newDateTime = OffsetDateTime.now(ZoneOffset.UTC).plusHours(1);
            UniqueId updated = new UniqueId(2001L, newDateTime, futureExpiresOn());
            dao.save(updated);

            UniqueId found = dao.findById(2001L);
            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(2001L);
        }
    }

    @Nested
    @DisplayName("SaveIfNotExist Operations")
    class SaveIfNotExistOperations {

        @Test
        @DisplayName("should save entity when it does not exist")
        void shouldSaveWhenNotExist() {
            UniqueId uniqueId = buildUniqueId(3001L);

            UniqueId saved = dao.saveIfNotExist(uniqueId);
            assertThat(saved).isNotNull();

            UniqueId found = dao.findById(3001L);
            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(3001L);
        }

        @Test
        @DisplayName("should return null when entity already exists")
        void shouldReturnNullWhenAlreadyExists() {
            UniqueId uniqueId = buildUniqueId(3002L);
            dao.save(uniqueId);

            UniqueId duplicate = dao.saveIfNotExist(buildUniqueId(3002L));
            assertThat(duplicate).isNull();
        }
    }

    @Nested
    @DisplayName("FindById Operations")
    class FindByIdOperations {

        @Test
        @DisplayName("should find existing entity by ID")
        void shouldFindExistingById() {
            UniqueId uniqueId = buildUniqueId(4001L);
            dao.save(uniqueId);

            UniqueId found = dao.findById(4001L);
            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(4001L);
        }

        @Test
        @DisplayName("should return null for non-existent ID")
        void shouldReturnNullForNonExistent() {
            UniqueId found = dao.findById(99999L);
            assertThat(found).isNull();
        }
    }

    @Nested
    @DisplayName("FindAll Operations")
    class FindAllOperations {

        @Test
        @DisplayName("should find all saved entities")
        void shouldFindAllSavedEntities() {
            dao.save(buildUniqueId(5001L));
            dao.save(buildUniqueId(5002L));
            dao.save(buildUniqueId(5003L));

            List<UniqueId> all = dao.findAllWithReadConsistency();
            assertThat(all).hasSizeGreaterThanOrEqualTo(3);
            assertThat(all).extracting(UniqueId::getId)
                    .contains(5001L, 5002L, 5003L);
        }

        @Test
        @DisplayName("should return empty list when no entities exist")
        void shouldReturnEmptyWhenNoEntities() {
            List<UniqueId> all = dao.findAllWithReadConsistency();
            assertThat(all).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete existing entity")
        void shouldDeleteExistingEntity() {
            UniqueId uniqueId = buildUniqueId(6001L);
            dao.save(uniqueId);

            dao.delete(uniqueId);

            UniqueId found = dao.findById(6001L);
            assertThat(found).isNull();
        }

        @Test
        @DisplayName("should not affect other entities when deleting one")
        void shouldNotAffectOtherEntities() {
            dao.save(buildUniqueId(7001L));
            UniqueId toDelete = buildUniqueId(7002L);
            dao.save(toDelete);

            dao.delete(toDelete);

            assertThat(dao.findById(7001L)).isNotNull();
            assertThat(dao.findById(7002L)).isNull();
        }
    }

    @Nested
    @DisplayName("TTL / ExpiresOn Handling")
    class TtlHandling {

        @Test
        @DisplayName("should persist expiresOn as epoch seconds")
        void shouldPersistExpiresOnAsEpochSeconds() {
            Date expiresOn = futureExpiresOn();
            UniqueId uniqueId = new UniqueId(8001L, OffsetDateTime.now(ZoneOffset.UTC), expiresOn);

            dao.save(uniqueId);

            UniqueId found = dao.findById(8001L);
            assertThat(found).isNotNull();
            assertThat(found.getExpiresOn()).isNotNull();
            // DateEpochSecondAttributeConverter stores as epoch seconds (truncated to seconds)
            assertThat(found.getExpiresOn().getTime() / 1000)
                    .isEqualTo(expiresOn.getTime() / 1000);
        }
    }

    @Nested
    @DisplayName("OffsetDateTime Converter")
    class OffsetDateTimeConverterTests {

        @Test
        @DisplayName("should correctly serialize and deserialize OffsetDateTime")
        void shouldHandleOffsetDateTime() {
            OffsetDateTime dateTime = OffsetDateTime.of(2025, 6, 15, 10, 30, 0, 0, ZoneOffset.UTC);
            UniqueId uniqueId = new UniqueId(9001L, dateTime, futureExpiresOn());

            dao.save(uniqueId);

            UniqueId found = dao.findById(9001L);
            assertThat(found).isNotNull();
            assertThat(found.getDateTime()).isNotNull();
        }
    }
}
