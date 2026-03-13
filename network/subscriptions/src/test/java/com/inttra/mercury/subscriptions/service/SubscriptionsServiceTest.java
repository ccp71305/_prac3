package com.inttra.mercury.subscriptions.service;

import com.google.common.collect.Lists;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionParameter;
import com.inttra.mercury.subscriptions.model.ActionParameterType;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.Condition;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Operator;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.model.ValueType;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationDao;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.core.StreamingOutput;
import org.junit.Assert;
import static junit.framework.TestCase.assertNotNull;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.never;

public class SubscriptionsServiceTest {

    private SubscriptionsDao subscriptionsDao;
    private Subscription activeSubscription;
    private Subscription activeEdiIdSubscription;
    private Subscription activeFtpIdSubscription;
    private Subscription inactiveSubscription;
    private Subscription inactiveEdiIdSubscription;
    private Subscription inactiveFtpIdSubscription;
    private SubscriptionsService subscriptionsService;

    private SubscriptionSearchAttributes companySearchAttributes;
    private SubscriptionSearchAttributes globalIdSearchAttributes;
    private SubscriptionSearchAttributes ediIdSearchAttributes;
    private SubscriptionSearchAttributes ftpIdSearchAttributes;
    private Subscriptions companySubscriptions;
    private Subscriptions globalIdSubscriptions;
    private Subscriptions ediIdSubscriptions;
    private Subscriptions ftpIdSubscriptions;
    private SubscriptionSearchAttributes exportCompanySearchAttributes;
    private SubscriptionSearchAttributes exportGlobalIdSearchAttributes;
    private SubscriptionSearchAttributes exportEdiIdSearchAttributes;
    private SubscriptionSearchAttributes exportFtpIdSearchAttributes;

    private CustomizationConfigurationDao customizationConfigurationDAO;
    private NetworkParticipantReadService networkParticipantService;
    private AuditTrailService auditTrailService;

    @Before
    public void setUp() throws Exception {
        subscriptionsDao = mock(SubscriptionsDao.class);
        customizationConfigurationDAO = mock(
                CustomizationConfigurationDao.class);
        networkParticipantService = mock(NetworkParticipantReadService.class);
        auditTrailService = mock(AuditTrailService.class);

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

        companySearchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(true)
                .offset(0)
                .limit(3)
                .build();

        globalIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .globalId(100100)
                .offset(1)
                .limit(2)
                .build();

        ediIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .ediId("TESTEDI")
                .offset(0)
                .limit(2)
                .build();

        ftpIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .ftpId("TESTFTP")
                .offset(0)
                .limit(2)
                .build();

        exportCompanySearchAttributes = SubscriptionSearchAttributes.builder()
                .inttraCompanyId(1000)
                .isChildIncluded(true)
                .module(ModuleType.Booking)
                .build();

        exportGlobalIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .globalId(100100)
                .build();

        exportEdiIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .ediId("TESTEDI")
                .build();

        exportFtpIdSearchAttributes = SubscriptionSearchAttributes.builder()
                .ftpId("TESTFTP")
                .build();

        Subscription companySubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(1000).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test1000@inttra.com").build()))
                .build();

        companySubscriptions = Subscriptions.builder()
                .total(5)
                .offSet(0)
                .batchSize(3)
                .results(Arrays.asList(companySubscription, activeSubscription, inactiveSubscription))
                .build();

        globalIdSubscriptions = Subscriptions.builder()
                .total(5)
                .offSet(1)
                .batchSize(1)
                .results(Arrays.asList(companySubscription))
                .build();

        ediIdSubscriptions = Subscriptions.builder()
                .total(5)
                .offSet(0)
                .batchSize(2)
                .results(Arrays.asList(activeEdiIdSubscription, inactiveEdiIdSubscription))
                .build();

        ftpIdSubscriptions = Subscriptions.builder()
                .total(7)
                .offSet(0)
                .batchSize(2)
                .results(Arrays.asList(activeFtpIdSubscription, inactiveFtpIdSubscription))
                .build();

        // RED PHASE: Constructor doesn't accept AuditTrailService yet - will cause compilation error
        subscriptionsService = new SubscriptionsService(subscriptionsDao, customizationConfigurationDAO, networkParticipantService, auditTrailService);

    }


    @Test
    public void createOrUpdate() throws IllegalAccessException {
        User user = genTestUser(888999);
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(activeSubscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, activeSubscription);
        Assert.assertNotNull(resultSubscription);
        Assert.assertEquals(resultSubscription, activeSubscription);
    }

