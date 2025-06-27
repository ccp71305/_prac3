package com.inttra.mercury.booking.carrierspotrates.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.mock;

public class SpotRatesToInttraRefDaoTest {

    DynamoDBMapper dynamoDBMapper;
    DynamoDBMapperConfig dynamoDBMapperConfig;
    @InjectMocks
    SpotRatesToInttraRefDao spotRatesToInttraRefDao;
    
    @BeforeEach
    public void setUp() throws Exception {

        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);

        spotRatesToInttraRefDao = new SpotRatesToInttraRefDao(dynamoDBMapper,dynamoDBMapperConfig){
            @SneakyThrows
            @Override
            protected List<SpotRatesToInttraRefDetail>  query(String hashKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getSpotRatesToInttraRefDetail());
            }
            @SneakyThrows
            @Override
            protected List<SpotRatesToInttraRefDetail> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression, DYNAMO_READ_BEHAVIOUR dynamo_read_behaviour) {
                return Collections.singletonList(getSpotRatesToInttraRefDetail());
            }
        };

    }
    
    @Test
    public void testSaveSpotRatesToInttraRef() {
        // Given
        String inttraReferenceNumber = "test-inttra-reference";
        String spotRateId = "test-spot-rate-id";
        String carrierId = "test-carrier-id";
        String priceId = "test-price-id";
        Audit audit = Audit.builder().createdBy("test-user")
                .createdDateUtc(java.time.OffsetDateTime.now())
                .build();
        

       Assertions.assertDoesNotThrow(() -> {
            spotRatesToInttraRefDao.saveSpotRatesToInttraRef(inttraReferenceNumber, audit, spotRateId, carrierId, priceId);
        });

    }
    
    @Test
    public void testFindByHashKey() {
        String spotRateLinkKey = "test-spot-rate-link-key";
        List<SpotRatesToInttraRefDetail> result = spotRatesToInttraRefDao.findByHashKey(spotRateLinkKey);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.get(0).getSpotRateId().equalsIgnoreCase("test-spot-rate-id"));
    }
    
    @Test
    public void testFindByInttraReference() {
        String inttraReferenceNumber = "test-inttra-reference";
        List<SpotRatesToInttraRefDetail> result = spotRatesToInttraRefDao.findByInttraReference(inttraReferenceNumber);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.get(0).getInttraReference().equalsIgnoreCase("test-inttra-reference"));
    }
    
    // Helper method to create a SpotRatesToInttraRefDetail object for testing
    private SpotRatesToInttraRefDetail getSpotRatesToInttraRefDetail() {
        SpotRatesToInttraRefDetail spotRatesToInttraRefDetail = new SpotRatesToInttraRefDetail();
        spotRatesToInttraRefDetail.setSpotRateLinkKey("test-spot-rate-link-key");
        spotRatesToInttraRefDetail.setExpiresOn(new java.util.Date());
        spotRatesToInttraRefDetail.setCarrierId("test-carrier-id");
        spotRatesToInttraRefDetail.setInttraReference("test-inttra-reference");
        spotRatesToInttraRefDetail.setSpotRateId("test-spot-rate-id");
        spotRatesToInttraRefDetail.setPriceId("test-price-id");
        return spotRatesToInttraRefDetail;
    }
}
