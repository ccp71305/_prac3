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

        assertEquals(key, containerEvent.getHashKey());
        assertNotSame(containerEvent.getExpiresOn(), expired);
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }

    @Test
    public void update() {
        String key = "id";
        OffsetDateTime offsetDateTime = OffsetDateTime.now(Clock.systemUTC());
        Date expired = Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(key);
        containerEvent.setLastModifiedDateUtc(offsetDateTime);
        containerEvent.setExpiresOn(expired);

        containerEventDao.update(containerEvent);

        assertEquals(key, containerEvent.getHashKey());
        assertNotSame(containerEvent.getExpiresOn(), expired);
        assertNotSame(containerEvent.getLastModifiedDateUtc(),  offsetDateTime);
    }
}
