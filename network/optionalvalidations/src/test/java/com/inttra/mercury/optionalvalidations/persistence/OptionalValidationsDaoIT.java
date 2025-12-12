package com.inttra.mercury.optionalvalidations.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.ArrayList;

@DisplayName("OptionalValidationsDao Integration Tests")
@Tag("integration")
class OptionalValidationsDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "optionalvalidations";

    private OptionalValidationsDao dao;
    private DynamoDbTable<OptionalValidation> table;

    @BeforeEach
    void setUp() {
        table = createTable(TABLE_NAME, OptionalValidation.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(OptionalValidation.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<OptionalValidation, DefaultPartitionKey<String>> repository =
            new EnhancedDynamoRepository<>(dynamoDbClient, enhancedClient, TABLE_NAME, OptionalValidation.class, repositoryConfig);

        dao = new OptionalValidationsDao(repository);
    }

    @Nested
    class CrudOperations {

        @Test
        void shouldSaveAndFindByHashKey() {
            final OptionalValidation def = createTestEntry("code1");
            final OptionalValidation saved = dao.save(def);

            assertThat(saved).isNotNull();

            final OptionalValidation found = dao.findByHashKey(saved.getHashKey());
            assertThat(found).isNotNull();
            assertThat(found.getHashKey()).isEqualTo(saved.getHashKey());
        }

        @Test
        void shouldDeleteAndNotExist() {
            final OptionalValidation def = createTestEntry("toDelete");
            final OptionalValidation saved = dao.save(def);
            assertThat(dao.findByHashKey(saved.getHashKey())).isNotNull();

            dao.deleteByHashKey(saved.getHashKey());
            assertThat(dao.findByHashKey(saved.getHashKey())).isNull();
        }
    }

    @Test
    @DisplayName("should batch get >100 items via GSI KEYS_ONLY")
    void shouldBatchGetMoreThan100Items() {
        final int total = 120;
        List<OptionalValidation> entries = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            OptionalValidation entry = OptionalValidation.builder()
                    .hashKey("batchKey" + i)
                    .inttraCompanyId(12345)
                    .moduleType(ModuleType.Booking)
                    .ruleName("BatchTest" + i)
                    .activeFlag(i % 2 == 0)
                    .build();
            entries.add(entry);
        }
        // Save entries individually (batchSave not supported with @DynamoDbVersionAttribute)
        for (OptionalValidation entry : entries) {
            dao.save(entry);
        }

        // Query by moduleType and inttraCompanyId (should trigger GSI KEYS_ONLY)
        List<OptionalValidation> results = dao.findByModuleAndCompanyId(ModuleType.Booking, 12345, true);
        assertThat(results).hasSize(total);
        // Assert all expected keys are present in results
        List<String> expectedKeys = entries.stream()
            .map(OptionalValidation::getHashKey)
            .collect(java.util.stream.Collectors.toList());
        List<String> actualKeys = results.stream()
            .map(OptionalValidation::getHashKey)
            .collect(java.util.stream.Collectors.toList());
        assertThat(actualKeys).containsExactlyInAnyOrderElementsOf(expectedKeys);
    }

    private OptionalValidation createTestEntry(final String id) {
        return OptionalValidation.builder()
                .hashKey(id)
                .inttraCompanyId(1)
                .moduleType(ModuleType.Booking)
                .ruleName("Test")
                .build();
    }
}
