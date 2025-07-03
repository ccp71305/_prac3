package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.messaging.model.MetaData;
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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class ContainerEventDaoTest {
    @Spy
    static ContainerEventDaoTest.ContainerEventDaoWrapper dao;

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private ContainerEventDao containerEventDao;

    private final Clock clock = Clock.systemUTC();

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

    private static class ContainerEventDaoWrapper extends ContainerEventDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public ContainerEventDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public ContainerEventDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        protected List<ContainerEvent> query(String hashKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
            return Collections.emptyList();
        }
    }
    @Test
    public void testFindById(){
        List<ContainerEvent> events = new ArrayList<>();
        events.add(ContainerEvent.builder().hashKey("key").build());
        doReturn(events).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertThat(dao.findById("123")).isNotNull().isNotEmpty().contains(ContainerEvent.builder().hashKey("key").build());

        doThrow(new ProvisionedThroughputExceededException("test message")).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertThrows(ProvisionedThroughputExceededException.class, ()->dao.findById("123"));

        doThrow(new ProvisionedThroughputExceededException("test message")).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertThrows(ProvisionedThroughputExceededException.class, ()->dao.findById("123"));
    }

    @Test
    public void testGetSingleById() {
        assertNull(dao.getSingleById(null));
        doReturn(null).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertNull(dao.getSingleById("123"));

        List<ContainerEvent> events = new ArrayList<>();
        doReturn(events).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertNull(dao.getSingleById("123"));

        events.clear();
        events.add(null);
        doReturn(events).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertNull(dao.getSingleById("123"));

        events.clear();
        events.add(ContainerEvent.builder().hashKey("key").build());
        doReturn(events).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertNull(dao.getSingleById("123"));

        events.clear();
        ContainerEvent event = ContainerEvent.builder().hashKey("key").containerEventSubmission(ContainerEventSubmission.builder().build()).build();
        events.add(event);
        doReturn(events).when(dao).query(anyString(), eq("id = :hashKeyValue"), any(DYNAMO_READ_BEHAVIOUR.class));
        assertThat(dao.getSingleById("123")).isNotNull().isSameAs(event);
    }

    @Test
    public void testRemoveUnwantedAttributes() {
        MetaData metaData = dao.removeUnwantedAttributes(getDefaultMetaData(), clock);
        assertThat(metaData).isNotNull();
        Map<String, String> projections = metaData.getProjections();
        assertThat(projections).isNotNull().containsKey(MetaData.Projection.XLOG_ID);
    }

    private MetaData getDefaultMetaData() {
        LocalDateTime localDateTime = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);
        MetaData metaData = new MetaData.Builder(
                "workflowId",
                "parentWorkflowId",
                "rootWorkflowId",
                "bucket",
                "fileName",
                "component",
                localDateTime).build();
        metaData.getProjections().put(ProcessingConstants.EDI_ID, "104");
        metaData.getProjections().put(ProcessingConstants.INTEGRATION_PROFILE_FORMAT_ID, "104");
        return metaData;
    }
}
