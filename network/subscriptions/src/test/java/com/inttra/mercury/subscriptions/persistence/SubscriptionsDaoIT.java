package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import org.junit.jupiter.api.AfterEach;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SubscriptionsDao Integration Tests")
@Tag("integration")
class SubscriptionsDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "Subscription";
    private static final String MODULE_INDEX = Subscription.SUBSCRIPTION_MODULE_INDEX;
    private static final String COMPANY_INDEX = Subscription.SUBSCRIPTION_MODULE_COMPANY_ID_INDEX;
    private static final String EDI_INDEX = Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX;
    private static final String FTP_INDEX = Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX;

    private SubscriptionsDao subscriptionsDao;
    private DynamoDbTable<Subscription> table;

    @BeforeEach
    void setUp() {
        // Build GSIs used by SubscriptionsDao
        final GlobalSecondaryIndex moduleGsi = GlobalSecondaryIndex.builder()
                .indexName(MODULE_INDEX)
                .keySchema(
                        KeySchemaElement.builder().attributeName("moduleType").keyType(KeyType.HASH).build()
                )
                .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                .build();

        final GlobalSecondaryIndex companyGsi = GlobalSecondaryIndex.builder()
                .indexName(COMPANY_INDEX)
                .keySchema(
                        KeySchemaElement.builder().attributeName("inttraCompanyId").keyType(KeyType.HASH).build(),
                        KeySchemaElement.builder().attributeName("moduleType").keyType(KeyType.RANGE).build()
                )
                .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                .build();

        final GlobalSecondaryIndex ediGsi = GlobalSecondaryIndex.builder()
                .indexName(EDI_INDEX)
                .keySchema(
                        KeySchemaElement.builder().attributeName("ediId").keyType(KeyType.HASH).build()
                )
                .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                .build();

        final GlobalSecondaryIndex ftpGsi = GlobalSecondaryIndex.builder()
                .indexName(FTP_INDEX)
                .keySchema(
                        KeySchemaElement.builder().attributeName("ftpId").keyType(KeyType.HASH).build()
                )
                .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
                .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
                .build();

    // Manually create table with correct attribute types (inttraCompanyId is numeric) without modifying shared BaseDynamoDbIT
        // TODO in dynamo-integration-test BaseDynamoIT --> infer Attribute type rather than using ScalarAttributeType.S
    dynamoDbClient.createTable(CreateTableRequest.builder()
        .tableName(TABLE_NAME)
        .keySchema(KeySchemaElement.builder().attributeName("hashKey").keyType(KeyType.HASH).build())
        .attributeDefinitions(
            AttributeDefinition.builder().attributeName("hashKey").attributeType(ScalarAttributeType.S).build(),
            AttributeDefinition.builder().attributeName("moduleType").attributeType(ScalarAttributeType.S).build(),
            AttributeDefinition.builder().attributeName("inttraCompanyId").attributeType(ScalarAttributeType.N).build(),
            AttributeDefinition.builder().attributeName("ediId").attributeType(ScalarAttributeType.S).build(),
            AttributeDefinition.builder().attributeName("ftpId").attributeType(ScalarAttributeType.S).build()
        )
        .globalSecondaryIndexes(moduleGsi, companyGsi, ediGsi, ftpGsi)
        .provisionedThroughput(ProvisionedThroughput.builder().readCapacityUnits(5L).writeCapacityUnits(5L).build())
        .build());

        // Create Enhanced Client table reference
        table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(Subscription.class));

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(Subscription.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<Subscription, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<Subscription, DefaultPartitionKey<String>>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        Subscription.class,
                        repositoryConfig
                );

        // Provide a lightweight ParameterStoreLookup stub for tests (avoids calling real SSM)
        // Provide test encryption configuration & stubbed parameter store values so Encryptor can be constructed
        final SubscriptionConfig testConfig = new SubscriptionConfig();
        testConfig.setPasswordKey("/test/subscriptions/password");
        testConfig.setSaltKey("/test/subscriptions/salt");

        final ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup() {
            @Override
            public String lookup(String parameterName) {
                if ("/test/subscriptions/password".equals(parameterName)) {
                    return "TestPassword123!"; // dummy strong-ish password
                }
                if ("/test/subscriptions/salt".equals(parameterName)) {
                    return "TestSaltValue"; // short salt; Encryptor will hex it
                }
                return "unused"; // default fallback
            }
        };

        subscriptionsDao = new SubscriptionsDao(repository, testConfig, parameterStoreLookup);
    }

    @AfterEach
    void tearDownTable() {
        try {
            dynamoDbClient.deleteTable(r -> r.tableName(TABLE_NAME));
        } catch (ResourceNotFoundException ignored) {
            // already deleted
        }
    }

    @Nested
    class BasicCrud {

        @Test
        void shouldSaveAndRetrieveById() {
            final Subscription s = createTestSubscription("SUB-001", ModuleType.ShippingInstruction, 1001, "EDI-1", "FTP-1");
            final Subscription saved = subscriptionsDao.save(s);

            assertThat(saved).isNotNull();
            final Optional<Subscription> retrieved = subscriptionsDao.findById(saved.getHashKey());
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEdiId()).isEqualTo("EDI-1");
        }

        @Test
        void shouldDeleteByHashKey() {
            final Subscription s = createTestSubscription("SUB-DELETE-001", ModuleType.ShippingInstruction, 2002, "EDI-DEL", "FTP-DEL");
            final Subscription saved = subscriptionsDao.save(s);
            assertThat(subscriptionsDao.findById(saved.getHashKey())).isPresent();

            subscriptionsDao.deleteByHashKey(saved.getHashKey());
            assertThat(subscriptionsDao.findById(saved.getHashKey())).isEmpty();
        }
    }

    @Nested
    class QueryByIndex {

        @Test
        void shouldFindByModuleAndCompanyId() {
            final Subscription s1 = createTestSubscription("SUB-C1-001", ModuleType.ShippingInstruction, 3001, "EDI-C1-1", "FTP-C1-1");
            final Subscription s2 = createTestSubscription("SUB-C1-002", ModuleType.ShippingInstruction, 3001, "EDI-C1-2", "FTP-C1-2");
            final Subscription s3 = createTestSubscription("SUB-C2-001", ModuleType.Booking, 3002, "EDI-C2-1", "FTP-C2-1");

            subscriptionsDao.save(s1);
            subscriptionsDao.save(s2);
            subscriptionsDao.save(s3);

            final List<Subscription> results = subscriptionsDao.findByModuleAndCompanyId(ModuleType.ShippingInstruction, 3001, true);
            assertThat(results).isNotEmpty();
            assertThat(results).size().isGreaterThanOrEqualTo(2);
        }

        @Test
        void shouldSearchByEdiId() {
            final Subscription s = createTestSubscription("SUB-EDI-001", ModuleType.TxReport, 4001, "EDI-SEARCH", "FTP-X");
            subscriptionsDao.save(s);

            final List<Subscription> results = subscriptionsDao.findByEdiId(ModuleType.TxReport, "EDI-SEARCH", true);
            assertThat(results).isNotEmpty();
            assertThat(results.get(0).getHashKey()).isNotNull();
        }

        @Test
        void shouldSearchByFtpId() {
            final Subscription s = createTestSubscription("SUB-FTP-001", ModuleType.TxReport, 5001, "EDI-X", "FTP-SEARCH");
            subscriptionsDao.save(s);

            final List<Subscription> results = subscriptionsDao.findByFtpId(ModuleType.TxReport, "FTP-SEARCH", true);
            assertThat(results).isNotEmpty();
        }
    }

    @Nested
    class ExportAndSearch {

        @Test
        void shouldExecuteSearchAndExportFlow() {
            final Subscription s1 = createTestSubscription("SUB-EXP-001", ModuleType.Booking, 6001, "EDI-EXP-1", "FTP-EXP-1");
            final Subscription s2 = createTestSubscription("SUB-EXP-002", ModuleType.Booking, 6001, "EDI-EXP-2", "FTP-EXP-2");
            subscriptionsDao.save(s1);
            subscriptionsDao.save(s2);

            final SubscriptionSearchAttributes search = SubscriptionSearchAttributes.builder()
                    .inttraCompanyId(6001)
                    .module(ModuleType.Booking)
                    .offset(0)
                    .build();

            final Subscriptions exportHashes = subscriptionsDao.searchSubscriptions(search);
            assertThat(exportHashes).isNotNull();
            assertThat(exportHashes.getResults()).size().isGreaterThanOrEqualTo(2);

            final Subscriptions details = subscriptionsDao.getSubscriptionDetailsForExport(exportHashes.getResults(), search);
            assertThat(details.getResults()).size().isGreaterThanOrEqualTo(2);
        }

        @Test
        @DisplayName("should export hash values for 300 subscriptions with 200 related companies and measure time")
        void shouldExportHashValuesForLargeCompanySetAndMeasureTime() {
            // Create 300 subscriptions with distinct company IDs 1000..1299, all Booking module
            final int total = 300;
            final int baseCompany = 1000;
            for (int i = 0; i < total; i++) {
                final int companyId = baseCompany + i;
                final String id = String.format("SUB-LARGE-%03d", i);
                final Subscription s = createTestSubscription(id, ModuleType.Booking, companyId, "EDI-L" + i, "FTP-L" + i);
                subscriptionsDao.save(s);
            }

            // Build search: pick inttraCompanyId = baseCompany (1000) and 200 related company ids (1001..1200)
            final List<Integer> related = IntStream.range(baseCompany + 1, baseCompany + 1 + 200)
                    .boxed().collect(Collectors.toList());

            final SubscriptionSearchAttributes search = SubscriptionSearchAttributes.builder()
                    .inttraCompanyId(baseCompany)
                    .relatedCompanyIds(related)
                    .isChildIncluded(true)
                    .module(ModuleType.Booking)
                    .offset(0)
                    .build();

            final int expectedCompanies = 1 + related.size(); // 1 + 200 = 201

            final long start = System.nanoTime();
            final List<Subscription> results = subscriptionsDao.getSubscriptionExportHashValues(search);
            final long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            System.out.println("getSubscriptionExportHashValues elapsed ms: " + elapsedMs);

            // We created one subscription per company ID in the created range, so expect one per requested company
            assertThat(results).isNotNull();
            assertThat(results).hasSize(expectedCompanies);
        }

        @Test
        @DisplayName("should export hash values for 300 subscriptions with related companies (no module) and measure time")
        void shouldExportHashValuesForLargeCompanySetNoModuleAndMeasureTime() {
            // Create 300 subscriptions with distinct company IDs 2000..2299, mixed modules
            final int total = 300;
            final int baseCompany = 2000;
            for (int i = 0; i < total; i++) {
                final int companyId = baseCompany + i;
                final String id = String.format("SUB-LARGE-NO-M-%03d", i);
                // Alternate module types so module is not provided in search
                final ModuleType module = (i % 2 == 0) ? ModuleType.Booking : ModuleType.ShippingInstruction;
                final Subscription s = createTestSubscription(id, module, companyId, "EDI-NM" + i, "FTP-NM" + i);
                subscriptionsDao.save(s);
            }

            // Build search: pick inttraCompanyId = baseCompany (2000) and 200 related company ids (2001..2200)
            final List<Integer> related = IntStream.range(baseCompany + 1, baseCompany + 1 + 200)
                    .boxed().collect(Collectors.toList());

            final SubscriptionSearchAttributes search = SubscriptionSearchAttributes.builder()
                    .inttraCompanyId(baseCompany)
                    .relatedCompanyIds(related)
                    .isChildIncluded(true)
                    .offset(0)
                    .build();

            final int expectedCompanies = 1 + related.size(); // 201

            final long start = System.nanoTime();
            final List<Subscription> results = subscriptionsDao.getSubscriptionExportHashValues(search);
            final long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            System.out.println("getSubscriptionExportHashValues (no module) elapsed ms: " + elapsedMs);

            assertThat(results).isNotNull();
            assertThat(results).hasSize(expectedCompanies);
        }
    }

    // Helper factory
    private Subscription createTestSubscription(String id, ModuleType module, int companyId, String ediId, String ftpId) {
        return Subscription.builder()
                .hashKey(id)
                .moduleType(module)
                .inttraCompanyId(companyId)
                .ediId(ediId)
                .ftpId(ftpId)
                .name("Test Sub " + id)
                .activeFlag(true)
                .build();
    }
}
