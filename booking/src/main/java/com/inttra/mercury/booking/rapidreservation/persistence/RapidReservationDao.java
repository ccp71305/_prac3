package com.inttra.mercury.booking.rapidreservation.persistence;

import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link RapidReservation} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
@Slf4j
public class RapidReservationDao {

    private final DatabaseRepository<RapidReservation, DefaultCompositeKey<String, String>> repository;

    @Inject
    public RapidReservationDao(DatabaseRepository<RapidReservation, DefaultCompositeKey<String, String>> repository) {
        this.repository = repository;
    }

    /**
     * Saves a RapidReservation entity to DynamoDB.
     *
     * @param rapidReservation the entity to save
     * @return the saved entity
     */
    public RapidReservation save(RapidReservation rapidReservation) {
        return repository.save(rapidReservation);
    }

    /**
     * Finds all RapidReservations for a given company ID.
     *
     * @param inttraCompanyId the company ID (partition key)
     * @return list of RapidReservations for the company
     */
    public List<RapidReservation> findByInttraCompanyId(String inttraCompanyId) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(inttraCompanyId))
            .build();
        List<RapidReservation> resultList = repository.query(querySpec);
        return resultList != null ? resultList : Collections.emptyList();
    }

    /**
     * Finds a specific RapidReservation by company ID and name.
     *
     * @param inttraCompanyId the company ID (partition key)
     * @param name the reservation name (sort key)
     * @return optional containing the found entity
     */
    public Optional<RapidReservation> findByInttraCompanyId_Name(String inttraCompanyId, String name) {
        return repository.findById(new DefaultCompositeKey<>(inttraCompanyId, name));
    }

    /**
     * Updates a RapidReservation entity with optimistic locking.
     * Skips null scalar attributes during update.
     *
     * @param rapidReservation the entity to update
     * @return the updated entity
     */
    public RapidReservation update(RapidReservation rapidReservation) {
        return repository.update(rapidReservation);
    }

    /**
     * Deletes a RapidReservation entity.
     *
     * @param rapidReservation the entity to delete
     */
    public void delete(RapidReservation rapidReservation) {
        repository.delete(rapidReservation);
    }

    /**
     * Deletes multiple RapidReservation entities.
     *
     * @param rapidReservations the entities to delete
     */
    public void delete(Iterable<RapidReservation> rapidReservations) {
        repository.delete(rapidReservations);
    }
}
