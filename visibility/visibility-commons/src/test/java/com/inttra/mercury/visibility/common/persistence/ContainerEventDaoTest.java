package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ContainerEventDaoTest {
    @Mocked
    private DynamoDBCrudRepository dynamoDBCrudRepository;

    @Mocked
    private DynamoDBMapper dynamoDBMapper;

    @Mocked
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private ContainerEventDao containerEventDao;

    @Before
    public void setup() {
        containerEventDao = new ContainerEventDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    public void saveWithoutId() {
        ContainerEvent containerEvent = new ContainerEvent();
        assertNull(containerEvent.getHashKey());
        assertNull(containerEvent.getExpiresOn());
        assertNull(containerEvent.getLastModifiedDateUtc());
        containerEventDao.save(containerEvent);
        assertNotNull(containerEvent.getHashKey());
        assertTrue(containerEvent.getHashKey().startsWith(ContainerEvent.PRIMARY_KEY_PREFIX));
        assertNotNull(containerEvent.getExpiresOn());
        assertNotNull(containerEvent.getLastModifiedDateUtc());
    }

    @Test
    public void saveWithId() {
        String key = "id";
        OffsetDateTime offsetDateTime = OffsetDateTime.now(Clock.systemUTC());
        Date expired = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(key);
        containerEvent.setLastModifiedDateUtc(offsetDateTime);
        containerEvent.setExpiresOn(expired);

        containerEventDao.save(containerEvent);

        assertEquals(ContainerEvent.PRIMARY_KEY_PREFIX + key, containerEvent.getHashKey());
        assertNotSame(containerEvent.getExpiresOn(), expired);
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }

    @Test
    public void updateWithoutPrefix() {
        String key = "id";
        OffsetDateTime offsetDateTime = OffsetDateTime.now(Clock.systemUTC());
        Date expired = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(key);
        containerEvent.setLastModifiedDateUtc(offsetDateTime);
        containerEvent.setExpiresOn(expired);

        containerEventDao.update(containerEvent);

        assertEquals(key, containerEvent.getHashKey());
        assertNull(containerEvent.getCreatedDate());
        assertEquals(expired, containerEvent.getExpiresOn());
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }

    @Test
    public void updateWithPrefix() {
        String key = "ce:id";
        OffsetDateTime offsetDateTime = OffsetDateTime.now(Clock.systemUTC());
        Date expired = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(key);
        containerEvent.setLastModifiedDateUtc(offsetDateTime);
        containerEvent.setExpiresOn(expired);

        containerEventDao.update(containerEvent);

        assertEquals(key, containerEvent.getHashKey());
        assertEquals(containerEvent.getCreatedDate(),  offsetDateTime);
        assertNotSame(containerEvent.getExpiresOn(), expired);
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }

    @Test
    public void updateWithPrefixAndCreateDate() {
        String key = "ce:id";
        OffsetDateTime createDate = OffsetDateTime.now(Clock.systemUTC()).minusDays(1);
        OffsetDateTime offsetDateTime = OffsetDateTime.now(Clock.systemUTC());
        Date expired = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(key);
        containerEvent.setCreatedDate(createDate);
        containerEvent.setLastModifiedDateUtc(offsetDateTime);
        containerEvent.setExpiresOn(expired);

        containerEventDao.update(containerEvent);

        assertEquals(key, containerEvent.getHashKey());
        assertEquals(createDate, containerEvent.getCreatedDate());
        assertEquals(expired, containerEvent.getExpiresOn());
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }
}
