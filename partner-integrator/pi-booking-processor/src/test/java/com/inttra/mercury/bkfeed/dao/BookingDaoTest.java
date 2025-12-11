package com.inttra.mercury.bkfeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BookingDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    @Test
    void testConstructor_WithValidParameters_ShouldInitialize() {
        BookingDao dao = new BookingDao(dynamoDBMapper, dynamoDBMapperConfig);
        
        assertNotNull(dao);
    }

    @Test
    void testConstructor_WithNullMapper_ShouldStillInitialize() {
        BookingDao dao = new BookingDao(null, dynamoDBMapperConfig);
        
        assertNotNull(dao);
    }
}
