package com.inttra.mercury.registration.persistence;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.database.model.ReflectionEntityMapper;
import com.inttra.mercury.registration.model.CompanyRole;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link RegistrationDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DynamoDB operations
 * without requiring Docker or a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Save operations (single, batch, conditional)</li>
 *   <li>Query operations (by ID, by status with GSI)</li>
 *   <li>Delete operations (by entity, by ID)</li>
 *   <li>Exists checks</li>
 *   <li>FindAll operations (all, by IDs)</li>
 *   <li>Export functionality with projection filtering</li>
 *   <li>GSI queries with date range filtering</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("RegistrationDao Integration Tests")
class RegistrationDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "RegistrationDetail";
    private static final String GSI_NAME = Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME;
    
    private RegistrationDao registrationDao;
    private DynamoDbTable<RegistrationDetail> table;

    @BeforeEach
    void setUp() {
        // Create table with GSI matching production schema
        final GlobalSecondaryIndex gsi = GlobalSecondaryIndex.builder()
                .indexName(GSI_NAME)
                .keySchema(
                        KeySchemaElement.builder()
                                .attributeName("registrationStatus")
                                .keyType(KeyType.HASH)
                                .build(),
                        KeySchemaElement.builder()
                                .attributeName("submittedOn")
                                .keyType(KeyType.RANGE)
                                .build()
                )
                .projection(Projection.builder()
                        .projectionType(ProjectionType.INCLUDE)
                        .nonKeyAttributes("assignedToUserId")
                        .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                        .readCapacityUnits(5L)
                        .writeCapacityUnits(5L)
                        .build())
                .build();

        createTableWithGsi(
                TABLE_NAME,
                "registrationId", ScalarAttributeType.S,
                null, null,
                List.of(gsi)
        );

        // Create Enhanced Client table reference
        table = enhancedClient.table(
                TABLE_NAME,
                TableSchema.fromBean(RegistrationDetail.class)
        );

        // Create a repository
        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(RegistrationDetail.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build();
        
        final EnhancedDynamoRepository<RegistrationDetail, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        RegistrationDetail.class,
                        repositoryConfig
                );
        
        registrationDao = new RegistrationDao(repository);
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("should save new registration successfully")
        void shouldSaveNewRegistration() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-001");

            // When
            final RegistrationDetail saved = registrationDao.save(registration);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getRegistrationId()).isEqualTo("REG-001");
            
            // Verify it was persisted
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-001");
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getCompanyName()).isEqualTo("Test Company");
            assertThat(retrieved.getBusinessEmail()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("should save registration only if not exists")
        void shouldSaveIfNotExist() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-002");

            // When: First save
            final Optional<RegistrationDetail> firstSaveOpt = registrationDao.saveIfNotExist(registration);

            // Then: Should succeed and be present
            assertThat(firstSaveOpt).isPresent();
            assertThat(firstSaveOpt.get().getRegistrationId()).isEqualTo("REG-002");

            // When: Try to save again with modified fields
            final RegistrationDetail modified = createTestRegistration("REG-002");
            modified.setCompanyName("Modified Company");
            final Optional<RegistrationDetail> secondSaveOpt = registrationDao.saveIfNotExist(modified);

            // Then: Should be empty since item already exists
            assertThat(secondSaveOpt).isEmpty();

            // And persisted item should remain with original values
            final RegistrationDetail persisted = registrationDao.getRegistrationDetailByID("REG-002");
            assertThat(persisted).isNotNull();
            assertThat(persisted.getCompanyName()).isEqualTo("Test Company");
        }

        @Test
        @DisplayName("should save multiple registrations in batch")
        void shouldSaveBatch() {
            // Given
            final List<RegistrationDetail> registrations = Arrays.asList(
                    createTestRegistration("REG-BATCH-001"),
                    createTestRegistration("REG-BATCH-002"),
                    createTestRegistration("REG-BATCH-003")
            );

            // When
            final List<RegistrationDetail> saved = registrationDao.save(registrations);

            // Then
            assertThat(saved).hasSize(3);
            assertThat(registrationDao.exists("REG-BATCH-001")).isTrue();
            assertThat(registrationDao.exists("REG-BATCH-002")).isTrue();
            assertThat(registrationDao.exists("REG-BATCH-003")).isTrue();
        }

        @Test
        @DisplayName("should update existing registration")
        void shouldUpdateRegistration() {
            // Given: Save initial registration
            final RegistrationDetail registration = createTestRegistration("REG-003");
            registrationDao.save(registration);

            // When: Fetch back (to get version), update and save
            final RegistrationDetail fetched = registrationDao.getRegistrationDetailByID("REG-003");
            fetched.setRegistrationStatus(RegistrationStatus.COMPANY_CREATED);
            fetched.setInttraCompanyId("COMPANY-123");
            final RegistrationDetail updated = registrationDao.save(fetched);

            // Then: Verify update
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.COMPANY_CREATED);
            assertThat(updated.getInttraCompanyId()).isEqualTo("COMPANY-123");
            
            // Verify persisted update
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-003");
            assertThat(retrieved.getRegistrationStatus()).isEqualTo(RegistrationStatus.COMPANY_CREATED);
            assertThat(retrieved.getInttraCompanyId()).isEqualTo("COMPANY-123");
        }
    }

    @Nested
    @DisplayName("Query Operations")
    class QueryOperations {

        @Test
        @DisplayName("should retrieve registration by ID")
        void shouldGetByID() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-QUERY-001");
            registrationDao.save(registration);

            // When
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-QUERY-001");

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getRegistrationId()).isEqualTo("REG-QUERY-001");
            assertThat(retrieved.getCompanyName()).isEqualTo("Test Company");
            assertThat(retrieved.getBusinessEmail()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("should return null when registration not found")
        void shouldReturnNullWhenNotFound() {
            // When
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("NON-EXISTENT");

            // Then
            assertThat(retrieved).isNull();
        }

        @Test
        @DisplayName("should query registrations by status using GSI")
        void shouldQueryByStatusUsingGSI() {
            // Given: Create registrations with different statuses and dates
            final OffsetDateTime now = OffsetDateTime.now(Clock.systemUTC());
            final OffsetDateTime twoDaysAgo = now.minusDays(2);
            final OffsetDateTime fiveDaysAgo = now.minusDays(5);
            final OffsetDateTime tenDaysAgo = now.minusDays(10);

            // Save registrations with SUBMITTED status
            saveRegistrationWithStatusAndDate("REG-SUBMITTED-001", RegistrationStatus.SUBMITTED, twoDaysAgo);
            saveRegistrationWithStatusAndDate("REG-SUBMITTED-002", RegistrationStatus.SUBMITTED, fiveDaysAgo);
            saveRegistrationWithStatusAndDate("REG-SUBMITTED-003", RegistrationStatus.SUBMITTED, tenDaysAgo);
            
            // Save registration with different status (should be filtered out)
            saveRegistrationWithStatusAndDate("REG-COMPLETED-001", RegistrationStatus.COMPLETED, twoDaysAgo);

            // When: Query SUBMITTED registrations from last 7 days
            final List<RegistrationDetail> results = 
                    registrationDao.getIndexedRegistrationDetails(RegistrationStatus.SUBMITTED, 7);

            // Then: Should return only SUBMITTED registrations within date range
            assertThat(results).hasSize(2);
            assertThat(results).allMatch(reg -> reg.getRegistrationStatus() == RegistrationStatus.SUBMITTED);
            assertThat(results).extracting(RegistrationDetail::getRegistrationId)
                    .containsExactlyInAnyOrder("REG-SUBMITTED-001", "REG-SUBMITTED-002");
        }

        @Test
        @DisplayName("should query registrations with different statuses using GSI")
        void shouldQueryDifferentStatusesUsingGSI() {
            // Given
            final OffsetDateTime threeDaysAgo = OffsetDateTime.now(Clock.systemUTC()).minusDays(3);
            
            saveRegistrationWithStatusAndDate("REG-OFAC-001", RegistrationStatus.OFAC_PASSED, threeDaysAgo);
            saveRegistrationWithStatusAndDate("REG-OFAC-002", RegistrationStatus.OFAC_PASSED, threeDaysAgo);
            saveRegistrationWithStatusAndDate("REG-SUBMITTED-001", RegistrationStatus.SUBMITTED, threeDaysAgo);

            // When: Query OFAC_PASSED registrations
            final List<RegistrationDetail> ofacResults = 
                    registrationDao.getIndexedRegistrationDetails(RegistrationStatus.OFAC_PASSED, 5);

            // Then
            assertThat(ofacResults).hasSize(2);
            assertThat(ofacResults).allMatch(reg -> reg.getRegistrationStatus() == RegistrationStatus.OFAC_PASSED);
        }

        @Test
        @DisplayName("should return empty list when no registrations match GSI query")
        void shouldReturnEmptyListWhenNoMatchesInGSI() {
            // Given
            final OffsetDateTime tenDaysAgo = OffsetDateTime.now(Clock.systemUTC()).minusDays(10);
            saveRegistrationWithStatusAndDate("REG-OLD-001", RegistrationStatus.SUBMITTED, tenDaysAgo);

            // When: Query for last 5 days (should not match)
            final List<RegistrationDetail> results = 
                    registrationDao.getIndexedRegistrationDetails(RegistrationStatus.SUBMITTED, 5);

            // Then
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete registration by entity")
        void shouldDeleteByEntity() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-DELETE-001");
            registrationDao.save(registration);
            assertThat(registrationDao.exists("REG-DELETE-001")).isTrue();

            // When
            registrationDao.delete(registration);

            // Then
            assertThat(registrationDao.exists("REG-DELETE-001")).isFalse();
            assertThat(registrationDao.getRegistrationDetailByID("REG-DELETE-001")).isNull();
        }

        @Test
        @DisplayName("should delete registration by ID")
        void shouldDeleteById() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-DELETE-002");
            registrationDao.save(registration);
            assertThat(registrationDao.exists("REG-DELETE-002")).isTrue();

            // When
            registrationDao.deleteById("REG-DELETE-002");

            // Then
            assertThat(registrationDao.exists("REG-DELETE-002")).isFalse();
            assertThat(registrationDao.getRegistrationDetailByID("REG-DELETE-002")).isNull();
        }
    }

    @Nested
    @DisplayName("Exists Operations")
    class ExistsOperations {

        @Test
        @DisplayName("should return true when registration exists")
        void shouldReturnTrueWhenExists() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-EXISTS-001");
            registrationDao.save(registration);

            // When
            final boolean exists = registrationDao.exists("REG-EXISTS-001");

            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("should return false when registration does not exist")
        void shouldReturnFalseWhenNotExists() {
            // When
            final boolean exists = registrationDao.exists("NON-EXISTENT-ID");

            // Then
            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("FindAll Operations")
    class FindAllOperations {

        @Test
        @DisplayName("should find all registrations")
        void shouldFindAll() {
            // Given
            registrationDao.save(createTestRegistration("REG-ALL-001"));
            registrationDao.save(createTestRegistration("REG-ALL-002"));
            registrationDao.save(createTestRegistration("REG-ALL-003"));

            // When
            final List<RegistrationDetail> all = registrationDao.findAll();

            // Then
            assertThat(all).hasSizeGreaterThanOrEqualTo(3);
            assertThat(all).extracting(RegistrationDetail::getRegistrationId)
                    .contains("REG-ALL-001", "REG-ALL-002", "REG-ALL-003");
        }

        @Test
        @DisplayName("should find registrations by IDs")
        void shouldFindAllByIds() {
            // Given
            registrationDao.save(createTestRegistration("REG-FINDBY-001"));
            registrationDao.save(createTestRegistration("REG-FINDBY-002"));
            registrationDao.save(createTestRegistration("REG-FINDBY-003"));

            final List<String> ids = Arrays.asList(
                    "REG-FINDBY-001",
                    "REG-FINDBY-003"
            );

            // When
            final List<RegistrationDetail> found = registrationDao.findAll(ids);

            // Then
            assertThat(found).hasSize(2);
            assertThat(found).extracting(RegistrationDetail::getRegistrationId)
                    .containsExactlyInAnyOrder("REG-FINDBY-001", "REG-FINDBY-003");
        }

        @Test
        @DisplayName("should return empty list when finding by non-existent IDs")
        void shouldReturnEmptyListForNonExistentIds() {
            // Given
            final List<String> ids = Arrays.asList(
                    "REG-FINDBY-001",
                    "REG-FINDBY-003"
            );

            // When
            final List<RegistrationDetail> found = registrationDao.findAll(ids);

            // Then
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Export Operations")
    class ExportOperations {

        @Test
        @DisplayName("should export registrations with projection filtering")
        void shouldExportWithProjectionFiltering() {
            // Given: Create registrations with both EXPORT and non-EXPORT fields
            final RegistrationDetail reg1 = createTestRegistration("REG-EXPORT-001");
            // Version is auto-managed by @DynamoDbVersionAttribute (DASHBOARD field, not in EXPORT)
            reg1.setCountryCode("US"); // DASHBOARD field, not in EXPORT
            reg1.setApprovedOn(OffsetDateTime.now(Clock.systemUTC())); // EXPORT field
            registrationDao.save(reg1);

            final RegistrationDetail reg2 = createTestRegistration("REG-EXPORT-002");
            // Version is auto-managed by @DynamoDbVersionAttribute
            reg2.setCountryCode("GB");
            registrationDao.save(reg2);

            // When
            final List<RegistrationDetail> exported = registrationDao.export();

            // Then: Should have results
            assertThat(exported).hasSizeGreaterThanOrEqualTo(2);
            
            // Verify EXPORT fields are present
            final RegistrationDetail exportedReg = exported.stream()
                    .filter(r -> "REG-EXPORT-001".equals(r.getRegistrationId()))
                    .findFirst()
                    .orElse(null);
            
            assertThat(exportedReg).isNull(); // registrationId is DASHBOARD only, not in EXPORT projection
            
            // Verify key EXPORT fields are in results
            exported.forEach(reg -> {
                // These are EXPORT fields and should be present
                assertThat(reg.getCompanyName()).isNotNull();
                assertThat(reg.getBusinessEmail()).isNotNull();
            });
        }

        @Test
        @DisplayName("should return empty list when exporting empty table")
        void shouldReturnEmptyListWhenExportingEmptyTable() {
            // When
            final List<RegistrationDetail> exported = registrationDao.export();

            // Then
            assertThat(exported).isEmpty();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Complex Scenarios")
    class EdgeCasesAndComplexScenarios {

        @Test
        @DisplayName("should handle registration status transitions")
        void shouldHandleStatusTransitions() {
            // Given: Create and save registration
            final RegistrationDetail registration = createTestRegistration("REG-TRANSITION-001");
            registration.setRegistrationStatus(RegistrationStatus.SUBMITTED);
            registrationDao.save(registration);

            // When: Transition through multiple statuses (fetch after each save to get version)
            RegistrationDetail current = registrationDao.getRegistrationDetailByID("REG-TRANSITION-001");
            current.setRegistrationStatus(RegistrationStatus.PENDING_OFAC);
            registrationDao.save(current);
            
            current = registrationDao.getRegistrationDetailByID("REG-TRANSITION-001");
            current.setRegistrationStatus(RegistrationStatus.OFAC_PASSED);
            registrationDao.save(current);
            
            current = registrationDao.getRegistrationDetailByID("REG-TRANSITION-001");
            current.setRegistrationStatus(RegistrationStatus.COMPANY_CREATED);
            registrationDao.save(current);
            
            current = registrationDao.getRegistrationDetailByID("REG-TRANSITION-001");
            current.setRegistrationStatus(RegistrationStatus.COMPLETED);
            final RegistrationDetail completed = registrationDao.save(current);

            // Then: Verify final status
            assertThat(completed.getRegistrationStatus()).isEqualTo(RegistrationStatus.COMPLETED);
            assertThat(completed.getRegistrationStatus().isTerminal()).isTrue();
            
            // Verify persisted
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-TRANSITION-001");
            assertThat(retrieved.getRegistrationStatus()).isEqualTo(RegistrationStatus.COMPLETED);
        }

        @Test
        @DisplayName("should handle registrations with all company roles")
        void shouldHandleAllCompanyRoles() {
            // Given: Create registrations with different company roles
            int roleIndex = 1;
            for (CompanyRole role : CompanyRole.values()) {
                final RegistrationDetail registration = createTestRegistration("REG-ROLE-" + roleIndex);
                registration.setCompanyRole(role);
                registrationDao.save(registration);
                roleIndex++;
            }

            // When: Retrieve all
            final List<RegistrationDetail> all = registrationDao.findAll();

            // Then: Verify all roles are present
            assertThat(all).hasSizeGreaterThanOrEqualTo(CompanyRole.values().length);
        }

        @Test
        @DisplayName("should handle registration with assigned user")
        void shouldHandleAssignedUser() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-ASSIGNED-001");
            registration.setAssignedToUserId("USER-123");
            registration.setAssignedToUser("John Doe");
            registrationDao.save(registration);

            // When
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-ASSIGNED-001");

            // Then
            assertThat(retrieved.getAssignedToUserId()).isEqualTo("USER-123");
            assertThat(retrieved.getAssignedToUser()).isEqualTo("John Doe");
        }

        @Test
        @DisplayName("should handle GSI query with exact date boundary")
        void shouldHandleGSIQueryWithExactDateBoundary() {
            // Given: Create registration at exact boundary
            final OffsetDateTime exactDate = OffsetDateTime.now(Clock.systemUTC())
                    .minusDays(5)
                    .withHour(0)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);
            
            saveRegistrationWithStatusAndDate("REG-BOUNDARY-001", RegistrationStatus.SUBMITTED, exactDate);

            // When: Query with same number of days
            final List<RegistrationDetail> results = 
                    registrationDao.getIndexedRegistrationDetails(RegistrationStatus.SUBMITTED, 5);

            // Then: Should include the registration (>= comparison)
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getRegistrationId()).isEqualTo("REG-BOUNDARY-001");
        }

        @Test
        @DisplayName("should handle concurrent modifications")
        void shouldHandleConcurrentModifications() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-CONCURRENT-001");
            registrationDao.save(registration);

            // When: Simulate concurrent updates (retrieve, modify, save)
            final RegistrationDetail copy1 = registrationDao.getRegistrationDetailByID("REG-CONCURRENT-001");
            copy1.setInttraCompanyId("COMPANY-001");
            
            final RegistrationDetail copy2 = registrationDao.getRegistrationDetailByID("REG-CONCURRENT-001");
            copy2.setAssignedToUserId("USER-001");
            
            // Save first update
            registrationDao.save(copy1);
            
            // Second save will fail due to version mismatch (optimistic locking)
            // This demonstrates @DynamoDbVersionAttribute protecting against concurrent modifications
            assertThatThrownBy(() -> registrationDao.save(copy2))
                    .isInstanceOf(ConditionalCheckFailedException.class)
                    .hasMessageContaining("conditional request failed");

            // Then: Verify only first write succeeded
            final RegistrationDetail retrieved = registrationDao.getRegistrationDetailByID("REG-CONCURRENT-001");
            assertThat(retrieved.getInttraCompanyId()).isEqualTo("COMPANY-001");
            assertThat(retrieved.getAssignedToUserId()).isNull(); // copy2 failed to save
        }
    }

    // ========== Helper Methods ==========

    /**
     * Creates a test registration with standard test data.
     *
     * @param registrationId the registration ID
     * @return populated RegistrationDetail
     */
    private RegistrationDetail createTestRegistration(String registrationId) {
        return RegistrationDetail.builder()
                .registrationId(registrationId)
                // Note: version is NOT set here - DynamoDB will auto-assign it on save
                .companyName("Test Company")
                .companyRole(CompanyRole.Shipper)
                .streetAddress("123 Test Street")
                .cityName("Test City")
                .countryCode("US")
                .countryName("United States")
                .postalCode("12345")
                .firstName("John")
                .lastName("Doe")
                .businessEmail("test@example.com")
                .phoneNumber("+1-555-0100")
                .preferredLanguage("en")
                .jobLevel("Manager")
                .jobFunction("Operations")
                .termsOfServiceChecked(true)
                .communicationConsentChecked(true)
                .registrationStatus(RegistrationStatus.SUBMITTED)
                .submittedOn(OffsetDateTime.now(Clock.systemUTC()))
                .build();
    }

    /**
     * Creates and saves a registration with specific status and submitted date.
     *
     * @param registrationId the registration ID
     * @param status the registration status
     * @param submittedOn the submitted date
     */
    private void saveRegistrationWithStatusAndDate(
            String registrationId,
            RegistrationStatus status,
            OffsetDateTime submittedOn) {
        
        final RegistrationDetail registration = createTestRegistration(registrationId);
        registration.setRegistrationStatus(status);
        registration.setSubmittedOn(submittedOn);
        registrationDao.save(registration);
    }
}
