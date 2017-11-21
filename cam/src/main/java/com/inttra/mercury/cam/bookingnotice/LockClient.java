package com.inttra.mercury.cam.bookingnotice;

import com.amazonaws.services.dynamodbv2.AcquireLockOptions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.LockItem;
import com.amazonaws.services.dynamodbv2.ReleaseLockOptions;
import com.google.inject.Inject;

import java.nio.ByteBuffer;
import java.util.Optional;

public class LockClient {

    public static final String LOCK_TABLE = "lock";

    private final AmazonDynamoDBLockClient dynamoDBLockClient;

    @Inject
    public LockClient(AmazonDynamoDBLockClient dynamoDBLockClient) {
        dynamoDBLockClient.assertLockTableExists();
        this.dynamoDBLockClient = dynamoDBLockClient;
    }

    public Optional<LockItem> tryAcquireLock(String lockName) {
        AcquireLockOptions lockOptions = AcquireLockOptions.builder(lockName)
                .withReplaceData(false)
                .withDeleteLockOnRelease(false)
                .build();
        try {
            return dynamoDBLockClient.tryAcquireLock(lockOptions);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Optional<String> getLockData(LockItem lock) {
        return lock.getData().map(data -> new String(data.array()));
    }

    public boolean release(LockItem lock) {
        ReleaseLockOptions releaseLockOptions = ReleaseLockOptions.builder(lock)
                .withDeleteLock(false)
                .build();

        return dynamoDBLockClient.releaseLock(releaseLockOptions);
    }

    public boolean release(LockItem lock, String data) {
        ReleaseLockOptions releaseLockOptions = ReleaseLockOptions.builder(lock)
                .withDeleteLock(false)
                .withData(ByteBuffer.wrap(data.getBytes()))
                .build();

        return dynamoDBLockClient.releaseLock(releaseLockOptions);
    }
}
