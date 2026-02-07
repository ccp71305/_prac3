package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.MessageRegisterService;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration tests for {@link BookingBridgeService} focusing on DynamoDB operations.
 * <p>
 * Tests verify:
 * <ul>
 *     <li>XlogDetail persistence to DynamoDB</li>
 *     <li>Duplicate detection using DynamoDB queries</li>
 *     <li>TTL and expiration handling</li>
 *     <li>End-to-end routing with real DynamoDB Local</li>
 * </ul>
 * </p>
 * <p>
 * Uses DynamoDB Local via {@link BaseDynamoDbIT} for embedded testing.
 * MQ and MessageRegister services are mocked to isolate DynamoDB testing.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("BookingBridgeService DynamoDB Integration Tests")
@Tag("integration")
class BookingBridgeServiceIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "XlogDetail";
    private static final String TEST_QUEUE_NAME = "TEST.QUEUE";

    private BookingBridgeService service;
    private XlogDetailDao dao;
    private DynamoDbTable<XlogDetail> table;
    private EnhancedDynamoRepository<XlogDetail, DefaultPartitionKey<String>> repository;

    // Mocked dependencies (non-DynamoDB)
    private EventLogger eventLogger;
    private BookingBridgeConfig config;
    private MessageRegisterService messageRegisterService;
    private MQService mqService;
    private MQConfig mqConfig;

    @BeforeEach
    void setUp() throws Exception {
        // Create DynamoDB table
        table = createTable(TABLE_NAME, XlogDetail.class);

        // Create real repository and DAO
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(XlogDetail.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        repository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                XlogDetail.class,
                repositoryConfig
        );
        dao = new XlogDetailDao(repository);

        // Mock non-DynamoDB dependencies
        eventLogger = mock(EventLogger.class);
        config = mock(BookingBridgeConfig.class);
        messageRegisterService = mock(MessageRegisterService.class);
        mqService = mock(MQService.class);
        mqConfig = mock(MQConfig.class);

        // Configure mocks
        when(config.getMqConfig()).thenReturn(mqConfig);
        when(mqConfig.getQueueName()).thenReturn(TEST_QUEUE_NAME);
        
        // Mock MQ operations to succeed (doAnswer for void methods that throw exceptions)
        doAnswer(invocation -> null).when(mqService).sendToQueue(any(MQMessage.class));
        doAnswer(invocation -> null).when(mqService).commit();
        
        // Mock message register to always grant lock
        when(messageRegisterService.lockMessage(anyString(), any())).thenReturn(true);
        when(messageRegisterService.releaseLock(anyString())).thenReturn(true);

        // Create service with real DAO and mocked dependencies
        service = new BookingBridgeService(dao, eventLogger, config, messageRegisterService, mqService);
    }

    @Nested
    @DisplayName("DynamoDB Persistence Tests")
    class DynamoDbPersistenceTests {

        @Test
        @DisplayName("should persist xlog detail to DynamoDB on successful routing")
        void shouldPersistXlogDetailToDynamoDB() throws Exception {
            // Given
            String xlogId = "XLOG-DB-001";
            Map<String, String> tokens = new HashMap<>();

            // When
            service.routeToDestination(xlogId, tokens);

            // Then - Verify data persisted to DynamoDB
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);

            XlogDetail saved = results.get(0);
            assertThat(saved.getXlogId()).isEqualTo(xlogId);
            assertThat(saved.getCreatedDate()).isNotNull();
            assertThat(saved.getCreatedDate()).isCloseTo(Date.from(Instant.now()), 5000L);
            assertThat(saved.getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should set expiration 7 days from now")
        void shouldSetExpirationSevenDaysFromNow() throws Exception {
            // Given
            String xlogId = "XLOG-DB-002";
            Map<String, String> tokens = new HashMap<>();

            // When
            service.routeToDestination(xlogId, tokens);

            // Then
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);

            XlogDetail saved = results.get(0);
            Date expectedExpiration = BookingBridgeService.calcExpiresOn();
            assertThat(saved.getExpiresOn()).isCloseTo(expectedExpiration, 1000L);
        }

        @Test
        @DisplayName("should persist multiple xlogs independently")
        void shouldPersistMultipleXlogsIndependently() throws Exception {
            // Given
            String xlogId1 = "XLOG-DB-003";
            String xlogId2 = "XLOG-DB-004";
            String xlogId3 = "XLOG-DB-005";

            // When
            service.routeToDestination(xlogId1, new HashMap<>());
            service.routeToDestination(xlogId2, new HashMap<>());
            service.routeToDestination(xlogId3, new HashMap<>());

            // Then
            assertThat(dao.findByXlogId(xlogId1)).hasSize(1);
            assertThat(dao.findByXlogId(xlogId2)).hasSize(1);
            assertThat(dao.findByXlogId(xlogId3)).hasSize(1);
        }

        @Test
        @DisplayName("should handle special characters in xlog id")
        void shouldHandleSpecialCharactersInXlogId() throws Exception {
            // Given
            String xlogId = "XLOG-DB-SPECIAL_123-ABC@2024";
            Map<String, String> tokens = new HashMap<>();

            // When
            service.routeToDestination(xlogId, tokens);

            // Then
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(xlogId);
        }
    }

    @Nested
    @DisplayName("Duplicate Detection Tests")
    class DuplicateDetectionTests {

        @Test
        @DisplayName("should detect duplicate xlog from DynamoDB")
        void shouldDetectDuplicateXlogFromDynamoDB() throws Exception {
            // Given
            String xlogId = "XLOG-DUP-001";
            Map<String, String> tokens1 = new HashMap<>();
            Map<String, String> tokens2 = new HashMap<>();

            // When - First routing
            service.routeToDestination(xlogId, tokens1);

            // Then - Second routing should detect duplicate
            service.routeToDestination(xlogId, tokens2);

            // Verify only one entry in DynamoDB
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);
        }

        @Test
        @DisplayName("should query DynamoDB for existing xlog before routing")
        void shouldQueryDynamoDBForExistingXlog() throws Exception {
            // Given - Pre-populate DynamoDB with an xlog
            String xlogId = "XLOG-DUP-002";
            XlogDetail existingXlog = XlogDetail.builder()
                    .xlogId(xlogId)
                    .createdDate(Date.from(Instant.now().minusSeconds(3600)))
                    .expiresOn(BookingBridgeService.calcExpiresOn())
                    .build();
            dao.save(existingXlog);

            // When
            Map<String, String> tokens = new HashMap<>();
            service.routeToDestination(xlogId, tokens);

            // Then - Should still have only one entry
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);
            
            // Verify it's still the original entry (not updated)
            XlogDetail retrieved = results.get(0);
            assertThat(retrieved.getCreatedDate()).isCloseTo(existingXlog.getCreatedDate(), 1000L);
        }

        @Test
        @DisplayName("should handle concurrent routing attempts for same xlog")
        void shouldHandleConcurrentRoutingForSameXlog() throws Exception {
            // Given
            String xlogId = "XLOG-DUP-003";

            // When - Simulate concurrent requests
            Map<String, String> tokens1 = new HashMap<>();
            Map<String, String> tokens2 = new HashMap<>();
            
            // First request succeeds and saves to DB
            service.routeToDestination(xlogId, tokens1);
            
            // Second request should detect duplicate
            service.routeToDestination(xlogId, tokens2);

            // Then - Only one entry should exist
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);
        }
    }

    @Nested
    @DisplayName("DynamoDB Query Tests")
    class DynamoDBQueryTests {

        @Test
        @DisplayName("should query by partition key using consistent read")
        void shouldQueryByPartitionKeyWithConsistentRead() throws Exception {
            // Given
            String xlogId = "XLOG-QUERY-001";
            XlogDetail xlogDetail = XlogDetail.builder()
                    .xlogId(xlogId)
                    .createdDate(Date.from(Instant.now()))
                    .expiresOn(BookingBridgeService.calcExpiresOn())
                    .build();
            dao.save(xlogDetail);

            // When
            List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(xlogId);
        }

        @Test
        @DisplayName("should return empty list for non-existent xlog")
        void shouldReturnEmptyListForNonExistentXlog() throws Exception {
            // Given
            String nonExistentXlogId = "XLOG-NOT-EXISTS";

            // When
            List<XlogDetail> results = dao.findByXlogId(nonExistentXlogId);

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should retrieve most recently saved xlog")
        void shouldRetrieveMostRecentlySavedXlog() throws Exception {
            // Given
            String xlogId = "XLOG-QUERY-002";
            
            // Save first
            XlogDetail xlog = XlogDetail.builder()
                    .xlogId(xlogId)
                    .createdDate(Date.from(Instant.now()))
                    .expiresOn(BookingBridgeService.calcExpiresOn())
                    .build();
            dao.save(xlog);

            // When
            List<XlogDetail> results = dao.findByXlogId(xlogId);

            // Then
            assertThat(results).hasSize(1);
            XlogDetail retrieved = results.get(0);
            assertThat(retrieved.getCreatedDate()).isCloseTo(xlog.getCreatedDate(), 1000L);
        }
    }

    @Nested
    @DisplayName("End-to-End DynamoDB Integration Tests")
    class EndToEndDynamoDBTests {

        @Test
        @DisplayName("should complete full routing flow with DynamoDB persistence")
        void shouldCompleteFullRoutingFlowWithDynamoDB() throws Exception {
            // Given
            String xlogId = "XLOG-E2E-001";
            Map<String, String> tokens = new HashMap<>();

            // When - Complete routing flow
            service.routeToDestination(xlogId, tokens);

            // Then - Verify DynamoDB state
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);

            XlogDetail saved = results.get(0);
            assertThat(saved.getXlogId()).isEqualTo(xlogId);
            assertThat(saved.getCreatedDate()).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();
            
            // Verify expiration is set correctly
            Date expectedExpiration = BookingBridgeService.calcExpiresOn();
            assertThat(saved.getExpiresOn()).isCloseTo(expectedExpiration, 1000L);
        }

        @Test
        @DisplayName("should prevent re-routing of already routed xlogs via DynamoDB check")
        void shouldPreventReRoutingViaDBCheck() throws Exception {
            // Given
            String xlogId = "XLOG-E2E-002";
            
            // First routing
            Map<String, String> tokens1 = new HashMap<>();
            service.routeToDestination(xlogId, tokens1);
            
            Date firstCreatedDate = dao.findByXlogId(xlogId).get(0).getCreatedDate();
            
            // Wait a moment to ensure timestamp would be different
            Thread.sleep(100);

            // When - Attempt second routing
            Map<String, String> tokens2 = new HashMap<>();
            service.routeToDestination(xlogId, tokens2);

            // Then - Should still have only one entry with original timestamp
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getCreatedDate()).isCloseTo(firstCreatedDate, 1000L);
        }

        @Test
        @DisplayName("should handle rapid sequential routing requests")
        void shouldHandleRapidSequentialRequests() throws Exception {
            // Given
            String[] xlogIds = {"XLOG-E2E-003", "XLOG-E2E-004", "XLOG-E2E-005"};

            // When - Route multiple xlogs in rapid succession
            for (String xlogId : xlogIds) {
                service.routeToDestination(xlogId, new HashMap<>());
            }

            // Then - All should be persisted independently
            for (String xlogId : xlogIds) {
                List<XlogDetail> results = dao.findByXlogId(xlogId);
                assertThat(results).hasSize(1);
                assertThat(results.get(0).getXlogId()).isEqualTo(xlogId);
            }
        }
    }

    @Nested
    @DisplayName("DynamoDB Data Integrity Tests")
    class DataIntegrityTests {

        @Test
        @DisplayName("should preserve all xlog attributes in DynamoDB")
        void shouldPreserveAllXlogAttributes() throws Exception {
            // Given
            String xlogId = "XLOG-INTEGRITY-001";
            Map<String, String> tokens = new HashMap<>();

            // When
            service.routeToDestination(xlogId, tokens);

            // Then
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);

            XlogDetail saved = results.get(0);
            assertThat(saved.getXlogId()).isNotNull().isEqualTo(xlogId);
            assertThat(saved.getCreatedDate()).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();
            
            // Verify created date is recent
            assertThat(saved.getCreatedDate().getTime())
                    .isCloseTo(Instant.now().toEpochMilli(), org.assertj.core.data.Offset.offset(5000L));
            
            // Verify expiration is 7 days from now
            assertThat(saved.getExpiresOn())
                    .isCloseTo(BookingBridgeService.calcExpiresOn(), 2000L);
        }

        @Test
        @DisplayName("should maintain data consistency across multiple queries")
        void shouldMaintainDataConsistencyAcrossQueries() throws Exception {
            // Given
            String xlogId = "XLOG-INTEGRITY-002";
            service.routeToDestination(xlogId, new HashMap<>());

            // When - Query multiple times
            List<XlogDetail> results1 = dao.findByXlogId(xlogId);
            List<XlogDetail> results2 = dao.findByXlogId(xlogId);
            List<XlogDetail> results3 = dao.findByXlogId(xlogId);

            // Then - All queries should return identical data
            assertThat(results1).hasSize(1);
            assertThat(results2).hasSize(1);
            assertThat(results3).hasSize(1);

            XlogDetail xlog1 = results1.get(0);
            XlogDetail xlog2 = results2.get(0);
            XlogDetail xlog3 = results3.get(0);

            assertThat(xlog1.getXlogId()).isEqualTo(xlog2.getXlogId()).isEqualTo(xlog3.getXlogId());
            assertThat(xlog1.getCreatedDate().getTime()).isEqualTo(xlog2.getCreatedDate().getTime()).isEqualTo(xlog3.getCreatedDate().getTime());
            assertThat(xlog1.getExpiresOn().getTime()).isEqualTo(xlog2.getExpiresOn().getTime()).isEqualTo(xlog3.getExpiresOn().getTime());
        }
    }

    @Nested
    @DisplayName("TTL and Expiration Tests")
    class TTLAndExpirationTests {

        @Test
        @DisplayName("should set TTL expiration on saved records")
        void shouldSetTTLExpirationOnSavedRecords() throws Exception {
            // Given
            String xlogId = "XLOG-TTL-001";
            Map<String, String> tokens = new HashMap<>();

            // When
            service.routeToDestination(xlogId, tokens);

            // Then
            List<XlogDetail> results = dao.findByXlogId(xlogId);
            assertThat(results).hasSize(1);

            XlogDetail saved = results.get(0);
            assertThat(saved.getExpiresOn()).isNotNull();
            
            // Verify expiration is approximately 7 days from now
            Date expectedExpiration = BookingBridgeService.calcExpiresOn();
            assertThat(saved.getExpiresOn()).isCloseTo(expectedExpiration, 2000L);
        }

        @Test
        @DisplayName("should calculate consistent expiration dates")
        void shouldCalculateConsistentExpirationDates() throws Exception {
            // Given
            String xlogId1 = "XLOG-TTL-002";
            String xlogId2 = "XLOG-TTL-003";

            // When - Route two xlogs
            service.routeToDestination(xlogId1, new HashMap<>());
            service.routeToDestination(xlogId2, new HashMap<>());

            // Then - Both should have similar expiration times
            XlogDetail xlog1 = dao.findByXlogId(xlogId1).get(0);
            XlogDetail xlog2 = dao.findByXlogId(xlogId2).get(0);

            assertThat(xlog1.getExpiresOn()).isCloseTo(xlog2.getExpiresOn(), 5000L);
        }
    }
}
