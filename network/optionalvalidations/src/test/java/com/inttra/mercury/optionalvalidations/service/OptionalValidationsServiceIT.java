package com.inttra.mercury.optionalvalidations.service;

import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationDefinitionDao;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import com.inttra.mercury.auth.model.InttraPrincipal;
import static org.mockito.Mockito.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link OptionalValidationsService} using embedded DynamoDB.
 */
@DisplayName("OptionalValidationsService Integration Tests")
@Tag("integration")
class OptionalValidationsServiceIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "optionalvalidations";

    private OptionalValidationsDao validationsDao;
    private OptionalValidationDefinitionDao definitionDao;
    private OptionalValidationsService service;
    private InttraPrincipal actor;

    @BeforeEach
    void setUp() {
        // create table mapping for OptionalValidation including GSI used by queries
        final GlobalSecondaryIndex gsi = GlobalSecondaryIndex.builder()
                .indexName(OptionalValidation.getIndexName())
                .keySchema(
                        KeySchemaElement.builder().attributeName("moduleType").keyType(KeyType.HASH).build(),
                        KeySchemaElement.builder().attributeName("inttraCompanyId").keyType(KeyType.RANGE).build()
                )
                .projection(Projection.builder().projectionType(ProjectionType.KEYS_ONLY).build())
                .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                .build();

        // Create table manually with correct attribute types for GSI
        // moduleType is enum (serialized as String), inttraCompanyId is Integer (Number type)
        dynamoDbClient.createTable(builder -> builder
                .tableName(TABLE_NAME)
                .keySchema(KeySchemaElement.builder().attributeName("hashKey").keyType(KeyType.HASH).build())
                .attributeDefinitions(
                        AttributeDefinition.builder().attributeName("hashKey").attributeType(ScalarAttributeType.S).build(),
                        AttributeDefinition.builder().attributeName("moduleType").attributeType(ScalarAttributeType.S).build(),
                        AttributeDefinition.builder().attributeName("inttraCompanyId").attributeType(ScalarAttributeType.N).build()
                )
                .globalSecondaryIndexes(gsi)
                .billingMode(software.amazon.awssdk.services.dynamodb.model.BillingMode.PAY_PER_REQUEST)
        );

        // build repository and DAO instances similar to other DAO ITs
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(OptionalValidation.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<OptionalValidation, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(dynamoDbClient, enhancedClient, TABLE_NAME, OptionalValidation.class, repositoryConfig);

        validationsDao = new OptionalValidationsDao(repository);

        // For integration purposes, mock the definition DAO (MySQL-backed DAO not required for this IT)
        definitionDao = mock(OptionalValidationDefinitionDao.class);
        when(definitionDao.getOptionalValidationDefinitions()).thenReturn(Collections.emptyList());

        // create a concrete actor to satisfy audit requirements
        actor = new InttraPrincipal();
        actor.setId("999");
        actor.setPrincipalType("TEST");
        actor.setChannel("IT");

        service = new OptionalValidationsService(validationsDao, definitionDao);
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        // Delete table after each test to avoid "Cannot create preexisting table" error
        try {
            dynamoDbClient.deleteTable(builder -> builder.tableName(TABLE_NAME));
        } catch (Exception e) {
            // Ignore if table doesn't exist
        }
    }

    @Nested
    class CrudFlows {

        @Test
        void shouldCreateAndFindByHashKey() {
            final OptionalValidation ov = OptionalValidation.builder()
                    .hashKey("it-001")
                    .inttraCompanyId(1)
                    .moduleType(ModuleType.Booking)
                    .ruleName("rule-it")
                    .build();

            final OptionalValidation saved = service.createOrUpdate(actor, ov);
            assertThat(saved).isNotNull();

            final Optional<OptionalValidation> found = service.findByHashKey(saved.getHashKey());
            assertThat(found).isPresent();
            assertThat(found.get().getHashKey()).isEqualTo(saved.getHashKey());
        }

        @Test
        void shouldListByModuleAndCompany() {
            final OptionalValidation ov1 = OptionalValidation.builder()
                    .hashKey("it-101")
                    .inttraCompanyId(5)
                    .moduleType(ModuleType.Booking)
                    .ruleName("r1")
                    .build();
            ov1.setActiveFlag(true);
            
            final OptionalValidation ov2 = OptionalValidation.builder()
                    .hashKey("it-102")
                    .inttraCompanyId(5)
                    .moduleType(ModuleType.Booking)
                    .ruleName("r2")
                    .build();
            ov2.setActiveFlag(false);

            service.createOrUpdate(actor, ov1);
            service.createOrUpdate(actor, ov2);

            final List<OptionalValidation> activeOnly = service.findOptionalValidation(ModuleType.Booking, 5, false);
            assertThat(activeOnly).hasSize(1);
            assertThat(activeOnly.get(0).getHashKey()).isEqualTo("it-101");

            final List<OptionalValidation> all = service.findOptionalValidation(ModuleType.Booking, 5, true);
            assertThat(all).hasSize(2);
        }

        @Test
        void shouldDeleteByHashKey() {
            final OptionalValidation ov = OptionalValidation.builder()
                    .hashKey("it-del")
                    .inttraCompanyId(1)
                    .moduleType(ModuleType.Booking)
                    .ruleName("rdel")
                    .build();

            final OptionalValidation saved = service.createOrUpdate(actor, ov);
            assertThat(service.findByHashKey(saved.getHashKey())).isPresent();

            service.deleteOptionalValidation(saved.getHashKey());
            assertThat(service.findByHashKey(saved.getHashKey())).isEmpty();
        }
    }
}
