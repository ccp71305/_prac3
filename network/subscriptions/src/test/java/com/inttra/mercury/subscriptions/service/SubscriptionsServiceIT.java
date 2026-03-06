package com.inttra.mercury.subscriptions.service;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import org.mockito.Mockito;


import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;

@DisplayName("SubscriptionsService Integration Tests")
@Tag("integration")
class SubscriptionsServiceIT extends BaseDynamoDbIT {
    // Mock ParameterStoreLookup for tests
    static class TestParameterStoreLookup extends ParameterStoreLookup {
        @Override
        public String lookup(String parameterName) {
            return parameterName;
        }
    }

    private static final String TABLE_NAME = "subscriptions";
    private SubscriptionsService service;
    private SubscriptionsDao subscriptionsDao;
    private NetworkParticipantReadService networkParticipantService;
    private final InttraPrincipal testActor;
    private AuditTrailService auditTrailService;

    {
        testActor = new InttraPrincipal();
        testActor.setId("test-user-id");
        testActor.setPrincipalType("TEST");
        testActor.setChannel("IT");
    }

    @BeforeEach
    void setupTable() {
        // Define all GSIs from Subscription model
        List<GlobalSecondaryIndex> gsis = new ArrayList<>();
        Map<String, ScalarAttributeType> gsiAttrTypes = new HashMap<>();

        // inttra_company_id_module_index
        gsis.add(GlobalSecondaryIndex.builder()
            .indexName("inttra_company_id_module_index")
            .keySchema(Arrays.asList(
                KeySchemaElement.builder().attributeName("inttraCompanyId").keyType("HASH").build(),
                KeySchemaElement.builder().attributeName("moduleType").keyType("RANGE").build()
            ))
            .projection(Projection.builder().projectionType(ProjectionType.KEYS_ONLY).build())
            .build());
        gsiAttrTypes.put("inttraCompanyId", ScalarAttributeType.N);
        gsiAttrTypes.put("moduleType", ScalarAttributeType.S);

        // edi_id_module_index
        gsis.add(GlobalSecondaryIndex.builder()
            .indexName("edi_id_module_index")
            .keySchema(Arrays.asList(
                KeySchemaElement.builder().attributeName("ediId").keyType("HASH").build(),
                KeySchemaElement.builder().attributeName("moduleType").keyType("RANGE").build()
            ))
            .projection(Projection.builder().projectionType(ProjectionType.KEYS_ONLY).build())
            .build());
        gsiAttrTypes.put("ediId", ScalarAttributeType.S);

        // ftp_id_module_index
        gsis.add(GlobalSecondaryIndex.builder()
            .indexName("ftp_id_module_index")
            .keySchema(Arrays.asList(
                KeySchemaElement.builder().attributeName("ftpId").keyType("HASH").build(),
                KeySchemaElement.builder().attributeName("moduleType").keyType("RANGE").build()
            ))
            .projection(Projection.builder().projectionType(ProjectionType.KEYS_ONLY).build())
            .build());
        gsiAttrTypes.put("ftpId", ScalarAttributeType.S);

        // module_index
        gsis.add(GlobalSecondaryIndex.builder()
            .indexName("module_index")
            .keySchema(List.of(
                KeySchemaElement.builder().attributeName("moduleType").keyType("HASH").build()
            ))
            .projection(Projection.builder().projectionType(ProjectionType.ALL).build())
            .build());

        createTableWithGsi(
            TABLE_NAME,
            "hashKey", ScalarAttributeType.S,
            null, null,
            gsis,
            gsiAttrTypes
        );

        // Setup test repository and DAO
        DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
            .domainType(Subscription.class)
            .isFindAllUnpaginatedScanEnabled(false)
            .build();

        EnhancedDynamoRepository<Subscription, DefaultPartitionKey<String>> repository =
            new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                Subscription.class,
                repositoryConfig);

        SubscriptionConfig subscriptionConfig = new SubscriptionConfig();
        subscriptionConfig.setSaltKey("test-salt");
        subscriptionConfig.setPasswordKey("test-password");

        ParameterStoreLookup parameterStoreLookup = new TestParameterStoreLookup();

        subscriptionsDao = new SubscriptionsDao(
            repository,
            subscriptionConfig,
            parameterStoreLookup
        );

