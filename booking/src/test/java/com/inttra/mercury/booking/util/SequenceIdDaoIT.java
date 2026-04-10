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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link SequenceIdDao}.
 * Uses DynamoDB Local (embedded) via {@link BaseDynamoDbIT}.
 */
@DisplayName("SequenceIdDao Integration Tests")
@Tag("integration")
class SequenceIdDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "SequenceId";

    private SequenceIdDao dao;
    private EnhancedDynamoRepository<SequenceId, DefaultPartitionKey<String>> repository;

    @BeforeEach
    void setUp() {
        createTable(TABLE_NAME, SequenceId.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(SequenceId.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                SequenceId.class,
                repositoryConfig
        );

        dao = new SequenceIdDao(repository);
    }

    private SequenceId buildSequenceId(String keyId, Long id) {
        return new SequenceId(keyId, id);
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save and retrieve a SequenceId entity")
        void shouldSaveAndRetrieve() {
            SequenceId seq = buildSequenceId("booking-seq-001", 100L);

            dao.save(seq);

            Optional<SequenceId> found = dao.findByKeyId("booking-seq-001");
            assertThat(found).isPresent();
            assertThat(found.get().getKeyId()).isEqualTo("booking-seq-001");
            assertThat(found.get().getId()).isEqualTo(100L);
        }

        @Test
        @DisplayName("should auto-increment version on initial save")
        void shouldAutoIncrementVersionOnSave() {
            SequenceId seq = buildSequenceId("version-test-001", 1L);

            dao.save(seq);

            Optional<SequenceId> found = dao.findByKeyId("version-test-001");
            assertThat(found).isPresent();
            // @DynamoDbVersionAttribute starts at 1 on first save
            assertThat(found.get().getVersion()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("should increment version on update")
        void shouldIncrementVersionOnUpdate() {
            SequenceId seq = buildSequenceId("update-test-001", 50L);
            dao.save(seq);

            Optional<SequenceId> saved = dao.findByKeyId("update-test-001");
            assertThat(saved).isPresent();
            assertThat(saved.get().getVersion()).isEqualTo(1L);

            // Update the id value
            SequenceId toUpdate = saved.get();
            toUpdate.setId(51L);
            dao.update(toUpdate);

            Optional<SequenceId> updated = dao.findByKeyId("update-test-001");
            assertThat(updated).isPresent();
            assertThat(updated.get().getId()).isEqualTo(51L);
            assertThat(updated.get().getVersion()).isEqualTo(2L);
        }

        @Test
        @DisplayName("should increment version on each successive update")
        void shouldIncrementVersionOnEachUpdate() {
            SequenceId seq = buildSequenceId("multi-update-001", 1L);
            dao.save(seq);

            // Perform multiple updates
            for (int i = 1; i <= 3; i++) {
                Optional<SequenceId> current = dao.findByKeyId("multi-update-001");
                assertThat(current).isPresent();
                current.get().setId((long) (i + 1));
                dao.update(current.get());
            }

            Optional<SequenceId> final_ = dao.findByKeyId("multi-update-001");
            assertThat(final_).isPresent();
            assertThat(final_.get().getId()).isEqualTo(4L);
            // Initial save (version 1) + 3 updates = version 4
            assertThat(final_.get().getVersion()).isEqualTo(4L);
        }
    }

    @Nested
    @DisplayName("FindByKeyId Operations")
    class FindByKeyIdOperations {

        @Test
        @DisplayName("should find existing entity by key ID")
        void shouldFindExistingByKeyId() {
            dao.save(buildSequenceId("find-test-001", 200L));

            Optional<SequenceId> found = dao.findByKeyId("find-test-001");
            assertThat(found).isPresent();
            assertThat(found.get().getKeyId()).isEqualTo("find-test-001");
            assertThat(found.get().getId()).isEqualTo(200L);
        }

        @Test
        @DisplayName("should return empty for non-existent key ID")
        void shouldReturnEmptyForNonExistent() {
            Optional<SequenceId> found = dao.findByKeyId("non-existent-key");
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("FindAll Operations")
    class FindAllOperations {

        @Test
        @DisplayName("should find all saved entities")
        void shouldFindAllSavedEntities() {
            dao.save(buildSequenceId("all-test-001", 1L));
            dao.save(buildSequenceId("all-test-002", 2L));
            dao.save(buildSequenceId("all-test-003", 3L));

            List<SequenceId> all = dao.findAllWithReadConsistency();
            assertThat(all).hasSizeGreaterThanOrEqualTo(3);
            assertThat(all).extracting(SequenceId::getKeyId)
                    .contains("all-test-001", "all-test-002", "all-test-003");
        }

        @Test
        @DisplayName("should return empty list when no entities exist")
        void shouldReturnEmptyWhenNoEntities() {
            List<SequenceId> all = dao.findAllWithReadConsistency();
            assertThat(all).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete existing entity")
        void shouldDeleteExistingEntity() {
            SequenceId seq = buildSequenceId("delete-test-001", 300L);
            dao.save(seq);

            // Read back to get version for deletion
            Optional<SequenceId> saved = dao.findByKeyId("delete-test-001");
            assertThat(saved).isPresent();

            dao.delete(saved.get());

            Optional<SequenceId> found = dao.findByKeyId("delete-test-001");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should not affect other entities when deleting one")
        void shouldNotAffectOtherEntities() {
            dao.save(buildSequenceId("keep-me-001", 1L));
            dao.save(buildSequenceId("delete-me-001", 2L));

            Optional<SequenceId> toDelete = dao.findByKeyId("delete-me-001");
            assertThat(toDelete).isPresent();
            dao.delete(toDelete.get());

            assertThat(dao.findByKeyId("keep-me-001")).isPresent();
            assertThat(dao.findByKeyId("delete-me-001")).isEmpty();
        }
    }
}
