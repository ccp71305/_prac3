package com.inttra.mercury.messageRegister.dao;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Singleton;
import java.util.List;
import java.util.Optional;

/**
 * DAO for MessageRegister operations using cloud-sdk DatabaseRepository.
 * Migrated from AWS SDK 1.x to AWS SDK 2.x.
 */
@Slf4j
@Singleton
public class MessageRegisterDao {
    
    private final DatabaseRepository<MessageRegister, DefaultPartitionKey<String>> repository;

    @Inject
    public MessageRegisterDao(DatabaseRepository<MessageRegister, DefaultPartitionKey<String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Finds a message register by ID.
     *
     * @param id the message register ID
     * @return list containing the MessageRegister if found
     */
    public List<MessageRegister> findMessageRegister(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id must not be null or empty");
        }
        Optional<MessageRegister> result = repository.findById(new DefaultPartitionKey<>(id));
        return result.map(List::of).orElse(List.of());
    }

    /**
     * Finds a single message register by ID.
     *
     * @param messageRegister the message register with ID to find
     * @return Optional containing the MessageRegister if found
     */
    public Optional<MessageRegister> findOne(MessageRegister messageRegister) {
        if (messageRegister == null || messageRegister.getId() == null) {
            throw new IllegalArgumentException("messageRegister and its ID must not be null");
        }
        return repository.findById(new DefaultPartitionKey<>(messageRegister.getId()));
    }

    /**
     * Saves a message register only if it doesn't exist.
     *
     * @param messageRegister the message register to save
     * @return the saved MessageRegister
     * @throws software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException if item already exists
     */
    public MessageRegister saveIfNotExist(MessageRegister messageRegister) {
        if (messageRegister == null) {
            throw new IllegalArgumentException("messageRegister must not be null");
        }
        return repository.saveIfNotExist(messageRegister).orElse(null);
    }

    /**
     * Saves a message register.
     *
     * @param messageRegister the message register to save
     * @return the saved MessageRegister
     */
    public MessageRegister save(MessageRegister messageRegister) {
        if (messageRegister == null) {
            throw new IllegalArgumentException("messageRegister must not be null");
        }
        return repository.save(messageRegister);
    }

    /**
     * Deletes a message register.
     *
     * @param messageRegister the message register to delete
     */
    public void delete(MessageRegister messageRegister) {
        if (messageRegister == null || messageRegister.getId() == null) {
            throw new IllegalArgumentException("messageRegister and its ID must not be null");
        }
        repository.deleteById(new DefaultPartitionKey<>(messageRegister.getId()));
    }

    /**
     * Deletes all message registers.
     */
    public void deleteAll() {
        List<MessageRegister> all = repository.findAll();
        if (all != null && !all.isEmpty()) {
            all.forEach(mr -> repository.deleteById(new DefaultPartitionKey<>(mr.getId())));
        }
    }
}
