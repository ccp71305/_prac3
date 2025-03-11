package com.inttra.mercury.pi;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.pi.dao.BLDynamoDao;
import com.inttra.mercury.pi.dao.DynamoSupport;
import com.inttra.mercury.pi.lambda.HandlerSupport;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HandlerSupportTest {

    @BeforeEach
    void setUp() {
        System.setProperty("dynamoDbEnvironment", "test");
    }

    @Test
    void testGetenvWithDefault() {
        String result = HandlerSupport.getenv("TEST_KEY", String::toUpperCase, "default_value");
        assertEquals("default_value", result);
    }

    @Test
    public void testNewBLDao() {
        try(MockedStatic<StringUtils> mockedStringUtils = mockStatic(StringUtils.class);
            MockedStatic<HandlerSupport> handlerSupport = mockStatic(HandlerSupport.class)){
            mockedStringUtils.when(() -> StringUtils.isBlank(org.mockito.ArgumentMatchers.anyString())).thenReturn(true);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
            DynamoDBMapper mockMapper = mock(DynamoDBMapper.class);
            DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

            // You will need to mock the methods that create the DynamoDB client and mapper
            MockedStatic<DynamoSupport> dynamoSupportMockedStatic = mockStatic(DynamoSupport.class);
            when(DynamoSupport.newClient()).thenReturn(mockClient);
            when(DynamoSupport.newMapper(mockClient, null)).thenReturn(mockMapper);
            when(DynamoSupport.newDynamoDBMapperConfig(any())).thenReturn(mockMapperConfig);
            BLDynamoDao dao = HandlerSupport.newBLDao();
        }
    }

}