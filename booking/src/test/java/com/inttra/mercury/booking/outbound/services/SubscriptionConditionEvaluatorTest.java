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

    // -----------------------------------------------------------------------
    // PORT_OF_LOAD subscription evaluation — country name only in booking
    // -----------------------------------------------------------------------

    /**
     * Verifies that when the booking's MainCarriage start location has <em>only</em> a country name
     * (no {@code countryCodeValue}), the {@link EnrichedAttributes#getLocationAdditionalInfoForLocation}
     * still resolves the {@link Geography} and the PORT_OF_LOAD UNLOC value is correctly populated,
     * so that a matching subscription is returned.
     *
     * <p>This test uses a <strong>real</strong> {@link EnrichedAttributes} instance — not a mock —
     * so that the actual {@code isMatch} logic is exercised end-to-end.
     */
    @Test
    public void testPortOfLoad_SubscriptionMatches_WhenPlaceOfLoadHasCountryNameOnly() {
        // Booking state
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getBookerId()).thenReturn(null);
        when(booking.isCoreBooking()).thenReturn(false);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.emptyList());

        // PlaceOfLoad location with country name only (no countryCodeValue) — mirrors sample booking
        Location placeOfLoadLocation = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .city("Refsvindinge")
                .subdivision("Syddanmark")
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryName("DENMARK")
                        .build())
                .build();

        // Geography returned when the subscription evaluator looks up the matched info
        Geography polGeography = Geography.builder()
                .locationId(1001)
                .unLocode("DK2NK")
                .countryId(45)
                .locationName("Refsvindinge")
                .build();

        // Real EnrichedAttributes so isMatch logic runs; countryIdentifierValue intentionally null
        LocationAdditionalInfo polInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .geography(polGeography)
                .countryIdentifierValue(null)
                .build();

        EnrichedAttributes realEnrichedAttributes = new EnrichedAttributes();
        realEnrichedAttributes.addTransactionLocationInfo(polInfo);

        // Build contract with a MainCarriage transport leg
        Contract contract = mock(Contract.class);
        Leg mainCarriageLeg = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(placeOfLoadLocation)
                .build();
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(mainCarriageLeg));

        // Booking detail with real enriched attributes
        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getPayload()).thenReturn(contract);
        when(detail.getEnrichedAttributes()).thenReturn(realEnrichedAttributes);
        when(booking.getDetails()).thenReturn(Collections.singletonList(detail));

        // Country geography mock for country-code resolution (returns null identifiers → empty string)
        when(geographyService.getCountryById(45)).thenReturn(Optional.empty());

        // Subscription with PORT_OF_LOAD IN ["DK2NK"]
        Condition contextConditionReq = getCondition(TargetType.CONTEXT_CODE, Operator.EQ,
                ValueType.CONTEXT_CODE, Collections.singletonList("requestBooking"));
        Condition polCondition = getCondition(TargetType.PORT_OF_LOAD, Operator.IN,
                ValueType.UNLOC, Collections.singletonList("DK2NK"));
        Subscription subscription = Subscription.builder()
                .conditions(Arrays.asList(contextConditionReq, polCondition))
                .conditionOperator(com.inttra.mercury.condition.ConditionOperator.AND)
                .actions(Collections.emptyList())
                .build();

        List<Subscription> matched = subscriptionConditionEvaluator
                .evaluateSubscriptionConditions(Collections.singletonList(subscription), booking, a -> true);

        Assert.assertNotNull(matched);
        assertEquals(matched.size(), 1,
                "Subscription with PORT_OF_LOAD IN [DK2NK] should match when booking location has country name only");
    }

    /**
     * When the subscription PORT_OF_LOAD condition references a UNLOC that does NOT match the
     * MainCarriage start-location identifier, the subscription must NOT be returned.
     */
    @Test
    public void testPortOfLoad_SubscriptionDoesNotMatch_WhenPortOfLoadUnlocDiffers() {
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getBookerId()).thenReturn(null);
        when(booking.isCoreBooking()).thenReturn(false);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.emptyList());

        Location placeOfLoadLocation = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryName("DENMARK")
                        .build())
                .build();

        Geography polGeography = Geography.builder()
                .locationId(1001)
                .unLocode("DK2NK")
                .countryId(45)
                .build();

        LocationAdditionalInfo polInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .geography(polGeography)
                .countryIdentifierValue(null)
                .build();

        EnrichedAttributes realEnrichedAttributes = new EnrichedAttributes();
        realEnrichedAttributes.addTransactionLocationInfo(polInfo);

        Contract contract = mock(Contract.class);
        Leg mainCarriageLeg = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(placeOfLoadLocation)
                .build();
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(mainCarriageLeg));

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getPayload()).thenReturn(contract);
        when(detail.getEnrichedAttributes()).thenReturn(realEnrichedAttributes);
        when(booking.getDetails()).thenReturn(Collections.singletonList(detail));

        when(geographyService.getCountryById(45)).thenReturn(Optional.empty());

        // Subscription expects DEHAM but booking has DK2NK → must NOT match
        Condition contextConditionReq = getCondition(TargetType.CONTEXT_CODE, Operator.EQ,
                ValueType.CONTEXT_CODE, Collections.singletonList("requestBooking"));
        Condition polCondition = getCondition(TargetType.PORT_OF_LOAD, Operator.IN,
                ValueType.UNLOC, Collections.singletonList("DEHAM"));
        Subscription subscription = Subscription.builder()
                .conditions(Arrays.asList(contextConditionReq, polCondition))
                .conditionOperator(com.inttra.mercury.condition.ConditionOperator.AND)
                .actions(Collections.emptyList())
                .build();

        List<Subscription> matched = subscriptionConditionEvaluator
                .evaluateSubscriptionConditions(Collections.singletonList(subscription), booking, a -> true);

        Assert.assertNotNull(matched);
        assertEquals(matched.size(), 0,
                "Subscription with PORT_OF_LOAD IN [DEHAM] should not match when booking location is DK2NK");
    }

    /**
     * End-to-end test verifying that the PORT_OF_LOAD_UNLOC condition value is correctly resolved
     * from {@link EnrichedAttributes} for a booking whose MainCarriage start location carries only
     * a country name with no country code value.
     *
     * <p>Specifically validates that the removal of the country-code guard in
     * {@code EnrichedAttributes.isMatch} allows the geography to be found and the UNLOC to be
     * returned via {@code getValuesForConditionEvaluation}.
     */
    @Test
    public void testGetValuesForConditionEvaluation_PortOfLoadUnlocPopulated_WhenCountryNameOnlyInLocation() {
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getBookerId()).thenReturn(null);
        when(booking.isCoreBooking()).thenReturn(false);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.emptyList());

        // PlaceOfLoad: country name only — no countryCodeValue
        Location placeOfLoadLocation = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryName("DENMARK")
                        .build())
                .build();

        Geography polGeography = Geography.builder()
                .locationId(1001)
                .unLocode("DK2NK")
                .countryId(45)
                .build();

        // Real EnrichedAttributes — no countryIdentifierValue
        LocationAdditionalInfo polInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .identifierValue("DK2NK")
                .geography(polGeography)
                .countryIdentifierValue(null)
                .build();

        EnrichedAttributes realEnrichedAttributes = new EnrichedAttributes();
        realEnrichedAttributes.addTransactionLocationInfo(polInfo);

        Contract contract = mock(Contract.class);
        Leg mainCarriageLeg = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(placeOfLoadLocation)
                .build();
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(mainCarriageLeg));

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getPayload()).thenReturn(contract);
        when(detail.getEnrichedAttributes()).thenReturn(realEnrichedAttributes);
        when(booking.getDetails()).thenReturn(Collections.singletonList(detail));

        when(geographyService.getCountryById(45)).thenReturn(Optional.empty());

        Map<String, Object> values = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking);

        assertEquals("DK2NK", values.get("PORT_OF_LOAD_UNLOC"),
                "PORT_OF_LOAD_UNLOC must be resolved via EnrichedAttributes even when location carries country name only");
    }

    /**
     * Verifies that when a location has a {@code countryCodeValue} present but the stored
     * {@link LocationAdditionalInfo#getCountryIdentifierValue()} is {@code null}, the geography
     * is still resolved (old guard would have broken this and returned empty PORT_OF_LOAD_UNLOC).
     */
    @Test
    public void testGetValuesForConditionEvaluation_PortOfLoadUnlocPopulated_WhenCountryCodeInLocationButAbsentInInfo() {
        when(booking.calcState()).thenReturn(BookingState.REQUEST);
        when(booking.hasDangerousGoods()).thenReturn(false);
        when(booking.isNonInttraBooking()).thenReturn(false);
        when(booking.getBookerId()).thenReturn(null);
        when(booking.isCoreBooking()).thenReturn(false);
        when(booking.calcAllHeaderPartiesFromEnrichedAttributes()).thenReturn(Collections.emptyList());

        // Location has a countryCodeValue; but stored info has no countryIdentifierValue
        Location placeOfLoadLocation = Location.builder()
                .locationType(LocationType.PlaceOfLoad)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("AUWFD")
                .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                        .countryCodeType(com.inttra.mercury.booking.model.Common.Types.CountryCodeType.ISO)
                        .countryCodeValue("AU")
                        .countryName("AUSTRALIA")
                        .build())
                .build();

        Geography podGeography = Geography.builder()
                .locationId(2002)
                .unLocode("AUWFD")
                .countryId(36)
                .build();

        LocationAdditionalInfo podInfo = LocationAdditionalInfo.builder()
                .locationType(LocationType.PlaceOfLoad)
                .locationIdentifierType(LocationIdentifierType.UNLOC)
                .identifierValue("AUWFD")
                .geography(podGeography)
                .countryIdentifierValue(null) // absent — this was causing the old guard to return false
                .build();

        EnrichedAttributes realEnrichedAttributes = new EnrichedAttributes();
        realEnrichedAttributes.addTransactionLocationInfo(podInfo);

        Contract contract = mock(Contract.class);
        Leg mainCarriageLeg = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(placeOfLoadLocation)
                .build();
        when(contract.calcTrasnportLegs()).thenReturn(Collections.singletonList(mainCarriageLeg));

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getState()).thenReturn(BookingState.REQUEST);
        when(detail.getPayload()).thenReturn(contract);
        when(detail.getEnrichedAttributes()).thenReturn(realEnrichedAttributes);
        when(booking.getDetails()).thenReturn(Collections.singletonList(detail));

        when(geographyService.getCountryById(36)).thenReturn(Optional.empty());

        Map<String, Object> values = subscriptionConditionEvaluator.getValuesForConditionEvaluation(booking);

        assertEquals("AUWFD", values.get("PORT_OF_LOAD_UNLOC"),
                "PORT_OF_LOAD_UNLOC must be resolved even when countryCodeValue is present in location but absent in stored LocationAdditionalInfo");
    }

}
