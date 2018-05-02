package com.inttra.mercury.oceanschedules.process.common.dynamo;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.CreateDynamoDBTableOptions;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceInUseException;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class LockUtilTest {
    private final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();

    @Mocked
    AmazonDynamoDBClientBuilder dynamoDBClientBuilder;

    @Mocked
    AwsClientBuilder.EndpointConfiguration endpointConfiguration;

    @Before
    public void setUp() throws Exception {
        dynamoDB.start();
        dynamoDbConfig.setReadCapacityUnits(1l);
        dynamoDbConfig.setWriteCapacityUnits(1l);
        dynamoDbConfig.setLockTableName("some_table");
        dynamoDbConfig.setHeartbeatFrequency(100L);
        dynamoDbConfig.setHeartbeatEnabled(true);
        dynamoDbConfig.setRegionEndpoint("region");
        dynamoDbConfig.setEnvironment("local_");
    }

    @After
    public void shutdown() {
        dynamoDB.stop();
    }

    @Test
    public void createLockUtilFromConfig() {

        new Expectations() {{
            dynamoDBClientBuilder.build();
            result = dynamoDB.getAmazonDynamoDB();
        }};

        LockUtil lockUtil = new LockUtil(dynamoDbConfig);
        AmazonDynamoDB  lockDb = Deencapsulation.getField(lockUtil, "dynamoDbClient");
        assertSame(dynamoDB.getAmazonDynamoDB(), lockDb);

    }


    @Test
    public void createTableFromConfig() throws InterruptedException {
        new Expectations() {{
            dynamoDBClientBuilder.build();
            result = dynamoDB.getAmazonDynamoDB();
        }};

        LockUtil lockUtil = new LockUtil(dynamoDbConfig);
        lockUtil.createLockTable();

        TableUtils.waitUntilExists(lockUtil.getAmazonDynamoDB(), dynamoDbConfig.getEnvironment() + dynamoDbConfig.getLockTableName(), 10, 1);

        // only reaches here if table is found
        assertTrue(true);

    }

    @Test
    public void createTableFromDefault() throws InterruptedException {
        new Expectations() {{
            dynamoDBClientBuilder.build();
            result = dynamoDB.getAmazonDynamoDB();
        }};
        dynamoDbConfig.setLockTableName(null);

        LockUtil lockUtil = new LockUtil(dynamoDbConfig);
        lockUtil.createLockTable();

        TableUtils.waitUntilExists(lockUtil.getAmazonDynamoDB(), dynamoDbConfig.getEnvironment() + LockUtil.LOCK_TABLE_NAME, 10, 1);

        // only reaches here if table is found
        assertTrue(true);

    }

    @Test
    public void resolveTableNameWithConfig() throws InterruptedException {
        new Expectations() {{
            dynamoDBClientBuilder.build();
            result = dynamoDB.getAmazonDynamoDB();
        }};
        String expectedTableName = dynamoDbConfig.getEnvironment() + dynamoDbConfig.getLockTableName();

        LockUtil lockUtil = new LockUtil(dynamoDbConfig);
        String actualTableName = Deencapsulation.invoke(lockUtil, "resolveTableName");

        assertTrue(expectedTableName.equalsIgnoreCase(actualTableName));
    }

    @Test
    public void resolveTableNameWithoutConfig() throws InterruptedException {
        new Expectations() {{
            dynamoDBClientBuilder.build();
            result = dynamoDB.getAmazonDynamoDB();
        }};
        dynamoDbConfig.setLockTableName(null);
        String expectedTableName = dynamoDbConfig.getEnvironment() + LockUtil.LOCK_TABLE_NAME;

        LockUtil lockUtil = new LockUtil(dynamoDbConfig);
        String actualTableName = Deencapsulation.invoke(lockUtil, "resolveTableName");

        assertTrue(expectedTableName.equalsIgnoreCase(actualTableName));
    }
}