        // Setup mock NetworkParticipantReadService
        networkParticipantService = Mockito.mock(NetworkParticipantReadService.class);
        // Setup mock AuditTrailService
        auditTrailService = Mockito.mock(AuditTrailService.class);
        Mockito.doNothing().when(auditTrailService).addAuditTrails(Mockito.anyList());
        // Setup service with real DAO and mock service
        service = new SubscriptionsService(subscriptionsDao, null, networkParticipantService,auditTrailService);
    }

    @Nested
    class CrudTests {
        @Test
        void shouldCreateAndFindByHashKey() throws IllegalAccessException {
            Subscription sub = Subscription.builder()
                .hashKey("sub-1")
                .inttraCompanyId(1001)
                .ediId("edi-1")
                .ftpId("ftp-1")
                .moduleType(ModuleType.Booking)
                .name("TestSub")
                .actions(new ArrayList<>())
                .build();
            service.createOrUpdate(testActor, sub);
            Optional<Subscription> found = service.findByHashKey("sub-1");
            assertThat(found).isPresent();
            assertThat(found.get().getInttraCompanyId()).isEqualTo(1001);
            assertThat(found.get().getModuleType()).isEqualTo(com.inttra.mercury.subscriptions.model.ModuleType.Booking);
        }

        @Test
        void shouldDeleteAndNotExist() throws IllegalAccessException {
            Subscription sub = Subscription.builder()
                .hashKey("sub-del")
                .inttraCompanyId(2002)
                .moduleType(ModuleType.ShippingInstruction)
                .actions(new ArrayList<>())
                .build();
            service.createOrUpdate(testActor, sub);
            assertThat(service.findByHashKey("sub-del")).isPresent();
            service.deleteSubscriptionById(testActor, "sub-del");
            assertThat(service.findByHashKey("sub-del")).isNotPresent();
        }
    }

    @Nested
    class GsiQueryTests {
        @Test
        void shouldQueryByInttraCompanyIdAndModuleType() throws IllegalAccessException {
            List<Subscription> entries = new ArrayList<>();
            for (int i = 0; i < 30; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("company-sub-" + i)
                    .inttraCompanyId(1001)
                    .moduleType(ModuleType.Booking)
                    .ediId("edi-" + i)
                    .ftpId("ftp-" + i)
                    .name("CompanyTest" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                entries.add(sub);
            }
            // Add distractors with same partition key but different module type
            for (int i = 0; i < 7; i++) {
                Subscription distractor = Subscription.builder()
                    .hashKey("company-sub-diff-" + i)
                    .inttraCompanyId(1001)
                    .moduleType(ModuleType.ShippingInstruction)
                    .ediId("edi-x-" + i)
                    .ftpId("ftp-x-" + i)
                    .name("CompanyDiff" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, distractor);

            }
            List<Subscription> found = service.findSubscription(1001, ModuleType.Booking, true);
            List<String> expectedKeys = entries.stream().map(Subscription::getHashKey).toList();
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();
            // Ensure only Booking moduleType is returned
            assertThat(found).allMatch(s -> s.getModuleType() == ModuleType.Booking);
            // Ensure no extra results leak from same partition key with different moduleType
            assertThat(found).hasSize(entries.size());
            // Ensure exact match of keys regardless of order
            assertThat(actualKeys).containsExactlyInAnyOrder(expectedKeys.toArray(new String[0]));
        }

        @Test
        void shouldQueryByEdiIdAndModuleType() throws IllegalAccessException {
            List<Subscription> entries = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("edi-sub-" + i)
                    .ediId("edi-lookup")
                    .moduleType(ModuleType.ShippingInstruction)
                    .inttraCompanyId(2002)
                    .ftpId("ftp-" + i)
                    .name("EdiTest" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                entries.add(sub);
            }
            List<Subscription> found = service.findSubscription("edi-lookup", ModuleType.ShippingInstruction, true);
            List<String> expectedKeys = entries.stream().map(Subscription::getHashKey).toList();
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();
            assertThat(actualKeys).containsAll(expectedKeys);
        }

        @Test
        void shouldQueryByFtpIdAndModuleType() throws IllegalAccessException {
            List<Subscription> entries = new ArrayList<>();
            for (int i = 0; i < 15; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("ftp-sub-" + i)
                    .ftpId("ftp-lookup")
                    .moduleType(ModuleType.ShippingInstruction)
                    .inttraCompanyId(3003)
                    .ediId("edi-" + i)
                    .name("FtpTest" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                entries.add(sub);
            }
            List<Subscription> found = service.findSubscriptionbyFtpId("ftp-lookup", ModuleType.ShippingInstruction, true);
            List<String> expectedKeys = entries.stream().map(Subscription::getHashKey).toList();
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();
            assertThat(actualKeys).containsAll(expectedKeys);
        }

        @Test
        void shouldQueryByModuleType() throws IllegalAccessException {
            List<Subscription> entries = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("mod-sub-" + i)
                    .moduleType(ModuleType.ShippingInstruction)
                    .inttraCompanyId(4004)
                    .ediId("edi-" + i)
                    .ftpId("ftp-" + i)
                    .name("ModTest" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                entries.add(sub);
            }
            List<Subscription> found = service.findAllSubscriptions(ModuleType.ShippingInstruction);
            List<String> expectedKeys = entries.stream().map(Subscription::getHashKey).toList();
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();
            assertThat(actualKeys).containsAll(expectedKeys);
        }

        @Test
        void shouldExportByInttraCompanyIdAndModuleTypeAndIsChildIncluded() throws IllegalAccessException {
            int companyId = 802441;
            // Seed Booking entries for companyId
            List<Subscription> bookings = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("export-book-" + i)
                    .inttraCompanyId(companyId)
                    .moduleType(ModuleType.Booking)
                    .ediId("edi-eb-" + i)
                    .ftpId("ftp-eb-" + i)
                    .name("ExportBook" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                bookings.add(sub);
            }
            // Add related company Booking entries
            List<Integer> relatedCompanyIds = Arrays.asList(802442, 802443);
            List<Subscription> relatedBookings = new ArrayList<>();
            for (int relId : relatedCompanyIds) {
                Subscription sub = Subscription.builder()
                    .hashKey("export-book-rel-" + relId)
                    .inttraCompanyId(relId)
                    .moduleType(ModuleType.Booking)
                    .ediId("edi-eb-rel-" + relId)
                    .ftpId("ftp-eb-rel-" + relId)
                    .name("ExportBookRel" + relId)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                relatedBookings.add(sub);
            }
            // Add distractors (different moduleType)
            for (int i = 0; i < 3; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("export-diff-" + i)
                    .inttraCompanyId(companyId)
                    .moduleType(ModuleType.ShippingInstruction)
                    .ediId("edi-diff-" + i)
                    .ftpId("ftp-diff-" + i)
                    .name("ExportDiff" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
            }
            // Build search attribute as per API
            SubscriptionSearchAttributes search = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(companyId)
                .module(ModuleType.Booking)
                .isChildIncluded(true)
                .relatedCompanyIds(relatedCompanyIds)
                .build();

            Set<Subscription> found = service.getSubscriptionExportHashValues(search);
            List<String> expectedKeys = new ArrayList<>();
            expectedKeys.addAll(bookings.stream().map(Subscription::getHashKey).toList());
            expectedKeys.addAll(relatedBookings.stream().map(Subscription::getHashKey).toList());
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();
            // Only Booking moduleType and correct company IDs
            assertThat(found).allMatch(s -> s.getModuleType() == ModuleType.Booking && (s.getInttraCompanyId() == companyId || relatedCompanyIds.contains(s.getInttraCompanyId())));
            assertThat(actualKeys).containsExactlyInAnyOrder(expectedKeys.toArray(new String[0]));
        }

        @Test
        void shouldSearchByInttraCompanyIdAndModuleTypeUsingSortKeyCondition() throws IllegalAccessException {
            int companyId = 7777;
            // Seed expected Booking entries for companyId
            List<Subscription> bookings = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                Subscription sub = Subscription.builder()
                    .hashKey("search-sub-book-" + i)
                    .inttraCompanyId(companyId)
                    .moduleType(ModuleType.Booking)
                    .ediId("edi-b-" + i)
                    .ftpId("ftp-b-" + i)
                    .name("SearchBook" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, sub);
                bookings.add(sub);
            }

            // Add distractors with same partition key but different module type
            for (int i = 0; i < 5; i++) {
                Subscription distractor = Subscription.builder()
                    .hashKey("search-sub-si-" + i)
                    .inttraCompanyId(companyId)
                    .moduleType(ModuleType.ShippingInstruction)
                    .ediId("edi-s-" + i)
                    .ftpId("ftp-s-" + i)
                    .name("SearchSI" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, distractor);
            }

            // Add other company items (should not be returned)
            for (int i = 0; i < 3; i++) {
                Subscription other = Subscription.builder()
                    .hashKey("search-sub-other-" + i)
                    .inttraCompanyId(8888)
                    .moduleType(ModuleType.Booking)
                    .ediId("edi-o-" + i)
                    .ftpId("ftp-o-" + i)
                    .name("SearchOther" + i)
                    .actions(new ArrayList<>())
                    .build();
                service.createOrUpdate(testActor, other);
            }

            // Execute search with both companyId and moduleType
            SubscriptionSearchAttributes search = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(companyId)
                .module(ModuleType.Booking)
                .isChildIncluded(false)
                .build();

            Subscriptions result = service.searchSubscriptions(search);
            List<Subscription> found = result.getResults();

            List<String> expectedKeys = bookings.stream().map(Subscription::getHashKey).toList();
            List<String> actualKeys = found.stream().map(Subscription::getHashKey).toList();

            // Validate proper sort key use (no SI records leaked, only Booking)
            assertThat(found).allMatch(s -> s.getModuleType() == ModuleType.Booking && s.getInttraCompanyId() == companyId);
            assertThat(found).hasSize(bookings.size());
            assertThat(actualKeys).containsExactlyInAnyOrder(expectedKeys.toArray(new String[0]));
        }
    }

    @Nested
    class BatchTests {
        // Batch operations are not directly supported by SubscriptionsService; skip or implement using createOrUpdate in a loop if needed
    }

    @Nested
    class EdgeCases {
        @ParameterizedTest
        @ValueSource(strings = {"non-existent"})
        void shouldReturnEmptyForMissingId(String id) {
            assertThat(service.findByHashKey(id)).isNotPresent();
        }

        @Test
        void shouldReturnEmptyForMissingGsiQuery() {
            List<Subscription> result = service.findSubscription(9999, ModuleType.Booking, true);
            assertThat(result).isEmpty();
        }
    }
}
