package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.BookingSource;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Operator;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SubscriptionConditionEvaluatorTest {

    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    GeographyService geographyService;
    NetworkParticipantServiceImpl networkParticipantService;
    Booking booking;
    Condition contextCondition;

    @BeforeMethod
    private void setUp(){
        geographyService = Mockito.mock(GeographyService.class);
        networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
        subscriptionConditionEvaluator = new SubscriptionConditionEvaluator(geographyService, networkParticipantService);
        booking = Mockito.mock(Booking.class);
        contextCondition = getCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("requestBooking", "confirmBooking"));
    }

    @Test
    public void testForBookingStateCondition() {
        Mockito.when(booking.calcState()).thenReturn(BookingState.REQUEST);
        Condition bookingStateCondition = getCondition(TargetType.BOOKING_STATE, Operator.EQ,
            ValueType.BOOKING_STATE, Arrays.asList(BookingState.REQUEST.toString()));
        Subscription bookingStateSubscription = Subscription.builder().conditions(Arrays.asList(contextCondition, bookingStateCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(bookingStateSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);

        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(bookingStateSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),0);
    }


    @Test
    public void testForIsDGSBooking() {
        Mockito.when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        Condition isDGSBookingCondition = getCondition(TargetType.IS_DGS_BOOKING, Operator.EQ,
            ValueType.BOOLEAN, Arrays.asList(Boolean.FALSE.toString()));
        Subscription isDGSSubscription = Subscription.builder().conditions(Arrays.asList(contextCondition, isDGSBookingCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(isDGSSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);
    }

    private Condition getCondition(TargetType targetType, Operator operator, ValueType valueType, List<String> valueList) {
        return Condition.builder().targetType(targetType).operator(operator)
            .valueType(valueType).values(valueList).build();
    }


    @Test
    public void testForBookingSource() {
        Mockito.when(booking.isNonInttraBooking()).thenReturn(true);
        Condition bookingSourceCondition = getCondition(TargetType.BOOKING_SOURCE, Operator.EQ,
            ValueType.BOOKING_SOURCE, Arrays.asList(BookingSource.NON_INTTRA.toString()));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(bookingSourceCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);


        bookingSourceCondition = getCondition(TargetType.BOOKING_SOURCE, Operator.EQ,
            ValueType.BOOKING_SOURCE, Arrays.asList(BookingSource.INTTRA.toString()));

        testSubscription = Subscription.builder().conditions(Arrays.asList(bookingSourceCondition))
            .actions(Collections.emptyList()).build();

        resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),0);

    }

    @Test
    public void testForBookerInttraCompanyId() {
        String bookerId = TestSupport.genRandomString("BOOKER_");
        Mockito.when(booking.getBookerId()).thenReturn(bookerId);

        Condition bookerInttraCompanyIdCondition = getCondition(TargetType.BOOKER, Operator.EQ,
            ValueType.INTTRA_COMPANY_ID, Arrays.asList(bookerId));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(bookerInttraCompanyIdCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);

    }
}
