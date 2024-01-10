package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

public class SubscriptionsDaoTest {

    private DynamoDBMapper dynamoDBMapper;
    private DynamoDBMapperConfig dynamoDBMapperConfig;
    private SubscriptionConfig subscriptionConfig;
    private ParameterStoreLookup parameterStoreLookup;
    private AmazonDynamoDB amazonDynamoDB;

    private SubscriptionsDao subscriptionsDao;

    private SubscriptionSearchAttributes companySearchAttributes;
    private Subscriptions companySubscriptions;

    @Before
    public void setup() {
        dynamoDBMapper = mock(DynamoDBMapper.class);
        dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);
        parameterStoreLookup = mock(ParameterStoreLookup.class);
        amazonDynamoDB = mock(AmazonDynamoDB.class);

        subscriptionConfig = new SubscriptionConfig();
        subscriptionConfig.setPasswordKey("dummyPasswordKey");
        subscriptionConfig.setSaltKey("dummySaltKey");

        Mockito.when(parameterStoreLookup.lookup(subscriptionConfig.getPasswordKey())).thenReturn(subscriptionConfig.getPasswordKey());
        Mockito.when(parameterStoreLookup.lookup(subscriptionConfig.getSaltKey())).thenReturn(subscriptionConfig.getSaltKey());

        subscriptionsDao = new SubscriptionsDao(dynamoDBMapper, dynamoDBMapperConfig, subscriptionConfig,
                parameterStoreLookup, amazonDynamoDB);

        companySearchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(true)
                .offset(0)
                .limit(3)
                .build();

        Subscription companySubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(1000).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test1000@inttra.com").build()))
                .build();

        Subscription activeSubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .build();

        Subscription inactiveSubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("testinactive@inttra.com").build()))
                .build();

        companySubscriptions = Subscriptions.builder()
                .total(5)
                .offSet(0)
                .batchSize(3)
                .results(Arrays.asList(companySubscription, activeSubscription, inactiveSubscription))
                .build();
    }

    @Test
    public void searchCompanyIdSubscriptions() {
        //Mockito.when(subscriptionsDao.queryWithSelectStatement("Select * from subscriptions.company_id_module_index where inttraCompanyId in [ 1000 ]" , null)).thenReturn(companySubscriptions.getResults());

        Subscriptions subscriptions = subscriptionsDao.searchSubscriptions(companySearchAttributes);

        Assert.assertNotNull(subscriptions);
        Assert.assertEquals(companySubscriptions.getResults().size(), subscriptions.getResults().size());
        Assert.assertEquals(companySubscriptions.getTotal().intValue(), subscriptions.getTotal().intValue());
        Assert.assertEquals(companySubscriptions.getOffSet().intValue(), subscriptions.getOffSet().intValue());
        Assert.assertEquals(companySubscriptions.getBatchSize().intValue(), subscriptions.getBatchSize().intValue());

    }
}
