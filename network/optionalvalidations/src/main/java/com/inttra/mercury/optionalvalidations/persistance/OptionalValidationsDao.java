package com.inttra.mercury.optionalvalidations.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Data Access Object for OptionalValidation entities.
 * Uses AWS SDK 2.x Enhanced Client with cloud-sdk wrapper.
 */
@Slf4j
public class OptionalValidationsDao {

    final DatabaseRepository<OptionalValidation, DefaultPartitionKey<String>> repository;

    @Inject
    public OptionalValidationsDao(DatabaseRepository<OptionalValidation, DefaultPartitionKey<String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Finds optional validations by module type and company ID.
     *
     * @param moduleType the module type
     * @param companyId the company ID
     * @param includeInActive whether to include inactive validations
     * @return list of optional validations matching the criteria
     */
    public List<OptionalValidation> findByModuleAndCompanyId(ModuleType moduleType, int companyId, boolean includeInActive) {
        if (moduleType == null) {
            throw new IllegalArgumentException("moduleType must not be null");
        }

        QuerySpec querySpec = DefaultQuerySpec.builder()
                .indexName(OptionalValidation.getIndexName())
                .partitionKeyName("moduleType")
                .partitionKeyValue(CloudAttributeValue.ofString(moduleType.name()))
                .sortKeyName("inttraCompanyId")
                .sortKeyValue(CloudAttributeValue.ofNumber(companyId))
                .build();

        List<OptionalValidation> gsiResults = repository.query(querySpec);

        if (gsiResults == null || gsiResults.isEmpty()) {
            return new ArrayList<>();
        }

        // GSI has KEYS_ONLY projection, so fetch full items using batch get
        List<DefaultPartitionKey<String>> keys = gsiResults.stream()
            .filter(Objects::nonNull)
            .map(OptionalValidation::getHashKey)
            .filter(Objects::nonNull)
            .map(DefaultPartitionKey::new)
            .collect(Collectors.toList());
        List<OptionalValidation> fullItems = repository.batchGetByIds(keys);

        if (!includeInActive) {
            return fullItems.stream()
                    .filter(OptionalValidation::getActiveFlag)
                    .collect(Collectors.toList());
        }

        return fullItems;
    }

    /**
     * Saves an optional validation.
     *
     * @param optionalValidation the validation to save
     * @return the saved validation
     */
    public OptionalValidation save(OptionalValidation optionalValidation) {
        if (optionalValidation == null) {
            throw new IllegalArgumentException("optionalValidation must not be null");
        }
        return repository.save(optionalValidation);
    }

    /**
     * Update an existing OptionalValidation using repository.update which
     * performs a conditional update (or upsert depending on repository semantics).
     * Returns the updated entity.
     *
     * @param optionalValidation entity to update
     * @return updated entity
     */
    public OptionalValidation update(OptionalValidation optionalValidation) {
        if (optionalValidation == null) {
            throw new IllegalArgumentException("optionalValidation must not be null");
        }
        return repository.update(optionalValidation);
    }

    /**
     * Finds an optional validation by its hash key.
     *
     * @param hashKey the hash key
     * @return the optional validation if found
     */
    public OptionalValidation findByHashKey(String hashKey) {
        if (hashKey == null) {
            throw new IllegalArgumentException("hashKey must not be null");
        }
        return repository.findById(new DefaultPartitionKey<>(hashKey)).orElse(null);
    }

    /**
     * Deletes an optional validation by its hash key.
     *
     * @param hashKey the hash key
     */
    public void deleteByHashKey(String hashKey) {
        if (hashKey == null) {
            throw new IllegalArgumentException("hashKey must not be null");
        }
        repository.deleteById(new DefaultPartitionKey<>(hashKey));
    }
}
