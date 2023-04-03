package com.inttra.mercury.subscriptions.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.Condition;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Operator;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.model.ValueType;
import com.inttra.mercury.subscriptions.model.SubscriptionCustomizationConfiguration;
import com.inttra.mercury.subscriptions.persistence.SubscriptionCustomizationConfigurationRepository;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class SubscriptionsServiceTest {

    private SubscriptionsDao subscriptionsDao;
    private Subscription activeSubscription;
    private Subscription activeEdiIdSubscription;
    private Subscription activeFtpIdSubscription;
    private Subscription inactiveSubscription;
    private Subscription inactiveEdiIdSubscription;
    private Subscription inactiveFtpIdSubscription;
    private SubscriptionsService subscriptionsService;

    private SubscriptionCustomizationConfigurationRepository subscriptionCustomizationConfigurationRepository;
    private SubscriptionCustomizationConfigurationService subscriptionCustomizationConfigurationService;

    @Before
    public void setUp() throws Exception {
        subscriptionsDao = Mockito.mock(SubscriptionsDao.class);
        subscriptionCustomizationConfigurationRepository = Mockito.mock(
                SubscriptionCustomizationConfigurationRepository.class);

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

        activeEdiIdSubscription = Subscription.builder()
                .hashKey(UUID.randomUUID().toString())
                .ediId("TESTEDI").moduleType(ModuleType.Booking).activeFlag(true)
                .conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ).valueType(ValueType.CONTEXT_CODE).values(Collections.singletonList(ContextCode.requestBooking.toString())).build()))
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("test@inttra.com").build()))
                .build();

        activeFtpIdSubscription = Subscription.builder()
                .hashKey(UUID.randomUUID().toString())
                .ftpId("TESTFTP").moduleType(ModuleType.InternalSystems).activeFlag(true)
                .conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ).valueType(ValueType.CONTEXT_CODE).values(Collections.singletonList(ContextCode.requestBooking.toString())).build()))
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("test@inttra.com").build()))
                .build();

        inactiveEdiIdSubscription = Subscription.builder()
                .hashKey(UUID.randomUUID().toString())
                .ediId("TESTEDI").moduleType(ModuleType.Booking).activeFlag(false)
                .conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ).valueType(ValueType.CONTEXT_CODE).values(Collections.singletonList(ContextCode.requestBooking.toString())).build()))
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("tesinactivet@inttra.com").build()))
                .build();

        inactiveFtpIdSubscription=Subscription.builder()
                .hashKey(UUID.randomUUID().toString())
                .ftpId("TESTFTP").moduleType(ModuleType.InternalSystems).activeFlag(false)
                .conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CONTEXT_CODE).operator(Operator.EQ).valueType(ValueType.CONTEXT_CODE).values(Collections.singletonList(ContextCode.requestBooking.toString())).build()))
                .actions(Collections.singletonList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("tesinactivet@inttra.com").build()))
                .build();

        subscriptionsService = new SubscriptionsService(subscriptionsDao);
        subscriptionCustomizationConfigurationService = new SubscriptionCustomizationConfigurationService(
                subscriptionCustomizationConfigurationRepository);

    }


    @Test
    public void createOrUpdate() {
        User user = genTestUser(888999);
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(activeSubscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, activeSubscription);
        Assert.assertNotNull(resultSubscription);
        Assert.assertEquals(resultSubscription, activeSubscription);
    }

    @Test
    public void testCreateSubscriptionByEdiId() {
        User user = genTestUser(888999);
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(activeEdiIdSubscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, activeEdiIdSubscription);
        Assert.assertNotNull(resultSubscription);
        Assert.assertEquals(resultSubscription, activeEdiIdSubscription);
    }

    @Test
    public void findSubscription() {
        Mockito.when(subscriptionsDao.findByModuleAndCompanyId(Mockito.eq(ModuleType.Booking), Mockito.eq(888999), Mockito.eq(true)))
                .thenReturn(Arrays.asList(activeSubscription));

        Mockito.when(subscriptionsDao.findByModuleAndCompanyId(Mockito.eq(ModuleType.Booking), Mockito.eq(888999), Mockito.eq(false)))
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
        Mockito.when(subscriptionsDao.findAll(Mockito.eq(ModuleType.Booking))).thenReturn(Arrays.asList(activeSubscription, inactiveSubscription));
        List<Subscription> resultSubscriptionList = subscriptionsService.findAllSubscriptions(ModuleType.Booking);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(2, resultSubscriptionList.size());
    }

    @Test
    public void findByHashKey() {
        String hashKey = activeSubscription.getHashKey();
        DynamoHashKeyImpl dynamoHashKey = new DynamoHashKeyImpl<String>(hashKey);
        Mockito.when(subscriptionsDao.findOne(Mockito.eq(dynamoHashKey))).thenReturn(Optional.of(activeSubscription));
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

    @Test
    public void findSubscriptionByEdiId() {

        Mockito.when(subscriptionsDao.findByEdiId(Mockito.eq(ModuleType.Booking), Mockito.eq("TESTEDI"), Mockito.eq(true)))
                .thenReturn(Arrays.asList(activeEdiIdSubscription));

        Mockito.when(subscriptionsDao.findByEdiId(Mockito.eq(ModuleType.Booking), Mockito.eq("TESTEDI"), Mockito.eq(false)))
                .thenReturn(Arrays.asList(inactiveEdiIdSubscription));

        // Find Active Subscription.
        List<Subscription> activeSubscriptionList = subscriptionsService.findSubscription("TESTEDI", ModuleType.Booking, true);
        Assert.assertNotNull(activeSubscriptionList);
        Assert.assertEquals(1, activeSubscriptionList.size());
        Assert.assertEquals(activeEdiIdSubscription, activeSubscriptionList.get(0));

        // Find Inactive Subscription.
        List<Subscription> inactiveSubscriptionList = subscriptionsService.findSubscription("TESTEDI", ModuleType.Booking, false);
        Assert.assertNotNull(inactiveSubscriptionList);
        Assert.assertEquals(1, inactiveSubscriptionList.size());
        Assert.assertEquals(inactiveEdiIdSubscription, inactiveSubscriptionList.get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateEmailAddressEx() {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com, test2@e2open.com").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateEmailAddressEx1() {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("test@inttra.com, test2@e2open.com").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateEmailAddressEx2() {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }


    @Test
    public void findSubscriptionByFtpId() {

        Mockito.when(subscriptionsDao.findByFtpId(Mockito.eq(ModuleType.InternalSystems), Mockito.eq("TESTFTP"), Mockito.eq(false)))
                .thenReturn(Arrays.asList(activeFtpIdSubscription));

        Mockito.when(subscriptionsDao.findByFtpId(Mockito.eq(ModuleType.InternalSystems), Mockito.eq("TESTFTP"), Mockito.eq(true)))
                .thenReturn(Arrays.asList(inactiveFtpIdSubscription));

        // Find Active Subscription.
        List<Subscription> activeSubscriptionList = subscriptionsService.findSubscriptionbyFtpId("TESTFTP", ModuleType.InternalSystems, false);
        Assert.assertNotNull(activeSubscriptionList);
        Assert.assertEquals(1, activeSubscriptionList.size());
        Assert.assertEquals(activeFtpIdSubscription, activeSubscriptionList.get(0));

        // Find Inactive Subscription.
        List<Subscription> inactiveSubscriptionList = subscriptionsService.findSubscriptionbyFtpId("TESTFTP", ModuleType.InternalSystems, true);
        Assert.assertNotNull(inactiveSubscriptionList);
        Assert.assertEquals(1, inactiveSubscriptionList.size());
        Assert.assertEquals(inactiveFtpIdSubscription, inactiveSubscriptionList.get(0));
    }

    @Test
    public void testGetAllCustomization() {

        List<SubscriptionCustomizationConfiguration> subscriptionCustomizationConfigurationList = new ArrayList<>();
        subscriptionCustomizationConfigurationList.add(new SubscriptionCustomizationConfiguration(1, "Test Customization 1", "Test Module", "Test Context",
                                                                                                  "Customization Display Name", "Customization", false));

        subscriptionCustomizationConfigurationList.add(new SubscriptionCustomizationConfiguration(2, "Test Customization 2", "Test Module", "Test Context",
                                                                                                  "Customization Display Name", "Customization", false));

        subscriptionCustomizationConfigurationList.add(new SubscriptionCustomizationConfiguration(3, "Test Customization 3", "Test Module", "Test Context",
                                                                                                  "Customization Display Name", "Customization", false));

        Mockito.when(subscriptionCustomizationConfigurationService.findCustomizationsByTypeModuleContext(
                "Test Subscription", "Test Module", "Test Context")).thenReturn(
                subscriptionCustomizationConfigurationList);


        List<SubscriptionCustomizationConfiguration> result = subscriptionCustomizationConfigurationService.findCustomizationsByTypeModuleContext(
                "Test Subscription", "Test Module", "Test Context");

        Assert.assertEquals(subscriptionCustomizationConfigurationList.size(), result.size());
        Assert.assertEquals(subscriptionCustomizationConfigurationList.get(0).getName(), result.get(0).getName());
        Assert.assertEquals(subscriptionCustomizationConfigurationList.get(0).getModule(), result.get(0).getModule());
        Assert.assertEquals(subscriptionCustomizationConfigurationList.get(0).getContext(), result.get(0).getContext());
    }
}
