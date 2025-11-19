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

    private OptionalValidation createTestEntry(final String id) {
        return OptionalValidation.builder()
                .hashKey(id)
                .inttraCompanyId(1)
                .moduleType(ModuleType.Booking)
                .ruleName("Test")
                .build();
    }
}
