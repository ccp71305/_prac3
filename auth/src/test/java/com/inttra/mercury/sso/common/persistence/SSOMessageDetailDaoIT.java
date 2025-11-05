package com.inttra.mercury.sso.common.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.model.SSOType;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Integration test for {@link SSOMessageDetailDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Save SSO message detail operations</li>
 *   <li>Find SSO message detail by composite key (messageId + messageType)</li>
 *   <li>Delete SSO message detail by entity</li>
 *   <li>Delete SSO message detail by composite key</li>
 *   <li>SSO type handling (OPENIDCONNECT vs SAML)</li>
 *   <li>Message type variations</li>
 *   <li>Details map operations</li>
 *   <li>TTL (expiresOn) management</li>
 *   <li>Created date tracking</li>
 *   <li>Destination URL handling</li>
 *   <li>Encoded destination URL generation</li>
 *   <li>Null and edge case handling</li>
 *   <li>Composite key operations</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("SSOMessageDetailDao Integration Tests")
class SSOMessageDetailDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "sso_message_detail";
    
    private SSOMessageDetailDao ssoMessageDetailDao;
    private DynamoDbTable<SSOMessageDetail> table;

    @BeforeEach
    void setUp() {
        // Create table with composite key
        createTable(TABLE_NAME, SSOMessageDetail.class);

        // Create Enhanced Client table reference
        table = enhancedClient.table(
                TABLE_NAME,
                TableSchema.fromBean(SSOMessageDetail.class)
        );

        // Create repository and DAO
        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(SSOMessageDetail.class)
                .build();
        
        final EnhancedDynamoRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        SSOMessageDetail.class,
                        repositoryConfig
                );
        
        ssoMessageDetailDao = new SSOMessageDetailDao(repository);
    }

    /**
     * Helper method to create an SSO message detail for OPENIDCONNECT.
     *
     * @param messageId the message ID (partition key)
     * @param messageType the message type (sort key)
     * @param authProviderId the authentication provider ID
     * @return SSOMessageDetail instance
     */
    private SSOMessageDetail createOidcMessageDetail(final String messageId, final String messageType, final String authProviderId) {
        final Map<String, String> details = new HashMap<>();
        details.put("destination_url", "https://app.example.com/dashboard");
        details.put("state", "random-state-value");
        details.put("nonce", "random-nonce-value");

        return SSOMessageDetail.builder()
                .messageId(messageId)
                .messageType(messageType)
                .authenticationProviderId(authProviderId)
                .ssoType(SSOType.OPENIDCONNECT)
                .details(details)
                .createdDateUtc(OffsetDateTime.now())
                .expiresOn(Date.from(OffsetDateTime.now().plus(15, ChronoUnit.MINUTES).toInstant()))
                .build();
    }

    /**
     * Helper method to create an SSO message detail for SAML.
     *
     * @param messageId the message ID (partition key)
     * @param messageType the message type (sort key)
     * @param authProviderId the authentication provider ID
     * @return SSOMessageDetail instance
     */
    private SSOMessageDetail createSamlMessageDetail(final String messageId, final String messageType, final String authProviderId) {
        final Map<String, String> details = new HashMap<>();
        details.put("destination_url", "https://saml.example.com/sso");
        details.put("relay_state", "saml-relay-state");
        details.put("saml_request_id", "saml-request-123");

        return SSOMessageDetail.builder()
                .messageId(messageId)
                .messageType(messageType)
                .authenticationProviderId(authProviderId)
                .ssoType(SSOType.SAML)
                .details(details)
                .createdDateUtc(OffsetDateTime.now())
                .expiresOn(Date.from(OffsetDateTime.now().plus(15, ChronoUnit.MINUTES).toInstant()))
                .build();
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save OPENIDCONNECT message detail successfully")
        void shouldSaveOidcMessageDetail() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail(
                    "msg-001", "auth_request", "oidc-provider-001"
            );

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getMessageId()).isEqualTo("msg-001");
            assertThat(saved.getMessageType()).isEqualTo("auth_request");
            assertThat(saved.getAuthenticationProviderId()).isEqualTo("oidc-provider-001");
            assertThat(saved.getSsoType()).isEqualTo(SSOType.OPENIDCONNECT);
            assertThat(saved.getDetails()).containsEntry("destination_url", "https://app.example.com/dashboard");
            assertThat(saved.getDetails()).containsEntry("state", "random-state-value");
            assertThat(saved.getCreatedDateUtc()).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();
        }

        @Test
        @DisplayName("should save SAML message detail successfully")
        void shouldSaveSamlMessageDetail() {
            // Given
            final SSOMessageDetail messageDetail = createSamlMessageDetail(
                    "msg-002", "saml_request", "saml-provider-001"
            );

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getMessageId()).isEqualTo("msg-002");
            assertThat(saved.getMessageType()).isEqualTo("saml_request");
            assertThat(saved.getAuthenticationProviderId()).isEqualTo("saml-provider-001");
            assertThat(saved.getSsoType()).isEqualTo(SSOType.SAML);
            assertThat(saved.getDetails()).containsEntry("destination_url", "https://saml.example.com/sso");
            assertThat(saved.getDetails()).containsEntry("relay_state", "saml-relay-state");
        }

        @Test
        @DisplayName("should save message detail without details map")
        void shouldSaveMessageDetailWithoutDetailsMap() {
            // Given
            final SSOMessageDetail messageDetail = SSOMessageDetail.builder()
                    .messageId("msg-003")
                    .messageType("minimal_message")
                    .authenticationProviderId("provider-003")
                    .ssoType(SSOType.OPENIDCONNECT)
                    .createdDateUtc(OffsetDateTime.now())
                    .build();

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getDetails()).isNull();
        }

        @Test
        @DisplayName("should save message detail with empty details map")
        void shouldSaveMessageDetailWithEmptyDetailsMap() {
            // Given
            final SSOMessageDetail messageDetail = SSOMessageDetail.builder()
                    .messageId("msg-004")
                    .messageType("empty_details")
                    .authenticationProviderId("provider-004")
                    .ssoType(SSOType.SAML)
                    .details(new HashMap<>())
                    .createdDateUtc(OffsetDateTime.now())
                    .build();

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getDetails()).isEmpty();
        }

        @Test
        @DisplayName("should save message detail without expiration")
        void shouldSaveMessageDetailWithoutExpiration() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("msg-005", "no_expiry", "provider-005");
            messageDetail.setExpiresOn(null);

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getExpiresOn()).isNull();
        }

        @Test
        @DisplayName("should save message detail with future expiration")
        void shouldSaveMessageDetailWithFutureExpiration() {
            // Given
            final Date futureExpiry = Date.from(OffsetDateTime.now().plus(1, ChronoUnit.HOURS).toInstant());
            final SSOMessageDetail messageDetail = createOidcMessageDetail("msg-006", "future_expiry", "provider-006");
            messageDetail.setExpiresOn(futureExpiry);

            // When
            final SSOMessageDetail saved = ssoMessageDetailDao.save(messageDetail);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getExpiresOn()).isNotNull();
            assertThat(saved.getExpiresOn().getTime()).isGreaterThan(System.currentTimeMillis());
        }

        @Test
        @DisplayName("should overwrite existing message detail when saving with same composite key")
        void shouldOverwriteExistingMessageDetail() {
            // Given: Save initial message detail
            final SSOMessageDetail initial = createOidcMessageDetail("msg-007", "request", "initial-provider");
            ssoMessageDetailDao.save(initial);

            // When: Save new message detail with same messageId and messageType
            final SSOMessageDetail updated = createOidcMessageDetail("msg-007", "request", "updated-provider");
            final SSOMessageDetail saved = ssoMessageDetailDao.save(updated);

            // Then: Should overwrite
            assertThat(saved.getAuthenticationProviderId()).isEqualTo("updated-provider");
            
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("msg-007", "request");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAuthenticationProviderId()).isEqualTo("updated-provider");
        }

        @Test
        @DisplayName("should save both OIDC and SAML message details with same message ID")
        void shouldSaveBothTypesWithSameMessageId() {
            // Given: Same messageId but different messageType (composite key)
            final SSOMessageDetail oidc = createOidcMessageDetail("msg-008", "oidc_request", "oidc-provider");
            final SSOMessageDetail saml = createSamlMessageDetail("msg-008", "saml_request", "saml-provider");

            // When
            ssoMessageDetailDao.save(oidc);
            ssoMessageDetailDao.save(saml);

            // Then: Both should exist independently
            final Optional<SSOMessageDetail> oidcRetrieved = ssoMessageDetailDao.findById("msg-008", "oidc_request");
            final Optional<SSOMessageDetail> samlRetrieved = ssoMessageDetailDao.findById("msg-008", "saml_request");

            assertThat(oidcRetrieved).isPresent();
            assertThat(samlRetrieved).isPresent();
            assertThat(oidcRetrieved.get().getSsoType()).isEqualTo(SSOType.OPENIDCONNECT);
            assertThat(samlRetrieved.get().getSsoType()).isEqualTo(SSOType.SAML);
        }
    }

    @Nested
    @DisplayName("Find By ID Operations")
    class FindByIdOperations {

        @Test
        @DisplayName("should find message detail by composite key")
        void shouldFindMessageDetailByCompositeKey() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("find-001", "auth_request", "find-provider");
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> found = ssoMessageDetailDao.findById("find-001", "auth_request");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getMessageId()).isEqualTo("find-001");
            assertThat(found.get().getMessageType()).isEqualTo("auth_request");
            assertThat(found.get().getAuthenticationProviderId()).isEqualTo("find-provider");
        }

        @Test
        @DisplayName("should return empty when composite key not found")
        void shouldReturnEmptyWhenCompositeKeyNotFound() {
            // When
            final Optional<SSOMessageDetail> found = ssoMessageDetailDao.findById("non-existent", "unknown");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should distinguish between different message types with same message ID")
        void shouldDistinguishBetweenDifferentMessageTypes() {
            // Given
            final SSOMessageDetail request = createOidcMessageDetail("find-002", "request", "provider-002");
            final SSOMessageDetail response = createOidcMessageDetail("find-002", "response", "provider-002");
            
            ssoMessageDetailDao.save(request);
            ssoMessageDetailDao.save(response);

            // When
            final Optional<SSOMessageDetail> requestFound = ssoMessageDetailDao.findById("find-002", "request");
            final Optional<SSOMessageDetail> responseFound = ssoMessageDetailDao.findById("find-002", "response");

            // Then
            assertThat(requestFound).isPresent();
            assertThat(responseFound).isPresent();
            assertThat(requestFound.get().getMessageType()).isEqualTo("request");
            assertThat(responseFound.get().getMessageType()).isEqualTo("response");
        }

        @Test
        @DisplayName("should find message detail with all fields populated")
        void shouldFindMessageDetailWithAllFields() {
            // Given
            final Map<String, String> details = new HashMap<>();
            details.put("destination_url", "https://full.example.com/target");
            details.put("custom_field1", "value1");
            details.put("custom_field2", "value2");

            final SSOMessageDetail messageDetail = SSOMessageDetail.builder()
                    .messageId("find-003")
                    .messageType("full_message")
                    .authenticationProviderId("full-provider")
                    .ssoType(SSOType.OPENIDCONNECT)
                    .details(details)
                    .createdDateUtc(OffsetDateTime.now())
                    .expiresOn(Date.from(OffsetDateTime.now().plus(30, ChronoUnit.MINUTES).toInstant()))
                    .build();
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> found = ssoMessageDetailDao.findById("find-003", "full_message");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getMessageId()).isEqualTo("find-003");
            assertThat(found.get().getMessageType()).isEqualTo("full_message");
            assertThat(found.get().getAuthenticationProviderId()).isEqualTo("full-provider");
            assertThat(found.get().getSsoType()).isEqualTo(SSOType.OPENIDCONNECT);
            assertThat(found.get().getDetails()).hasSize(3);
            assertThat(found.get().getCreatedDateUtc()).isNotNull();
            assertThat(found.get().getExpiresOn()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete message detail by entity")
        void shouldDeleteMessageDetailByEntity() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("delete-001", "to_delete", "delete-provider");
            ssoMessageDetailDao.save(messageDetail);

            // When
            ssoMessageDetailDao.delete(messageDetail);

            // Then: Should not be found
            final Optional<SSOMessageDetail> found = ssoMessageDetailDao.findById("delete-001", "to_delete");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should delete message detail by composite key")
        void shouldDeleteMessageDetailByCompositeKey() {
            // Given
            final SSOMessageDetail messageDetail = createSamlMessageDetail("delete-002", "saml_delete", "saml-provider");
            ssoMessageDetailDao.save(messageDetail);

            // When
            ssoMessageDetailDao.deleteById("delete-002", "saml_delete");

            // Then: Should not be found
            final Optional<SSOMessageDetail> found = ssoMessageDetailDao.findById("delete-002", "saml_delete");
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should delete only specified message detail with composite key")
        void shouldDeleteOnlySpecifiedMessageDetail() {
            // Given: Save multiple message details with same messageId
            final SSOMessageDetail request = createOidcMessageDetail("delete-003", "request", "provider-003");
            final SSOMessageDetail response = createOidcMessageDetail("delete-003", "response", "provider-003");
            
            ssoMessageDetailDao.save(request);
            ssoMessageDetailDao.save(response);

            // When: Delete only request
            ssoMessageDetailDao.deleteById("delete-003", "request");

            // Then: Request should be deleted, response should remain
            final Optional<SSOMessageDetail> requestFound = ssoMessageDetailDao.findById("delete-003", "request");
            final Optional<SSOMessageDetail> responseFound = ssoMessageDetailDao.findById("delete-003", "response");

            assertThat(requestFound).isEmpty();
            assertThat(responseFound).isPresent();
        }

        @Test
        @DisplayName("should handle delete of non-existent message detail by entity gracefully")
        void shouldHandleDeleteOfNonExistentMessageDetailByEntity() {
            // Given: Non-existent message detail
            final SSOMessageDetail nonExistent = SSOMessageDetail.builder()
                    .messageId("non-existent")
                    .messageType("unknown")
                    .authenticationProviderId("provider")
                    .ssoType(SSOType.OPENIDCONNECT)
                    .build();

            // When/Then: Should not throw exception
            ssoMessageDetailDao.delete(nonExistent);
        }

        @Test
        @DisplayName("should throw exception when deleting non-existent message detail by ID")
        void shouldThrowExceptionWhenDeletingNonExistentMessageDetailById() {
            // When/Then: Should throw exception
            assertThat(org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> ssoMessageDetailDao.deleteById("non-existent", "unknown")
            )).hasMessageContaining("No record found");
        }
    }

    @Nested
    @DisplayName("SSO Type Handling")
    class SSOTypeHandling {

        @Test
        @DisplayName("should save and retrieve OPENIDCONNECT type")
        void shouldSaveAndRetrieveOidcType() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("type-001", "oidc", "oidc-provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("type-001", "oidc");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getSsoType()).isEqualTo(SSOType.OPENIDCONNECT);
        }

        @Test
        @DisplayName("should save and retrieve SAML type")
        void shouldSaveAndRetrieveSamlType() {
            // Given
            final SSOMessageDetail messageDetail = createSamlMessageDetail("type-002", "saml", "saml-provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("type-002", "saml");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getSsoType()).isEqualTo(SSOType.SAML);
        }

        @Test
        @DisplayName("should distinguish between OPENIDCONNECT and SAML types")
        void shouldDistinguishBetweenOidcAndSamlTypes() {
            // Given
            final SSOMessageDetail oidc = createOidcMessageDetail("type-003", "oidc_msg", "oidc-provider");
            final SSOMessageDetail saml = createSamlMessageDetail("type-004", "saml_msg", "saml-provider");
            
            ssoMessageDetailDao.save(oidc);
            ssoMessageDetailDao.save(saml);

            // When
            final Optional<SSOMessageDetail> oidcFound = ssoMessageDetailDao.findById("type-003", "oidc_msg");
            final Optional<SSOMessageDetail> samlFound = ssoMessageDetailDao.findById("type-004", "saml_msg");

            // Then
            assertThat(oidcFound).isPresent();
            assertThat(samlFound).isPresent();
            assertThat(oidcFound.get().getSsoType()).isEqualTo(SSOType.OPENIDCONNECT);
            assertThat(samlFound.get().getSsoType()).isEqualTo(SSOType.SAML);
        }
    }

    @Nested
    @DisplayName("Details Map Operations")
    class DetailsMapOperations {

        @Test
        @DisplayName("should save and retrieve details map with multiple entries")
        void shouldSaveAndRetrieveDetailsMapWithMultipleEntries() {
            // Given
            final Map<String, String> details = new HashMap<>();
            details.put("destination_url", "https://details.example.com");
            details.put("state", "state-value");
            details.put("nonce", "nonce-value");
            details.put("custom_param1", "custom-value1");
            details.put("custom_param2", "custom-value2");

            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-001", "multi_details", "provider");
            messageDetail.setDetails(details);
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-001", "multi_details");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDetails()).hasSize(5);
            assertThat(retrieved.get().getDetails()).containsEntry("destination_url", "https://details.example.com");
            assertThat(retrieved.get().getDetails()).containsEntry("state", "state-value");
            assertThat(retrieved.get().getDetails()).containsEntry("custom_param1", "custom-value1");
        }

        @Test
        @DisplayName("should handle details map with special characters")
        void shouldHandleDetailsMapWithSpecialCharacters() {
            // Given
            final Map<String, String> details = new HashMap<>();
            details.put("url", "https://example.com/path?param1=value1&param2=value2");
            details.put("special_chars", "test@example.com:password#123");

            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-002", "special_chars", "provider");
            messageDetail.setDetails(details);
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-002", "special_chars");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDetails()).containsEntry("url", "https://example.com/path?param1=value1&param2=value2");
            assertThat(retrieved.get().getDetails()).containsEntry("special_chars", "test@example.com:password#123");
        }

        @Test
        @DisplayName("should get destination URL from details map")
        void shouldGetDestinationUrlFromDetailsMap() {
            // Given
            final Map<String, String> details = new HashMap<>();
            details.put("Destination_Url", "https://destination.example.com/target");

            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-003", "dest_url", "provider");
            messageDetail.setDetails(details);
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-003", "dest_url");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDestinationUrl()).isEqualTo("https://destination.example.com/target");
        }

        @Test
        @DisplayName("should return null destination URL when not in details map")
        void shouldReturnNullDestinationUrlWhenNotInDetailsMap() {
            // Given
            final Map<String, String> details = new HashMap<>();
            details.put("other_field", "other_value");

            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-004", "no_dest", "provider");
            messageDetail.setDetails(details);
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-004", "no_dest");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDestinationUrl()).isNull();
        }

        @Test
        @DisplayName("should return null destination URL when details map is null")
        void shouldReturnNullDestinationUrlWhenDetailsMapIsNull() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-005", "null_details", "provider");
            messageDetail.setDetails(null);
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-005", "null_details");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDestinationUrl()).isNull();
        }

        @Test
        @DisplayName("should handle empty details map")
        void shouldHandleEmptyDetailsMap() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("details-006", "empty_map", "provider");
            messageDetail.setDetails(new HashMap<>());
            
            ssoMessageDetailDao.save(messageDetail);

            // When
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("details-006", "empty_map");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDetails()).isEmpty();
            assertThat(retrieved.get().getDestinationUrl()).isNull();
        }
    }

    @Nested
    @DisplayName("TTL and Expiration Management")
    class TTLManagement {

        @Test
        @DisplayName("should save message detail with TTL expiration")
        void shouldSaveMessageDetailWithTtlExpiration() {
            // Given
            final Date expiry = Date.from(OffsetDateTime.now().plus(15, ChronoUnit.MINUTES).toInstant());
            final SSOMessageDetail messageDetail = createOidcMessageDetail("ttl-001", "with_ttl", "provider");
            messageDetail.setExpiresOn(expiry);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("ttl-001", "with_ttl");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getExpiresOn()).isNotNull();
            assertThat(retrieved.get().getExpiresOn().getTime()).isCloseTo(expiry.getTime(), org.assertj.core.data.Offset.offset(1000L));
        }

        @Test
        @DisplayName("should save message detail without TTL expiration")
        void shouldSaveMessageDetailWithoutTtlExpiration() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("ttl-002", "no_ttl", "provider");
            messageDetail.setExpiresOn(null);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("ttl-002", "no_ttl");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getExpiresOn()).isNull();
        }

        @Test
        @DisplayName("should handle different TTL durations")
        void shouldHandleDifferentTtlDurations() {
            // Given: Short TTL (5 minutes)
            final Date shortExpiry = Date.from(OffsetDateTime.now().plus(5, ChronoUnit.MINUTES).toInstant());
            final SSOMessageDetail shortTtl = createOidcMessageDetail("ttl-003", "short_ttl", "provider");
            shortTtl.setExpiresOn(shortExpiry);

            // Given: Long TTL (1 hour)
            final Date longExpiry = Date.from(OffsetDateTime.now().plus(1, ChronoUnit.HOURS).toInstant());
            final SSOMessageDetail longTtl = createOidcMessageDetail("ttl-004", "long_ttl", "provider");
            longTtl.setExpiresOn(longExpiry);

            // When
            ssoMessageDetailDao.save(shortTtl);
            ssoMessageDetailDao.save(longTtl);

            // Then
            final Optional<SSOMessageDetail> shortRetrieved = ssoMessageDetailDao.findById("ttl-003", "short_ttl");
            final Optional<SSOMessageDetail> longRetrieved = ssoMessageDetailDao.findById("ttl-004", "long_ttl");

            assertThat(shortRetrieved).isPresent();
            assertThat(longRetrieved).isPresent();
            assertThat(longRetrieved.get().getExpiresOn().getTime())
                    .isGreaterThan(shortRetrieved.get().getExpiresOn().getTime());
        }
    }

    @Nested
    @DisplayName("Created Date Tracking")
    class CreatedDateTracking {

        @Test
        @DisplayName("should save and retrieve created date")
        void shouldSaveAndRetrieveCreatedDate() {
            // Given
            final OffsetDateTime createdDate = OffsetDateTime.now();
            final SSOMessageDetail messageDetail = createOidcMessageDetail("created-001", "with_created", "provider");
            messageDetail.setCreatedDateUtc(createdDate);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("created-001", "with_created");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getCreatedDateUtc()).isNotNull();
            assertThat(retrieved.get().getCreatedDateUtc()).isCloseTo(createdDate, within(1, ChronoUnit.SECONDS));
        }

        @Test
        @DisplayName("should handle message detail without created date")
        void shouldHandleMessageDetailWithoutCreatedDate() {
            // Given
            final SSOMessageDetail messageDetail = createOidcMessageDetail("created-002", "no_created", "provider");
            messageDetail.setCreatedDateUtc(null);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("created-002", "no_created");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getCreatedDateUtc()).isNull();
        }
    }

    @Nested
    @DisplayName("Message Type Variations")
    class MessageTypeVariations {

        @Test
        @DisplayName("should handle various message type values")
        void shouldHandleVariousMessageTypeValues() {
            // Given: Different message types
            final SSOMessageDetail request = createOidcMessageDetail("msg-type-001", "auth_request", "provider");
            final SSOMessageDetail response = createOidcMessageDetail("msg-type-002", "auth_response", "provider");
            final SSOMessageDetail callback = createOidcMessageDetail("msg-type-003", "callback", "provider");
            final SSOMessageDetail error = createOidcMessageDetail("msg-type-004", "error", "provider");

            // When
            ssoMessageDetailDao.save(request);
            ssoMessageDetailDao.save(response);
            ssoMessageDetailDao.save(callback);
            ssoMessageDetailDao.save(error);

            // Then: All should be retrievable
            assertThat(ssoMessageDetailDao.findById("msg-type-001", "auth_request")).isPresent();
            assertThat(ssoMessageDetailDao.findById("msg-type-002", "auth_response")).isPresent();
            assertThat(ssoMessageDetailDao.findById("msg-type-003", "callback")).isPresent();
            assertThat(ssoMessageDetailDao.findById("msg-type-004", "error")).isPresent();
        }

        @Test
        @DisplayName("should handle message type with special characters")
        void shouldHandleMessageTypeWithSpecialCharacters() {
            // Given
            final String messageType = "auth_request_v2.0-beta";
            final SSOMessageDetail messageDetail = createOidcMessageDetail("msg-type-005", messageType, "provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("msg-type-005", messageType);

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMessageType()).isEqualTo(messageType);
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle message ID with UUID format")
        void shouldHandleMessageIdWithUuidFormat() {
            // Given
            final String uuidMessageId = UUID.randomUUID().toString();
            final SSOMessageDetail messageDetail = createOidcMessageDetail(uuidMessageId, "uuid_message", "provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById(uuidMessageId, "uuid_message");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMessageId()).isEqualTo(uuidMessageId);
        }

        @Test
        @DisplayName("should handle very long message ID")
        void shouldHandleVeryLongMessageId() {
            // Given
            final String longMessageId = "msg-" + "a".repeat(200);
            final SSOMessageDetail messageDetail = createOidcMessageDetail(longMessageId, "long_id", "provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById(longMessageId, "long_id");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMessageId()).isEqualTo(longMessageId);
        }

        @Test
        @DisplayName("should handle very long authentication provider ID")
        void shouldHandleVeryLongAuthenticationProviderId() {
            // Given
            final String longProviderId = "provider-" + "x".repeat(200);
            final SSOMessageDetail messageDetail = createOidcMessageDetail("edge-001", "long_provider", longProviderId);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("edge-001", "long_provider");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAuthenticationProviderId()).isEqualTo(longProviderId);
        }

        @Test
        @DisplayName("should handle details map with very long values")
        void shouldHandleDetailsMapWithVeryLongValues() {
            // Given
            final String longUrl = "https://example.com/" + "path/".repeat(100) + "resource";
            final Map<String, String> details = new HashMap<>();
            details.put("destination_url", longUrl);

            final SSOMessageDetail messageDetail = createOidcMessageDetail("edge-002", "long_url", "provider");
            messageDetail.setDetails(details);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("edge-002", "long_url");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDetails()).containsEntry("destination_url", longUrl);
        }

        @Test
        @DisplayName("should handle details map with many entries")
        void shouldHandleDetailsMapWithManyEntries() {
            // Given
            final Map<String, String> details = new HashMap<>();
            for (int i = 0; i < 50; i++) {
                details.put("key" + i, "value" + i);
            }

            final SSOMessageDetail messageDetail = createOidcMessageDetail("edge-003", "many_details", "provider");
            messageDetail.setDetails(details);

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById("edge-003", "many_details");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getDetails()).hasSize(50);
        }

        @Test
        @DisplayName("should handle message ID with special characters")
        void shouldHandleMessageIdWithSpecialCharacters() {
            // Given
            final String specialId = "msg_2024-11-04_v1.0@test:123";
            final SSOMessageDetail messageDetail = createOidcMessageDetail(specialId, "special_id", "provider");

            // When
            ssoMessageDetailDao.save(messageDetail);
            final Optional<SSOMessageDetail> retrieved = ssoMessageDetailDao.findById(specialId, "special_id");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMessageId()).isEqualTo(specialId);
        }
    }
}
