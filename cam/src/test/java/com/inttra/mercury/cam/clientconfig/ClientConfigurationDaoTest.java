package com.inttra.mercury.cam.clientconfig;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Optional;

/**
 *
 */
public class ClientConfigurationDaoTest {
    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int MISSING_PARTICIPANT_ID = 456;


    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<ClientConfiguration, Integer, ?> tableMapper = mapper.newTableMapper(ClientConfiguration.class);
    private ClientConfigurationDao configurationDao = new ClientConfigurationDao(mapper);

    @Before
    public void before() throws Exception {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }

    @After
    public void after() throws Exception {
        tableMapper.deleteTableIfExists();
    }

    @Test
    public void findClientConfiguration() {
        ClientConfiguration expectedConfig = ClientConfiguration.builder()
                .forecastDefaultStartWeek(8)
                .cutoffDay(3)
                .cutoffWeek(39)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();
        tableMapper.save(expectedConfig);

        Optional<ClientConfiguration> actual = configurationDao.findOne(GLOBAL_PARTICIPANT_ID);

        Assert.assertTrue(actual.isPresent());
        Assert.assertEquals(expectedConfig.getGlobalParticipantId(), actual.get().getGlobalParticipantId() );
        Assert.assertEquals(expectedConfig.getCutoffDay(), actual.get().getCutoffDay() );
        Assert.assertEquals(expectedConfig.getCutoffWeek(), actual.get().getCutoffWeek() );
        Assert.assertEquals(expectedConfig.getForecastDefaultStartWeek(), actual.get().getForecastDefaultStartWeek() );
    }

    @Test
    public void missingClientConfiguration() {
        Optional<ClientConfiguration> actual = configurationDao.findOne(MISSING_PARTICIPANT_ID);
        Assert.assertFalse(actual.isPresent());
    }

    @Test
    public void saveClientConfiguration() {
        ClientConfiguration expectedConfig = ClientConfiguration.builder()
                .forecastDefaultStartWeek(9)
                .cutoffDay(4)
                .cutoffWeek(40)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();

        configurationDao.save(expectedConfig);

        ClientConfiguration actual = tableMapper.load(GLOBAL_PARTICIPANT_ID);

        Assert.assertEquals(expectedConfig.getGlobalParticipantId(), actual.getGlobalParticipantId() );
        Assert.assertEquals(expectedConfig.getCutoffDay(), actual.getCutoffDay() );
        Assert.assertEquals(expectedConfig.getCutoffWeek(), actual.getCutoffWeek() );
        Assert.assertEquals(expectedConfig.getForecastDefaultStartWeek(), actual.getForecastDefaultStartWeek() );

    }
}
