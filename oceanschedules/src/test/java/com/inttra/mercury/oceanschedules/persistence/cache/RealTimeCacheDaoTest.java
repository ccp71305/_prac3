package com.inttra.mercury.oceanschedules.persistence.cache;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBSaveExpression;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RealTimeCacheDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private RealTimeCacheDao realTimeCacheDao;

    @BeforeEach
    void setUp() {
        realTimeCacheDao = new RealTimeCacheDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    void testAddCache() {
        RealTimeCache<?> cache = new RealTimeCache<>();
        cache.setHashKey("test-key");
        cache.setInttraSchedules("test-value");
        cache.setExpiresOn(new Date());

        realTimeCacheDao.addCache(cache);

        verify(dynamoDBMapper).save(cache);
    }

    @Test
    void testAcquireLock_Success() {
        RealTimeCache<?> cache = new RealTimeCache<>();
        cache.setHashKey("test-key");
        cache.setLocked("LOCKED");

        doNothing().when(dynamoDBMapper).save(any(RealTimeCache.class), any(DynamoDBSaveExpression.class));

        boolean result = realTimeCacheDao.acquireLock(cache);

        assertTrue(result);
        verify(dynamoDBMapper).save(any(RealTimeCache.class), any(DynamoDBSaveExpression.class));
    }

    @Test
    void testAcquireLock_Failure() {
        RealTimeCache<?> cache = new RealTimeCache<>();
        cache.setHashKey("test-key");
        cache.setLocked("LOCKED");

        doThrow(new ConditionalCheckFailedException("Lock already acquired"))
                .when(dynamoDBMapper).save(any(RealTimeCache.class), any(DynamoDBSaveExpression.class));

        boolean result = realTimeCacheDao.acquireLock(cache);

        assertFalse(result);
        verify(dynamoDBMapper).save(any(RealTimeCache.class), any(DynamoDBSaveExpression.class));
    }

    @Test
    void testAddCache_WithAllFields() {
        RealTimeCache<?> cache = new RealTimeCache<>();
        cache.setHashKey("cache-key-123");
        cache.setInttraSchedules("{\"schedules\": []}");
        cache.setCarrierConfigName("TEST_CARRIER");
        cache.setWriteDateTime(new Date());
        cache.setExpiresOn(new Date(System.currentTimeMillis() + 3600000));

        realTimeCacheDao.addCache(cache);

        verify(dynamoDBMapper).save(cache);
    }

    @Test
    void testAcquireLock_VerifiesLockAttribute() {
        RealTimeCache<?> cache = new RealTimeCache<>();
        cache.setHashKey("lock-test-key");
        cache.setLocked("LOCKED");
        cache.setExpiresOn(new Date(System.currentTimeMillis() + 60000));

        ArgumentCaptor<DynamoDBSaveExpression> expressionCaptor = ArgumentCaptor.forClass(DynamoDBSaveExpression.class);
        doNothing().when(dynamoDBMapper).save(any(RealTimeCache.class), expressionCaptor.capture());

        boolean result = realTimeCacheDao.acquireLock(cache);

        assertTrue(result);
        DynamoDBSaveExpression capturedExpression = expressionCaptor.getValue();
        assertNotNull(capturedExpression);
        assertNotNull(capturedExpression.getExpected());
        verify(dynamoDBMapper).save(cache, capturedExpression);
    }
}
