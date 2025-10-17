package com.inttra.mercury.registration.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.ProjectionType;
import com.inttra.mercury.registration.model.RegistrationEntityId;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.services.Utils;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class RegistrationDao {
    
    private static final int SCAN_LIMIT = 1000;
    private final DatabaseRepository<RegistrationDetail, RegistrationEntityId> repository;
    private final String exportProjections;
    private final String dashboardProjections;
    
    public RegistrationDao(DatabaseRepository<RegistrationDetail, RegistrationEntityId> repository) {
        this.repository = repository;
        this.exportProjections = Utils.getProjectionString(ProjectionType.EXPORT);
        this.dashboardProjections = Utils.getProjectionString(ProjectionType.DASHBOARD);
        log.info("Registrations Export projections: {}", this.exportProjections);
    }
    
    public List<RegistrationDetail> getIndexedRegistrationDetails(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        Map<String, CloudAttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":statusValue", CloudAttributeValue.ofString(registrationStatus.name()));
        expressionAttributeValues.put(":submittedOn", CloudAttributeValue.ofString(getDateOlderThan(numberOfDaysOld).toString()));
        
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .tableName("RegistrationDetail")
            .indexName(Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME)
            .partitionKeyName("registrationStatus")
            .partitionKeyValue(CloudAttributeValue.ofString(registrationStatus.name()))
            .queryExpression("registrationStatus = :statusValue and submittedOn >= :submittedOn")
            .expressionAttributeValues(expressionAttributeValues)
            .consistentRead(false)
            .build();
        
        List<RegistrationDetail> resultList = repository.query(querySpec);
        return resultList != null ? resultList : Collections.emptyList();
    }
    
    public RegistrationDetail getRegistrationDetailByID(String registrationId) {
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .tableName("RegistrationDetail")
            .partitionKeyName("registrationId")
            .partitionKeyValue(CloudAttributeValue.ofString(registrationId))
            .consistentRead(true) // to be consistent with 1.x implementation which used consistent read by default
            .build();
        
        List<RegistrationDetail> results = repository.query(querySpec);
        return results != null && !results.isEmpty() ? results.get(0) : null;
    }
    
    public RegistrationDetail save(RegistrationDetail registrationDetail) {
        return repository.save(registrationDetail);
    }
    
    public RegistrationDetail saveIfNotExist(RegistrationDetail registrationDetail) {
        return repository.saveIfNotExist(registrationDetail);
    }
    
    public List<RegistrationDetail> save(List<RegistrationDetail> registrationDetails) {
        return repository.save(registrationDetails);
    }
    
    public void delete(RegistrationDetail registrationDetail) {
        repository.delete(registrationDetail);
    }
    
    public void deleteById(String registrationId) {
        repository.deleteById(RegistrationEntityId.of(registrationId));
    }
    
    public boolean exists(String registrationId) {
        return repository.exists(RegistrationEntityId.of(registrationId));
    }
    
    public List<RegistrationDetail> findAll(List<RegistrationEntityId> registrationDetailIds) {
        return repository.findAll(registrationDetailIds);
    }
    
    public List<RegistrationDetail> findAll() {
        return repository.findAll();
    }
    
    /**
     * Export all registration details with projection to include only export-specific fields.
     * This method performs a scan operation with a projection expression to limit the returned
     * attributes to those marked with @Projections(type = {EXPORT}).
     *
     * @return List of RegistrationDetail entities with export projections applied
     */
    public List<RegistrationDetail> export() {
        // Get all registrations and apply export projection filtering
        List<RegistrationDetail> allRegistrations = repository.findAll();
        
        if (allRegistrations == null || allRegistrations.isEmpty()) {
            return allRegistrations;
        }
        
        log.info("Export retrieved {} registrations, applying export projection filtering", allRegistrations.size());
        
        // Apply export projection filtering by creating new instances with only export fields
        return allRegistrations.stream()
            .map(this::createExportProjection)
            .collect(Collectors.toList());
    }
    
    /**
     * Creates a new RegistrationDetail instance with only export fields populated.
     * This simulates DynamoDB projection expression by manually copying only the fields
     * that are annotated with @Projections(type = {EXPORT}).
     * <p>
     * Based on RegistrationDetail fields marked with EXPORT projection:
     * companyName, companyRole, scacCode, streetAddress, streetAddress2, countryName,
     * subdivisionName, cityName, postalCode, taxId, firstName, lastName, businessEmail,
     * phoneNumber, preferredLanguage, jobLevel, jobFunction, termsOfServiceChecked,
     * communicationConsentChecked, inttraCompanyId, registrationStatus, submittedOn,
     * assignedToUserId, assignedToUser, activityMessageLogs, logMessage, approvedOn
     */
    private RegistrationDetail createExportProjection(RegistrationDetail original) {
        if (original == null) {
            return null;
        }
        
        // Build a new instance with only export fields populated
        return RegistrationDetail.builder()
            // Basic company information (EXPORT fields)
            .companyName(original.getCompanyName())
            .companyRole(original.getCompanyRole())
            .scacCode(original.getScacCode())
            .streetAddress(original.getStreetAddress())
            .streetAddress2(original.getStreetAddress2())
            .countryName(original.getCountryName())
            .subdivisionName(original.getSubdivisionName())
            .cityName(original.getCityName())
            .postalCode(original.getPostalCode())
            .taxId(original.getTaxId())
            
            // Contact information (EXPORT fields)
            .firstName(original.getFirstName())
            .lastName(original.getLastName())
            .businessEmail(original.getBusinessEmail())
            .phoneNumber(original.getPhoneNumber())
            .preferredLanguage(original.getPreferredLanguage())
            .jobLevel(original.getJobLevel())
            .jobFunction(original.getJobFunction())
            
            // Agreements (EXPORT fields)
            .termsOfServiceChecked(original.isTermsOfServiceChecked())
            .communicationConsentChecked(original.isCommunicationConsentChecked())
            
            // System fields (EXPORT fields)
            .inttraCompanyId(original.getInttraCompanyId())
            .registrationStatus(original.getRegistrationStatus())
            .submittedOn(original.getSubmittedOn())
            .assignedToUserId(original.getAssignedToUserId())
            .assignedToUser(original.getAssignedToUser())
            .activityMessageLogs(original.getActivityMessageLogs())
            .logMessage(original.getLogMessage())
            .approvedOn(original.getApprovedOn())
            
            .build();
    }
    
    
    private OffsetDateTime getDateOlderThan(int numberOfDays) {
        return OffsetDateTime.now(Clock.systemUTC()).minusDays(numberOfDays)
            .withHour(0)
            .withMinute(0)
            .withSecond(0);
    }
}