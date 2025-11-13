package com.inttra.mercury.sso.oauth.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import net.minidev.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link OAuthMetadataDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Save OAuth metadata operations (PROVIDER and CLIENT types)</li>
 *   <li>Find OAuth metadata by composite key (id + metadataType)</li>
 *   <li>Find OAuth metadata by authentication provider name (GSI query)</li>
 *   <li>Update OAuth metadata (partial updates)</li>
 *   <li>Delete OAuth metadata</li>
 *   <li>Find all OAuth metadata</li>
 *   <li>Metadata type handling (PROVIDER vs CLIENT)</li>
 *   <li>Active flag management</li>
 *   <li>Dynamic flag handling</li>
 *   <li>Referrer host list operations</li>
 *   <li>OIDC metadata JSON handling</li>
 *   <li>Client info configuration</li>
 *   <li>Audit trail tracking</li>
 *   <li>Null and edge case handling</li>
 *   <li>Update validation scenarios</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("OAuthMetadataDao Integration Tests")
class OAuthMetadataDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "OAuthMetadata";
    private static final String GSI_AUTH_PROVIDER_NAME = OAuthMetadata.AUTHENTICATION_PROVIDER_NAME_INDEX;
    
    private OAuthMetadataDao oauthMetadataDao;
    private DynamoDbTable<OAuthMetadata> table;

    @BeforeEach
    void setUp() {
        // Create table with GSI for authentication provider name queries
        final GlobalSecondaryIndex gsi = GlobalSecondaryIndex.builder()
                .indexName(GSI_AUTH_PROVIDER_NAME)
                .keySchema(
                        KeySchemaElement.builder()
                                .attributeName("authenticationProviderName")
                                .keyType(KeyType.HASH)
                                .build()
                )
                .projection(Projection.builder()
                        .projectionType(ProjectionType.KEYS_ONLY)
                        .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                        .readCapacityUnits(5L)
                        .writeCapacityUnits(5L)
                        .build())
                .build();

        createTableWithGsi(
                TABLE_NAME,
                "id", ScalarAttributeType.S,
                "metadataType", ScalarAttributeType.S,
                List.of(gsi)
        );

        // Create Enhanced Client table reference
        table = enhancedClient.table(
                TABLE_NAME,
                TableSchema.fromBean(OAuthMetadata.class)
        );

        // Create repository and DAO
        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(OAuthMetadata.class)
                .isFindAllUnpaginatedScanEnabled(true) // Enable findAll() for tests
                .build();
        
        final EnhancedDynamoRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        OAuthMetadata.class,
                        repositoryConfig
                );
        
        oauthMetadataDao = new OAuthMetadataDao(repository);
    }

    /**
     * Helper method to create OAuth provider metadata.
     *
     * @param id the ID (partition key)
     * @param authProviderName the authentication provider name
     * @return OAuthMetadata instance for PROVIDER type
     */
    private OAuthMetadata createProviderMetadata(final String id, final String authProviderName) {
        return OAuthMetadata.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .authenticationProviderName(authProviderName)
                .oidcMetadata(createSampleOidcMetadata())
                .activeFlag(true)
                .isDynamic(false)
                .referrerHostList(Arrays.asList("https://provider.example.com"))
                .build();
    }

    /**
     * Helper method to create OAuth client metadata.
     *
     * @param id the ID (partition key)
     * @param clientId the client ID
     * @return OAuthMetadata instance for CLIENT type
     */
    private OAuthMetadata createClientMetadata(final String id, final String clientId) {
        return OAuthMetadata.builder()
                .id(id)
                .metadataType(OAuthMetadataType.CLIENT)
                .clientInfo(createSampleClientInfo(clientId))
                .activeFlag(true)
                .isDynamic(false)
                .build();
    }

    /**
     * Helper method to create sample OIDC metadata JSON.
     *
     * @return JSONObject with sample OIDC metadata
     */
    private JSONObject createSampleOidcMetadata() {
        final JSONObject oidcMetadata = new JSONObject();
        oidcMetadata.put("issuer", "https://oauth.example.com");
        oidcMetadata.put("authorization_endpoint", "https://oauth.example.com/authorize");
        oidcMetadata.put("token_endpoint", "https://oauth.example.com/token");
        oidcMetadata.put("userinfo_endpoint", "https://oauth.example.com/userinfo");
        oidcMetadata.put("jwks_uri", "https://oauth.example.com/.well-known/jwks.json");
        return oidcMetadata;
    }

    /**
     * Helper method to create sample OAuth client info.
     *
     * @param clientId the client ID
     * @return OAuthClientInfo instance
     */
    private OAuthClientInfo createSampleClientInfo(final String clientId) {
        return OAuthClientInfo.builder()
                .clientId(clientId)
                .clientSecret("test-secret-" + clientId)
                .redirectUri("https://app.example.com/callback")
                .scope("openid,profile,email")
                .authenticationMethodType(ClientAuthenticationMethodType.SECRET_POST)
                .idTokenSigningAlgorithmSupported("RS256")
                .userIdentifierKeyName("sub")
                .build();
    }

    /**
     * Helper method to create an Audit instance.
     *
     * @param createdBy the creator name
     * @return Audit instance
     */
    private Audit createAudit(final String createdBy) {
        return Audit.builder()
                .createdById("user-123")
                .createdBy(createdBy)
                .createdDateUtc(OffsetDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save PROVIDER metadata successfully")
        void shouldSaveProviderMetadata() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("provider-001", "OktaProvider");
            metadata.setAudit(createAudit("admin"));

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getId()).isEqualTo("provider-001");
            assertThat(saved.getMetadataType()).isEqualTo(OAuthMetadataType.PROVIDER.name());
            assertThat(saved.getAuthenticationProviderName()).isEqualTo("OktaProvider");
            assertThat(saved.getActiveFlag()).isTrue();
            assertThat(saved.getIsDynamic()).isFalse();
            assertThat(saved.getOidcMetadata()).isNotNull();
            assertThat(saved.getOidcMetadata().getAsString("issuer")).isEqualTo("https://oauth.example.com");
            assertThat(saved.getAudit()).isNotNull();
            assertThat(saved.getAudit().getCreatedBy()).isEqualTo("admin");
        }

        @Test
        @DisplayName("should save CLIENT metadata successfully")
        void shouldSaveClientMetadata() {
            // Given
            final OAuthMetadata metadata = createClientMetadata("client-001", "test-client-001");

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getId()).isEqualTo("client-001");
            assertThat(saved.getMetadataType()).isEqualTo(OAuthMetadataType.CLIENT.name());
            assertThat(saved.getClientInfo()).isNotNull();
            assertThat(saved.getClientInfo().getClientId()).isEqualTo("test-client-001");
            assertThat(saved.getClientInfo().getClientSecret()).isEqualTo("test-secret-test-client-001");
            assertThat(saved.getActiveFlag()).isTrue();
        }

        @Test
        @DisplayName("should save metadata with dynamic flag true")
        void shouldSaveMetadataWithDynamicFlagTrue() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("provider-002", "DynamicProvider");
            metadata.setIsDynamic(true);

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getIsDynamic()).isTrue();
        }

        @Test
        @DisplayName("should save metadata with inactive flag")
        void shouldSaveInactiveMetadata() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("provider-003", "InactiveProvider");
            metadata.setActiveFlag(false);

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getActiveFlag()).isFalse();
        }

        @Test
        @DisplayName("should save metadata without referrer host list")
        void shouldSaveMetadataWithoutReferrerHosts() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("provider-004", "NoHostsProvider");
            metadata.setReferrerHostList(null);

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getReferrerHostList()).isNull();
        }

        @Test
        @DisplayName("should save metadata with multiple referrer hosts")
        void shouldSaveMetadataWithMultipleReferrerHosts() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("provider-005", "MultiHostProvider");
            metadata.setReferrerHostList(Arrays.asList(
                    "https://app1.example.com",
                    "https://app2.example.com",
                    "https://app3.example.com"
            ));

            // When
            final OAuthMetadata saved = oauthMetadataDao.save(metadata);

            // Then
            assertThat(saved.getReferrerHostList()).hasSize(3);
            assertThat(saved.getReferrerHostList()).containsExactly(
                    "https://app1.example.com",
                    "https://app2.example.com",
                    "https://app3.example.com"
            );
        }

        @Test
        @DisplayName("should overwrite existing metadata when saving with same composite key")
        void shouldOverwriteExistingMetadata() {
            // Given: Save initial metadata
            final OAuthMetadata initial = createProviderMetadata("provider-006", "InitialProvider");
            oauthMetadataDao.save(initial);

            // When: Save new metadata with same id and metadataType
            final OAuthMetadata updated = createProviderMetadata("provider-006", "UpdatedProvider");
            final OAuthMetadata saved = oauthMetadataDao.save(updated);

            // Then: Should overwrite
            assertThat(saved.getAuthenticationProviderName()).isEqualTo("UpdatedProvider");
            
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("provider-006", OAuthMetadataType.PROVIDER.name());
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAuthenticationProviderName()).isEqualTo("UpdatedProvider");
        }

        @Test
        @DisplayName("should save both PROVIDER and CLIENT metadata with same ID")
        void shouldSaveBothTypesWithSameId() {
            // Given: Same ID but different metadataType (composite key)
            final OAuthMetadata provider = createProviderMetadata("oauth-001", "SameIdProvider");
            final OAuthMetadata client = createClientMetadata("oauth-001", "same-id-client");

            // When
            oauthMetadataDao.save(provider);
            oauthMetadataDao.save(client);

            // Then: Both should exist independently
            final Optional<OAuthMetadata> providerRetrieved = oauthMetadataDao.findById("oauth-001", OAuthMetadataType.PROVIDER.name());
            final Optional<OAuthMetadata> clientRetrieved = oauthMetadataDao.findById("oauth-001", OAuthMetadataType.CLIENT.name());

            assertThat(providerRetrieved).isPresent();
            assertThat(clientRetrieved).isPresent();
            assertThat(providerRetrieved.get().getAuthenticationProviderName()).isEqualTo("SameIdProvider");
            assertThat(clientRetrieved.get().getClientInfo().getClientId()).isEqualTo("same-id-client");
        }
    }

    @Nested
    @DisplayName("Find By ID Operations")
    class FindByIdOperations {

        @Test
        @DisplayName("should find metadata by composite key")
        void shouldFindMetadataByCompositeKey() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("find-001", "FindProvider");
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findById("find-001", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo("find-001");
            assertThat(found.get().getMetadataType()).isEqualTo(OAuthMetadataType.PROVIDER.name());
            assertThat(found.get().getAuthenticationProviderName()).isEqualTo("FindProvider");
        }

        @Test
        @DisplayName("should return empty when composite key not found")
        void shouldReturnEmptyWhenCompositeKeyNotFound() {
            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findById("non-existent", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should distinguish between PROVIDER and CLIENT with same ID")
        void shouldDistinguishBetweenProviderAndClient() {
            // Given
            final OAuthMetadata provider = createProviderMetadata("find-002", "TestProvider");
            final OAuthMetadata client = createClientMetadata("find-002", "test-client");
            
            oauthMetadataDao.save(provider);
            oauthMetadataDao.save(client);

            // When
            final Optional<OAuthMetadata> providerFound = oauthMetadataDao.findById("find-002", OAuthMetadataType.PROVIDER.name());
            final Optional<OAuthMetadata> clientFound = oauthMetadataDao.findById("find-002", OAuthMetadataType.CLIENT.name());

            // Then
            assertThat(providerFound).isPresent();
            assertThat(clientFound).isPresent();
            assertThat(providerFound.get().getAuthenticationProviderName()).isEqualTo("TestProvider");
            assertThat(clientFound.get().getClientInfo()).isNotNull();
        }

        @Test
        @DisplayName("should find CLIENT metadata with full client info")
        void shouldFindClientMetadataWithFullClientInfo() {
            // Given
            final OAuthMetadata metadata = createClientMetadata("find-003", "full-client-info");
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findById("find-003", OAuthMetadataType.CLIENT.name());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getClientInfo()).isNotNull();
            assertThat(found.get().getClientInfo().getClientId()).isEqualTo("full-client-info");
            assertThat(found.get().getClientInfo().getRedirectUri()).isEqualTo("https://app.example.com/callback");
            assertThat(found.get().getClientInfo().getScope()).isEqualTo("openid,profile,email");
            assertThat(found.get().getClientInfo().getAuthenticationMethodType()).isEqualTo(ClientAuthenticationMethodType.SECRET_POST);
        }
    }

    @Nested
    @DisplayName("Find By Authentication Provider Name (GSI) Operations")
    class FindByAuthProviderNameOperations {

        @Test
        @DisplayName("should find metadata by authentication provider name using GSI")
        void shouldFindMetadataByAuthProviderName() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("gsi-001", "UniqueAuthProvider");
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findByAuthenticationProviderName("UniqueAuthProvider");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo("gsi-001");
            assertThat(found.get().getAuthenticationProviderName()).isEqualTo("UniqueAuthProvider");
        }

        @Test
        @DisplayName("should return empty when authentication provider name not found")
        void shouldReturnEmptyWhenAuthProviderNameNotFound() {
            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findByAuthenticationProviderName("NonExistentProvider");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should return first result when multiple entries have same auth provider name")
        void shouldReturnFirstWhenMultipleEntriesWithSameAuthProviderName() {
            // Given: Multiple entries with same auth provider name (edge case)
            final OAuthMetadata metadata1 = createProviderMetadata("gsi-002", "SharedAuthProvider");
            final OAuthMetadata metadata2 = createProviderMetadata("gsi-003", "SharedAuthProvider");
            
            oauthMetadataDao.save(metadata1);
            oauthMetadataDao.save(metadata2);

            // When
            final Optional<OAuthMetadata> found = oauthMetadataDao.findByAuthenticationProviderName("SharedAuthProvider");

            // Then: Should return one of them
            assertThat(found).isPresent();
            assertThat(found.get().getAuthenticationProviderName()).isEqualTo("SharedAuthProvider");
            assertThat(found.get().getId()).isIn("gsi-002", "gsi-003");
        }

        @Test
        @DisplayName("should distinguish between different authentication provider names")
        void shouldDistinguishBetweenDifferentAuthProviderNames() {
            // Given
            oauthMetadataDao.save(createProviderMetadata("gsi-004", "OktaAuthProvider"));
            oauthMetadataDao.save(createProviderMetadata("gsi-005", "AzureAuthProvider"));
            oauthMetadataDao.save(createProviderMetadata("gsi-006", "GoogleAuthProvider"));

            // When
            final Optional<OAuthMetadata> oktaFound = oauthMetadataDao.findByAuthenticationProviderName("OktaAuthProvider");
            final Optional<OAuthMetadata> azureFound = oauthMetadataDao.findByAuthenticationProviderName("AzureAuthProvider");
            final Optional<OAuthMetadata> googleFound = oauthMetadataDao.findByAuthenticationProviderName("GoogleAuthProvider");

            // Then
            assertThat(oktaFound).isPresent();
            assertThat(azureFound).isPresent();
            assertThat(googleFound).isPresent();
            
            assertThat(oktaFound.get().getId()).isEqualTo("gsi-004");
            assertThat(azureFound.get().getId()).isEqualTo("gsi-005");
            assertThat(googleFound.get().getId()).isEqualTo("gsi-006");
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("should update OIDC metadata")
        void shouldUpdateOidcMetadata() {
            // Given: Existing metadata
            final OAuthMetadata existing = createProviderMetadata("update-001", "UpdateOidcProvider");
            oauthMetadataDao.save(existing);

            // When: Update OIDC metadata
            final JSONObject newOidcMetadata = new JSONObject();
            newOidcMetadata.put("issuer", "https://new-oauth.example.com");
            newOidcMetadata.put("token_endpoint", "https://new-oauth.example.com/token");
            
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-001")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .oidcMetadata(newOidcMetadata)
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-001", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getOidcMetadata().getAsString("issuer")).isEqualTo("https://new-oauth.example.com");
            assertThat(updated.get().getAuthenticationProviderName()).isEqualTo("UpdateOidcProvider"); // Should preserve
        }

        @Test
        @DisplayName("should update authentication provider name")
        void shouldUpdateAuthenticationProviderName() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-002", "OldAuthProvider");
            oauthMetadataDao.save(existing);

            // When
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-002")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .authenticationProviderName("NewAuthProvider")
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-002", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getAuthenticationProviderName()).isEqualTo("NewAuthProvider");
        }

        @Test
        @DisplayName("should update active flag")
        void shouldUpdateActiveFlag() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-003", "ActiveProvider");
            existing.setActiveFlag(true);
            oauthMetadataDao.save(existing);

            // When
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-003")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .activeFlag(false)
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-003", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getActiveFlag()).isFalse();
        }

        @Test
        @DisplayName("should update dynamic flag")
        void shouldUpdateDynamicFlag() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-004", "DynamicProvider");
            existing.setIsDynamic(false);
            oauthMetadataDao.save(existing);

            // When
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-004")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .isDynamic(true)
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-004", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getIsDynamic()).isTrue();
        }

        @Test
        @DisplayName("should update referrer host list")
        void shouldUpdateReferrerHostList() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-005", "ReferrerProvider");
            existing.setReferrerHostList(Arrays.asList("https://old1.com", "https://old2.com"));
            oauthMetadataDao.save(existing);

            // When
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-005")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .referrerHostList(Arrays.asList("https://new1.com", "https://new2.com", "https://new3.com"))
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-005", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getReferrerHostList()).containsExactly(
                    "https://new1.com", "https://new2.com", "https://new3.com"
            );
        }

        @Test
        @DisplayName("should update client info")
        void shouldUpdateClientInfo() {
            // Given
            final OAuthMetadata existing = createClientMetadata("update-006", "old-client");
            oauthMetadataDao.save(existing);

            // When
            final OAuthClientInfo newClientInfo = createSampleClientInfo("new-client");
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-006")
                    .metadataType(OAuthMetadataType.CLIENT)
                    .clientInfo(newClientInfo)
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-006", OAuthMetadataType.CLIENT.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getClientInfo().getClientId()).isEqualTo("new-client");
        }

        @Test
        @DisplayName("should update audit information")
        void shouldUpdateAuditInformation() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-007", "AuditProvider");
            existing.setAudit(createAudit("creator"));
            oauthMetadataDao.save(existing);

            // When
            final Audit updatedAudit = createAudit("modifier");
            updatedAudit.setLastModifiedById("user-456");
            updatedAudit.setLastModifiedBy("modifier");
            updatedAudit.setLastModifiedDateUtc(OffsetDateTime.now());
            
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-007")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .audit(updatedAudit)
                    .build();
            
            oauthMetadataDao.update(update);

            // Then
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-007", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getAudit()).isNotNull();
            assertThat(updated.get().getAudit().getLastModifiedBy()).isEqualTo("modifier");
        }

        @Test
        @DisplayName("should perform partial update without affecting other fields")
        void shouldPerformPartialUpdate() {
            // Given
            final OAuthMetadata existing = createProviderMetadata("update-008", "PartialProvider");
            existing.setReferrerHostList(Arrays.asList("https://keep.com"));
            existing.setActiveFlag(true);
            existing.setAudit(createAudit("original"));
            oauthMetadataDao.save(existing);

            // When: Update only auth provider name
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("update-008")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .authenticationProviderName("UpdatedPartialProvider")
                    .build();
            
            oauthMetadataDao.update(update);

            // Then: Only auth provider name should change, others preserved
            final Optional<OAuthMetadata> updated = oauthMetadataDao.findById("update-008", OAuthMetadataType.PROVIDER.name());
            assertThat(updated).isPresent();
            assertThat(updated.get().getAuthenticationProviderName()).isEqualTo("UpdatedPartialProvider");
            assertThat(updated.get().getReferrerHostList()).containsExactly("https://keep.com");
            assertThat(updated.get().getActiveFlag()).isTrue();
            assertThat(updated.get().getAudit().getCreatedBy()).isEqualTo("original");
        }

        @Test
        @DisplayName("should throw exception when updating non-existent metadata")
        void shouldThrowExceptionWhenUpdatingNonExistent() {
            // Given
            final OAuthMetadata update = OAuthMetadata.builder()
                    .id("non-existent")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .authenticationProviderName("SomeProvider")
                    .build();

            // When/Then
            assertThatThrownBy(() -> oauthMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("No OAuthMetadata found with id: non-existent");
        }

        @Test
        @DisplayName("should throw exception when update has null ID")
        void shouldThrowExceptionWhenUpdateHasNullId() {
            // Given
            final OAuthMetadata update = OAuthMetadata.builder()
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .authenticationProviderName("SomeProvider")
                    .build();

            // When/Then
            assertThatThrownBy(() -> oauthMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id and metadataType must not be null");
        }

        @Test
        @DisplayName("should throw exception when update has null metadataType")
        void shouldThrowExceptionWhenUpdateHasNullMetadataType() {
            // Given
            final OAuthMetadata update = new OAuthMetadata();
            update.setId("some-id");
            update.setAuthenticationProviderName("SomeProvider");

            // When/Then
            assertThatThrownBy(() -> oauthMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("id and metadataType must not be null");
        }

        @Test
        @DisplayName("should throw exception when update metadata is null")
        void shouldThrowExceptionWhenUpdateMetadataIsNull() {
            // When/Then
            assertThatThrownBy(() -> oauthMetadataDao.update(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("metadata cannot be null");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete metadata successfully")
        void shouldDeleteMetadataSuccessfully() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("delete-001", "DeleteProvider");
            oauthMetadataDao.save(metadata);

            // When
            oauthMetadataDao.delete(metadata);

            // Then: Should not be found
            final Optional<OAuthMetadata> found = oauthMetadataDao.findById("delete-001", OAuthMetadataType.PROVIDER.name());
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should delete only specified metadata with composite key")
        void shouldDeleteOnlySpecifiedMetadata() {
            // Given: Save both PROVIDER and CLIENT with same ID
            final OAuthMetadata provider = createProviderMetadata("delete-002", "DeleteProviderOnly");
            final OAuthMetadata client = createClientMetadata("delete-002", "keep-client");
            
            oauthMetadataDao.save(provider);
            oauthMetadataDao.save(client);

            // When: Delete only provider
            oauthMetadataDao.delete(provider);

            // Then: Provider should be deleted, client should remain
            final Optional<OAuthMetadata> providerFound = oauthMetadataDao.findById("delete-002", OAuthMetadataType.PROVIDER.name());
            final Optional<OAuthMetadata> clientFound = oauthMetadataDao.findById("delete-002", OAuthMetadataType.CLIENT.name());

            assertThat(providerFound).isEmpty();
            assertThat(clientFound).isPresent();
        }

        @Test
        @DisplayName("should handle delete of non-existent metadata gracefully")
        void shouldHandleDeleteOfNonExistentMetadata() {
            // Given: Non-existent metadata
            final OAuthMetadata nonExistent = OAuthMetadata.builder()
                    .id("non-existent")
                    .metadataType(OAuthMetadataType.PROVIDER)
                    .build();

            // When/Then: Should not throw exception
            oauthMetadataDao.delete(nonExistent);
        }
    }

    @Nested
    @DisplayName("Find All Operations")
    class FindAllOperations {

        @Test
        @DisplayName("should return all saved metadata")
        void shouldReturnAllSavedMetadata() {
            // Given
            oauthMetadataDao.save(createProviderMetadata("findall-001", "Provider1"));
            oauthMetadataDao.save(createProviderMetadata("findall-002", "Provider2"));
            oauthMetadataDao.save(createClientMetadata("findall-003", "client1"));

            // When
            final List<OAuthMetadata> allMetadata = oauthMetadataDao.findAll();

            // Then
            assertThat(allMetadata).hasSizeGreaterThanOrEqualTo(3);
            assertThat(allMetadata).extracting(OAuthMetadata::getId)
                    .contains("findall-001", "findall-002", "findall-003");
        }

        @Test
        @DisplayName("should return empty list when no metadata exists")
        void shouldReturnEmptyListWhenNoMetadataExists() {
            // When
            final List<OAuthMetadata> allMetadata = oauthMetadataDao.findAll();

            // Then
            assertThat(allMetadata).isEmpty();
        }

        @Test
        @DisplayName("should return all metadata including active and inactive")
        void shouldReturnAllMetadataIncludingActiveAndInactive() {
            // Given
            final OAuthMetadata active = createProviderMetadata("findall-004", "ActiveProvider");
            active.setActiveFlag(true);
            
            final OAuthMetadata inactive = createProviderMetadata("findall-005", "InactiveProvider");
            inactive.setActiveFlag(false);
            
            oauthMetadataDao.save(active);
            oauthMetadataDao.save(inactive);

            // When
            final List<OAuthMetadata> allMetadata = oauthMetadataDao.findAll();

            // Then
            assertThat(allMetadata).hasSizeGreaterThanOrEqualTo(2);
            assertThat(allMetadata).anyMatch(m -> m.getActiveFlag() != null && m.getActiveFlag());
            assertThat(allMetadata).anyMatch(m -> m.getActiveFlag() != null && !m.getActiveFlag());
        }
    }

    @Nested
    @DisplayName("Metadata Type Handling")
    class MetadataTypeHandling {

        @Test
        @DisplayName("should save and retrieve PROVIDER type metadata")
        void shouldSaveAndRetrieveProviderType() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("type-001", "ProviderType");

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("type-001", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMetadataType()).isEqualTo(OAuthMetadataType.PROVIDER.name());
        }

        @Test
        @DisplayName("should save and retrieve CLIENT type metadata")
        void shouldSaveAndRetrieveClientType() {
            // Given
            final OAuthMetadata metadata = createClientMetadata("type-002", "client-type");

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("type-002", OAuthMetadataType.CLIENT.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getMetadataType()).isEqualTo(OAuthMetadataType.CLIENT.name());
        }

        @Test
        @DisplayName("should distinguish between PROVIDER and CLIENT types with same ID")
        void shouldDistinguishBetweenProviderAndClientTypes() {
            // Given
            final OAuthMetadata provider = createProviderMetadata("type-003", "MixedProvider");
            final OAuthMetadata client = createClientMetadata("type-003", "mixed-client");
            
            oauthMetadataDao.save(provider);
            oauthMetadataDao.save(client);

            // When
            final List<OAuthMetadata> all = oauthMetadataDao.findAll();

            // Then
            assertThat(all).hasSizeGreaterThanOrEqualTo(2);
            assertThat(all).anyMatch(m -> m.getId().equals("type-003") && m.getMetadataType().equals(OAuthMetadataType.PROVIDER.name()));
            assertThat(all).anyMatch(m -> m.getId().equals("type-003") && m.getMetadataType().equals(OAuthMetadataType.CLIENT.name()));
        }
    }

    @Nested
    @DisplayName("OIDC Metadata Handling")
    class OidcMetadataHandling {

        @Test
        @DisplayName("should save and retrieve OIDC metadata with all fields")
        void shouldSaveAndRetrieveOidcMetadataWithAllFields() {
            // Given
            final JSONObject oidcMetadata = new JSONObject();
            oidcMetadata.put("issuer", "https://issuer.example.com");
            oidcMetadata.put("authorization_endpoint", "https://issuer.example.com/auth");
            oidcMetadata.put("token_endpoint", "https://issuer.example.com/token");
            oidcMetadata.put("userinfo_endpoint", "https://issuer.example.com/userinfo");
            oidcMetadata.put("jwks_uri", "https://issuer.example.com/jwks");
            
            final OAuthMetadata metadata = createProviderMetadata("oidc-001", "OidcProvider");
            metadata.setOidcMetadata(oidcMetadata);
            
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("oidc-001", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getOidcMetadata()).isNotNull();
            assertThat(retrieved.get().getOidcMetadata().getAsString("issuer")).isEqualTo("https://issuer.example.com");
            assertThat(retrieved.get().getOidcMetadata().getAsString("authorization_endpoint")).isEqualTo("https://issuer.example.com/auth");
            assertThat(retrieved.get().getOidcMetadata().getAsString("token_endpoint")).isEqualTo("https://issuer.example.com/token");
        }

        @Test
        @DisplayName("should handle empty OIDC metadata")
        void shouldHandleEmptyOidcMetadata() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("oidc-002", "EmptyOidcProvider");
            metadata.setOidcMetadata(new JSONObject());
            
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("oidc-002", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getOidcMetadata()).isNotNull();
            assertThat(retrieved.get().getOidcMetadata()).isEmpty();
        }

        @Test
        @DisplayName("should handle null OIDC metadata")
        void shouldHandleNullOidcMetadata() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("oidc-003", "NullOidcProvider");
            metadata.setOidcMetadata(null);
            
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("oidc-003", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getOidcMetadata()).isNull();
        }
    }

    @Nested
    @DisplayName("Client Info Handling")
    class ClientInfoHandling {

        @Test
        @DisplayName("should save and retrieve client info with all fields")
        void shouldSaveAndRetrieveClientInfoWithAllFields() {
            // Given
            final OAuthClientInfo clientInfo = OAuthClientInfo.builder()
                    .clientId("full-client")
                    .clientSecret("secret-123")
                    .redirectUri("https://app.example.com/oauth/callback")
                    .scope("openid,profile,email,address")
                    .authenticationMethodType(ClientAuthenticationMethodType.SECRET_BASIC)
                    .idTokenSigningAlgorithmSupported("RS256")
                    .userIdentifierKeyName("email")
                    .build();
            
            final OAuthMetadata metadata = createClientMetadata("client-001", "full-client");
            metadata.setClientInfo(clientInfo);
            
            oauthMetadataDao.save(metadata);

            // When
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("client-001", OAuthMetadataType.CLIENT.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getClientInfo()).isNotNull();
            assertThat(retrieved.get().getClientInfo().getClientId()).isEqualTo("full-client");
            assertThat(retrieved.get().getClientInfo().getClientSecret()).isEqualTo("secret-123");
            assertThat(retrieved.get().getClientInfo().getRedirectUri()).isEqualTo("https://app.example.com/oauth/callback");
            assertThat(retrieved.get().getClientInfo().getScope()).isEqualTo("openid,profile,email,address");
            assertThat(retrieved.get().getClientInfo().getAuthenticationMethodType()).isEqualTo(ClientAuthenticationMethodType.SECRET_BASIC);
            assertThat(retrieved.get().getClientInfo().getUserIdentifierKeyName()).isEqualTo("email");
        }

        @Test
        @DisplayName("should handle different authentication method types")
        void shouldHandleDifferentAuthenticationMethodTypes() {
            // Given
            final OAuthMetadata secretPost = createClientMetadata("client-002", "secret-post-client");
            secretPost.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_POST);
            
            final OAuthMetadata secretBasic = createClientMetadata("client-003", "secret-basic-client");
            secretBasic.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_BASIC);
            
            oauthMetadataDao.save(secretPost);
            oauthMetadataDao.save(secretBasic);

            // When
            final Optional<OAuthMetadata> retrievedPost = oauthMetadataDao.findById("client-002", OAuthMetadataType.CLIENT.name());
            final Optional<OAuthMetadata> retrievedBasic = oauthMetadataDao.findById("client-003", OAuthMetadataType.CLIENT.name());

            // Then
            assertThat(retrievedPost).isPresent();
            assertThat(retrievedPost.get().getClientInfo().getAuthenticationMethodType()).isEqualTo(ClientAuthenticationMethodType.SECRET_POST);
            
            assertThat(retrievedBasic).isPresent();
            assertThat(retrievedBasic.get().getClientInfo().getAuthenticationMethodType()).isEqualTo(ClientAuthenticationMethodType.SECRET_BASIC);
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle ID with special characters")
        void shouldHandleIdWithSpecialCharacters() {
            // Given
            final String specialId = "oauth-provider-2024_v1.0-beta";
            final OAuthMetadata metadata = createProviderMetadata(specialId, "SpecialIdProvider");

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById(specialId, OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getId()).isEqualTo(specialId);
        }

        @Test
        @DisplayName("should handle very long authentication provider name")
        void shouldHandleVeryLongAuthenticationProviderName() {
            // Given
            final String longAuthProviderName = "VeryLongAuthenticationProviderNameForTestingPurposesWithManyCharacters2024";
            final OAuthMetadata metadata = createProviderMetadata("edge-001", longAuthProviderName);

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("edge-001", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAuthenticationProviderName()).isEqualTo(longAuthProviderName);
        }

        @Test
        @DisplayName("should handle very long referrer host URLs")
        void shouldHandleVeryLongReferrerHostUrls() {
            // Given
            final String longUrl = "https://very-long-subdomain-name-for-testing-purposes.example-company-domain.com/path/to/oauth/callback";
            final OAuthMetadata metadata = createProviderMetadata("edge-002", "LongUrlProvider");
            metadata.setReferrerHostList(Arrays.asList(longUrl));

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("edge-002", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).containsExactly(longUrl);
        }

        @Test
        @DisplayName("should handle duplicate referrer hosts in list")
        void shouldHandleDuplicateReferrerHostsInList() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata("edge-003", "DuplicateHostsProvider");
            metadata.setReferrerHostList(Arrays.asList(
                    "https://duplicate.com",
                    "https://duplicate.com",
                    "https://unique.com"
            ));

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("edge-003", OAuthMetadataType.PROVIDER.name());

            // Then: Should preserve duplicates (list behavior)
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).hasSize(3);
        }

        @Test
        @DisplayName("should handle complex OIDC metadata with nested objects")
        void shouldHandleComplexOidcMetadataWithNestedObjects() {
            // Given
            final JSONObject oidcMetadata = new JSONObject();
            oidcMetadata.put("issuer", "https://complex.example.com");
            
            final JSONObject nestedObject = new JSONObject();
            nestedObject.put("key1", "value1");
            nestedObject.put("key2", 123);
            oidcMetadata.put("nested", nestedObject);
            
            final OAuthMetadata metadata = createProviderMetadata("edge-004", "ComplexOidcProvider");
            metadata.setOidcMetadata(oidcMetadata);

            // When
            oauthMetadataDao.save(metadata);
            final Optional<OAuthMetadata> retrieved = oauthMetadataDao.findById("edge-004", OAuthMetadataType.PROVIDER.name());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getOidcMetadata()).isNotNull();
            assertThat(retrieved.get().getOidcMetadata().get("nested")).isNotNull();
        }
    }
}
