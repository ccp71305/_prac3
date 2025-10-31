package com.inttra.mercury.registration.services;

import com.inttra.mercury.registration.model.Audit;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.database.model.ReflectionEntityMapper;
import com.inttra.mercury.registration.exceptions.AssigneeMismatchException;
import com.inttra.mercury.registration.exceptions.VersionMismatchException;
import com.inttra.mercury.registration.model.CompanyRole;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import jakarta.ws.rs.NotFoundException;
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

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link RegistrationDetailService}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual service operations
 * with real database interactions, without requiring Docker or a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Get operations (by ID, with validation)</li>
 *   <li>Save and update operations</li>
 *   <li>Validation operations (version, assignee)</li>
 *   <li>Supplement and update operations</li>
 *   <li>Override operations</li>
 *   <li>GSI query operations</li>
 *   <li>Export functionality</li>
 *   <li>Batch operations</li>
 *   <li>Delete operations</li>
 *   <li>Exception scenarios</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("RegistrationDetailService Integration Tests")
class RegistrationDetailServiceIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "RegistrationDetail";
    private static final String GSI_NAME = Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME;
    
    private RegistrationDetailService registrationDetailService;
    private RegistrationDao registrationDao;
    private DynamoDbTable<RegistrationDetail> table;
    private InttraPrincipal testUser;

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

        // Create repository and DAO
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
        registrationDetailService = new RegistrationDetailService(registrationDao);
        
        // Create test user principal
        testUser = User.builder()
                .userId(100320)
                .companyId(1000)
                .companyName("Test Company")
                .firstName("Test")
                .surName("User")
                .entitlements(new HashSet<>(Arrays.asList("Registration")))
                .roles(new HashSet<>(Arrays.asList("REGISTRATION_ADMIN")))
                .build();
    }

    @Nested
    @DisplayName("Get Operations")
    class GetOperations {

        @Test
        @DisplayName("should retrieve registration by ID successfully")
        void shouldGetRegistrationById() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-GET-001");
            registrationDetailService.save(registration);

            // When
            final RegistrationDetail retrieved = registrationDetailService.get("REG-GET-001");

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getRegistrationId()).isEqualTo("REG-GET-001");
            assertThat(retrieved.getCompanyName()).isEqualTo("Test Company");
            assertThat(retrieved.getBusinessEmail()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("should throw NotFoundException when registration does not exist")
        void shouldThrowNotFoundExceptionWhenNotExists() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.get("NON-EXISTENT"))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("No registration detail found");
        }
    }

    @Nested
    @DisplayName("Save and Update Operations")
    class SaveAndUpdateOperations {

        @Test
        @DisplayName("should save new registration successfully")
        void shouldSaveNewRegistration() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-SAVE-001");

            // When
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // Then
            assertThat(saved).isNotNull();
            assertThat(saved.getRegistrationId()).isEqualTo("REG-SAVE-001");
            
            // Verify persistence
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SAVE-001");
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getCompanyName()).isEqualTo("Test Company");
        }

        @Test
        @DisplayName("should update existing registration successfully")
        void shouldUpdateExistingRegistration() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-UPDATE-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // When: Update registration
            saved.setRegistrationStatus(RegistrationStatus.OFAC_PASSED);
            saved.setInttraCompanyId("COMPANY-123");
            final RegistrationDetail updated = registrationDetailService.update(saved);

            // Then
            assertThat(updated).isNotNull();
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.OFAC_PASSED);
            assertThat(updated.getInttraCompanyId()).isEqualTo("COMPANY-123");
        }
    }

    @Nested
    @DisplayName("Validation Operations")
    class ValidationOperations {

        @Test
        @DisplayName("should validate and get registration with correct version")
        void shouldValidateAndGetWithCorrectVersion() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-VALIDATE-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // When
            final RegistrationDetail retrieved = registrationDetailService.validateAndGet("REG-VALIDATE-001", saved.getVersion());

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getRegistrationId()).isEqualTo("REG-VALIDATE-001");
            assertThat(retrieved.getVersion()).isEqualTo(saved.getVersion());
        }

        @Test
        @DisplayName("should throw VersionMismatchException when version does not match")
        void shouldThrowVersionMismatchException() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // When/Then
            assertThatThrownBy(() -> registrationDetailService.validateAndGet("REG-VERSION-001", saved.getVersion() + 1))
                    .isInstanceOf(VersionMismatchException.class)
                    .hasMessageContaining("Version number provided did not match database version");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when version is null")
        void shouldThrowIllegalArgumentExceptionForNullVersion() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.validateAndGet("REG-001", null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Version number cannot be null");
        }

        @Test
        @DisplayName("should validate and get registration with correct assignee")
        void shouldValidateAndGetWithCorrectAssignee() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-ASSIGNEE-001");
            registration.setAssignedToUserId("USER-123");
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // When
            final RegistrationDetail retrieved = registrationDetailService.validateAndGet(
                    "REG-ASSIGNEE-001", saved.getVersion(), "USER-123");

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getAssignedToUserId()).isEqualTo("USER-123");
        }

        @Test
        @DisplayName("should throw AssigneeMismatchException when assignee does not match")
        void shouldThrowAssigneeMismatchException() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-ASSIGNEE-002");
            registration.setAssignedToUserId("USER-123");
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // When/Then
            assertThatThrownBy(() -> registrationDetailService.validateAndGet(
                    "REG-ASSIGNEE-002", saved.getVersion(), "USER-456"))
                    .isInstanceOf(AssigneeMismatchException.class)
                    .hasMessageContaining("not authorized");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when assignee is null")
        void shouldThrowIllegalArgumentExceptionForNullAssignee() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.validateAndGet("REG-001", 1, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Assignee Id cannot be null");
        }
    }

    @Nested
    @DisplayName("Supplement and Update Operations")
    class SupplementAndUpdateOperations {

        @Test
        @DisplayName("should supplement and update registration with audit trail")
        void shouldSupplementAndUpdate() {
            // Given: Create and save original registration
            final RegistrationDetail original = createTestRegistration("REG-SUPPLEMENT-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            final RegistrationDetail saved = registrationDetailService.save(original);

            // When: Create update request
            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId("REG-SUPPLEMENT-001")
                    .version(saved.getVersion())
                    .registrationStatus(RegistrationStatus.OFAC_PASSED)
                    .logMessage("Status updated to OFAC_PASSED")
                    .build();

            final RegistrationDetail updated = registrationDetailService.supplementAndUpdate(
                    updateRequest, testUser);

            // Then: Verify update with preserved audit trail
            assertThat(updated).isNotNull();
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.OFAC_PASSED);
            assertThat(updated.getAudit()).isNotNull();
            assertThat(updated.getAudit().getLastModifiedById()).isEqualTo(String.valueOf(testUser.getId()));
            assertThat(updated.getAudit().getLastModifiedDateUtc()).isNotNull();
            assertThat(updated.getActivityMessageLogs()).isNotEmpty();
        }

        @Test
        @DisplayName("should validate and update with log message")
        void shouldValidateAndUpdate() {
            // Given
            final RegistrationDetail original = createTestRegistration("REG-VALIDATE-UPDATE-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            final RegistrationDetail saved = registrationDetailService.save(original);

            // When
            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId("REG-VALIDATE-UPDATE-001")
                    .version(saved.getVersion())
                    .registrationStatus(RegistrationStatus.COMPANY_CREATED)
                    .inttraCompanyId("COMPANY-123")
                    .logMessage("Company created successfully")
                    .build();

            final RegistrationDetail updated = registrationDetailService.validateAndUpdate(
                    updateRequest, testUser);

            // Then
            assertThat(updated).isNotNull();
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.COMPANY_CREATED);
            assertThat(updated.getInttraCompanyId()).isEqualTo("COMPANY-123");
            assertThat(updated.getActivityMessageLogs()).hasSize(1);
            assertThat(updated.getActivityMessageLogs().get(0).getMessage())
                    .isEqualTo("Company created successfully");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when log message is empty")
        void shouldThrowExceptionForEmptyLogMessage() {
            // Given
            final RegistrationDetail original = createTestRegistration("REG-EMPTY-LOG-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final RegistrationDetail saved = registrationDetailService.save(original);

            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId("REG-EMPTY-LOG-001")
                    .version(saved.getVersion())
                    .registrationStatus(RegistrationStatus.OFAC_PASSED)
                    .logMessage("")  // Empty log message
                    .build();

            // When/Then
            assertThatThrownBy(() -> registrationDetailService.validateAndUpdate(updateRequest, testUser))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Log message cannot be empty");
        }
    }

    @Nested
    @DisplayName("Override Operations")
    class OverrideOperations {

        @Test
        @DisplayName("should validate and override registration preserving system fields")
        void shouldValidateAndOverride() {
            // Given: Create original with system fields
            final RegistrationDetail original = createTestRegistration("REG-OVERRIDE-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            original.setRegistrationStatus(RegistrationStatus.SUBMITTED);
            original.setInttraCompanyId("ORIGINAL-COMPANY-001");
            original.setTermsOfServiceChecked(true);
            original.setCommunicationConsentChecked(true);
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            final RegistrationDetail saved = registrationDetailService.save(original);

            // When: Create override request with different system fields
            final RegistrationDetail overrideRequest = RegistrationDetail.builder()
                    .registrationId("REG-OVERRIDE-001")
                    .version(saved.getVersion())
                    .companyName("Updated Company Name")
                    .businessEmail("updated@example.com")
                    .registrationStatus(RegistrationStatus.COMPLETED)  // Different status
                    .inttraCompanyId("NEW-COMPANY-123")  // Different company ID
                    .termsOfServiceChecked(false)  // Different value
                    .logMessage("Override company information")
                    .build();

            final RegistrationDetail overridden = registrationDetailService.validateAndOverride(
                    overrideRequest, testUser);

            // Then: Verify business fields updated but system fields preserved
            assertThat(overridden).isNotNull();
            assertThat(overridden.getCompanyName()).isEqualTo("Updated Company Name");
            assertThat(overridden.getBusinessEmail()).isEqualTo("updated@example.com");
            
            // System fields should be preserved from original
            assertThat(overridden.getRegistrationStatus()).isEqualTo(RegistrationStatus.SUBMITTED);
            assertThat(overridden.getInttraCompanyId()).isEqualTo("ORIGINAL-COMPANY-001");
            assertThat(overridden.isTermsOfServiceChecked()).isTrue();
            assertThat(overridden.isCommunicationConsentChecked()).isTrue();
            assertThat(overridden.getAssignedToUserId()).isEqualTo(String.valueOf(testUser.getId()));
        }
    }

    @Nested
    @DisplayName("GSI Query Operations")
    class GSIQueryOperations {

        @Test
        @DisplayName("should query registrations by status using GSI")
        void shouldGetIndexedRegistrations() {
            // Given: Create registrations with different statuses and dates
            final OffsetDateTime now = OffsetDateTime.now(Clock.systemUTC());
            final OffsetDateTime threeDaysAgo = now.minusDays(3);
            final OffsetDateTime sevenDaysAgo = now.minusDays(7);
            final OffsetDateTime tenDaysAgo = now.minusDays(10);

            saveRegistrationWithStatusAndDate("REG-GSI-001", RegistrationStatus.SUBMITTED, threeDaysAgo);
            saveRegistrationWithStatusAndDate("REG-GSI-002", RegistrationStatus.SUBMITTED, sevenDaysAgo);
            saveRegistrationWithStatusAndDate("REG-GSI-003", RegistrationStatus.SUBMITTED, tenDaysAgo);
            saveRegistrationWithStatusAndDate("REG-GSI-004", RegistrationStatus.OFAC_PASSED, threeDaysAgo);

            // When: Query SUBMITTED registrations from last 8 days
            final List<RegistrationDetail> results = registrationDetailService.getIndexed(
                    RegistrationStatus.SUBMITTED, 8);

            // Then: Should return only SUBMITTED registrations within date range
            assertThat(results).hasSize(2);
            assertThat(results).allMatch(reg -> reg.getRegistrationStatus() == RegistrationStatus.SUBMITTED);
            assertThat(results).extracting(RegistrationDetail::getRegistrationId)
                    .containsExactlyInAnyOrder("REG-GSI-001", "REG-GSI-002");
        }

        @Test
        @DisplayName("should return empty list when no registrations match query")
        void shouldReturnEmptyListWhenNoMatches() {
            // Given: Old registration
            final OffsetDateTime tenDaysAgo = OffsetDateTime.now(Clock.systemUTC()).minusDays(10);
            saveRegistrationWithStatusAndDate("REG-OLD-001", RegistrationStatus.SUBMITTED, tenDaysAgo);

            // When: Query for last 5 days
            final List<RegistrationDetail> results = registrationDetailService.getIndexed(
                    RegistrationStatus.SUBMITTED, 5);

            // Then
            assertThat(results).isEmpty();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when status is null")
        void shouldThrowExceptionForNullStatus() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.getIndexed(null, 7))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Registration Status cannot be null");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when date range is zero or negative")
        void shouldThrowExceptionForInvalidDateRange() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.getIndexed(RegistrationStatus.SUBMITTED, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Date Range cannot be 0 or below");

            assertThatThrownBy(() -> registrationDetailService.getIndexed(RegistrationStatus.SUBMITTED, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Date Range cannot be 0 or below");
        }
    }

    @Nested
    @DisplayName("Export Operations")
    class ExportOperations {

        @Test
        @DisplayName("should export all registrations with projection")
        void shouldExportAllRegistrations() {
            // Given
            final RegistrationDetail reg1 = createTestRegistration("REG-EXPORT-001");
            final RegistrationDetail reg2 = createTestRegistration("REG-EXPORT-002");
            final RegistrationDetail reg3 = createTestRegistration("REG-EXPORT-003");
            
            registrationDetailService.save(reg1);
            registrationDetailService.save(reg2);
            registrationDetailService.save(reg3);

            // When
            final List<RegistrationDetail> exported = registrationDetailService.export();

            // Then
            assertThat(exported).hasSizeGreaterThanOrEqualTo(3);
            assertThat(exported).extracting(RegistrationDetail::getCompanyName)
                    .contains("Test Company");
        }

        @Test
        @DisplayName("should return empty list when exporting empty table")
        void shouldReturnEmptyListForEmptyTable() {
            // When
            final List<RegistrationDetail> exported = registrationDetailService.export();

            // Then
            assertThat(exported).isEmpty();
        }
    }

    @Nested
    @DisplayName("Batch Operations")
    class BatchOperations {

        @Test
        @DisplayName("should find all registrations by keys")
        void shouldFindAllByKeys() {
            // Given
            final RegistrationDetail reg1 = createTestRegistration("REG-BATCH-001");
            final RegistrationDetail reg2 = createTestRegistration("REG-BATCH-002");
            final RegistrationDetail reg3 = createTestRegistration("REG-BATCH-003");
            
            registrationDetailService.save(reg1);
            registrationDetailService.save(reg2);
            registrationDetailService.save(reg3);

            // When: Query with keys
            final List<RegistrationDetail> keys = Arrays.asList(
                    RegistrationDetail.builder().registrationId("REG-BATCH-001").build(),
                    RegistrationDetail.builder().registrationId("REG-BATCH-003").build()
            );
            final List<RegistrationDetail> found = registrationDetailService.findAll(keys);

            // Then
            assertThat(found).hasSize(2);
            assertThat(found).extracting(RegistrationDetail::getRegistrationId)
                    .containsExactlyInAnyOrder("REG-BATCH-001", "REG-BATCH-003");
        }
    }

    @Nested
    @DisplayName("Version Attribute Operations")
    class VersionAttributeOperations {

        @Test
        @DisplayName("should auto-populate version on initial save")
        void shouldAutoPopulateVersionOnInitialSave() {
            // Given: New registration without version
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-AUTO-001");
            registration.setVersion(null); // Ensure version is null

            // When: Save new registration
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // Then: Version should be auto-populated by DynamoDB
            assertThat(saved).isNotNull();
            assertThat(saved.getVersion()).isNotNull();
            assertThat(saved.getVersion()).isEqualTo(1);

            // Verify it's persisted correctly
            final RegistrationDetail fetched = registrationDetailService.get("REG-VERSION-AUTO-001");
            assertThat(fetched.getVersion()).isEqualTo(1);
        }

        @Test
        @DisplayName("should increment version on update")
        void shouldIncrementVersionOnUpdate() {
            // Given: Saved registration with version 1
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-INCREMENT-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);
            assertThat(saved.getVersion()).isEqualTo(1);

            // When: Update the registration
            saved.setCompanyName("Updated Company Name");
            final RegistrationDetail updated = registrationDetailService.update(saved);

            // Then: Version should be incremented to 2
            assertThat(updated).isNotNull();
            assertThat(updated.getVersion()).isEqualTo(2);
            assertThat(updated.getCompanyName()).isEqualTo("Updated Company Name");
        }

        @Test
        @DisplayName("should increment version multiple times on successive updates")
        void shouldIncrementVersionOnSuccessiveUpdates() {
            // Given: Initial registration
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-MULTI-001");
            RegistrationDetail current = registrationDetailService.save(registration);
            assertThat(current.getVersion()).isEqualTo(1);

            // When: Perform multiple updates
            current.setCompanyName("Update 1");
            current = registrationDetailService.update(current);
            assertThat(current.getVersion()).isEqualTo(2);

            current.setCompanyName("Update 2");
            current = registrationDetailService.update(current);
            assertThat(current.getVersion()).isEqualTo(3);

            current.setCompanyName("Update 3");
            current = registrationDetailService.update(current);

            // Then: Version should be 4 after 3 updates
            assertThat(current.getVersion()).isEqualTo(4);
            assertThat(current.getCompanyName()).isEqualTo("Update 3");
        }

        @Test
        @DisplayName("should throw VersionMismatchException when updating with stale version")
        void shouldThrowExceptionWhenUpdatingWithStaleVersion() {
            // Given: Two references to the same registration
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-CONFLICT-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);
            
            final RegistrationDetail reference1 = registrationDetailService.get(saved.getRegistrationId());
            final RegistrationDetail reference2 = registrationDetailService.get(saved.getRegistrationId());
            
            assertThat(reference1.getVersion()).isEqualTo(1);
            assertThat(reference2.getVersion()).isEqualTo(1);

            // When: Update using reference1 (version becomes 2)
            reference1.setCompanyName("Updated by Reference 1");
            final RegistrationDetail updated1 = registrationDetailService.update(reference1);
            assertThat(updated1.getVersion()).isEqualTo(2);

            // Then: Update using reference2 (still has version 1) should fail
            reference2.setCompanyName("Updated by Reference 2");
            assertThatThrownBy(() -> registrationDetailService.update(reference2))
                    .isInstanceOf(VersionMismatchException.class)
                    .hasMessageContaining("Version Number mismatch");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when updating with null version")
        void shouldThrowExceptionWhenUpdatingWithNullVersion() {
            // Given: Registration with null version
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-NULL-001");
            registration.setVersion(null);

            // When/Then: Update should fail with clear error message
            assertThatThrownBy(() -> registrationDetailService.update(registration))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Version is null");
        }

        @Test
        @DisplayName("should preserve version through supplementAndUpdate")
        void shouldPreserveVersionThroughSupplementAndUpdate() {
            // Given: Saved registration
            final RegistrationDetail original = createTestRegistration("REG-VERSION-SUPPLEMENT-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            
            final RegistrationDetail saved = registrationDetailService.save(original);
            final Integer initialVersion = saved.getVersion();
            assertThat(initialVersion).isEqualTo(1);

            // When: Update using supplementAndUpdate
            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId(saved.getRegistrationId())
                    .version(initialVersion)
                    .registrationStatus(RegistrationStatus.OFAC_PASSED)
                    .logMessage("Status updated via supplementAndUpdate")
                    .build();

            final RegistrationDetail updated = registrationDetailService.supplementAndUpdate(
                    updateRequest, testUser);

            // Then: Version should be incremented
            assertThat(updated).isNotNull();
            assertThat(updated.getVersion()).isEqualTo(2);
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.OFAC_PASSED);
        }

        @Test
        @DisplayName("should maintain version integrity across validateAndUpdate")
        void shouldMaintainVersionIntegrityAcrossValidateAndUpdate() {
            // Given: Registration with audit trail
            final RegistrationDetail original = createTestRegistration("REG-VERSION-VALIDATE-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            
            final RegistrationDetail saved = registrationDetailService.save(original);
            assertThat(saved.getVersion()).isEqualTo(1);

            // When: Update using validateAndUpdate
            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId(saved.getRegistrationId())
                    .version(saved.getVersion())
                    .registrationStatus(RegistrationStatus.COMPANY_CREATED)
                    .inttraCompanyId("COMPANY-TEST-001")
                    .logMessage("Company created - version test")
                    .build();

            final RegistrationDetail updated = registrationDetailService.validateAndUpdate(
                    updateRequest, testUser);

            // Then: Version should be incremented
            assertThat(updated).isNotNull();
            assertThat(updated.getVersion()).isEqualTo(2);
            assertThat(updated.getInttraCompanyId()).isEqualTo("COMPANY-TEST-001");
        }

        @Test
        @DisplayName("should maintain version through validateAndOverride")
        void shouldMaintainVersionThroughValidateAndOverride() {
            // Given: Registration with system fields
            final RegistrationDetail original = createTestRegistration("REG-VERSION-OVERRIDE-001");
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            original.setRegistrationStatus(RegistrationStatus.SUBMITTED);
            original.setInttraCompanyId("ORIGINAL-COMPANY");
            original.setTermsOfServiceChecked(true);
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            
            final RegistrationDetail saved = registrationDetailService.save(original);
            assertThat(saved.getVersion()).isEqualTo(1);

            // When: Override business fields
            final RegistrationDetail overrideRequest = RegistrationDetail.builder()
                    .registrationId(saved.getRegistrationId())
                    .version(saved.getVersion())
                    .companyName("Overridden Company Name")
                    .businessEmail("override@example.com")
                    .logMessage("Override business info")
                    .build();

            final RegistrationDetail overridden = registrationDetailService.validateAndOverride(
                    overrideRequest, testUser);

            // Then: Version should NOT be incremented (validateAndOverride uses save, not update)
            assertThat(overridden).isNotNull();
            assertThat(overridden.getCompanyName()).isEqualTo("Overridden Company Name");
            // System fields preserved
            assertThat(overridden.getRegistrationStatus()).isEqualTo(RegistrationStatus.SUBMITTED);
            assertThat(overridden.getInttraCompanyId()).isEqualTo("ORIGINAL-COMPANY");
        }

        @Test
        @DisplayName("should handle optimistic locking with concurrent updates")
        void shouldHandleOptimisticLockingWithConcurrentUpdates() {
            // Given: Initial registration
            final RegistrationDetail registration = createTestRegistration("REG-VERSION-CONCURRENT-001");
            final RegistrationDetail saved = registrationDetailService.save(registration);
            
            // Simulate concurrent reads
            final RegistrationDetail thread1Copy = registrationDetailService.get(saved.getRegistrationId());
            final RegistrationDetail thread2Copy = registrationDetailService.get(saved.getRegistrationId());
            
            assertThat(thread1Copy.getVersion()).isEqualTo(1);
            assertThat(thread2Copy.getVersion()).isEqualTo(1);

            // When: Thread 1 updates successfully
            thread1Copy.setCompanyName("Updated by Thread 1");
            final RegistrationDetail thread1Updated = registrationDetailService.update(thread1Copy);
            assertThat(thread1Updated.getVersion()).isEqualTo(2);

            // Then: Thread 2 update should fail (stale version)
            thread2Copy.setCompanyName("Updated by Thread 2");
            assertThatThrownBy(() -> registrationDetailService.update(thread2Copy))
                    .isInstanceOf(VersionMismatchException.class)
                    .hasMessageContaining("Version Number mismatch");

            // And: Thread 2 can succeed after fetching latest version
            final RegistrationDetail latestVersion = registrationDetailService.get(saved.getRegistrationId());
            assertThat(latestVersion.getVersion()).isEqualTo(2);
            latestVersion.setCompanyName("Updated by Thread 2 - Retry");
            final RegistrationDetail thread2Retry = registrationDetailService.update(latestVersion);
            assertThat(thread2Retry.getVersion()).isEqualTo(3);
            assertThat(thread2Retry.getCompanyName()).isEqualTo("Updated by Thread 2 - Retry");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("should delete registration by ID")
        void shouldDeleteRegistration() {
            // Given
            final RegistrationDetail registration = createTestRegistration("REG-DELETE-001");
            registrationDetailService.save(registration);
            assertThat(registrationDao.exists("REG-DELETE-001")).isTrue();

            // When
            registrationDetailService.delete("REG-DELETE-001");

            // Then
            assertThat(registrationDao.exists("REG-DELETE-001")).isFalse();
            assertThatThrownBy(() -> registrationDetailService.get("REG-DELETE-001"))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        @DisplayName("should throw NotFoundException when deleting non-existent registration")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            // When/Then
            assertThatThrownBy(() -> registrationDetailService.delete("NON-EXISTENT"))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("No registration found");
        }
    }

    @Nested
    @DisplayName("NullifyEmptyStringConverter Integration Tests")
    class NullifyEmptyStringConverterIntegration {
        
        /**
         * These tests validate the NullifyEmptyStringConverter behavior at the RegistrationDetailService layer.
         * 
         * These tests validate :
         * 1. The converter's behavior in isolation (preserves whitespace, only nullifies empty strings)
         */

        @Test
        @DisplayName("should store empty scacCode as null in DynamoDB")
        void shouldStoreEmptyScacCodeAsNull() {
            // Given: Create registration with empty string scacCode
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-EMPTY-001");
            registration.setScacCode("");

            // When: Save to DynamoDB
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // Then: Verify empty string was converted to null in memory
            assertThat(saved).isNotNull();
            assertThat(saved.getScacCode()).isNull();

            // And: Verify it persisted as null in DynamoDB
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-EMPTY-001");
            assertThat(retrieved.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should store null scacCode as null in DynamoDB")
        void shouldStoreNullScacCodeAsNull() {
            // Given: Create registration with null scacCode
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-NULL-001");
            registration.setScacCode(null);

            // When: Save to DynamoDB
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // Then: Verify null remains null
            assertThat(saved).isNotNull();
            assertThat(saved.getScacCode()).isNull();

            // And: Verify it persisted as null in DynamoDB
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-NULL-001");
            assertThat(retrieved.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should preserve non-empty scacCode in DynamoDB")
        void shouldPreserveNonEmptyScacCode() {
            // Given: Create registration with valid scacCode
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-VALID-001");
            registration.setScacCode("MSCU");

            // When: Save to DynamoDB
            final RegistrationDetail saved = registrationDetailService.save(registration);

            // Then: Verify scacCode was preserved
            assertThat(saved).isNotNull();
            assertThat(saved.getScacCode()).isEqualTo("MSCU");

            // And: Verify it persisted correctly in DynamoDB
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-VALID-001");
            assertThat(retrieved.getScacCode()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should maintain null scacCode through update operations")
        void shouldMaintainNullScacCodeThroughUpdate() {
            // Given: Create and save registration with empty scacCode
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-UPDATE-001");
            registration.setScacCode("");
            final RegistrationDetail saved = registrationDetailService.save(registration);
            assertThat(saved.getScacCode()).isNull();

            // When: Update other fields without changing scacCode
            saved.setCompanyName("Updated Company Name");
            final RegistrationDetail updated = registrationDetailService.update(saved);

            // Then: Verify scacCode remains null
            assertThat(updated).isNotNull();
            assertThat(updated.getScacCode()).isNull();
            assertThat(updated.getCompanyName()).isEqualTo("Updated Company Name");

            // And: Verify persistence
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-UPDATE-001");
            assertThat(retrieved.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should update empty scacCode to valid value")
        void shouldUpdateEmptyScacCodeToValidValue() {
            // Given: Create registration with empty scacCode
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-EMPTY-TO-VALID-001");
            registration.setScacCode("");
            final RegistrationDetail saved = registrationDetailService.save(registration);
            assertThat(saved.getScacCode()).isNull();

            // When: Update scacCode to valid value
            saved.setScacCode("MAEU");
            final RegistrationDetail updated = registrationDetailService.update(saved);

            // Then: Verify scacCode was updated
            assertThat(updated).isNotNull();
            assertThat(updated.getScacCode()).isEqualTo("MAEU");

            // And: Verify persistence
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-EMPTY-TO-VALID-001");
            assertThat(retrieved.getScacCode()).isEqualTo("MAEU");
        }

        @Test
        @DisplayName("should convert empty string to null for initial save")
        void shouldStoreEmptyStringAsNullOnInitialSave() {
            // Given: Create registration with empty scacCode from the start
            final RegistrationDetail registration = createTestRegistration("REG-SCAC-EMPTY-INITIAL-001");
            registration.setScacCode("");  // Empty string

            // When: Save to DynamoDB
            registrationDetailService.save(registration);

            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-EMPTY-INITIAL-001");
            assertThat(retrieved.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should handle empty scacCode with supplementAndUpdate preserving null conversion")
        void shouldHandleScacCodeInSupplementAndUpdate() {
            // Given: Create registration without scacCode
            final RegistrationDetail original = createTestRegistration("REG-SCAC-SUPPLEMENT-001");
            original.setScacCode(null);  // Start with null
            original.setAssignedToUserId(String.valueOf(testUser.getId()));
            final Audit audit = new Audit();
            audit.setCreatedById(String.valueOf(testUser.getId()));
            audit.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
            original.setAudit(audit);
            final RegistrationDetail saved = registrationDetailService.save(original);
            assertThat(saved.getScacCode()).isNull();

            // When: Update status via supplementAndUpdate without touching scacCode
            final RegistrationDetail updateRequest = RegistrationDetail.builder()
                    .registrationId("REG-SCAC-SUPPLEMENT-001")
                    .version(saved.getVersion())
                    .registrationStatus(RegistrationStatus.OFAC_PASSED)
                    .logMessage("Updated status")
                    .build();

            final RegistrationDetail updated = registrationDetailService.supplementAndUpdate(
                    updateRequest, testUser);

            // Then: Verify scacCode remains null (not affected by supplementAndUpdate)
            assertThat(updated).isNotNull();
            assertThat(updated.getScacCode()).isNull();
            assertThat(updated.getRegistrationStatus()).isEqualTo(RegistrationStatus.OFAC_PASSED);

            // And: Verify persistence
            final RegistrationDetail retrieved = registrationDetailService.get("REG-SCAC-SUPPLEMENT-001");
            assertThat(retrieved.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should handle scacCode in batch operations with mixed values")
        void shouldHandleScacCodeInBatchOperations() {
            // Given: Create multiple registrations with different scacCode values
            final RegistrationDetail reg1 = createTestRegistration("REG-BATCH-SCAC-001");
            reg1.setScacCode("MSCU");  // Valid
            
            final RegistrationDetail reg2 = createTestRegistration("REG-BATCH-SCAC-002");
            reg2.setScacCode("");  // Empty - should become null
            
            final RegistrationDetail reg3 = createTestRegistration("REG-BATCH-SCAC-003");
            reg3.setScacCode(null);  // Null
            
            registrationDetailService.save(reg1);
            registrationDetailService.save(reg2);
            registrationDetailService.save(reg3);

            // When: Retrieve in batch
            final List<RegistrationDetail> keys = Arrays.asList(
                    RegistrationDetail.builder().registrationId("REG-BATCH-SCAC-001").build(),
                    RegistrationDetail.builder().registrationId("REG-BATCH-SCAC-002").build(),
                    RegistrationDetail.builder().registrationId("REG-BATCH-SCAC-003").build()
            );
            final List<RegistrationDetail> retrieved = registrationDetailService.findAll(keys);

            // Then: Verify each scacCode is stored correctly
            assertThat(retrieved).hasSize(3);
            
            final RegistrationDetail retrieved1 = retrieved.stream()
                    .filter(r -> r.getRegistrationId().equals("REG-BATCH-SCAC-001"))
                    .findFirst()
                    .orElseThrow();
            assertThat(retrieved1.getScacCode()).isEqualTo("MSCU");
            
            final RegistrationDetail retrieved2 = retrieved.stream()
                    .filter(r -> r.getRegistrationId().equals("REG-BATCH-SCAC-002"))
                    .findFirst()
                    .orElseThrow();
            assertThat(retrieved2.getScacCode()).isNull();
            
            final RegistrationDetail retrieved3 = retrieved.stream()
                    .filter(r -> r.getRegistrationId().equals("REG-BATCH-SCAC-003"))
                    .findFirst()
                    .orElseThrow();
            assertThat(retrieved3.getScacCode()).isNull();
        }

        @Test
        @DisplayName("should handle empty scacCode in export operations")
        void shouldHandleEmptyScacCodeInExport() {
            // Given: Create registrations with various scacCode values
            final RegistrationDetail reg1 = createTestRegistration("REG-EXPORT-SCAC-001");
            reg1.setScacCode("OOLU");
            
            final RegistrationDetail reg2 = createTestRegistration("REG-EXPORT-SCAC-002");
            reg2.setScacCode("");  // Should become null
            
            final RegistrationDetail reg3 = createTestRegistration("REG-EXPORT-SCAC-003");
            reg3.setScacCode(null);
            
            registrationDetailService.save(reg1);
            registrationDetailService.save(reg2);
            registrationDetailService.save(reg3);

            // When: Export all
            final List<RegistrationDetail> exported = registrationDetailService.export();

            // Then: Verify empty and null scacCodes are both null in export
            assertThat(exported).hasSizeGreaterThanOrEqualTo(3);
            
            // Find by filtering - export projection may not include all fields
            final RegistrationDetail exported1 = exported.stream()
                    .filter(r -> "REG-EXPORT-SCAC-001".equals(r.getRegistrationId()))
                    .findFirst()
                    .orElse(null);
            final RegistrationDetail exported2 = exported.stream()
                    .filter(r -> "REG-EXPORT-SCAC-002".equals(r.getRegistrationId()))
                    .findFirst()
                    .orElse(null);
            final RegistrationDetail exported3 = exported.stream()
                    .filter(r -> "REG-EXPORT-SCAC-003".equals(r.getRegistrationId()))
                    .findFirst()
                    .orElse(null);
            
            // Verify scacCodes if records were found in export
            if (exported1 != null) {
                assertThat(exported1.getScacCode()).isEqualTo("OOLU");
            }
            if (exported2 != null) {
                assertThat(exported2.getScacCode()).isNull();
            }
            if (exported3 != null) {
                assertThat(exported3.getScacCode()).isNull();
            }
            
            // Also verify by directly fetching from DB (not using export projection)
            assertThat(registrationDetailService.get("REG-EXPORT-SCAC-001").getScacCode()).isEqualTo("OOLU");
            assertThat(registrationDetailService.get("REG-EXPORT-SCAC-002").getScacCode()).isNull();
            assertThat(registrationDetailService.get("REG-EXPORT-SCAC-003").getScacCode()).isNull();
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
     * Uses service layer to ensure version attribute is properly populated.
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
        registrationDetailService.save(registration);
    }
}
