package com.inttra.mercury.subscriptions.service;

import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SubscriptionsServiceTest {

    @Mock
    private SubscriptionsDao subscriptionsDao;

    private SubscriptionsService subscriptionsService;

    @Before
    public void setUp() throws Exception {
        subscriptionsService = new SubscriptionsService(subscriptionsDao);
    }

    @Test
    public void testCreateWhenRecordDoesNotExist() throws Exception {
        // setup
        SubscriptionId subscriptionId = new SubscriptionId(1, ModuleType.Booking, ContextCode.BK_REQUEST);
        when(subscriptionsDao.findOne(subscriptionId)).thenReturn(Optional.empty());

        // call
        subscriptionsService.createOrUpdate(1, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.CARGO_TYPE, ActionType.EDI);

        // verify
        verify(subscriptionsDao, times(1))
            .save(Subscription.builder()
                .subscriptionId(subscriptionId)
                .actions(Collections.singletonList(new Action(TargetType.CARGO_TYPE, ActionType.EDI)))
                .build());
    }

    @Test
    public void testUpdateWhenRecordExists() throws Exception {
        // setup
        SubscriptionId subscriptionId = new SubscriptionId(1, ModuleType.Booking, ContextCode.BK_REQUEST);
        when(subscriptionsDao.findOne(subscriptionId)).thenReturn(Optional.of(Subscription.builder()
            .subscriptionId(subscriptionId)
            .actions(Collections.singletonList(new Action(TargetType.CARGO_TYPE, ActionType.EDI)))
            .build()));

        // call with a different action type
        subscriptionsService.createOrUpdate(1, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.CARGO_TYPE, ActionType.EMAIL);

        // verify updated with the new action type
        verify(subscriptionsDao, times(1))
            .save(Subscription.builder()
                .subscriptionId(subscriptionId)
                .actions(Collections.singletonList(new Action(TargetType.CARGO_TYPE, ActionType.EMAIL)))
                .build());
    }

    @Test
    public void testUpdateAsNewActionWhenRecordExists() throws Exception {
        // setup
        SubscriptionId subscriptionId = new SubscriptionId(1, ModuleType.Booking, ContextCode.BK_REQUEST);
        Action action = new Action(TargetType.CARGO_TYPE, ActionType.EDI);
        when(subscriptionsDao.findOne(subscriptionId)).thenReturn(Optional.of(Subscription.builder()
            .subscriptionId(subscriptionId)
            .actions(CollectionSupport.list(action))
            .build()));

        // call with a different target type
        subscriptionsService.createOrUpdate(1, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.PLACE_OF_DELIVERY, ActionType.EDI);

        // verify updated as a new action object
        verify(subscriptionsDao, times(1))
            .save(Subscription.builder()
                .subscriptionId(subscriptionId)
                .actions(CollectionSupport.list(
                    action,
                    new Action(TargetType.PLACE_OF_DELIVERY, ActionType.EDI)
                )).build());
    }

    @Test
    public void testGetFilteredSubscriptionByTargetTypeWhenDoesNotExist() throws Exception {
        // setup
        SubscriptionId subscriptionId = new SubscriptionId(1, ModuleType.Booking, ContextCode.BK_REQUEST);
        when(subscriptionsDao.findOne(subscriptionId)).thenReturn(Optional.empty());

        // call
        Optional result = subscriptionsService.getFilteredSubscriptionByTargetType(1, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.CARGO_TYPE);

        // verify
        Assert.assertEquals(result, Optional.empty());
    }

    @Test
    public void testGetFilteredSubscriptionByTargetTypeShouldReturnFiltered() throws Exception {
        // setup
        SubscriptionId subscriptionId = new SubscriptionId(1, ModuleType.Booking, ContextCode.BK_REQUEST);
        Action cargoAction = new Action(TargetType.CARGO_TYPE, ActionType.EDI);
        Action placeOfDeliveryAction = new Action(TargetType.PLACE_OF_DELIVERY, ActionType.EDI);
        when(subscriptionsDao.findOne(subscriptionId)).thenReturn(Optional.of(Subscription.builder()
            .subscriptionId(subscriptionId)
            .actions(CollectionSupport.list(
                cargoAction,
                placeOfDeliveryAction
            )).build()));

        // call with target type filter criteria
        Optional result = subscriptionsService.getFilteredSubscriptionByTargetType(1, ModuleType.Booking, ContextCode.BK_REQUEST, TargetType.CARGO_TYPE);

        // verify should return action1 based on target type
        Assert.assertEquals(result, Optional.of(Subscription.builder()
            .subscriptionId(subscriptionId)
            .actions(CollectionSupport.list(
                cargoAction
            )).build()));
    }

}