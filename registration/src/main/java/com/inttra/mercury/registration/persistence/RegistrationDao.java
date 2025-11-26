package com.inttra.mercury.registration.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.ProjectionType;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.services.Utils;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class RegistrationDao {
    
    private static final int SCAN_LIMIT = 1000;
    private final DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> repository;
    private final String exportProjections;
    private final String dashboardProjections;
    
    public RegistrationDao(DatabaseRepository<RegistrationDetail, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
        this.exportProjections = Utils.getProjectionString(ProjectionType.EXPORT);
        this.dashboardProjections = Utils.getProjectionString(ProjectionType.DASHBOARD);
        log.info("Registrations Export projections: {}", this.exportProjections);
    }
    
    public List<RegistrationDetail> getIndexedRegistrationDetails(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        // Build threshold and express it as a sort-key condition on the GSI: submittedOn >=
        // threshold
        final OffsetDateTime threshold = getDateOlderThan(numberOfDaysOld);

        QuerySpec querySpec = DefaultQuerySpec.builder()
                .tableName("RegistrationDetail")
                .indexName(Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME)
                .partitionKeyName("registrationStatus")
                .partitionKeyValue(CloudAttributeValue.ofString(registrationStatus.name()))
                // Use sort-key condition so DynamoDB applies it as a key condition (server-side)
                .sortKeyName("submittedOn")
                .sortKeyCondition(">=")
                .sortKeyValue(CloudAttributeValue.ofString(threshold.toString()))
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

    public RegistrationDetail update(RegistrationDetail registrationDetail) {
        return repository.update(registrationDetail);
    }
    
    public Optional<RegistrationDetail> saveIfNotExist(RegistrationDetail registrationDetail) {
        // repository.saveIfNotExist returns Optional: present when put succeeded,
        // empty when conditional put failed (item already exists).
        return repository.saveIfNotExist(registrationDetail);
    }
    
    public List<RegistrationDetail> save(List<RegistrationDetail> registrationDetails) {
        return repository.save(registrationDetails);
    }
    
    public void delete(RegistrationDetail registrationDetail) {
        repository.delete(registrationDetail);
    }
    
    public void deleteById(String registrationId) {
        repository.deleteById(new DefaultPartitionKey<>(registrationId));
    }
    
    public boolean exists(String registrationId) {
        return repository.exists(new DefaultPartitionKey<>(registrationId));
    }
    
    public List<RegistrationDetail> findAll(List<String> registrationIds) {
        final List<DefaultPartitionKey<String>> ids = registrationIds.stream()
            .map(DefaultPartitionKey::new)
            .collect(Collectors.toList());
        return repository.findAll(ids);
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
        return repository.export(exportProjections, SCAN_LIMIT);
    }
    
    private OffsetDateTime getDateOlderThan(int numberOfDays) {
        return OffsetDateTime.now(Clock.systemUTC()).minusDays(numberOfDays)
            .withHour(0)
            .withMinute(0)
            .withSecond(0);
    }
}