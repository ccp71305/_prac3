package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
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
 * Integration test for {@link SamlMetadataDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Save SAML metadata operations</li>
 *   <li>Find SAML metadata by entity ID</li>
 *   <li>Find SAML metadata by IDP provider name (GSI query)</li>
 *   <li>Update SAML metadata (partial updates)</li>
 *   <li>Find all SAML metadata</li>
 *   <li>Entity descriptor type handling (IDP vs SP)</li>
 *   <li>Active flag management</li>
 *   <li>Referrer host list operations</li>
 *   <li>Audit trail tracking</li>
 *   <li>Null and edge case handling</li>
 *   <li>Update validation scenarios</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("SamlMetadataDao Integration Tests")
class SamlMetadataDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "SAMLMetadata";
    private static final String GSI_IDP_PROVIDER_NAME = SAMLMetadata.IDENTITY_PROVIDER_NAME_INDEX;
    
    private SamlMetadataDao samlMetadataDao;
    private DynamoDbTable<SAMLMetadata> table;

    @BeforeEach
    void setUp() {
        // Create table with GSI for IDP provider name queries
        final GlobalSecondaryIndex gsi = GlobalSecondaryIndex.builder()
                .indexName(GSI_IDP_PROVIDER_NAME)
                .keySchema(
                        KeySchemaElement.builder()
                                .attributeName("idpProviderName")
                                .keyType(KeyType.HASH)
                                .build()
                )
                .projection(Projection.builder()
                        .projectionType(ProjectionType.ALL)
                        .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                        .readCapacityUnits(5L)
                        .writeCapacityUnits(5L)
                        .build())
                .build();

        createTableWithGsi(
                TABLE_NAME,
                "entityId", ScalarAttributeType.S,
                null, null,
                List.of(gsi)
        );

        // Create Enhanced Client table reference
        table = enhancedClient.table(
                TABLE_NAME,
                TableSchema.fromBean(SAMLMetadata.class)
        );

        // Create repository and DAO
        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(SAMLMetadata.class)
                .isFindAllUnpaginatedScanEnabled(true) // Enable findAll() for tests
                .build();
        
        final EnhancedDynamoRepository<SAMLMetadata, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        SAMLMetadata.class,
                        repositoryConfig
                );
        
        samlMetadataDao = new SamlMetadataDao(repository);
    }

    /**
     * Helper method to create a basic SAML metadata for IDP.
     *
     * @param entityId the entity ID
     * @param idpProviderName the IDP provider name
     * @return SAMLMetadata instance
     */
    private SAMLMetadata createIdpMetadata(final String entityId, final String idpProviderName) {
        return SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .idpProviderName(idpProviderName)
                .entityDescriptor(createSampleEntityDescriptor(entityId))
                .activeFlag(true)
                .referrerHostList(Arrays.asList("https://example.com", "https://test.com"))
                .build();
    }

    /**
     * Helper method to create SAML metadata for SP (Service Provider).
     *
     * @param entityId the entity ID
     * @return SAMLMetadata instance
     */
    private SAMLMetadata createSpMetadata(final String entityId) {
        return SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.SP)
                .entityDescriptor(createSampleEntityDescriptor(entityId))
                .activeFlag(true)
                .build();
    }

    /**
     * Helper method to create a sample entity descriptor XML.
     *
     * @param entityId the entity ID
     * @return Base64 encoded entity descriptor XML
     */
    private String createSampleEntityDescriptor(final String entityId) {
        // This is a simplified sample; in real scenarios, this would be proper SAML XML
        final String xml = String.format(
            "<?xml version=\"1.0\"?><EntityDescriptor entityID=\"%s\" xmlns=\"urn:oasis:names:tc:SAML:2.0:metadata\"></EntityDescriptor>",
            entityId
        );
        return java.util.Base64.getEncoder().encodeToString(xml.getBytes());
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
        @DisplayName("should save IDP metadata successfully")
        void shouldSaveIdpMetadata() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("idp-entity-001", "OktaIDP");
            metadata.setAudit(createAudit("admin"));

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getEntityId()).isEqualTo("idp-entity-001");
            assertThat(saved.getIdpProviderName()).isEqualTo("OktaIDP");
            assertThat(saved.getEntityDescriptorType()).isEqualTo(EntityDescriptorType.IDP);
            assertThat(saved.isActive()).isTrue();
            assertThat(saved.getReferrerHostList()).containsExactly("https://example.com", "https://test.com");
            assertThat(saved.getAudit()).isNotNull();
            assertThat(saved.getAudit().getCreatedBy()).isEqualTo("admin");
        }

        @Test
        @DisplayName("should save SP metadata successfully")
        void shouldSaveSpMetadata() {
            // Given
            final SAMLMetadata metadata = createSpMetadata("sp-entity-001");

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getEntityId()).isEqualTo("sp-entity-001");
            assertThat(saved.getEntityDescriptorType()).isEqualTo(EntityDescriptorType.SP);
            assertThat(saved.isActive()).isTrue();
        }

        @Test
        @DisplayName("should save metadata with inactive flag")
        void shouldSaveInactiveMetadata() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("idp-entity-002", "AzureAD");
            metadata.setActiveFlag(false);

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.isActive()).isFalse();
        }

        @Test
        @DisplayName("should save metadata without referrer host list")
        void shouldSaveMetadataWithoutReferrerHosts() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("idp-entity-003", "GoogleIDP");
            metadata.setReferrerHostList(null);

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getReferrerHostList()).isNull();
            assertThat(saved.hasReferrerHostList()).isFalse();
        }

        @Test
        @DisplayName("should save metadata with empty referrer host list")
        void shouldSaveMetadataWithEmptyReferrerHosts() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("idp-entity-004", "SalesforceIDP");
            metadata.setReferrerHostList(Collections.emptyList());

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getReferrerHostList()).isEmpty();
            assertThat(saved.hasReferrerHostList()).isFalse();
        }

        @Test
        @DisplayName("should save metadata with multiple referrer hosts")
        void shouldSaveMetadataWithMultipleReferrerHosts() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("idp-entity-005", "PingIdentity");
            metadata.setReferrerHostList(Arrays.asList(
                    "https://app1.example.com",
                    "https://app2.example.com",
                    "https://app3.example.com"
            ));

            // When
            final SAMLMetadata saved = samlMetadataDao.save(metadata);

            // Then
            assertThat(saved.getReferrerHostList()).hasSize(3);
            assertThat(saved.hasReferrerHostList()).isTrue();
        }

        @Test
        @DisplayName("should overwrite existing metadata when saving with same entity ID")
        void shouldOverwriteExistingMetadata() {
            // Given: Save initial metadata
            final SAMLMetadata initial = createIdpMetadata("idp-entity-006", "InitialIDP");
            samlMetadataDao.save(initial);

            // When: Save new metadata with same entity ID
            final SAMLMetadata updated = createIdpMetadata("idp-entity-006", "UpdatedIDP");
            final SAMLMetadata saved = samlMetadataDao.save(updated);

            // Then: Should overwrite
            assertThat(saved.getIdpProviderName()).isEqualTo("UpdatedIDP");
            
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("idp-entity-006");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getIdpProviderName()).isEqualTo("UpdatedIDP");
        }
    }

    @Nested
    @DisplayName("Find By Entity ID Operations")
    class FindByEntityIdOperations {

        @Test
        @DisplayName("should find metadata by entity ID")
        void shouldFindMetadataByEntityId() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("find-entity-001", "FindTestIDP");
            samlMetadataDao.save(metadata);

            // When
            final Optional<SAMLMetadata> found = samlMetadataDao.findOne("find-entity-001");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getEntityId()).isEqualTo("find-entity-001");
            assertThat(found.get().getIdpProviderName()).isEqualTo("FindTestIDP");
        }

        @Test
        @DisplayName("should return empty when entity ID not found")
        void shouldReturnEmptyWhenEntityIdNotFound() {
            // When
            final Optional<SAMLMetadata> found = samlMetadataDao.findOne("non-existent-entity");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should find multiple different entities")
        void shouldFindMultipleDifferentEntities() {
            // Given
            samlMetadataDao.save(createIdpMetadata("entity-multi-001", "IDP1"));
            samlMetadataDao.save(createIdpMetadata("entity-multi-002", "IDP2"));
            samlMetadataDao.save(createSpMetadata("entity-multi-003"));

            // When
            final Optional<SAMLMetadata> found1 = samlMetadataDao.findOne("entity-multi-001");
            final Optional<SAMLMetadata> found2 = samlMetadataDao.findOne("entity-multi-002");
            final Optional<SAMLMetadata> found3 = samlMetadataDao.findOne("entity-multi-003");

            // Then
            assertThat(found1).isPresent();
            assertThat(found2).isPresent();
            assertThat(found3).isPresent();
            assertThat(found1.get().getIdpProviderName()).isEqualTo("IDP1");
            assertThat(found2.get().getIdpProviderName()).isEqualTo("IDP2");
            assertThat(found3.get().getEntityDescriptorType()).isEqualTo(EntityDescriptorType.SP);
        }
    }

    @Nested
    @DisplayName("Find By IDP Provider Name (GSI) Operations")
    class FindByIdpProviderNameOperations {

        @Test
        @DisplayName("should find metadata by IDP provider name using GSI")
        void shouldFindMetadataByIdpProviderName() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("gsi-entity-001", "UniqueIDP");
            samlMetadataDao.save(metadata);

            // When
            final Optional<SAMLMetadata> found = samlMetadataDao.findByIDPProviderName("UniqueIDP");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getEntityId()).isEqualTo("gsi-entity-001");
            assertThat(found.get().getIdpProviderName()).isEqualTo("UniqueIDP");
        }

        @Test
        @DisplayName("should return empty when IDP provider name not found")
        void shouldReturnEmptyWhenIdpProviderNameNotFound() {
            // When
            final Optional<SAMLMetadata> found = samlMetadataDao.findByIDPProviderName("NonExistentIDP");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("should return first result when multiple entries have same IDP provider name")
        void shouldReturnFirstWhenMultipleEntriesWithSameIdpName() {
            // Given: Multiple entities with same IDP provider name (edge case)
            final SAMLMetadata metadata1 = createIdpMetadata("gsi-entity-002", "SharedIDP");
            final SAMLMetadata metadata2 = createIdpMetadata("gsi-entity-003", "SharedIDP");
            
            samlMetadataDao.save(metadata1);
            samlMetadataDao.save(metadata2);

            // When
            final Optional<SAMLMetadata> found = samlMetadataDao.findByIDPProviderName("SharedIDP");

            // Then: Should return one of them (first found)
            assertThat(found).isPresent();
            assertThat(found.get().getIdpProviderName()).isEqualTo("SharedIDP");
            assertThat(found.get().getEntityId()).isIn("gsi-entity-002", "gsi-entity-003");
        }

        @Test
        @DisplayName("should distinguish between different IDP provider names")
        void shouldDistinguishBetweenDifferentIdpProviderNames() {
            // Given
            samlMetadataDao.save(createIdpMetadata("gsi-entity-004", "OktaIDP"));
            samlMetadataDao.save(createIdpMetadata("gsi-entity-005", "AzureADIDP"));
            samlMetadataDao.save(createIdpMetadata("gsi-entity-006", "GoogleIDP"));

            // When
            final Optional<SAMLMetadata> oktaFound = samlMetadataDao.findByIDPProviderName("OktaIDP");
            final Optional<SAMLMetadata> azureFound = samlMetadataDao.findByIDPProviderName("AzureADIDP");
            final Optional<SAMLMetadata> googleFound = samlMetadataDao.findByIDPProviderName("GoogleIDP");

            // Then
            assertThat(oktaFound).isPresent();
            assertThat(azureFound).isPresent();
            assertThat(googleFound).isPresent();
            
            assertThat(oktaFound.get().getEntityId()).isEqualTo("gsi-entity-004");
            assertThat(azureFound.get().getEntityId()).isEqualTo("gsi-entity-005");
            assertThat(googleFound.get().getEntityId()).isEqualTo("gsi-entity-006");
        }

        @Test
        @DisplayName("should not find SP metadata by IDP provider name")
        void shouldNotFindSpMetadataByIdpProviderName() {
            // Given: SP metadata without IDP provider name
            final SAMLMetadata spMetadata = createSpMetadata("gsi-entity-007");
            samlMetadataDao.save(spMetadata);

            // When: Query with a non-existent IDP name
            final Optional<SAMLMetadata> found = samlMetadataDao.findByIDPProviderName("NonExistentIDP");

            // Then
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("should update entity descriptor")
        void shouldUpdateEntityDescriptor() {
            // Given: Existing metadata
            final SAMLMetadata existing = createIdpMetadata("update-entity-001", "UpdateTestIDP");
            samlMetadataDao.save(existing);

            // When: Update entity descriptor
            final String newDescriptor = createSampleEntityDescriptor("updated-descriptor");
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-001")
                    .entityDescriptor(newDescriptor)
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify - only entityDescriptor should change, idpProviderName preserved
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-001");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityDescriptor()).isEqualTo(newDescriptor);
            assertThat(retrieved.get().getIdpProviderName()).isEqualTo("UpdateTestIDP");
        }

        @Test
        @DisplayName("should update IDP provider name")
        void shouldUpdateIdpProviderName() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-002", "OldIDP");
            samlMetadataDao.save(existing);

            // When
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-002")
                    .idpProviderName("NewIDP")
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-002");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getIdpProviderName()).isEqualTo("NewIDP");
        }

        @Test
        @DisplayName("should update active flag")
        void shouldUpdateActiveFlag() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-003", "ActiveTestIDP");
            existing.setActiveFlag(true);
            samlMetadataDao.save(existing);

            // When
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-003")
                    .activeFlag(false)
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-003");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().isActive()).isFalse();
        }

        @Test
        @DisplayName("should update referrer host list")
        void shouldUpdateReferrerHostList() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-004", "ReferrerTestIDP");
            existing.setReferrerHostList(Arrays.asList("https://old1.com", "https://old2.com"));
            samlMetadataDao.save(existing);

            // When
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-004")
                    .referrerHostList(Arrays.asList("https://new1.com", "https://new2.com", "https://new3.com"))
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-004");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).containsExactly(
                    "https://new1.com", "https://new2.com", "https://new3.com"
            );
        }

        @Test
        @DisplayName("should update audit information")
        void shouldUpdateAuditInformation() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-005", "AuditTestIDP");
            existing.setAudit(createAudit("creator"));
            samlMetadataDao.save(existing);

            // When
            final Audit updatedAudit = createAudit("modifier");
            updatedAudit.setLastModifiedById("user-456");
            updatedAudit.setLastModifiedBy("modifier");
            updatedAudit.setLastModifiedDateUtc(OffsetDateTime.now());
            
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-005")
                    .audit(updatedAudit)
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-005");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAudit()).isNotNull();
            assertThat(retrieved.get().getAudit().getLastModifiedBy()).isEqualTo("modifier");
        }

        @Test
        @DisplayName("should update entity descriptor type")
        void shouldUpdateEntityDescriptorType() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-006", "TypeTestIDP");
            samlMetadataDao.save(existing);

            // When
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-006")
                    .entityDescriptorType(EntityDescriptorType.SP)
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-006");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityDescriptorType()).isEqualTo(EntityDescriptorType.SP);
        }

        @Test
        @DisplayName("should perform partial update without affecting other fields")
        void shouldPerformPartialUpdate() {
            // Given
            final SAMLMetadata existing = createIdpMetadata("update-entity-007", "PartialTestIDP");
            existing.setReferrerHostList(Arrays.asList("https://keep.com"));
            existing.setActiveFlag(true);
            existing.setAudit(createAudit("original"));
            samlMetadataDao.save(existing);

            // When: Update only IDP provider name (other scalar fields remain null so they won't be updated)
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("update-entity-007")
                    .idpProviderName("UpdatedPartialIDP")
                    .build();
            
            samlMetadataDao.update(update);

            // Then: Fetch and verify - only IDP name should change, others preserved
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("update-entity-007");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getIdpProviderName()).isEqualTo("UpdatedPartialIDP");
            assertThat(retrieved.get().getReferrerHostList()).containsExactly("https://keep.com");
            assertThat(retrieved.get().isActive()).isTrue(); // Preserved since activeFlag was null in update
            assertThat(retrieved.get().getAudit().getCreatedBy()).isEqualTo("original");
        }

        @Test
        @DisplayName("should throw exception when updating non-existent metadata")
        void shouldThrowExceptionWhenUpdatingNonExistent() {
            // Given
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("non-existent-entity")
                    .idpProviderName("SomeIDP")
                    .build();

            // When/Then
            assertThatThrownBy(() -> samlMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Metadata not found for entityId: non-existent-entity");
        }

        @Test
        @DisplayName("should throw exception when update has null entity ID")
        void shouldThrowExceptionWhenUpdateHasNullEntityId() {
            // Given
            final SAMLMetadata update = SAMLMetadata.builder()
                    .idpProviderName("SomeIDP")
                    .build();

            // When/Then
            assertThatThrownBy(() -> samlMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("entityId must not be null or empty");
        }

        @Test
        @DisplayName("should throw exception when update has empty entity ID")
        void shouldThrowExceptionWhenUpdateHasEmptyEntityId() {
            // Given
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("   ")
                    .idpProviderName("SomeIDP")
                    .build();

            // When/Then
            assertThatThrownBy(() -> samlMetadataDao.update(update))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("entityId must not be null or empty");
        }

        @Test
        @DisplayName("should throw exception when update metadata is null")
        void shouldThrowExceptionWhenUpdateMetadataIsNull() {
            // When/Then
            assertThatThrownBy(() -> samlMetadataDao.update(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("metadata must not be null");
        }
    }

    @Nested
    @DisplayName("Find All Operations")
    class FindAllOperations {

        @Test
        @DisplayName("should return all saved metadata")
        void shouldReturnAllSavedMetadata() {
            // Given
            samlMetadataDao.save(createIdpMetadata("findall-entity-001", "IDP1"));
            samlMetadataDao.save(createIdpMetadata("findall-entity-002", "IDP2"));
            samlMetadataDao.save(createSpMetadata("findall-entity-003"));

            // When
            final List<SAMLMetadata> allMetadata = samlMetadataDao.findAll();

            // Then
            assertThat(allMetadata).hasSize(3);
            assertThat(allMetadata).extracting(SAMLMetadata::getEntityId)
                    .containsExactlyInAnyOrder("findall-entity-001", "findall-entity-002", "findall-entity-003");
        }

        @Test
        @DisplayName("should return empty list when no metadata exists")
        void shouldReturnEmptyListWhenNoMetadataExists() {
            // When
            final List<SAMLMetadata> allMetadata = samlMetadataDao.findAll();

            // Then
            assertThat(allMetadata).isEmpty();
        }

        @Test
        @DisplayName("should return all metadata including active and inactive")
        void shouldReturnAllMetadataIncludingActiveAndInactive() {
            // Given
            final SAMLMetadata active = createIdpMetadata("findall-entity-004", "ActiveIDP");
            active.setActiveFlag(true);
            
            final SAMLMetadata inactive = createIdpMetadata("findall-entity-005", "InactiveIDP");
            inactive.setActiveFlag(false);
            
            samlMetadataDao.save(active);
            samlMetadataDao.save(inactive);

            // When
            final List<SAMLMetadata> allMetadata = samlMetadataDao.findAll();

            // Then
            assertThat(allMetadata).hasSize(2);
            assertThat(allMetadata).anyMatch(SAMLMetadata::isActive);
            assertThat(allMetadata).anyMatch(m -> !m.isActive());
        }
    }

    @Nested
    @DisplayName("Entity Descriptor Type Handling")
    class EntityDescriptorTypeHandling {

        @Test
        @DisplayName("should save and retrieve IDP type metadata")
        void shouldSaveAndRetrieveIdpType() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("type-entity-001", "TypeIDP");

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("type-entity-001");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityDescriptorType()).isEqualTo(EntityDescriptorType.IDP);
        }

        @Test
        @DisplayName("should save and retrieve SP type metadata")
        void shouldSaveAndRetrieveSpType() {
            // Given
            final SAMLMetadata metadata = createSpMetadata("type-entity-002");

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("type-entity-002");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityDescriptorType()).isEqualTo(EntityDescriptorType.SP);
        }

        @Test
        @DisplayName("should distinguish between IDP and SP types")
        void shouldDistinguishBetweenIdpAndSpTypes() {
            // Given
            final SAMLMetadata idp = createIdpMetadata("type-entity-003", "MixedIDP");
            final SAMLMetadata sp = createSpMetadata("type-entity-004");
            
            samlMetadataDao.save(idp);
            samlMetadataDao.save(sp);

            // When
            final List<SAMLMetadata> all = samlMetadataDao.findAll();

            // Then
            assertThat(all).hasSize(2);
            assertThat(all).anyMatch(m -> m.getEntityDescriptorType() == EntityDescriptorType.IDP);
            assertThat(all).anyMatch(m -> m.getEntityDescriptorType() == EntityDescriptorType.SP);
        }
    }

    @Nested
    @DisplayName("Active Flag Management")
    class ActiveFlagManagement {

        @Test
        @DisplayName("should handle active flag as true")
        void shouldHandleActiveFlagAsTrue() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("active-entity-001", "ActiveIDP");
            metadata.setActiveFlag(true);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("active-entity-001");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getActiveFlag()).isTrue();
            assertThat(retrieved.get().isActive()).isTrue();
        }

        @Test
        @DisplayName("should handle active flag as false")
        void shouldHandleActiveFlagAsFalse() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("active-entity-002", "InactiveIDP");
            metadata.setActiveFlag(false);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("active-entity-002");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getActiveFlag()).isFalse();
            assertThat(retrieved.get().isActive()).isFalse();
        }

        @Test
        @DisplayName("should handle null active flag as false")
        void shouldHandleNullActiveFlagAsFalse() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("active-entity-003", "NullActiveIDP");
            metadata.setActiveFlag(null);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("active-entity-003");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().isActive()).isFalse(); // isActive() should handle null
        }

        @Test
        @DisplayName("should toggle active flag via update")
        void shouldToggleActiveFlagViaUpdate() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("active-entity-004", "ToggleIDP");
            metadata.setActiveFlag(true);
            samlMetadataDao.save(metadata);

            // When: Toggle to false
            final SAMLMetadata update1 = SAMLMetadata.builder()
                    .entityId("active-entity-004")
                    .activeFlag(false)
                    .build();
            samlMetadataDao.update(update1);

            // Then: Fetch and verify
            Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("active-entity-004");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().isActive()).isFalse();

            // When: Toggle back to true
            final SAMLMetadata update2 = SAMLMetadata.builder()
                    .entityId("active-entity-004")
                    .activeFlag(true)
                    .build();
            samlMetadataDao.update(update2);

            // Then: Fetch and verify
            retrieved = samlMetadataDao.findOne("active-entity-004");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().isActive()).isTrue();
        }
    }

    @Nested
    @DisplayName("Referrer Host List Operations")
    class ReferrerHostListOperations {

        @Test
        @DisplayName("should check if referrer host list exists")
        void shouldCheckIfReferrerHostListExists() {
            // Given
            final SAMLMetadata withHosts = createIdpMetadata("referrer-entity-001", "WithHostsIDP");
            withHosts.setReferrerHostList(Arrays.asList("https://host1.com"));
            
            final SAMLMetadata withoutHosts = createIdpMetadata("referrer-entity-002", "WithoutHostsIDP");
            withoutHosts.setReferrerHostList(null);
            
            samlMetadataDao.save(withHosts);
            samlMetadataDao.save(withoutHosts);

            // When
            final Optional<SAMLMetadata> retrieved1 = samlMetadataDao.findOne("referrer-entity-001");
            final Optional<SAMLMetadata> retrieved2 = samlMetadataDao.findOne("referrer-entity-002");

            // Then
            assertThat(retrieved1).isPresent();
            assertThat(retrieved1.get().hasReferrerHostList()).isTrue();
            
            assertThat(retrieved2).isPresent();
            assertThat(retrieved2.get().hasReferrerHostList()).isFalse();
        }

        @Test
        @DisplayName("should handle empty referrer host list")
        void shouldHandleEmptyReferrerHostList() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("referrer-entity-003", "EmptyHostsIDP");
            metadata.setReferrerHostList(Collections.emptyList());
            
            samlMetadataDao.save(metadata);

            // When
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("referrer-entity-003");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).isEmpty();
            assertThat(retrieved.get().hasReferrerHostList()).isFalse();
        }

        @Test
        @DisplayName("should preserve order of referrer hosts")
        void shouldPreserveOrderOfReferrerHosts() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("referrer-entity-004", "OrderedHostsIDP");
            metadata.setReferrerHostList(Arrays.asList(
                    "https://first.com",
                    "https://second.com",
                    "https://third.com"
            ));
            
            samlMetadataDao.save(metadata);

            // When
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("referrer-entity-004");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList())
                    .containsExactly("https://first.com", "https://second.com", "https://third.com");
        }
    }

    @Nested
    @DisplayName("Audit Trail Operations")
    class AuditTrailOperations {

        @Test
        @DisplayName("should save metadata with audit information")
        void shouldSaveMetadataWithAuditInformation() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("audit-entity-001", "AuditIDP");
            final Audit audit = createAudit("testUser");
            metadata.setAudit(audit);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("audit-entity-001");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAudit()).isNotNull();
            assertThat(retrieved.get().getAudit().getCreatedBy()).isEqualTo("testUser");
            assertThat(retrieved.get().getAudit().getCreatedById()).isEqualTo("user-123");
        }

        @Test
        @DisplayName("should preserve audit information across updates")
        void shouldPreserveAuditInformationAcrossUpdates() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("audit-entity-002", "PreserveAuditIDP");
            final Audit originalAudit = createAudit("creator");
            metadata.setAudit(originalAudit);
            samlMetadataDao.save(metadata);

            // When: Update without changing audit
            final SAMLMetadata update = SAMLMetadata.builder()
                    .entityId("audit-entity-002")
                    .idpProviderName("UpdatedPreserveAuditIDP")
                    .build();
            samlMetadataDao.update(update);

            // Then: Audit should be preserved
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("audit-entity-002");
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAudit()).isNotNull();
            assertThat(retrieved.get().getAudit().getCreatedBy()).isEqualTo("creator");
        }

        @Test
        @DisplayName("should handle metadata without audit information")
        void shouldHandleMetadataWithoutAuditInformation() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("audit-entity-003", "NoAuditIDP");
            metadata.setAudit(null);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("audit-entity-003");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getAudit()).isNull();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle entity ID with special characters")
        void shouldHandleEntityIdWithSpecialCharacters() {
            // Given
            final String specialEntityId = "https://idp.example.com/metadata/saml2/entity-id-123";
            final SAMLMetadata metadata = createIdpMetadata(specialEntityId, "SpecialIDP");

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne(specialEntityId);

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityId()).isEqualTo(specialEntityId);
        }

        @Test
        @DisplayName("should handle very long entity descriptor")
        void shouldHandleVeryLongEntityDescriptor() {
            // Given
            final StringBuilder longDescriptor = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                longDescriptor.append("VeryLongEntityDescriptorContent");
            }
            final String encoded = java.util.Base64.getEncoder().encodeToString(longDescriptor.toString().getBytes());
            
            final SAMLMetadata metadata = createIdpMetadata("edge-entity-001", "LongDescriptorIDP");
            metadata.setEntityDescriptor(encoded);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("edge-entity-001");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getEntityDescriptor()).isEqualTo(encoded);
        }

        @Test
        @DisplayName("should handle IDP provider name with special characters")
        void shouldHandleIdpProviderNameWithSpecialCharacters() {
            // Given
            final String specialIdpName = "My-IDP_Provider.2024";
            final SAMLMetadata metadata = createIdpMetadata("edge-entity-002", specialIdpName);

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("edge-entity-002");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getIdpProviderName()).isEqualTo(specialIdpName);
        }

        @Test
        @DisplayName("should handle very long referrer host URLs")
        void shouldHandleVeryLongReferrerHostUrls() {
            // Given
            final String longUrl = "https://very-long-subdomain-name-for-testing-purposes.example-company-domain.com/path/to/resource";
            final SAMLMetadata metadata = createIdpMetadata("edge-entity-003", "LongUrlIDP");
            metadata.setReferrerHostList(Arrays.asList(longUrl));

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("edge-entity-003");

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).containsExactly(longUrl);
        }

        @Test
        @DisplayName("should handle duplicate referrer hosts in list")
        void shouldHandleDuplicateReferrerHostsInList() {
            // Given
            final SAMLMetadata metadata = createIdpMetadata("edge-entity-004", "DuplicateHostsIDP");
            metadata.setReferrerHostList(Arrays.asList(
                    "https://duplicate.com",
                    "https://duplicate.com",
                    "https://unique.com"
            ));

            // When
            samlMetadataDao.save(metadata);
            final Optional<SAMLMetadata> retrieved = samlMetadataDao.findOne("edge-entity-004");

            // Then: Should preserve duplicates (list behavior)
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getReferrerHostList()).hasSize(3);
        }
    }
}
