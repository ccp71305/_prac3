package com.inttra.mercury.sso.common.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * DAO for SSO Message Detail operations using cloud-sdk DatabaseRepository.
 *
 */
@Slf4j
public class SSOMessageDetailDao {

    private final DatabaseRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> repository;

    @Inject
    public SSOMessageDetailDao(DatabaseRepository<SSOMessageDetail, DefaultCompositeKey<String, String>> repository) {
        this.repository = repository;
    }

    public SSOMessageDetail save(SSOMessageDetail detail) {
        return repository.save(detail);
    }

    public Optional<SSOMessageDetail> findById(String messageId, String messageType) {
        return repository.findById(new DefaultCompositeKey<>(messageId, messageType));
    }

    public void delete(SSOMessageDetail detail) {
        repository.delete(detail);
    }

    public void deleteById(String messageId, String messageType) {
        repository.deleteById(new DefaultCompositeKey<>(messageId, messageType));
    }
}
