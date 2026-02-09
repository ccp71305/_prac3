package com.inttra.mercury.booking.bridge.dao;

import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for XlogDetail entity using cloud-sdk DynamoDB repository.
 */
@Slf4j
public class XlogDetailDao {

    private final DatabaseRepository<XlogDetail, DefaultPartitionKey<String>> repository;

    public XlogDetailDao(DatabaseRepository<XlogDetail, DefaultPartitionKey<String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Saves an XlogDetail entity to DynamoDB.
     *
     * @param xlogDetail the XlogDetail to save
     * @return the saved XlogDetail
     * @throws IllegalArgumentException if xlogDetail is null
     */
    public XlogDetail save(XlogDetail xlogDetail) {
        if (xlogDetail == null) {
            throw new IllegalArgumentException("xlogDetail must not be null");
        }
        
        log.info("Saving XlogDetail with xlogId: {}", xlogDetail.getXlogId());
        return repository.save(xlogDetail);
    }

    /**
     * Finds XlogDetail by xlogId using consistent read.
     *
     * @param xlogId the xlog identifier
     * @return List containing the XlogDetail if found, empty list otherwise
     */
    public List<XlogDetail> findByXlogId(String xlogId) {
        log.info("Finding XlogDetail by xlogId: {}", xlogId);
        
        try {
            final DefaultPartitionKey<String> key = new DefaultPartitionKey<>(xlogId);
            final Optional<XlogDetail> result = repository.findById(key, true);
            
            return result.map(List::of).orElse(List.of());
        } catch (Exception e) {
            log.error("Error finding XlogDetail by xlogId: {}", xlogId, e);
            return List.of();
        }
    }
}