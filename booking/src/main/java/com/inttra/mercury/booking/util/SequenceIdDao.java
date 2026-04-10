package com.inttra.mercury.booking.util;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link SequenceId} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
@Slf4j
@Singleton
public class SequenceIdDao {

    private final DatabaseRepository<SequenceId, DefaultPartitionKey<String>> repository;

    @Inject
    public SequenceIdDao(DatabaseRepository<SequenceId, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
    }

    /**
     * Saves a SequenceId entity to DynamoDB.
     * Uses optimistic locking via version attribute.
     *
     * @param sequenceId the entity to save
     * @return the saved entity
     */
    public SequenceId save(SequenceId sequenceId) {
        return repository.save(sequenceId);
    }

    /**
     * Updates a SequenceId entity.
     * Uses optimistic locking via version attribute.
     *
     * @param sequenceId the entity to update
     * @return the updated entity
     */
    public SequenceId update(SequenceId sequenceId) {
        return repository.save(sequenceId);
    }

    /**
     * Finds all SequenceId entities with consistent read.
     *
     * @return list of all SequenceId entities
     */
    public List<SequenceId> findAllWithReadConsistency() {
        return repository.findAll();
    }

    /**
     * Finds a SequenceId by its key ID.
     *
     * @param keyId the partition key
     * @return optional containing the found entity
     */
    public Optional<SequenceId> findByKeyId(String keyId) {
        return repository.findById(new DefaultPartitionKey<>(keyId));
    }

    /**
     * Deletes a SequenceId entity.
     *
     * @param sequenceId the entity to delete
     */
    public void delete(SequenceId sequenceId) {
        repository.delete(sequenceId);
    }
}
