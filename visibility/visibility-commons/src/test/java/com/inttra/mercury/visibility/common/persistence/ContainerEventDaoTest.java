package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class ContainerEventDaoTest {
    @Mock
    private DynamoDBCrudRepository dynamoDBCrudRepository;

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private ContainerEventDao containerEventDao;

    @BeforeEach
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

    @Test
    public void saveGPSEvent() {
        String scac = "MY_SCAC";
        String bkNum = "MY_BK";
        String containerNumber = "MY_CNTR";
        ContainerEvent containerEvent = new ContainerEvent();

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        // Add BK Reference
        Reference bkRef = new Reference(ReferenceType.CarrierBookingReference, bkNum,false);
        containerEventSubmission.setReferences(Set.of(bkRef));
        // Add Equipment
        EquipmentDetail equipmentDetail = new EquipmentDetail();
        equipmentDetail.setEquipmentReference(containerNumber);
        containerEventSubmission.setEquipmentDetails(equipmentDetail);

        ContainerEventEnrichedProperties containerEventEnrichedProperties = new ContainerEventEnrichedProperties();
        containerEvent.setEnrichedProperties(containerEventEnrichedProperties);
        // Add Carrier
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setScacCode(scac);
        containerEventEnrichedProperties.setCarrierNetworkParticipant(networkParticipant);

        //Add Status Code
        StatusEventCode statusEventCode = new StatusEventCode();
        statusEventCode.setEventCode(ProcessingConstants.GPS_EVENT_CODE);
        containerEventEnrichedProperties.setStatusEventCode(statusEventCode);

        assertNull(containerEvent.getHashKey());

        containerEventDao.save(containerEvent);
        String hashKey = containerEvent.getHashKey();
        assertNotNull(hashKey);
        assertTrue(hashKey.startsWith(ContainerEvent.PRIMARY_KEY_PREFIX));
        assertTrue(hashKey.contains(scac));
        assertTrue(hashKey.contains(bkNum));
        assertTrue(hashKey.contains(containerNumber));

    }
}
