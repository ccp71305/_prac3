package com.inttra.mercury.sso.oauth.services;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import jakarta.ws.rs.NotFoundException;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link OAuthMetadataService} operations.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual service and DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance or mocks.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Delete OAuth metadata by id and type (PROVIDER and CLIENT)</li>
 *   <li>Delete metadata validation (null, empty, blank IDs)</li>
 *   <li>Delete metadata type validation (null, invalid types)</li>
 *   <li>Delete metadata not found scenarios</li>
 *   <li>Delete metadata with various states (active, inactive, dynamic)</li>
 *   <li>Delete metadata with client info</li>
 *   <li>Delete metadata with referrer hosts</li>
 *   <li>Delete metadata composite key handling (same ID, different types)</li>
 *   <li>Delete metadata special characters in ID</li>
 *   <li>Delete metadata logging and audit trail</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("OAuthMetadataService Integration Tests")
class OAuthMetadataServiceIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "OAuthMetadata";
    private static final String GSI_AUTH_PROVIDER_NAME = OAuthMetadata.AUTHENTICATION_PROVIDER_NAME_INDEX;
    
    private OAuthMetadataService oauthMetadataService;
    private OAuthMetadataDao oauthMetadataDao;
    private DynamoDbTable<OAuthMetadata> table;
    private InttraPrincipal testUser;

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
                .isFindAllUnpaginatedScanEnabled(true)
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
        oauthMetadataService = new OAuthMetadataService(oauthMetadataDao, null, null);

        // Create test user
        testUser = new InttraPrincipal();
        testUser.setId("test-user");
        testUser.setCompanyId(100);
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
                .audit(createAudit("system"))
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
                .audit(createAudit("system"))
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
    @DisplayName("Delete Success Scenarios")
    class DeleteSuccessScenarios {

        @Test
        @DisplayName("should delete PROVIDER metadata successfully")
        void shouldDeleteProviderMetadataSuccessfully() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata(
                    "https://accounts.provider.com",
                    "TestProvider"
            );
            oauthMetadataDao.save(metadata);

            // Verify metadata exists
            Optional<OAuthMetadata> beforeDelete = oauthMetadataDao.findById(
                    "https://accounts.provider.com",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(beforeDelete).isPresent();

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "https://accounts.provider.com",
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then: Verify metadata is deleted
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "https://accounts.provider.com",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete CLIENT metadata successfully")
        void shouldDeleteClientMetadataSuccessfully() {
            // Given
            final OAuthMetadata metadata = createClientMetadata(
                    "client-app-001",
                    "test-client-001"
            );
            oauthMetadataDao.save(metadata);

            // Verify metadata exists
            Optional<OAuthMetadata> beforeDelete = oauthMetadataDao.findById(
                    "client-app-001",
                    OAuthMetadataType.CLIENT.name()
            );
            assertThat(beforeDelete).isPresent();

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "client-app-001",
                    OAuthMetadataType.CLIENT.name()
            );

            // Then: Verify metadata is deleted
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "client-app-001",
                    OAuthMetadataType.CLIENT.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete only specified metadata type with same ID")
        void shouldDeleteOnlySpecifiedMetadataType() {
            // Given: Save both PROVIDER and CLIENT with same ID
            final String commonId = "same-id-001";
            final OAuthMetadata provider = createProviderMetadata(commonId, "ProviderSameId");
            final OAuthMetadata client = createClientMetadata(commonId, "client-same-id");
            
            oauthMetadataDao.save(provider);
            oauthMetadataDao.save(client);

            // Verify both exist
            assertThat(oauthMetadataDao.findById(commonId, OAuthMetadataType.PROVIDER.name())).isPresent();
            assertThat(oauthMetadataDao.findById(commonId, OAuthMetadataType.CLIENT.name())).isPresent();

            // When: Delete only PROVIDER
            oauthMetadataService.deleteMetadata(
                    testUser,
                    commonId,
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then: Only provider should be deleted, client should remain
            Optional<OAuthMetadata> providerAfter = oauthMetadataDao.findById(commonId, OAuthMetadataType.PROVIDER.name());
            Optional<OAuthMetadata> clientAfter = oauthMetadataDao.findById(commonId, OAuthMetadataType.CLIENT.name());

            assertThat(providerAfter).isEmpty();
            assertThat(clientAfter).isPresent();
            assertThat(clientAfter.get().getClientInfo()).isNotNull();
            assertThat(clientAfter.get().getClientInfo().getClientId()).isEqualTo("client-same-id");
        }

        @Test
        @DisplayName("should delete inactive metadata successfully")
        void shouldDeleteInactiveMetadataSuccessfully() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata(
                    "inactive-provider-001",
                    "InactiveProvider"
            );
            metadata.setActiveFlag(false);
            oauthMetadataDao.save(metadata);

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "inactive-provider-001",
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "inactive-provider-001",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete dynamic metadata successfully")
        void shouldDeleteDynamicMetadataSuccessfully() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata(
                    "dynamic-provider-001",
                    "DynamicProvider"
            );
            metadata.setIsDynamic(true);
            oauthMetadataDao.save(metadata);

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "dynamic-provider-001",
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "dynamic-provider-001",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete metadata with client info populated")
        void shouldDeleteMetadataWithClientInfo() {
            // Given
            final OAuthMetadata metadata = createClientMetadata(
                    "client-with-info",
                    "full-client-info"
            );
            oauthMetadataDao.save(metadata);

            // Verify client info is populated
            Optional<OAuthMetadata> beforeDelete = oauthMetadataDao.findById(
                    "client-with-info",
                    OAuthMetadataType.CLIENT.name()
            );
            assertThat(beforeDelete).isPresent();
            assertThat(beforeDelete.get().getClientInfo()).isNotNull();
            assertThat(beforeDelete.get().getClientInfo().getClientId()).isEqualTo("full-client-info");

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "client-with-info",
                    OAuthMetadataType.CLIENT.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "client-with-info",
                    OAuthMetadataType.CLIENT.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete metadata with referrer hosts populated")
        void shouldDeleteMetadataWithReferrerHosts() {
            // Given
            final OAuthMetadata metadata = createProviderMetadata(
                    "provider-with-referrers",
                    "ProviderWithReferrers"
            );
            metadata.setReferrerHostList(Arrays.asList(
                    "https://app1.example.com",
                    "https://app2.example.com",
                    "https://app3.example.com"
            ));
            oauthMetadataDao.save(metadata);

            // Verify referrer hosts are populated
            Optional<OAuthMetadata> beforeDelete = oauthMetadataDao.findById(
                    "provider-with-referrers",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(beforeDelete).isPresent();
            assertThat(beforeDelete.get().getReferrerHostList()).hasSize(3);

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    "provider-with-referrers",
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    "provider-with-referrers",
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete metadata with special characters in ID")
        void shouldDeleteMetadataWithSpecialCharactersInId() {
            // Given
            final String idWithSpecialChars = "https://auth.example.com/oauth2/v1?param=value&other=123";
            final OAuthMetadata metadata = createProviderMetadata(
                    idWithSpecialChars,
                    "ProviderSpecialChars"
            );
            oauthMetadataDao.save(metadata);

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    idWithSpecialChars,
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    idWithSpecialChars,
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }

        @Test
        @DisplayName("should delete metadata with very long ID")
        void shouldDeleteMetadataWithVeryLongId() {
            // Given
            final String longId = "https://accounts.example.com/very/long/path/with/many/segments/" +
                    "to/test/maximum/length/handling/in/delete/operation/" + "a".repeat(100);
            final OAuthMetadata metadata = createProviderMetadata(longId, "ProviderLongId");
            oauthMetadataDao.save(metadata);

            // When
            oauthMetadataService.deleteMetadata(
                    testUser,
                    longId,
                    OAuthMetadataType.PROVIDER.name()
            );

            // Then
            Optional<OAuthMetadata> afterDelete = oauthMetadataDao.findById(
                    longId,
                    OAuthMetadataType.PROVIDER.name()
            );
            assertThat(afterDelete).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Error Scenarios")
    class DeleteErrorScenarios {

        @Test
        @DisplayName("should throw NotFoundException when metadata does not exist")
        void shouldThrowNotFoundExceptionWhenMetadataDoesNotExist() {
            // Given: No metadata with this ID exists

            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        "non-existent-id",
                        OAuthMetadataType.PROVIDER.name()
                )
            )
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("No metadata found");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when id is null")
        void shouldThrowIllegalArgumentExceptionWhenIdIsNull() {
            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        null,
                        OAuthMetadataType.PROVIDER.name()
                )
            )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Id cannot be blank");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when id is empty")
        void shouldThrowIllegalArgumentExceptionWhenIdIsEmpty() {
            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        "",
                        OAuthMetadataType.PROVIDER.name()
                )
            )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Id cannot be blank");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when id is blank")
        void shouldThrowIllegalArgumentExceptionWhenIdIsBlank() {
            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        "   ",
                        OAuthMetadataType.PROVIDER.name()
                )
            )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Id cannot be blank");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when metadataType is null")
        void shouldThrowIllegalArgumentExceptionWhenMetadataTypeIsNull() {
            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        "some-id",
                        null
                )
            )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid value for MetadataType");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when metadataType is invalid")
        void shouldThrowIllegalArgumentExceptionWhenMetadataTypeIsInvalid() {
            // When/Then
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        "some-id",
                        "INVALID_TYPE"
                )
            )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("No enum constant");
        }

        @Test
        @DisplayName("should throw NotFoundException when deleting PROVIDER type but only CLIENT exists")
        void shouldThrowNotFoundExceptionWhenWrongTypeSpecified() {
            // Given: Save CLIENT metadata
            final String id = "mixed-type-001";
            final OAuthMetadata client = createClientMetadata(id, "client-only");
            oauthMetadataDao.save(client);

            // When/Then: Try to delete as PROVIDER (wrong type)
            assertThatThrownBy(() -> 
                oauthMetadataService.deleteMetadata(
                        testUser,
                        id,
                        OAuthMetadataType.PROVIDER.name()
                )
            )
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("No metadata found");

            // Verify CLIENT still exists
            Optional<OAuthMetadata> clientAfter = oauthMetadataDao.findById(id, OAuthMetadataType.CLIENT.name());
            assertThat(clientAfter).isPresent();
        }
    }

    @Nested
    @DisplayName("Delete Verification Scenarios")
    class DeleteVerificationScenarios {

        @Test
        @DisplayName("should verify metadata is not retrievable after deletion")
        void shouldVerifyMetadataIsNotRetrievableAfterDeletion() {
            // Given
            final String id = "verify-delete-001";
            final OAuthMetadata metadata = createProviderMetadata(id, "VerifyDeleteProvider");
            oauthMetadataDao.save(metadata);

            // When: Delete the metadata
            oauthMetadataService.deleteMetadata(testUser, id, OAuthMetadataType.PROVIDER.name());

            // Then: Verify it cannot be retrieved
            Optional<OAuthMetadata> found = oauthMetadataDao.findById(id, OAuthMetadataType.PROVIDER.name());
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should verify findAll does not return deleted metadata")
        void shouldVerifyFindAllDoesNotReturnDeletedMetadata() {
            // Given: Create and save multiple metadata
            final OAuthMetadata metadata1 = createProviderMetadata("findall-001", "Provider1");
            final OAuthMetadata metadata2 = createProviderMetadata("findall-002", "Provider2");
            final OAuthMetadata metadata3 = createProviderMetadata("findall-003", "Provider3");
            
            oauthMetadataDao.save(metadata1);
            oauthMetadataDao.save(metadata2);
            oauthMetadataDao.save(metadata3);

            // Verify all three exist
            List<OAuthMetadata> beforeDelete = oauthMetadataDao.findAll();
            assertThat(beforeDelete).hasSizeGreaterThanOrEqualTo(3);

            // When: Delete one metadata
            oauthMetadataService.deleteMetadata(testUser, "findall-002", OAuthMetadataType.PROVIDER.name());

            // Then: Verify findAll returns only remaining metadata
            List<OAuthMetadata> afterDelete = oauthMetadataDao.findAll();
            assertThat(afterDelete).extracting(OAuthMetadata::getId)
                    .contains("findall-001", "findall-003")
                    .doesNotContain("findall-002");
        }

        @Test
        @DisplayName("should allow re-creating metadata after deletion")
        void shouldAllowReCreatingMetadataAfterDeletion() {
            // Given: Create, save, and delete metadata
            final String id = "recreate-001";
            final OAuthMetadata originalMetadata = createProviderMetadata(id, "OriginalProvider");
            oauthMetadataDao.save(originalMetadata);
            
            oauthMetadataService.deleteMetadata(testUser, id, OAuthMetadataType.PROVIDER.name());

            // Verify deletion
            assertThat(oauthMetadataDao.findById(id, OAuthMetadataType.PROVIDER.name())).isEmpty();

            // When: Create new metadata with same ID
            final OAuthMetadata newMetadata = createProviderMetadata(id, "NewProvider");
            oauthMetadataDao.save(newMetadata);

            // Then: Verify new metadata exists
            Optional<OAuthMetadata> found = oauthMetadataDao.findById(id, OAuthMetadataType.PROVIDER.name());
            assertThat(found).isPresent();
            assertThat(found.get().getAuthenticationProviderName()).isEqualTo("NewProvider");
        }

        @Test
        @DisplayName("should verify deletion of multiple metadata items sequentially")
        void shouldVerifyDeletionOfMultipleMetadataSequentially() {
            // Given: Create multiple metadata
            final OAuthMetadata metadata1 = createProviderMetadata("multi-001", "Provider1");
            final OAuthMetadata metadata2 = createProviderMetadata("multi-002", "Provider2");
            final OAuthMetadata metadata3 = createClientMetadata("multi-003", "client-1");
            
            oauthMetadataDao.save(metadata1);
            oauthMetadataDao.save(metadata2);
            oauthMetadataDao.save(metadata3);

            // When: Delete all three sequentially
            oauthMetadataService.deleteMetadata(testUser, "multi-001", OAuthMetadataType.PROVIDER.name());
            oauthMetadataService.deleteMetadata(testUser, "multi-002", OAuthMetadataType.PROVIDER.name());
            oauthMetadataService.deleteMetadata(testUser, "multi-003", OAuthMetadataType.CLIENT.name());

            // Then: Verify all are deleted
            assertThat(oauthMetadataDao.findById("multi-001", OAuthMetadataType.PROVIDER.name())).isEmpty();
            assertThat(oauthMetadataDao.findById("multi-002", OAuthMetadataType.PROVIDER.name())).isEmpty();
            assertThat(oauthMetadataDao.findById("multi-003", OAuthMetadataType.CLIENT.name())).isEmpty();
        }
    }
}
