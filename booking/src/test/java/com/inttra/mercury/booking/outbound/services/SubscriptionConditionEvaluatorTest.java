package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.BookingSource;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceImpl;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.condition.Operator;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SubscriptionConditionEvaluatorTest {

    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    GeographyService geographyService;
    NetworkParticipantServiceImpl networkParticipantService;
    UserService userService;
    Booking booking;
    Condition contextCondition;
    BookingDetail bookingDetail;
    Audit audit;
    User user;

    @BeforeMethod
    private void setUp(){
        geographyService = mock(GeographyService.class);
        networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        userService = Mockito.mock(UserServiceImpl.class);
        subscriptionConditionEvaluator = new SubscriptionConditionEvaluator(geographyService, networkParticipantService, userService);
        booking = mock(Booking.class);
        contextCondition = getCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("requestBooking", "confirmBooking"));
        bookingDetail = mock(BookingDetail.class);
        audit = mock(Audit.class);
        user = mock(User.class);

        TransactionParty party = TransactionParty.builder().partyINTTRACompanyId("888888").build();
        TransactionParty party2 = TransactionParty.builder().partyINTTRACompanyId("666666").build();
        TransactionParty party3 = TransactionParty.builder().partyINTTRACompanyId("999999").build();
        EnrichedAttributes enrichedAttributes = EnrichedAttributes.builder().transactionPartyList(Arrays.asList(party, party2, party3)).build();
        when(bookingDetail.getEnrichedAttributes()).thenReturn(enrichedAttributes);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Arrays.asList(party, party2, party3));
        when(booking.getDetails()).thenReturn(Collections.singletonList(bookingDetail));
    }

    @Test
    public void testForBookingStateCondition() {
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        Condition bookingStateCondition = getCondition(TargetType.BOOKING_STATE, Operator.EQ,
            ValueType.BOOKING_STATE, Arrays.asList(BookingState.REQUEST.toString()));
        Subscription bookingStateSubscription = Subscription.builder().conditions(Arrays.asList(contextCondition, bookingStateCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(bookingStateSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);

        when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(bookingStateSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),0);
    }


    @Test
    public void testForIsDGSBooking() {
        when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        Condition isDGSBookingCondition = getCondition(TargetType.IS_DGS_BOOKING, Operator.EQ,
            ValueType.BOOLEAN, Arrays.asList(Boolean.FALSE.toString()));
        Subscription isDGSSubscription = Subscription.builder().conditions(Arrays.asList(contextCondition, isDGSBookingCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(isDGSSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);
    }

    private Condition getCondition(TargetType targetType, Operator operator, ValueType valueType, List<String> valueList) {
        return Condition.bookingConditionBuilder().targetType(targetType).operator(operator)
            .valueType(valueType).values(valueList).build();
    }


    @Test
    public void testForBookingSource() {
        when(booking.isNonInttraBooking()).thenReturn(true);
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
        when(booking.getBookerId()).thenReturn(bookerId);
        Condition bookerInttraCompanyIdCondition = getCondition(TargetType.BOOKER, Operator.EQ,
            ValueType.INTTRA_COMPANY_ID, Arrays.asList(bookerId));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(bookerInttraCompanyIdCondition))
            .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);

    }

    @Test 
    public void testForTransactionPartyCondition() {
        Condition condition = getCondition(TargetType.TRANSACTION_PARTY, Operator.CONTAINS,
                ValueType.INTTRA_COMPANY_ID, Arrays.asList("666666"));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);
    }

    @Test
    public void testForChannelCondition() {
        when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getEarliestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(booking.getEarliestCustomerBookingDetail().getChannel()).thenReturn(Channel.EDI);
        Condition condition = getCondition(TargetType.BOOKING_ORIGINATED_CHANNEL, Operator.EQ,
                ValueType.CHANNEL, Arrays.asList(Channel.EDI.getDescription()));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),1);
    }

    @Test
    public void testForIdpProviderCondition() {
        when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(bookingDetail.getAudit()).thenReturn(audit);
        when(audit.getCreatedById()).thenReturn("1234");
        when(audit.getCreatedByType()).thenReturn("User");
        when(userService.getUserById(any())).thenReturn(user);
        when(user.getIdpProvider()).thenReturn("TRADELENS");
        Condition condition = getCondition(TargetType.IDP_PROVIDER, Operator.EQ,
                ValueType.IDP_PROVIDER, Collections.singletonList("TRADELENS"));
        Subscription testSubscription = Subscription.builder().conditions(Collections.singletonList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Collections.singletonList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(), 1);
    }

    @Test
    public void testForIdpProviderCondition_NoIdpSetToUser() {
        when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(bookingDetail.getAudit()).thenReturn(audit);
        when(audit.getCreatedById()).thenReturn("1234");
        when(audit.getCreatedByType()).thenReturn("User");
        when(userService.getUserById(any())).thenReturn(user);
        when(user.getIdpProvider()).thenReturn(null);
        Condition condition = getCondition(TargetType.IDP_PROVIDER, Operator.IN,
                ValueType.IDP_PROVIDER, Arrays.asList("TRADELENS", "INTTRA"));
        Subscription testSubscription = Subscription.builder().conditions(Collections.singletonList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Collections.singletonList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(), 1);
    }

    @Test
    public void testForIdpProviderCondition_NoUser() {
        when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(bookingDetail.getAudit()).thenReturn(audit);
        when(audit.getCreatedById()).thenReturn(null);
        Condition condition = getCondition(TargetType.IDP_PROVIDER, Operator.IN,
                ValueType.IDP_PROVIDER, Arrays.asList("TRADELENS", "INTTRA"));
        Subscription testSubscription = Subscription.builder().conditions(Collections.singletonList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Collections.singletonList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(), 0);
    }

    @Test
    public void testForIdpProviderCondition_CreatedByType_Client() {
        when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(bookingDetail.getAudit()).thenReturn(audit);
        when(audit.getCreatedById()).thenReturn("1234");
        when(audit.getCreatedByType()).thenReturn("Client");
        Condition condition = getCondition(TargetType.IDP_PROVIDER, Operator.IN,
                ValueType.IDP_PROVIDER, Arrays.asList("TRADELENS", "INTTRA"));
        Subscription testSubscription = Subscription.builder().conditions(Collections.singletonList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Collections.singletonList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(), 0);
    }


    @Test
    public void testForIdpProviderCondition_NonInttra() {
        when(booking.getLatestCustomerBookingDetail()).thenReturn(null);
        Condition condition = getCondition(TargetType.IDP_PROVIDER, Operator.IN,
                ValueType.IDP_PROVIDER, Arrays.asList("TRADELENS", "INTTRA"));
        Subscription testSubscription = Subscription.builder().conditions(Collections.singletonList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Collections.singletonList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(), 0);
    }

}
