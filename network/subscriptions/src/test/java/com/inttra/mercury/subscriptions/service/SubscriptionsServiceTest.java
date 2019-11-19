package com.inttra.mercury.subscriptions.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class SubscriptionsServiceTest {

    private ParameterStoreLookup parameterStoreLookup;
    private SubscriptionConfig subscriptionConfig;
    private SubscriptionsDao subscriptionsDao;
    private Subscription activeSubscription;
    private Subscription inactiveSubscription;
    private SubscriptionsService subscriptionsService;

    @Before
    public void setUp() throws Exception {
        subscriptionsDao = Mockito.mock(SubscriptionsDao.class);
        subscriptionConfig = new SubscriptionConfig();
        subscriptionConfig.setPasswordKey("password");
        subscriptionConfig.setSaltKey("salt");
        parameterStoreLookup = Mockito.mock(ParameterStoreLookup.class);
        when(parameterStoreLookup.lookup(anyString())).thenReturn("secureValue");

        activeSubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .build();

        inactiveSubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("testinactive@inttra.com").build()))
                .build();

        subscriptionsService = new SubscriptionsService(subscriptionsDao, subscriptionConfig, parameterStoreLookup);

    }


    @Test
    public void createOrUpdate() {
        User user = genTestUser(888999);
        when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(activeSubscription);
        Subscription resultSubscription = subscriptionsService.inSecureCreateOrUpdate(user, activeSubscription);
        Assert.assertNotNull(resultSubscription);
        Assert.assertEquals(resultSubscription, activeSubscription);
    }

    @Test
    public void findSubscription() {
        when(subscriptionsDao.findByModuleAndCompanyId(Mockito.eq(ModuleType.Booking), Mockito.eq(888999), Mockito.eq(true)))
            .thenReturn(Arrays.asList(activeSubscription));

        when(subscriptionsDao.findByModuleAndCompanyId(Mockito.eq(ModuleType.Booking), Mockito.eq(888999), Mockito.eq(false)))
            .thenReturn(Arrays.asList(inactiveSubscription));

        // Find Active Subscription.
        List<Subscription> activeSubscriptionList = subscriptionsService.findSubscription(888999, ModuleType.Booking, true);
        Assert.assertNotNull(activeSubscriptionList);
        Assert.assertEquals(1, activeSubscriptionList.size());
        Assert.assertEquals(activeSubscription, activeSubscriptionList.get(0));

        // Find Inactive Subscription.
        List<Subscription> inactiveSubscriptionList = subscriptionsService.findSubscription(888999, ModuleType.Booking, false);
        Assert.assertNotNull(inactiveSubscriptionList);
        Assert.assertEquals(1, inactiveSubscriptionList.size());
        Assert.assertEquals(inactiveSubscription, inactiveSubscriptionList.get(0));
    }

    @Test
    public void findAllSubscriptions() {
        when(subscriptionsDao.findAll(Mockito.eq(ModuleType.Booking))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        List<Subscription> resultSubscriptionList = subscriptionsService.findAllSubscriptions(ModuleType.Booking);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(2, resultSubscriptionList.size());
    }

    @Test
    public void findByHashKey() {
        String hashKey = activeSubscription.getHashKey();
        DynamoHashKeyImpl dynamoHashKey = new DynamoHashKeyImpl<String>(hashKey);
        when(subscriptionsDao.findOne(Mockito.eq(dynamoHashKey))).thenReturn(Optional.of(activeSubscription));
        Subscription subscription = subscriptionsService.findByHashKey(hashKey).orElse(null);
        Assert.assertNotNull(subscription);
        Assert.assertEquals(activeSubscription, subscription);
    }

    private final User genTestUser(int companyId) {
        User user = new User();
        user.setUserId(78277837);
        user.setCompanyId(companyId);
        user.setFirstName("John");
        user.setSurName("");
        user.setId(String.valueOf(user.getUserId()));
        user.setLoginName("John Smith");
        user.setRoles(Arrays.asList("Booking").stream().collect(Collectors.toSet()));
        user.setChannel("WEB");
        return user;
    }
}
