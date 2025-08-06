package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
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
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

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
        assertEquals(resultSubscriptionList.size(),1);

        when(booking.calcState()).thenReturn(BookingState.CONFIRM);
        resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(bookingStateSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        assertEquals(resultSubscriptionList.size(),0);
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
        assertEquals(resultSubscriptionList.size(),1);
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
        assertEquals(resultSubscriptionList.size(),1);


        bookingSourceCondition = getCondition(TargetType.BOOKING_SOURCE, Operator.EQ,
            ValueType.BOOKING_SOURCE, Arrays.asList(BookingSource.INTTRA.toString()));

        testSubscription = Subscription.builder().conditions(Arrays.asList(bookingSourceCondition))
            .actions(Collections.emptyList()).build();

        resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        assertEquals(resultSubscriptionList.size(),0);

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
        assertEquals(resultSubscriptionList.size(),1);

    }

    @Test 
    public void testForTransactionPartyCondition() {
        Condition condition = getCondition(TargetType.TRANSACTION_PARTY, Operator.CONTAINS,
                ValueType.INTTRA_COMPANY_ID, Arrays.asList("666666"));
        Subscription testSubscription = Subscription.builder().conditions(Arrays.asList(condition))
                .actions(Collections.emptyList()).build();

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(Arrays.asList(testSubscription), booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        assertEquals(resultSubscriptionList.size(),1);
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
        assertEquals(resultSubscriptionList.size(),1);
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
        assertEquals(resultSubscriptionList.size(), 1);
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
        assertEquals(resultSubscriptionList.size(), 1);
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
        assertEquals(resultSubscriptionList.size(), 0);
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
        assertEquals(resultSubscriptionList.size(), 0);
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
        assertEquals(resultSubscriptionList.size(), 0);
    }

    @Test
    void testAllKeysPresentWithBooking() {
        // Setup mocks
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.hasDangerousGoods()).thenReturn(true);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getBookerId()).thenReturn("BOOKER1");
        when(booking.isCoreBooking()).thenReturn(false);

        // Transaction parties
        TransactionParty party = TransactionParty.builder().partyINTTRACompanyId("ID1").build();
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.singletonList(party));

        // Details
        Geography geo = mock(Geography.class);
        when(geo.getUnLocode()).thenReturn("UNLOC1");
        when(geo.getCountryId()).thenReturn(1);

        Country country = mock(Country.class);
        CountryIdentifier identifier = new CountryIdentifier();
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        identifier.setValue("US");
        
        when(booking.getDetails()).thenReturn(Collections.singletonList(bookingDetail));
        when(bookingDetail.getState()).thenReturn(BookingState.REQUEST);
        EnrichedAttributes enrichedAttributes = mock(EnrichedAttributes.class);
        when(bookingDetail.getEnrichedAttributes()).thenReturn(enrichedAttributes);

        TransportLeg mc = Leg.builder()
                . endLocation(Location.builder().locationType(LocationType.PlaceOfDischarge).identifierType(LocationIdentifierType.UNLOC).identifierValue("UNLOC1").build())
                .startLocation(Location.builder().locationType(LocationType.PlaceOfLoad).identifierType(LocationIdentifierType.UNLOC).identifierValue("UNLOC1").build())
                .stage(TransportStageType.MainCarriage)
                .build();
    
        Contract contract = mock(Contract.class);
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(mc));
        when(bookingDetail.getPayload()).thenReturn(contract);

        LocationAdditionalInfo locationAdditionalInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.BookingOffice)
                .geography(geo)
                .country(country)
                .build();
        LocationAdditionalInfo locationAdditionalInfo1 = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfReceipt)
                .geography(geo)
                .country(country)
                .build();
        LocationAdditionalInfo locationAdditionalInfo2 = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .geography(geo)
                .country(country)
                .build();
        LocationAdditionalInfo locationAdditionalInfo3 = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfDelivery)
                .geography(geo)
                .country(country)
                .build();
        LocationAdditionalInfo locationAdditionalInfo4 = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfDischarge)
                .geography(geo)
                .country(country)
                .build();
       
        when(enrichedAttributes.getTransactionLocationInfoList()).thenReturn(List.of(locationAdditionalInfo, locationAdditionalInfo1, locationAdditionalInfo2, locationAdditionalInfo3, locationAdditionalInfo4));
        when(enrichedAttributes.getLocationAdditionalInfoForLocation(any())).thenReturn(Optional.of(locationAdditionalInfo));

        // Geography mocks
        
        when(geographyService.getCountryById(1)).thenReturn(Optional.of(mock(Country.class)));
        when(geographyService.getCountryById(anyInt())).thenReturn(Optional.of(mock(Country.class)));

        // PlaceOfReceipt, PortOfLoad, BookingOffice, BookersLocation
        doReturn(Optional.of(geo)).when(geographyService).getGeographyById(anyInt());
        when(networkParticipantService.getByInttraCompanyId(anyString())).thenReturn(Optional.of(mock(NetworkParticipant.class)));

        // BookersCountry
     
        when(country.getIdentifiers()).thenReturn(Collections.singletonList(identifier));
        when(geographyService.getCountryByName(anyString())).thenReturn(Optional.of(country));

        // Channel
        when(booking.getEarliestCustomerBookingDetail()).thenReturn(bookingDetail);
        when(bookingDetail.getChannel()).thenReturn(Channel.EDI);

        // LatestCustomerBookingDetail for IDP_PROVIDER
        when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        Audit audit = mock(Audit.class);
        when(bookingDetail.getAudit()).thenReturn(audit);
        when(audit.getCreatedById()).thenReturn("userId");
        when(audit.getCreatedByType()).thenReturn("User");
        com.inttra.mercury.auth.model.User user = mock(com.inttra.mercury.auth.model.User.class);
        when(userService.getUserById(anyString())).thenReturn(user);
        when(user.getIdpProvider()).thenReturn("INTTRA");

        Map<String, Object> result = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking);

        assertEquals("requestBooking", result.get("CONTEXT_CODE_CONTEXT_CODE"));
        assertEquals("UNLOC1", result.get("PLACE_OF_RECEIPT_UNLOC"));
        assertEquals("", result.get("PLACE_OF_RECEIPT_COUNTRY_CODE")); // Because getCountryCodeFromGeography returns null
        assertEquals("UNLOC1", result.get("PORT_OF_LOAD_UNLOC"));
        assertEquals("", result.get("PORT_OF_LOAD_COUNTRY_CODE"));
        assertEquals("UNLOC1", result.get("BOOKING_OFFICE_UNLOC"));
        assertEquals("", result.get("BOOKING_OFFICE_COUNTRY_CODE"));
        assertEquals(BookingState.REQUEST.toString(), result.get("BOOKING_STATE_BOOKING_STATE"));
        assertEquals("true", result.get("IS_DGS_BOOKING_BOOLEAN"));
        assertEquals(BookingSource.INTTRA.toString(), result.get("BOOKING_SOURCE_BOOKING_SOURCE"));
        assertEquals("BOOKER1", result.get("BOOKER_INTTRA_COMPANY_ID"));
        assertEquals(Collections.singletonList("ID1"), result.get("TRANSACTION_PARTY_INTTRA_COMPANY_ID"));
    }

    @Test
    void testNullBookingDetailAndNulls() {
        when(booking.calcState()).thenReturn(null);
        when(booking.getDetails()).thenReturn(Collections.emptyList());
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(true);
        when(booking.getBookerId()).thenReturn(null);
        when(booking.isCoreBooking()).thenReturn(true);
        when(booking.calcAllHeaderParties()).thenReturn(null);

        Map<String, Object> result = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking);

        assertEquals("", result.get("CONTEXT_CODE_CONTEXT_CODE"));
        assertEquals("", result.get("PLACE_OF_RECEIPT_UNLOC"));
        assertEquals("", result.get("PLACE_OF_RECEIPT_COUNTRY_CODE"));
        assertEquals("", result.get("PORT_OF_LOAD_UNLOC"));
        assertEquals("", result.get("PORT_OF_LOAD_COUNTRY_CODE"));
        assertEquals("", result.get("BOOKING_OFFICE_UNLOC"));
        assertEquals("", result.get("BOOKING_OFFICE_COUNTRY_CODE"));
        assertEquals("", result.get("BOOKERS_LOCATION_UNLOC"));
        assertEquals("", result.get("BOOKERS_LOCATION_COUNTRY_CODE"));
        assertEquals("", result.get("BOOKING_STATE_BOOKING_STATE"));
        assertEquals("false", result.get("IS_DGS_BOOKING_BOOLEAN"));
        assertEquals(BookingSource.NON_INTTRA.toString(), result.get("BOOKING_SOURCE_BOOKING_SOURCE"));
        assertNull(result.get("BOOKER_INTTRA_COMPANY_ID"));
        assertEquals(Collections.emptyList(), result.get("TRANSACTION_PARTY_INTTRA_COMPANY_ID"));
        assertNull(result.get("BOOKING_ORIGINATED_CHANNEL_CHANNEL"));
        assertEquals("", result.get("IDP_PROVIDER_IDP_PROVIDER"));
    }

    @Test
    void testWithBookingDetailParameter() {
        when(bookingDetail.getState()).thenReturn(BookingState.AMEND);
        when(bookingDetail.isSOBooking()).thenReturn(true);
        when(booking.getDetails()).thenReturn(Collections.singletonList(bookingDetail));
        when(bookingDetail.getEnrichedAttributes()).thenReturn(mock(EnrichedAttributes.class));
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(true);
        when(booking.getBookerId()).thenReturn("BOOKER2");
        when(booking.isCoreBooking()).thenReturn(false);
        TransactionParty party = TransactionParty.builder().partyINTTRACompanyId("ID2").build();
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.singletonList(party));

        Map<String, Object> result = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking, bookingDetail);

        assertEquals("requestSO", result.get("CONTEXT_CODE_CONTEXT_CODE"));
        assertEquals("BOOKER2", result.get("BOOKER_INTTRA_COMPANY_ID"));
        assertEquals(Collections.singletonList("ID2"), result.get("TRANSACTION_PARTY_INTTRA_COMPANY_ID"));
    }

}
