package com.inttra.mercury.emailservice.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO for Blacklist Email operations using cloud-sdk DatabaseRepository.
 * Migrated from AWS SDK 1.x to AWS SDK 2.x.
 *
 */
@Slf4j
public class BlacklistEmailDao {

    private final DatabaseRepository<BlacklistEmail, DefaultPartitionKey<String>> repository;

    @Inject
    public BlacklistEmailDao(DatabaseRepository<BlacklistEmail, DefaultPartitionKey<String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Finds a blacklist email entry by email address.
     *
     * @param emailAddress the email address to look up
     * @return Optional containing the BlacklistEmail if found
     */
    public Optional<BlacklistEmail> findByEmailAddress(String emailAddress) {
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("emailAddress must not be null or empty");
        }
        return repository.findById(new DefaultPartitionKey<>(emailAddress));
    }

    /**
     * Finds blacklist email entries for multiple email addresses.
     *
     * @param emailAddresses the list of email addresses to look up
     * @return list of BlacklistEmail entries found
     */
    public List<BlacklistEmail> findByEmailAddresses(List<String> emailAddresses) {
        if (emailAddresses == null || emailAddresses.isEmpty()) {
            return new ArrayList<>();
        }

        List<DefaultPartitionKey<String>> keys = emailAddresses.stream()
            .filter(email -> email != null && !email.trim().isEmpty())
            .map(DefaultPartitionKey::new)
            .collect(Collectors.toList());

        return repository.findAll(keys);
    }

    /**
     * Gets a blacklist email entry by email address.
     *
     * @param emailAddress the email address to look up
     * @return the BlacklistEmail or null if not found
     */
    public BlacklistEmail getByEmailAddress(String emailAddress) {
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("emailAddress must not be null or empty");
        }

        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(emailAddress))
            .consistentRead(true)
            .build();

        final List<BlacklistEmail> results = repository.query(querySpec);
        return results != null && !results.isEmpty() ? results.get(0) : null;
    }

    /**
     * Saves a blacklist email entry.
     *
     * @param blacklistEmail the entry to save
     * @return the saved BlacklistEmail
     */
    public BlacklistEmail save(BlacklistEmail blacklistEmail) {
        if (blacklistEmail == null) {
            throw new IllegalArgumentException("blacklistEmail must not be null");
        }
        return repository.save(blacklistEmail);
    }

    /**
     * Deletes a blacklist email entry by email address.
     *
     * @param emailAddress the email address to delete
     */
    public void deleteByEmailAddress(String emailAddress) {
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("emailAddress must not be null or empty");
        }
        repository.deleteById(new DefaultPartitionKey<>(emailAddress));
    }

    /**
     * Deletes a blacklist email entry.
     *
     * @param blacklistEmail the entry to delete
     */
    public void delete(BlacklistEmail blacklistEmail) {
        if (blacklistEmail == null) {
            throw new IllegalArgumentException("blacklistEmail must not be null");
        }
        repository.delete(blacklistEmail);
    }

    /**
     * Checks if a blacklist email entry exists for the given email address.
     *
     * @param emailAddress the email address to check
     * @return true if the entry exists, false otherwise
     */
    public boolean exists(String emailAddress) {
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("emailAddress must not be null or empty");
        }
        return repository.exists(new DefaultPartitionKey<>(emailAddress));
    }

    /**
     * Scans blacklist email entries with pagination support.
     *
     * @param limit the maximum number of items to return
     * @param exclusiveStartKey the email address to start scanning from (for pagination)
     * @return list of BlacklistEmail entries
     */
    public List<BlacklistEmail> scanAll(Integer limit, String exclusiveStartKey) {
        if (!(repository instanceof EnhancedDynamoRepository)) {
            throw new UnsupportedOperationException("Repository does not support paginated scan");
        }
        
        EnhancedDynamoRepository<BlacklistEmail, DefaultPartitionKey<String>> enhancedRepo =
            (EnhancedDynamoRepository<BlacklistEmail, DefaultPartitionKey<String>>) repository;
        
        Map<String, AttributeValue> startKey = null;
        if (exclusiveStartKey != null && !exclusiveStartKey.trim().isEmpty()) {
            startKey = new HashMap<>();
            startKey.put("hashKey", AttributeValue.builder().s(exclusiveStartKey).build());
        }
        
        EnhancedDynamoRepository.ScanResult<BlacklistEmail> scanResult =
            enhancedRepo.findAll(limit, startKey, null);
        
        if (scanResult != null && scanResult.getItems() != null) {
            List<BlacklistEmail> finalResults = new ArrayList<>();
            scanResult.getItems().forEach(result -> {
                result.setEmailMessageStorageLink(null);
                finalResults.add(result);
            });
            return finalResults;
        }
        
        return new ArrayList<>();
    }
}
