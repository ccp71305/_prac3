package com.inttra.mercury.booking.rapidreservation.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

public class RapidReservationDaoTest {

    DynamoDBMapper dynamoDBMapper;
    DynamoDBMapperConfig dynamoDBMapperConfig;
    @InjectMocks
    RapidReservationDao rapidReservationDao;

    @BeforeEach
    public void setUp() throws Exception {

        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);

        rapidReservationDao = new RapidReservationDao(dynamoDBMapper,dynamoDBMapperConfig){
            @SneakyThrows
            @Override
            protected List<RapidReservation> query(String hashKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getRapidReservation());
            }
            @SneakyThrows
            @Override
            protected List<RapidReservation> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getRapidReservation());
            }
        };

    }
    
    @Test
    public void testFindByInttraCompanyId() {
        String inttraCompanyId = "inttraCompanyId";
        List<RapidReservation> result = rapidReservationDao.findByInttraCompanyId(inttraCompanyId);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("inttraCompanyId", result.get(0).getInttraCompanyId());
    }
    
    @Test
    public void testFindByInttraCompanyId_Name() {
        String inttraCompanyId = "inttraCompanyId";
        String name = "name";
        assertDoesNotThrow(() -> {
           rapidReservationDao.findByInttraCompanyId_Name(inttraCompanyId, name).orElse(null);
        });
       
    }
    
    @Test
    public void testUpdateRapidReservation() {
        RapidReservation rapidReservation = getRapidReservation();
        assertDoesNotThrow(() -> {
            rapidReservationDao.updateRapidReservation(rapidReservation);
        });
    }

    private RapidReservation getRapidReservation() {
        RapidReservation rapidReservation = new RapidReservation();
        rapidReservation.setInttraCompanyId("inttraCompanyId");
        rapidReservation.setName("name");
        
        return rapidReservation;
    }
}
