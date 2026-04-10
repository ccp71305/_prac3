package com.inttra.mercury.booking.util;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;

/**
 * Data Access Object for {@link UniqueId} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
@Slf4j
@Singleton
public class UniqueIdDao {

    private final DatabaseRepository<UniqueId, DefaultPartitionKey<Long>> repository;

    @Inject
    public UniqueIdDao(DatabaseRepository<UniqueId, DefaultPartitionKey<Long>> repository) {
        this.repository = repository;
    }

    /**
     * Saves a UniqueId entity to DynamoDB.
     *
     * @param uniqueId the entity to save
     * @return the saved entity
     */
    public UniqueId save(UniqueId uniqueId) {
        return repository.save(uniqueId);
    }

    /**
     * Saves a UniqueId entity only if it doesn't already exist.
     *
     * @param uniqueId the entity to save
     * @return the saved entity, or null if it already exists
     */
    public UniqueId saveIfNotExist(UniqueId uniqueId) {
        return repository.saveIfNotExist(uniqueId).orElse(null);
    }

    /**
     * Finds all UniqueId entities with consistent read.
     *
     * @return list of all UniqueId entities
     */
    public List<UniqueId> findAllWithReadConsistency() {
        // SDK 2.x: Use scan with consistent read setting from repository config
        return repository.findAll();
    }

    /**
     * Finds a UniqueId by its ID.
     *
     * @param id the partition key
     * @return the found entity or null
     */
    public UniqueId findById(Long id) {
        return repository.findById(new DefaultPartitionKey<>(id)).orElse(null);
    }

    /**
     * Deletes a UniqueId entity.
     *
     * @param uniqueId the entity to delete
     */
    public void delete(UniqueId uniqueId) {
        repository.delete(uniqueId);
    }
}
