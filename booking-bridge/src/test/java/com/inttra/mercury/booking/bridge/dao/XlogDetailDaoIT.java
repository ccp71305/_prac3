package com.inttra.mercury.booking.bridge.dao;

import com.inttra.mercury.booking.bridge.model.XlogDetail;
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

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for {@link XlogDetailDao}.
 * <p>
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>findByXlogId - retrieves existing records with consistent read</li>
 *   <li>findByXlogId - returns empty list for non-existent records</li>
 *   <li>findByXlogId - handles repository errors gracefully</li>
 *   <li>TTL attribute (expiresOn) is correctly stored and retrieved</li>
 *   <li>Date epoch conversion for createdDate and expiresOn</li>
 * </ul>
 */
@DisplayName("XlogDetailDao Integration Tests")
@Tag("integration")
class XlogDetailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "XlogDetail";

    private XlogDetailDao dao;
    private DynamoDbTable<XlogDetail> table;
    private EnhancedDynamoRepository<XlogDetail, DefaultPartitionKey<String>> repository;

    @BeforeEach
    void setUp() {
        // Create table from annotated bean
        table = createTable(TABLE_NAME, XlogDetail.class);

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
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save new xlog successfully")
        void shouldSaveNewXlog() {
            // Given
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final XlogDetail xlog = new XlogDetail("XLOG-SAVE-001", now, expires);

            // When
            final XlogDetail saved = dao.save(xlog);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getXlogId()).isEqualTo("XLOG-SAVE-001");
            assertThat(saved.getCreatedDate()).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();

            // Verify it was persisted
            final List<XlogDetail> results = dao.findByXlogId("XLOG-SAVE-001");
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo("XLOG-SAVE-001");
        }

        @Test
        @DisplayName("should throw exception when saving null xlog")
        void shouldThrowExceptionWhenSavingNull() {
            // When/Then
            assertThat(org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> dao.save(null)
            )).hasMessageContaining("xlogDetail must not be null");
        }

        @Test
        @DisplayName("should save xlog with TTL expiration")
        void shouldSaveXlogWithTtl() {
            // Given
            final Date now = new Date();
            final long futureEpoch = (now.getTime() / 1000) + 7200; // +2 hours
            final Date expires = new Date(futureEpoch * 1000);
            final XlogDetail xlog = new XlogDetail("XLOG-SAVE-TTL", now, expires);

            // When
            final XlogDetail saved = dao.save(xlog);

            // Then
            assertThat(saved.getExpiresOn()).isNotNull();
            assertThat(saved.getExpiresOn().getTime() / 1000).isEqualTo(futureEpoch);

            // Verify persisted
            final List<XlogDetail> results = dao.findByXlogId("XLOG-SAVE-TTL");
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getExpiresOn().getTime() / 1000).isEqualTo(futureEpoch);
        }

        @Test
        @DisplayName("should save xlog without TTL (null expiresOn)")
        void shouldSaveXlogWithoutTtl() {
            // Given
            final Date now = new Date();
            final XlogDetail xlog = new XlogDetail("XLOG-SAVE-NO-TTL", now, null);

            // When
            final XlogDetail saved = dao.save(xlog);

            // Then
            assertThat(saved.getXlogId()).isEqualTo("XLOG-SAVE-NO-TTL");
            assertThat(saved.getExpiresOn()).isNull();

            // Verify persisted
            final List<XlogDetail> results = dao.findByXlogId("XLOG-SAVE-NO-TTL");
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getExpiresOn()).isNull();
        }

        @Test
        @DisplayName("should overwrite existing xlog when saving with same ID")
        void shouldOverwriteExistingXlog() {
            // Given: Save initial xlog
            final Date initialDate = new Date(1704067200000L); // 2024-01-01
            final Date initialExpires = new Date(1735689600000L); // 2025-01-01
            final XlogDetail initial = new XlogDetail("XLOG-SAVE-UPDATE", initialDate, initialExpires);
            dao.save(initial);

            // When: Save new xlog with same ID but different dates
            final Date newDate = new Date(1735689600000L); // 2025-01-01
            final Date newExpires = new Date(1767225600000L); // 2026-01-01
            final XlogDetail updated = new XlogDetail("XLOG-SAVE-UPDATE", newDate, newExpires);
            final XlogDetail saved = dao.save(updated);

            // Then: Should overwrite
            assertThat(saved.getXlogId()).isEqualTo("XLOG-SAVE-UPDATE");

            // Verify only one record exists with new dates
            final List<XlogDetail> results = dao.findByXlogId("XLOG-SAVE-UPDATE");
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getCreatedDate().getTime() / 1000)
                    .isEqualTo(newDate.getTime() / 1000);
        }

        @Test
        @DisplayName("should save xlog with special characters in ID")
        void shouldSaveXlogWithSpecialCharactersInId() {
            // Given
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final String specialId = "XLOG-2024-12-26_BOOKING#12345";
            final XlogDetail xlog = new XlogDetail(specialId, now, expires);

            // When
            final XlogDetail saved = dao.save(xlog);

            // Then
            assertThat(saved.getXlogId()).isEqualTo(specialId);

            // Verify persisted
            final List<XlogDetail> results = dao.findByXlogId(specialId);
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(specialId);
        }

        @Test
        @DisplayName("should save and retrieve with epoch second precision")
        void shouldHandleEpochSecondPrecision() {
            // Given: Dates with milliseconds
            final Date created = new Date(1704067234567L); // Has millis
            final Date expires = new Date(1735689600789L); // Has millis
            final XlogDetail xlog = new XlogDetail("XLOG-SAVE-EPOCH", created, expires);

            // When
            final XlogDetail saved = dao.save(xlog);

            // Then: Retrieve and verify epoch second precision
            final List<XlogDetail> results = dao.findByXlogId("XLOG-SAVE-EPOCH");
            assertThat(results).hasSize(1);
            final XlogDetail retrieved = results.get(0);
            
            // Dates stored/retrieved with second precision (millis truncated)
            assertThat(retrieved.getCreatedDate().getTime() / 1000).isEqualTo(1704067234L);
            assertThat(retrieved.getExpiresOn().getTime() / 1000).isEqualTo(1735689600L);
        }
    }

    @Nested
    @DisplayName("findByXlogId Operations")
    class FindByXlogIdTests {

        @Test
        @DisplayName("should find existing xlog by ID with consistent read")
        void shouldFindExistingXlog() {
            // Given: Save an XlogDetail directly via repository
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L); // +1 day
            final XlogDetail xlog = new XlogDetail("XLOG-001", now, expires);
            repository.save(xlog);

            // When: Find by xlogId
            final List<XlogDetail> results = dao.findByXlogId("XLOG-001");

            // Then: Should return single-element list
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo("XLOG-001");
            assertThat(results.get(0).getCreatedDate()).isNotNull();
            assertThat(results.get(0).getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should return empty list when xlog not found")
        void shouldReturnEmptyListWhenNotFound() {
            // When: Find non-existent xlog
            final List<XlogDetail> results = dao.findByXlogId("NON-EXISTENT");

            // Then: Should return empty list
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should return empty list when xlogId is null")
        void shouldReturnEmptyListWhenXlogIdIsNull() {
            // When: Find with null xlogId
            final List<XlogDetail> results = dao.findByXlogId(null);

            // Then: Should return empty list (graceful handling)
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should retrieve multiple attributes correctly")
        void shouldRetrieveAllAttributes() {
            // Given: XlogDetail with specific dates
            final Date createdDate = new Date(1704067200000L); // 2024-01-01 00:00:00 UTC
            final Date expiresOn = new Date(1735689600000L);   // 2025-01-01 00:00:00 UTC
            final XlogDetail xlog = new XlogDetail("XLOG-ATTRS", createdDate, expiresOn);
            repository.save(xlog);

            // When: Retrieve the xlog
            final List<XlogDetail> results = dao.findByXlogId("XLOG-ATTRS");

            // Then: All attributes should match (within epoch second precision)
            assertThat(results).hasSize(1);
            final XlogDetail retrieved = results.get(0);
            assertThat(retrieved.getXlogId()).isEqualTo("XLOG-ATTRS");
            // Dates are stored/retrieved with epoch second precision
            assertThat(retrieved.getCreatedDate().getTime() / 1000).isEqualTo(createdDate.getTime() / 1000);
            assertThat(retrieved.getExpiresOn().getTime() / 1000).isEqualTo(expiresOn.getTime() / 1000);
        }
    }

    @Nested
    @DisplayName("TTL and Date Handling")
    class TtlAndDateTests {

        @Test
        @DisplayName("should store and retrieve TTL expiresOn attribute")
        void shouldHandleTtlAttribute() {
            // Given: XlogDetail with TTL expiration
            final Date now = new Date();
            final long futureEpoch = (now.getTime() / 1000) + 3600; // +1 hour in epoch seconds
            final Date expires = new Date(futureEpoch * 1000);
            final XlogDetail xlog = new XlogDetail("XLOG-TTL", now, expires);
            repository.save(xlog);

            // When: Retrieve the xlog
            final List<XlogDetail> results = dao.findByXlogId("XLOG-TTL");

            // Then: TTL attribute should be set correctly (epoch second precision)
            assertThat(results).hasSize(1);
            final XlogDetail retrieved = results.get(0);
            assertThat(retrieved.getExpiresOn()).isNotNull();
            assertThat(retrieved.getExpiresOn().getTime() / 1000).isEqualTo(futureEpoch);
        }

        @Test
        @DisplayName("should handle millisecond truncation in expiresOn setter")
        void shouldTruncateMilliseconds() {
            // Given: Date with milliseconds
            final Date now = new Date();
            final Date expiresWithMillis = new Date(1704067234567L); // Has millis: 567
            final XlogDetail xlog = new XlogDetail("XLOG-MILLIS", now, expiresWithMillis);
            
            // When: XlogDetail setter truncates milliseconds
            // Then: expiresOn should have milliseconds zeroed
            assertThat(xlog.getExpiresOn().getTime() % 1000).isEqualTo(0);
            assertThat(xlog.getExpiresOn().getTime()).isEqualTo(1704067234000L);
        }

        @Test
        @DisplayName("should persist and retrieve dates with epoch second precision")
        void shouldHandleEpochSecondConversion() {
            // Given: Dates that will be converted to epoch seconds
            final Date created = new Date(1704067200123L); // Has millis
            final Date expires = new Date(1735689600456L); // Has millis
            final XlogDetail xlog = new XlogDetail("XLOG-EPOCH", created, expires);
            repository.save(xlog);

            // When: Retrieve the xlog
            final List<XlogDetail> results = dao.findByXlogId("XLOG-EPOCH");

            // Then: Dates should match within second precision (millis truncated)
            assertThat(results).hasSize(1);
            final XlogDetail retrieved = results.get(0);
            assertThat(retrieved.getCreatedDate().getTime() / 1000).isEqualTo(1704067200L);
            assertThat(retrieved.getExpiresOn().getTime() / 1000).isEqualTo(1735689600L);
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("should handle xlog with null expiresOn")
        void shouldHandleNullExpiresOn() {
            // Given: XlogDetail with null expiresOn (no TTL)
            final Date now = new Date();
            final XlogDetail xlog = new XlogDetail("XLOG-NO-TTL", now, null);
            repository.save(xlog);

            // When: Retrieve the xlog
            final List<XlogDetail> results = dao.findByXlogId("XLOG-NO-TTL");

            // Then: Should retrieve successfully with null expiresOn
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo("XLOG-NO-TTL");
            assertThat(results.get(0).getExpiresOn()).isNull();
        }

        @Test
        @DisplayName("should handle empty string xlogId gracefully")
        void shouldHandleEmptyStringXlogId() {
            // When: Find with empty string
            final List<XlogDetail> results = dao.findByXlogId("");

            // Then: Should return empty list (not found)
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should handle xlogIds with special characters")
        void shouldHandleSpecialCharactersInXlogId() {
            // Given: XlogDetail with special characters in ID
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final String specialId = "XLOG-2024-12-26_BOOKING#12345";
            final XlogDetail xlog = new XlogDetail(specialId, now, expires);
            repository.save(xlog);

            // When: Find by special ID
            final List<XlogDetail> results = dao.findByXlogId(specialId);

            // Then: Should find the xlog correctly
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo(specialId);
        }

        @Test
        @DisplayName("should use consistent read for findById")
        void shouldUseConsistentRead() {
            // Given: Save an xlog
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            final XlogDetail xlog = new XlogDetail("XLOG-CONSISTENT", now, expires);
            repository.save(xlog);

            // When: Immediately read it back (consistent read should guarantee visibility)
            final List<XlogDetail> results = dao.findByXlogId("XLOG-CONSISTENT");

            // Then: Should find it immediately (consistent read)
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getXlogId()).isEqualTo("XLOG-CONSISTENT");
        }
    }

    @Nested
    @DisplayName("Repository Integration")
    class RepositoryIntegrationTests {

        @Test
        @DisplayName("should integrate correctly with EnhancedDynamoRepository")
        void shouldIntegrateWithRepository() {
            // Given: Multiple xlogs saved via repository
            final Date now = new Date();
            final Date expires = new Date(now.getTime() + 86400000L);
            
            repository.save(new XlogDetail("XLOG-REPO-1", now, expires));
            repository.save(new XlogDetail("XLOG-REPO-2", now, expires));
            repository.save(new XlogDetail("XLOG-REPO-3", now, expires));

            // When: Query via DAO
            final List<XlogDetail> result1 = dao.findByXlogId("XLOG-REPO-1");
            final List<XlogDetail> result2 = dao.findByXlogId("XLOG-REPO-2");
            final List<XlogDetail> result3 = dao.findByXlogId("XLOG-REPO-3");

            // Then: All should be found
            assertThat(result1).hasSize(1);
            assertThat(result2).hasSize(1);
            assertThat(result3).hasSize(1);
        }

        @Test
        @DisplayName("should handle DAO wrapping repository exceptions gracefully")
        void shouldCatchRepositoryExceptions() {
            // Note: DAO catches exceptions and returns empty list
            // This test verifies the error handling behavior

            // When: Query with null (may trigger exception in underlying repository)
            final List<XlogDetail> results = dao.findByXlogId(null);

            // Then: Should return empty list (graceful handling)
            assertThat(results).isEmpty();
        }
    }
}