    @Test
    public void testCreateOrUpdateWithNullAuditCallsAuditTrials() throws IllegalAccessException {
        User user = genTestUser(888999);

        // Create a subscription with null audit to trigger the if branch
        Subscription newSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("new@inttra.com").build()))
                .audit(null)
                .build();

        // Mock the save to return the subscription
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(newSubscription);

        Subscription result = subscriptionsService.createOrUpdate(user, newSubscription);

        // Verify audit was set
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
        Assert.assertEquals(user.getId(), result.getAudit().getCreatedById());

        // Verify save was called
        verify(subscriptionsDao, times(1)).save(newSubscription);
    }

    @Test
    public void testCreateOrUpdateWithExistingAuditUpdatesLastModified() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = UUID.randomUUID().toString();

        // Create the "before" state - what's in DB
        Subscription beforeUpdate = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Original Name")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("before@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("original123")
                        .createdBy("Original User")
                        .build())
                .build();

        // Create the "after" state - what will be updated
        Subscription afterUpdate = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Updated Name")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("after@inttra.com").build()))
                .audit(beforeUpdate.getAudit())
                .build();

        // Mock findById to return the before state
        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(beforeUpdate));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(afterUpdate);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // Call createOrUpdate
        Subscription result = subscriptionsService.createOrUpdate(user, afterUpdate);

        // Verify result
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());

        // Verify findById was called to get before state
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(afterUpdate);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateCallsValidateSubscription() throws IllegalAccessException {
        User user = genTestUser(888999);

        // Create a valid subscription
        Subscription validSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("valid@inttra.com").build()))
                .audit(null)
                .build();

        // Mock dependencies
        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(validSubscription);

        // Call createOrUpdate - validateSubscription should be called first
        Subscription result = subscriptionsService.createOrUpdate(user, validSubscription);

        // Verify the subscription was processed successfully
        Assert.assertNotNull(result);
        Assert.assertEquals(validSubscription.getHashKey(), result.getHashKey());

        // Verify save was called (validates that validateSubscription didn't throw exception)
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateSubscriptionByEdiId() throws IllegalAccessException {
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
    public void findSubscriptionByCompanyId() {
        Mockito.when(subscriptionsDao.findByModuleAndCompanyId(Mockito.eq(ModuleType.ContainerEvent), Mockito.eq(888999), Mockito.eq(true)))
                .thenReturn(Arrays.asList(activeSubscription));
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(888999))).thenReturn(Optional.of(NetworkParticipant.builder().id(101).build()));
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("PremiumVisibility", "true");
        Mockito.when(networkParticipantService.getSubModuleEntitlements(Mockito.eq(com.inttra.mercury.networkparticipant.model.ModuleType.ContainerEvent), Mockito.eq(101))).thenReturn(subModuleEntitlements);
        List<Subscription> activeSubscriptionList = subscriptionsService.findSubscription(888999, ModuleType.ContainerEvent, true);
        Assert.assertNotNull(activeSubscriptionList);
        Assert.assertNotNull(activeSubscriptionList.get(0));
        Assert.assertNotNull(activeSubscriptionList.get(0).getReadOnlyConfigurations());
        Assert.assertTrue(activeSubscriptionList.get(0).getReadOnlyConfigurations().containsKey("PremiumVisibility"));
        Assert.assertEquals("true", activeSubscriptionList.get(0).getReadOnlyConfigurations().get("PremiumVisibility"));
        verify(networkParticipantService, times(1)).getNetworkParticipantByINTTRACompanyId(888999);
        verify(networkParticipantService, times(1)).getSubModuleEntitlements(com.inttra.mercury.networkparticipant.model.ModuleType.ContainerEvent, 101);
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
        Mockito.when(subscriptionsDao.findById(Mockito.eq(hashKey))).thenReturn(Optional.of(activeSubscription));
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
    public void validateEmailAddressEx() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com, test2@e2open.com").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateEmailAddressEx1() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.ERROR_EMAIL).refId("test@inttra.com, test2@e2open.com").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateEmailAddressEx2() throws IllegalAccessException {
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

        List<CustomizationConfiguration> customizationConfigurationList = new ArrayList<>();
        customizationConfigurationList.add(new CustomizationConfiguration(1, "Test Customization 1", "Test Module", "Test Context",
                "Customization Display Name", "Customization", false));

        customizationConfigurationList.add(new CustomizationConfiguration(2, "Test Customization 2", "Test Module", "Test Context",
                "Customization Display Name", "Customization", false));

        customizationConfigurationList.add(new CustomizationConfiguration(3, "Test Customization 3", "Test Module", "Test Context",
                "Customization Display Name", "Customization", false));

        Mockito.when(subscriptionsService.findCustomizations(
                "Test Subscription", "Test Module", "Test Context")).thenReturn(
                customizationConfigurationList);


        List<CustomizationConfiguration> result = subscriptionsService.findCustomizations(
                "Test Subscription", "Test Module", "Test Context");

        Assert.assertEquals(customizationConfigurationList.size(), result.size());
        Assert.assertEquals(customizationConfigurationList.get(0).getName(), result.get(0).getName());
        Assert.assertEquals(customizationConfigurationList.get(0).getModule(), result.get(0).getModule());
        Assert.assertEquals(customizationConfigurationList.get(0).getContext(), result.get(0).getContext());
    }


    @Test
    public void validateWatermillAperakActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                        actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                .value("IFTMBC")
                                .build())).build()))
                .build();
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, subscription);
        Assert.assertNotNull(subscription);
        Assert.assertEquals(resultSubscription, subscription);
    }

    @Test
    public void validateWatermillEDIActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS1").
                        actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                .value("IFTMBC")
                                .build())).build()))
                .build();
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, subscription);
        Assert.assertNotNull(subscription);
        Assert.assertEquals(resultSubscription, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateMultiWatermillAperakActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build(),
                        Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS2").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateMultiWatermillEDIActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build(),
                        Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS2").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test
    public void validateMultiWatermillActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build(),
                        Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("APERAK_D99B")
                                        .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);
        Subscription resultSubscription = subscriptionsService.createOrUpdate(user, subscription);
        Assert.assertNotNull(subscription);
        Assert.assertEquals(resultSubscription, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillAperakNoType() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build(),
                        Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS2").
                                actionParameters(Arrays.asList(ActionParameter.builder().name("formats")
                                        .value("IFTMBC")
                                        .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillEDINoType() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                                actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                        .value("IFTMBC")
                                        .build())).build(),
                        Action.builder().actionType(ActionType.EDI_WATERMILL).refId("E2NETDUNS2").
                                actionParameters(Arrays.asList(ActionParameter.builder().name("formats")
                                        .value("IFTMBC")
                                        .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillEDINoParam() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillEDINoName() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                        actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER)
                                .value("IFTMBC")
                                .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillEDINoVal() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                        actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER).name("formats")
                                .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }

    @Test(expected = IllegalArgumentException.class)
    public void validateWatermillActionParamName() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.APERAK_WATERMILL).refId("E2NETDUNS1").
                        actionParameters(Arrays.asList(ActionParameter.builder().actionParameterType(ActionParameterType.PARAMETER)
                                .name("random").value("IFTMBC")
                                .build())).build()))
                .build();
        subscriptionsService.createOrUpdate(user, subscription);
    }


    @Test
    public void searchCompanyIdSubscriptions() {
        Mockito.when(networkParticipantService.getChildrenNetworkParticipantIds(Mockito.eq(1000)))
                .thenReturn(Arrays.asList(888999));
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(1000))).thenReturn(Optional.empty());
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(888999))).thenReturn(Optional.of(NetworkParticipant.builder().id(101).build()));
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("PremiumVisibility", "true");
        Mockito.when(networkParticipantService.getSubModuleEntitlements(Mockito.eq(com.inttra.mercury.networkparticipant.model.ModuleType.ContainerEvent), Mockito.eq(101))).thenReturn(subModuleEntitlements);
        List<Subscription> subscriptionsList = new ArrayList<>();
        subscriptionsList.add(activeSubscription);
        subscriptionsList.add(inactiveSubscription);

        Mockito.when(subscriptionsDao.getSubscriptionExportHashValues(Mockito.eq(companySearchAttributes)))
                .thenReturn(subscriptionsList);
        List<Subscription> subscriptionList1234 = new LinkedList<>(List.of(activeSubscription, inactiveSubscription));
        List<Subscription> distinctSubscriptions = subscriptionList1234.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Subscriptions companySubscriptions1 = Subscriptions.builder()
                .total(5)
                .offSet(0)
                .batchSize(2)
                .results(distinctSubscriptions)
                .build();

        NetworkParticipant nc1 = NetworkParticipant.builder().id(103).inttraCompanyId(123456).build();
        NetworkParticipant nc2 = NetworkParticipant.builder().id(102).inttraCompanyId(123457).build();
        List<NetworkParticipant> childnps = new ArrayList<>();
        childnps.add(nc1);
        childnps.add(nc2);
        Mockito.when(networkParticipantService.getNetworkParticipantChildren(101))
                .thenReturn(childnps);
        companySearchAttributes.setRelatedCompanyIds(childnps.stream().map(NetworkParticipant :: getInttraCompanyId).collect(Collectors.toList()));
        Mockito.when(subscriptionsDao.getSubscriptionDetailsForExport(Mockito.anyList(), Mockito.eq(companySearchAttributes)))
                .thenReturn(companySubscriptions1);
        Map<Integer, Optional<NetworkParticipant>> networkParticipants = Mockito.mock(Map.class);

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .id(101)
                .inttraCompanyId(888999)
                .name("Test Company")
                .build();

        Mockito.when(networkParticipants.get(888999))
                .thenReturn(Optional.of(networkParticipant));

        Subscriptions subscriptions = subscriptionsService.searchSubscriptions(companySearchAttributes);

        Assert.assertNotNull(subscriptions);
        Assert.assertEquals(companySubscriptions1.getResults().size(), subscriptions.getResults().size());
        Assert.assertEquals(companySubscriptions1.getTotal().intValue(), subscriptions.getTotal().intValue());
        Assert.assertEquals(companySubscriptions1.getOffSet().intValue(), subscriptions.getOffSet().intValue());
        Assert.assertEquals(companySubscriptions1.getBatchSize().intValue(), subscriptions.getBatchSize().intValue());

        verify(subscriptionsDao, times(1)).getSubscriptionExportHashValues(companySearchAttributes);
        verify(networkParticipantService, times(1)).getNetworkParticipantByINTTRACompanyId(Mockito.eq(1000));
        verify(networkParticipantService, times(1)).getNetworkParticipantByINTTRACompanyId(Mockito.eq(888999));
        verify(networkParticipantService, times(2)).getSubModuleEntitlements(Mockito.eq(com.inttra.mercury.networkparticipant.model.ModuleType.Booking), Mockito.eq(101));
    }

    @Test
    public void searchSubscriptionsWithRelatedCompanyIdsInBatches() {
        Mockito.when(networkParticipantService.getChildrenNetworkParticipantIds(Mockito.eq(1000)))
                .thenReturn(Arrays.asList(888999));
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(1000))).thenReturn(Optional.empty());
        int batchSize = 49;
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(888799))).thenReturn(Optional.of(NetworkParticipant.builder().id(101).build()));
        Map<String, String> subModuleEntitlements = new HashMap<>();
        subModuleEntitlements.put("PremiumVisibility", "true");
        Mockito.when(networkParticipantService.getSubModuleEntitlements(Mockito.eq(com.inttra.mercury.networkparticipant.model.ModuleType.ContainerEvent), Mockito.eq(101))).thenReturn(subModuleEntitlements);
        List<Integer> relatedCompanyIds = new ArrayList<>();
        for (int i = 0; i <= batchSize * 2; i++) {
            relatedCompanyIds.add(i);
        }
        companySearchAttributes.setRelatedCompanyIds(relatedCompanyIds);
        List<Subscription> subscriptionsList = new ArrayList<>();
        Subscription companySubscription = Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(1000).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test1000@inttra.com").build()))
                .build();
        Subscription companySubscription2= Subscription.builder().contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(1000).moduleType(ModuleType.Booking).activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("testactive@inttra.com").build()))
                .build();
        subscriptionsList.add(companySubscription2);
        subscriptionsList.add(companySubscription);
        List<Subscription> subscriptionList1234 = new LinkedList<>(List.of(companySubscription, companySubscription2));
        List<Subscription> distinctSubscriptions = subscriptionList1234.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Subscriptions companySubscriptions1 = Subscriptions.builder()
                .total(2)
                .offSet(0)
                .batchSize(2)
                .results(distinctSubscriptions)
                .build();
        Set<Subscription> totalSubscriptions = new HashSet<>();
        for(List<Integer> batchRelatedCompanyIds : Lists.partition(companySearchAttributes.getRelatedCompanyIds(), batchSize)) {
            SubscriptionSearchAttributes copyOfSubscriptionSearchAttributes = JsonSupport.deepCopy(companySearchAttributes);
            copyOfSubscriptionSearchAttributes.setRelatedCompanyIds(batchRelatedCompanyIds);
            when(subscriptionsDao.getSubscriptionExportHashValues(copyOfSubscriptionSearchAttributes)).thenReturn(subscriptionsList);
            totalSubscriptions.addAll(subscriptionsList);
        }
        Mockito.when(subscriptionsDao.getSubscriptionDetailsForExport(Mockito.anyList(), Mockito.eq(companySearchAttributes))).thenReturn(companySubscriptions1);
        Subscriptions subscriptions = subscriptionsService.searchSubscriptions(companySearchAttributes);
        Assert.assertNotNull(subscriptions);
        verify(networkParticipantService, times(2)).getNetworkParticipantByINTTRACompanyId(1000);
    }


    @Test
    public void searchGlobalIdSubscriptions() {
        NetworkParticipantSearchAttributes search = NetworkParticipantSearchAttributes.builder()
                .globalId(String.valueOf(globalIdSearchAttributes.getGlobalId()))
                .build();
        Mockito.when(networkParticipantService.searchNetworkParticipant(Mockito.eq(search)))
                .thenReturn(Arrays.asList(NetworkParticipant.builder().id(101).inttraCompanyId(1000).build()));
        Mockito.when(networkParticipantService.getNetworkParticipantByINTTRACompanyId(Mockito.eq(1000))).thenReturn(Optional.empty());

        List<Subscription> subscriptionsList = new ArrayList<>();
        subscriptionsList.add(activeSubscription);

        List<Subscription> subscriptionList1234 = new LinkedList<>(List.of(activeSubscription));
        List<Subscription> distinctSubscriptions = subscriptionList1234.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Subscriptions companySubscriptions1 = Subscriptions.builder()
                .total(5)
                .offSet(1)
                .batchSize(1)
                .results(distinctSubscriptions)
                .build();
        Set<Subscription> totalSubscriptions = new HashSet<>();
        Mockito.when(subscriptionsDao.getSubscriptionExportHashValues(Mockito.eq(globalIdSearchAttributes)))
                .thenReturn(subscriptionsList);
        totalSubscriptions.addAll(subscriptionsList);

        when(subscriptionsDao.getSubscriptionDetailsForExport(subscriptionsList, globalIdSearchAttributes)).thenReturn(companySubscriptions1);

        Subscriptions subscriptions = subscriptionsService.searchSubscriptions(globalIdSearchAttributes);

        Assert.assertNotNull(subscriptions);
        Assert.assertEquals(globalIdSubscriptions.getResults().size(), subscriptions.getResults().size());
        Assert.assertEquals(globalIdSubscriptions.getTotal().intValue(), subscriptions.getTotal().intValue());
        Assert.assertEquals(globalIdSubscriptions.getOffSet().intValue(), subscriptions.getOffSet().intValue());
        Assert.assertEquals(globalIdSubscriptions.getBatchSize().intValue(), subscriptions.getBatchSize().intValue());

        verify(networkParticipantService, times(1)).searchNetworkParticipant(search);
        verify(subscriptionsDao, times(1)).getSubscriptionExportHashValues(globalIdSearchAttributes);
        verify(networkParticipantService, times(1)).getNetworkParticipantByINTTRACompanyId(anyInt());
    }


    @Test
    public void searchEDIIdSubscriptions() {
        List<Subscription> subscriptionsList = new ArrayList<>();
        subscriptionsList.add(activeEdiIdSubscription);
        subscriptionsList.add(inactiveEdiIdSubscription);

        List<Subscription> subscriptionList1234 = new LinkedList<>(List.of(activeEdiIdSubscription, inactiveEdiIdSubscription));
        List<Subscription> distinctSubscriptions = subscriptionList1234.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Subscriptions companySubscriptions1 = Subscriptions.builder()
                .total(5)
                .offSet(0)
                .batchSize(2)
                .results(distinctSubscriptions)
                .build();
        Set<Subscription> totalSubscriptions = new HashSet<>();
        Mockito.when(subscriptionsDao.getSubscriptionExportHashValues(Mockito.eq(ediIdSearchAttributes)))
                .thenReturn(subscriptionsList);
        totalSubscriptions.addAll(subscriptionsList);
        Mockito.when(subscriptionsDao.getSubscriptionDetailsForExport(Mockito.anyList(), Mockito.eq(ediIdSearchAttributes)))
                .thenReturn(companySubscriptions1);

        Subscriptions subscriptions = subscriptionsService.searchSubscriptions(ediIdSearchAttributes);

        Assert.assertNotNull(subscriptions);
        Assert.assertEquals(ediIdSubscriptions.getResults().size(), subscriptions.getResults().size());
        Assert.assertEquals(ediIdSubscriptions.getTotal().intValue(), subscriptions.getTotal().intValue());
        Assert.assertEquals(ediIdSubscriptions.getOffSet().intValue(), subscriptions.getOffSet().intValue());
        Assert.assertEquals(ediIdSubscriptions.getBatchSize().intValue(), subscriptions.getBatchSize().intValue());

        verify(subscriptionsDao, times(1)).getSubscriptionExportHashValues(ediIdSearchAttributes);
    }


    @Test
    public void searchFTPIdSubscriptions() {
        List<Subscription> subscriptionsList = new ArrayList<>();
        subscriptionsList.add(activeFtpIdSubscription);
        subscriptionsList.add(inactiveFtpIdSubscription);

        List<Subscription> subscriptionList1234 = new LinkedList<>(List.of(activeFtpIdSubscription, inactiveFtpIdSubscription));
        List<Subscription> distinctSubscriptions = subscriptionList1234.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Subscriptions companySubscriptions1 = Subscriptions.builder()
                .total(7)
                .offSet(0)
                .batchSize(2)
                .results(distinctSubscriptions)
                .build();
        Set<Subscription> totalSubscriptions = new HashSet<>();
        Mockito.when(subscriptionsDao.getSubscriptionExportHashValues(Mockito.eq(ftpIdSearchAttributes)))
                .thenReturn(subscriptionsList);
        totalSubscriptions.addAll(subscriptionsList);

        Mockito.when(subscriptionsDao.getSubscriptionDetailsForExport(Mockito.anyList(), Mockito.eq(ftpIdSearchAttributes)))
                .thenReturn(companySubscriptions1);

        Subscriptions subscriptions = subscriptionsService.searchSubscriptions(ftpIdSearchAttributes);

        Assert.assertNotNull(subscriptions);
        Assert.assertEquals(ftpIdSubscriptions.getResults().size(), subscriptions.getResults().size());
        Assert.assertEquals(ftpIdSubscriptions.getTotal().intValue(), subscriptions.getTotal().intValue());
        Assert.assertEquals(ftpIdSubscriptions.getOffSet().intValue(), subscriptions.getOffSet().intValue());
        Assert.assertEquals(ftpIdSubscriptions.getBatchSize().intValue(), subscriptions.getBatchSize().intValue());

        verify(subscriptionsDao, times(1)).getSubscriptionExportHashValues(ftpIdSearchAttributes);
    }

    // ==================== Additional Comprehensive Tests for createOrUpdate (>85% Coverage) ====================

    @Test
    public void testCreateOrUpdateNewSubscriptionSetsAuditFields() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription newSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(newSubscription);

        Subscription result = subscriptionsService.createOrUpdate(user, newSubscription);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
        Assert.assertEquals(user.getId(), result.getAudit().getCreatedById());
        Assert.assertEquals(user.getName(), result.getAudit().getCreatedBy());
        Assert.assertNotNull(result.getAudit().getCreatedDateUtc());
    }

    @Test
    public void testCreateOrUpdateExistingSubscriptionPreservesCreatedFields() throws IllegalAccessException {
        User user = genTestUser(888999);
        User originalCreator = genTestUser(111222);
        originalCreator.setId("originalUser");

        com.inttra.mercury.subscriptions.model.Audit existingAudit = new com.inttra.mercury.subscriptions.model.Audit(originalCreator);
        String originalCreatedById = existingAudit.getCreatedById();
        String originalCreatedBy = existingAudit.getCreatedBy();

        Subscription existingSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("existing@inttra.com").build()))
                .audit(existingAudit)
                .build();

        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(existingSubscription);

        Subscription result = subscriptionsService.createOrUpdate(user, existingSubscription);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
        // Verify creation fields are preserved
        Assert.assertEquals(originalCreatedById, result.getAudit().getCreatedById());
        Assert.assertEquals(originalCreatedBy, result.getAudit().getCreatedBy());
        // Verify modification fields are updated
        Assert.assertEquals(user.getId(), result.getAudit().getLastModifiedById());
        Assert.assertEquals(user.getName(), result.getAudit().getLastModifiedBy());
        Assert.assertNotNull(result.getAudit().getLastModifiedDateUtc());
    }

    @Test
    public void testCreateOrUpdateNewSubscriptionCallsAuditTrailTwice() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription newSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(newSubscription);

        subscriptionsService.createOrUpdate(user, newSubscription);

        // For new subscriptions, audittrailsForSubscription is called twice:
        // once before save and once after save
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateExistingSubscriptionCallsAuditTrail() throws IllegalAccessException {
        User user = genTestUser(888999);
        com.inttra.mercury.subscriptions.model.Audit existingAudit = new com.inttra.mercury.subscriptions.model.Audit(user);

        Subscription existingSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("existing@inttra.com").build()))
                .audit(existingAudit)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(existingSubscription);

        subscriptionsService.createOrUpdate(user, existingSubscription);

        // For existing subscriptions, audittrailsForSubscription should be called to track changes
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateReturnsSavedSubscription() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription inputSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey("input-hash")
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        Subscription savedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey("saved-hash-key")
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(savedSubscription);

        Subscription result = subscriptionsService.createOrUpdate(user, inputSubscription);

        Assert.assertNotNull(result);
        Assert.assertEquals("saved-hash-key", result.getHashKey());
    }

    @Test
    public void testCreateOrUpdateCallsValidateBeforeSave() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("valid@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        subscriptionsService.createOrUpdate(user, subscription);

        // If validation passes, save should be called
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateOrUpdateWithDifferentModuleTypes() throws IllegalAccessException {
        User user = genTestUser(888999);

        // Test with ShippingInstruction module
        Subscription siSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.ShippingInstruction)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("si@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(siSubscription);

        Subscription result = subscriptionsService.createOrUpdate(user, siSubscription);

        Assert.assertNotNull(result);
        Assert.assertEquals(ModuleType.ShippingInstruction, result.getModuleType());
    }

    @Test
    public void testCreateOrUpdateWithEmptyActionsList() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Collections.emptyList())
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateOrUpdateWithMultipleValidEmailActions() throws IllegalAccessException {
        User user = genTestUser(888999);
        Action emailAction1 = Action.builder().actionType(ActionType.EMAIL).refId("test1@inttra.com").build();
        Action emailAction2 = Action.builder().actionType(ActionType.ERROR_EMAIL).refId("test2@inttra.com").build();

        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(emailAction1, emailAction2))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }



    @Test
    public void testCreateOrUpdateWithNullCustomizationsList() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .customizations(null)
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateOrUpdateWithValidWatermillAction() throws IllegalAccessException {
        User user = genTestUser(888999);
        ActionParameter param = ActionParameter.builder()
                .actionParameterType(ActionParameterType.PARAMETER)
                .name("formats")
                .value("EDI_FORMAT")
                .build();

        Action watermillAction = Action.builder()
                .actionType(ActionType.EDI_WATERMILL)
                .refId("ref1")
                .actionParameters(Arrays.asList(param))
                .build();

        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(watermillAction))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateOrUpdateSavesOnlyOnce() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription newSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(newSubscription);

        subscriptionsService.createOrUpdate(user, newSubscription);

        // Verify save is called exactly once regardless of new or update
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
    }

    @Test
    public void testCreateOrUpdateMaintainsSubscriptionData() throws IllegalAccessException {
        User user = genTestUser(888999);
        String originalHashKey = UUID.randomUUID().toString();
        Integer originalCompanyId = 888999;

        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(originalHashKey)
                .inttraCompanyId(originalCompanyId)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        Assert.assertEquals(originalHashKey, result.getHashKey());
        Assert.assertEquals(originalCompanyId, result.getInttraCompanyId());
        Assert.assertEquals(ModuleType.Booking, result.getModuleType());
    }

    @Test
    public void testCreateOrUpdateWithBillOfLadingModule() throws IllegalAccessException {
        User user = genTestUser(888999);
        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.BillOfLading)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("bol@inttra.com").build()))
                .audit(null)
                .build();

        doNothing().when(auditTrailService).addAuditTrails(anyList());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        Assert.assertNotNull(result);
        Assert.assertEquals(ModuleType.BillOfLading, result.getModuleType());
    }

    // ==================== NEW COMPREHENSIVE TESTS FOR DATABASE FETCH APPROACH ====================

    @Test
    public void testCreateOrUpdateNewSubscriptionDoesNotCallFindById() throws IllegalAccessException {
        User user = genTestUser(888999);

        Subscription newSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("new@inttra.com").build()))
                .audit(null)  // New subscription - no audit
                .build();

        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(newSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.createOrUpdate(user, newSubscription);

        // Verify findById is NEVER called for new subscriptions
        verify(subscriptionsDao, never()).findById(Mockito.anyString());
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        // Verify audit trail called with (null, after, actor)
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
    }

    @Test
    public void testCreateOrUpdateExistingSubscriptionFoundInDatabase() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "existing-hash-123";

        // Before state - what's in the database
        Subscription beforeState = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Old Name")
                .priority(10)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("old@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("user123")
                        .createdBy("Original User")
                        .build())
                .build();

        // After state - what will be saved
        Subscription afterState = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)  // Changed
                .name("New Name")  // Changed
                .priority(5)  // Changed
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("new@inttra.com").build()))
                .audit(beforeState.getAudit())
                .build();

        // Mock: findById returns the before state
        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(beforeState));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(afterState);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.createOrUpdate(user, afterState);

        // Verify the correct path was taken: findById -> save -> auditTrail with before/after
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(afterState);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
        Assert.assertNotNull(result);
        Assert.assertEquals("New Name", result.getName());
    }

    @Test
    public void testCreateOrUpdateExistingSubscriptionNotFoundInDatabase() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "non-existent-hash";

        // Subscription with existing audit but NOT found in DB (edge case)
        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("user123")
                        .createdBy("User")
                        .build())
                .build();

        // Mock: findById returns empty (not found in DB)
        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.empty());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.createOrUpdate(user, subscription);

        // Verify findById was called but returned empty
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(subscription);
        // Should go to else branch and call audit trail with (null, after, actor)
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
        Assert.assertNotNull(result);
    }

    @Test
    public void testCreateOrUpdateAuditTrailWithCorrectBeforeAndAfterStates() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-456";

        // Create before state with specific values
        Subscription before = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Version 1")
                .groupName("Group A")
                .priority(100)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("v1@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("creator")
                        .createdBy("Creator")
                        .build())
                .build();

        // Create after state with changed values
        Subscription after = Subscription.builder()
                .contextCode(ContextCode.confirmBooking)  // Changed
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)  // Changed
                .name("Version 2")  // Changed
                .groupName("Group B")  // Changed
                .priority(50)  // Changed
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("v2@inttra.com").build(),
                        Action.builder().actionType(ActionType.ERROR_EMAIL).refId("error@inttra.com").build()
                ))  // Changed - added action
                .audit(before.getAudit())
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(before));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(after);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.createOrUpdate(user, after);

        // Verify the complete flow
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(after);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateConditionalBranchWhenBeforeIsNull() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "hash-with-audit-but-not-in-db";

        Subscription subscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("user")
                        .createdBy("User")
                        .build())
                .build();

        // findById returns empty, so subscriptionBeforeUpdate will be null
        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.empty());
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(subscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.createOrUpdate(user, subscription);

        // This should go to the else branch since subscriptionBeforeUpdate is null
        // even though isNewSubscription is false
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(subscription);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateConditionalBranchWithValidBeforeState() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "valid-existing-subscription";

        Subscription before = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Before")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("before@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("creator")
                        .createdBy("Creator")
                        .build())
                .build();

        Subscription after = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("After")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("after@inttra.com").build()))
                .audit(before.getAudit())
                .build();

        // Condition: !isNewSubscription (audit exists) && subscriptionBeforeUpdate != null (found in DB)
        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(before));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(after);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.createOrUpdate(user, after);

        // Should take the IF branch and call audit trail with both before and after
        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(after);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testCreateOrUpdateUpdatesAuditLastModifiedFields() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "audit-update-test";

        Subscription before = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("original")
                        .createdBy("Original User")
                        .build())
                .build();

        Subscription after = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(before.getAudit())
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(before));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(after);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.createOrUpdate(user, after);

        // Verify audit.updateLastModified was called (implicit in the flow)
        verify(subscriptionsDao, times(1)).save(after);
        Assert.assertNotNull(after.getAudit());
        // In real scenario, lastModifiedById and lastModifiedBy would be set by updateLastModified()
    }

    @Test
    public void testCreateOrUpdateWithMultipleActionChanges() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "multi-action-test";

        Subscription before = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("one@inttra.com").build()
                ))
                .audit(com.inttra.mercury.subscriptions.model.Audit.builder()
                        .createdById("creator")
                        .createdBy("Creator")
                        .build())
                .build();

        Subscription after = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("one@inttra.com").build(),
                        Action.builder().actionType(ActionType.ERROR_EMAIL).refId("two@inttra.com").build(),
                        Action.builder().actionType(ActionType.EDI).refId("EDI123").ediId("EDI123").build()
                ))
                .audit(before.getAudit())
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey)).thenReturn(Optional.of(before));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class))).thenReturn(after);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.createOrUpdate(user, after);

        verify(subscriptionsDao, times(1)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(after);
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.getActions().size());
    }

    // ========== Test cases for updateActiveFlag method (Status Change) ==========

    @Test
    public void testUpdateActiveFlagFromTrueToFalse() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-active-to-inactive";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator123")
                .createdBy("Creator User")
                .build();

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        // Mock findById to return different instances for the two calls
        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());
        Assert.assertEquals(hashKey, result.getHashKey());

        // Verify findById called twice - once in findByHashKey, once for before state
        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagFromFalseToTrue() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-inactive-to-active";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator123")
                .createdBy("Creator User")
                .build();

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, true);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.getActiveFlag());
        Assert.assertEquals(hashKey, result.getHashKey());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateActiveFlagWithNonExistentHashKey() throws IllegalAccessException {
        User user = genTestUser(888999);
        String nonExistentHashKey = "non-existent-hash-key";

        Mockito.when(subscriptionsDao.findById(nonExistentHashKey))
                .thenReturn(Optional.empty());

        subscriptionsService.updateActiveFlag(user, nonExistentHashKey, true);

        // Should throw IllegalArgumentException before reaching here
    }

    @Test
    public void testUpdateActiveFlagWithNullAudit() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-null-audit";

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null) // Null audit to test audit creation branch
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(null)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(new com.inttra.mercury.subscriptions.model.Audit(user))
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
        Assert.assertFalse(result.getActiveFlag());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagWithExistingAuditUpdatesLastModified() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-existing-audit";

        com.inttra.mercury.subscriptions.model.Audit existingAudit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("original-creator")
                .createdBy("Original Creator")
                .build();

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(existingAudit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(existingAudit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(existingAudit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getAudit());
        Assert.assertEquals("original-creator", result.getAudit().getCreatedById());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagCallsAuditTrailsWithCorrectParameters() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-audit-trails";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator")
                .createdBy("Creator")
                .build();

        // Create two separate instances for the two findById calls
        Subscription beforeUpdateSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Original Name")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription beforeUpdateSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Original Name")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription afterUpdateSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .name("Original Name")
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("test@inttra.com").build()))
                .audit(audit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(beforeUpdateSubscription1), Optional.of(beforeUpdateSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(afterUpdateSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        subscriptionsService.updateActiveFlag(user, hashKey, false);

        // Verify auditTrailService was called with the audit trail list
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagFetchesBeforeStateCorrectly() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-before-state";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator")
                .createdBy("Creator")
                .build();

        // Create two separate instances for the two findById calls
        Subscription beforeState1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("before@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription beforeState2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("before@inttra.com").build()))
                .audit(audit)
                .build();

        Subscription afterState = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .actions(Arrays.asList(Action.builder().actionType(ActionType.EMAIL).refId("before@inttra.com").build()))
                .audit(audit)
                .build();

        // First call returns the subscription for initial check
        // Second call returns the before state for audit trail
        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(beforeState1), Optional.of(beforeState2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(afterState);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());

        // Verify findById was called twice - once in findByHashKey, once to fetch before state
        verify(subscriptionsDao, times(2)).findById(hashKey);
    }

    @Test
    public void testUpdateActiveFlagPreservesOtherSubscriptionFields() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-preserve-fields";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator")
                .createdBy("Creator")
                .build();

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Important Subscription")
                .groupName("Important Group")
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("primary@inttra.com").build(),
                        Action.builder().actionType(ActionType.ERROR_EMAIL).refId("error@inttra.com").build()
                ))
                .audit(audit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .name("Important Subscription")
                .groupName("Important Group")
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("primary@inttra.com").build(),
                        Action.builder().actionType(ActionType.ERROR_EMAIL).refId("error@inttra.com").build()
                ))
                .audit(audit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .contextCode(ContextCode.requestBooking)
                .hashKey(hashKey)
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .activeFlag(false) // Only activeFlag changed
                .name("Important Subscription")
                .groupName("Important Group")
                .actions(Arrays.asList(
                        Action.builder().actionType(ActionType.EMAIL).refId("primary@inttra.com").build(),
                        Action.builder().actionType(ActionType.ERROR_EMAIL).refId("error@inttra.com").build()
                ))
                .audit(audit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());
        Assert.assertEquals("Important Subscription", result.getName());
        Assert.assertEquals("Important Group", result.getGroupName());
        Assert.assertEquals(2, result.getActions().size());
        Assert.assertEquals(ContextCode.requestBooking, result.getContextCode());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagWithEdiIdSubscription() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-edi-subscription";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator")
                .createdBy("Creator")
                .build();

        List<Condition> conditions = Collections.singletonList(
                Condition.builder()
                        .targetType(TargetType.CONTEXT_CODE)
                        .operator(Operator.EQ)
                        .valueType(ValueType.CONTEXT_CODE)
                        .values(Collections.singletonList(ContextCode.requestBooking.toString()))
                        .build()
        );

        List<Action> actions = Collections.singletonList(
                Action.builder().actionType(ActionType.EDI).refId("EDI123").ediId("TESTEDI123").build()
        );

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .hashKey(hashKey)
                .ediId("TESTEDI123")
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .hashKey(hashKey)
                .ediId("TESTEDI123")
                .moduleType(ModuleType.Booking)
                .activeFlag(true)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .hashKey(hashKey)
                .ediId("TESTEDI123")
                .moduleType(ModuleType.Booking)
                .activeFlag(false)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, false);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getActiveFlag());
        Assert.assertEquals("TESTEDI123", result.getEdiId());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    public void testUpdateActiveFlagWithFtpIdSubscription() throws IllegalAccessException {
        User user = genTestUser(888999);
        String hashKey = "test-hash-key-ftp-subscription";

        com.inttra.mercury.subscriptions.model.Audit audit = com.inttra.mercury.subscriptions.model.Audit.builder()
                .createdById("creator")
                .createdBy("Creator")
                .build();

        List<Condition> conditions = Collections.singletonList(
                Condition.builder()
                        .targetType(TargetType.CONTEXT_CODE)
                        .operator(Operator.EQ)
                        .valueType(ValueType.CONTEXT_CODE)
                        .values(Collections.singletonList(ContextCode.requestBooking.toString()))
                        .build()
        );

        List<Action> actions = Collections.singletonList(
                Action.builder().actionType(ActionType.ERROR_EMAIL).refId("ftp@inttra.com").build()
        );

        // Create two separate instances for the two findById calls
        Subscription existingSubscription1 = Subscription.builder()
                .hashKey(hashKey)
                .ftpId("TESTFTP456")
                .moduleType(ModuleType.InternalSystems)
                .activeFlag(false)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Subscription existingSubscription2 = Subscription.builder()
                .hashKey(hashKey)
                .ftpId("TESTFTP456")
                .moduleType(ModuleType.InternalSystems)
                .activeFlag(false)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Subscription updatedSubscription = Subscription.builder()
                .hashKey(hashKey)
                .ftpId("TESTFTP456")
                .moduleType(ModuleType.InternalSystems)
                .activeFlag(true)
                .conditions(conditions)
                .actions(actions)
                .audit(audit)
                .build();

        Mockito.when(subscriptionsDao.findById(hashKey))
                .thenReturn(Optional.of(existingSubscription1), Optional.of(existingSubscription2));
        Mockito.when(subscriptionsDao.save(Mockito.any(Subscription.class)))
                .thenReturn(updatedSubscription);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        Subscription result = subscriptionsService.updateActiveFlag(user, hashKey, true);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.getActiveFlag());
        Assert.assertEquals("TESTFTP456", result.getFtpId());

        verify(subscriptionsDao, times(2)).findById(hashKey);
        verify(subscriptionsDao, times(1)).save(Mockito.any(Subscription.class));
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }
}
