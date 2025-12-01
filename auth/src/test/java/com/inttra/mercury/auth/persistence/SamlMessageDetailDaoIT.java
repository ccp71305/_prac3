package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link SamlMessageDetailDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Save SAML message detail operations</li>
 *   <li>Retrieve SAML message detail by composite key</li>
 *   <li>Query all SAML messages for a given messageId</li>
 *   <li>Delete SAML message detail</li>
 *   <li>TTL (Time To Live) management</li>
 *   <li>Null and edge case handling</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("SamlMessageDetailDao Integration Tests")
class SamlMessageDetailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "samlmessagedetail";
    private SamlMessageDetailDao samlMessageDetailDao;
    private DynamoDbTable<SamlMessageDetail> table;

    @BeforeEach
    void setUp() {
        createTableWithGsi(
            TABLE_NAME,
            "hashKey", ScalarAttributeType.S,
            "entityId", ScalarAttributeType.S,
            List.of()
        );

        table = enhancedClient.table(
            TABLE_NAME,
            TableSchema.fromBean(SamlMessageDetail.class)
        );

        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(SamlMessageDetail.class)
                .build();

        final EnhancedDynamoRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository =
            new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                TABLE_NAME,
                SamlMessageDetail.class,
                repositoryConfig
            );

        samlMessageDetailDao = new SamlMessageDetailDao(repository);
    }

    @Nested
    @DisplayName("Save and Retrieve Operations")
    class SaveAndRetrieveOperations {

        @Test
        @DisplayName("should save and retrieve SAML message detail")
        void shouldSaveAndRetrieveSamlMessageDetail() {
            // Given
            final String messageId = UUID.randomUUID().toString();
            final String entityId = "entity-" + UUID.randomUUID();
            final String messageType = "AUTHN_REQUEST";
            final Map<String, String> details = new HashMap<>();
            details.put("key1", "value1");
            details.put("key2", "value2");

            // When
            final SamlMessageDetail saved = samlMessageDetailDao.saveSamlMessage(messageId, entityId, messageType, details);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getHashKey()).isEqualTo(messageId);
            assertThat(saved.getEntityId()).isEqualTo(entityId);
            assertThat(saved.getMessageType()).isEqualTo(messageType);
            assertThat(saved.getDetails()).containsEntry("key1", "value1");
            assertThat(saved.getDetails()).containsEntry("key2", "value2");
            assertThat(saved.getTtlInEpochSeconds()).isNotNull();

            // Verify persistence
            final SamlMessageDetail retrieved = samlMessageDetailDao.getSamlMessageDetail(messageId, entityId);
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getHashKey()).isEqualTo(messageId);
            assertThat(retrieved.getEntityId()).isEqualTo(entityId);
            assertThat(retrieved.getMessageType()).isEqualTo(messageType);
            assertThat(retrieved.getDetails()).containsEntry("key1", "value1");
            assertThat(retrieved.getDetails()).containsEntry("key2", "value2");
        }

        @Test
        @DisplayName("should save SAML message with null details")
        void shouldSaveSamlMessageWithNullDetails() {
            // Given
            final String messageId = UUID.randomUUID().toString();
            final String entityId = "entity-" + UUID.randomUUID();
            final String messageType = "LOGOUT_REQUEST";

            // When
            final SamlMessageDetail saved = samlMessageDetailDao.saveSamlMessage(messageId, entityId, messageType, null);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getHashKey()).isEqualTo(messageId);
            assertThat(saved.getEntityId()).isEqualTo(entityId);
            assertThat(saved.getMessageType()).isEqualTo(messageType);
            assertThat(saved.getDetails()).isNull();
        }

        @Test
        @DisplayName("should throw exception when messageId is null")
        void shouldThrowExceptionWhenMessageIdIsNull() {
            // Given
            final String entityId = "entity-001";
            final String messageType = "AUTHN_REQUEST";
            final Map<String, String> details = new HashMap<>();

            // When/Then
            assertThatThrownBy(() -> samlMessageDetailDao.saveSamlMessage(null, entityId, messageType, details))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("messageId must not be null or empty");
        }

        @Test
        @DisplayName("should throw exception when entityId is null")
        void shouldThrowExceptionWhenEntityIdIsNull() {
            // Given
            final String messageId = "msg-001";
            final String messageType = "AUTHN_REQUEST";
            final Map<String, String> details = new HashMap<>();

            // When/Then
            assertThatThrownBy(() -> samlMessageDetailDao.saveSamlMessage(messageId, null, messageType, details))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entityId must not be null or empty");
        }
    }

    @Nested
    @DisplayName("Query Operations")
    class QueryOperations {

        @Test
        @DisplayName("should query all SAML messages for a messageId")
        void shouldQueryAllSamlMessagesForMessageId() {
            // Given
            final String messageId = UUID.randomUUID().toString();
            samlMessageDetailDao.saveSamlMessage(messageId, "entity-001", "AUTHN_REQUEST", Map.of("k1", "v1"));
            samlMessageDetailDao.saveSamlMessage(messageId, "entity-002", "AUTHN_REQUEST", Map.of("k2", "v2"));
            samlMessageDetailDao.saveSamlMessage(messageId, "entity-003", "LOGOUT_REQUEST", Map.of("k3", "v3"));

            // When
            final List<SamlMessageDetail> results = samlMessageDetailDao.getAllSamlMessageDetailForMessageId(messageId);

            // Then
            assertThat(results).hasSize(3);
            assertThat(results).extracting(SamlMessageDetail::getEntityId)
                .containsExactlyInAnyOrder("entity-001", "entity-002", "entity-003");
        }

        @Test
        @DisplayName("should return empty list when no messages found for messageId")
        void shouldReturnEmptyListWhenNoMessagesFound() {
            // Given
            final String nonExistentMessageId = UUID.randomUUID().toString();

            // When
            final List<SamlMessageDetail> results = samlMessageDetailDao.getAllSamlMessageDetailForMessageId(nonExistentMessageId);

            // Then
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete SAML message detail")
        void shouldDeleteSamlMessageDetail() {
            // Given
            final String messageId = UUID.randomUUID().toString();
            final String entityId = "entity-" + UUID.randomUUID();
            samlMessageDetailDao.saveSamlMessage(messageId, entityId, "AUTHN_REQUEST", Map.of("key", "value"));

            // When
            samlMessageDetailDao.delete(messageId, entityId);

            // Then
            final SamlMessageDetail retrieved = samlMessageDetailDao.getSamlMessageDetail(messageId, entityId);
            assertThat(retrieved).isNull();
        }

        @Test
        @DisplayName("should throw exception when deleting with null messageId")
        void shouldThrowExceptionWhenDeletingWithNullMessageId() {
            // When/Then
            assertThatThrownBy(() -> samlMessageDetailDao.delete(null, "entity-001"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("messageId must not be null or empty");
        }
    }

    @Nested
    @DisplayName("TTL Operations")
    class TtlOperations {

        @Test
        @DisplayName("should save SAML message with TTL")
        void shouldSaveSamlMessageWithTtl() {
            // Given
            final String messageId = UUID.randomUUID().toString();
            final String entityId = "entity-" + UUID.randomUUID();
            final long currentTimeSeconds = System.currentTimeMillis() / 1000;

            // When
            final SamlMessageDetail saved = samlMessageDetailDao.saveSamlMessage(messageId, entityId, "AUTHN_REQUEST", Map.of("key", "value"));

            // Then
            assertThat(saved.getTtlInEpochSeconds()).isNotNull();
            assertThat(saved.getTtlInEpochSeconds()).isGreaterThan(currentTimeSeconds);
        }
    }
}
