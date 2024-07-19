package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceImpl;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.condition.Operator;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SubscriptionConditionEvaluatorIntegrationTest extends AbstractIntegrationTest {

    List<Subscription> subscriptionList;
    SubscriptionConditionEvaluator subscriptionConditionEvaluator;
    GeographyService geographyService;
    NetworkParticipantServiceImpl networkParticipantService;
    UserService userService;
    String unlocCode;
    String countryCode;
    Condition contextCodeCondition;

  public void setUp() {
      geographyService = Mockito.mock(GeographyService.class);
      networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
      userService = Mockito.mock(UserServiceImpl.class);
      subscriptionConditionEvaluator = new SubscriptionConditionEvaluator(geographyService, networkParticipantService, userService);
      unlocCode = "ADSCO";
      countryCode = "AD";
      Geography geography = Geography.builder().locationId(TestSupport.getRandomNumber())
              .countryId(100).unLocode(unlocCode).countryCode(countryCode).build();
      CountryIdentifier countryIdentifier = CountryIdentifier.builder().id(10).type(CountryIdentifierType.ISOAlpha2).value(countryCode).build();
      Country country = Country.builder().id(100).identifiers(Arrays.asList(countryIdentifier)).build();
      NetworkParticipant networkParticipant =NetworkParticipant.builder().inttraCompanyId("999999")
          .address(Arrays.asList(Address.builder().geoLocationId("100").build())).id(100).build();

      contextCodeCondition = getCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("requestBooking", "confirmBooking"));
      Mockito.when(geographyService.getByLocationCode(Mockito.anyString())).thenReturn(Optional.of(geography));
      Mockito.when(geographyService.getGeographyById(Mockito.anyInt())).thenReturn(Optional.of(geography));
      Mockito.when(geographyService.getCountryById(Mockito.anyInt())).thenReturn(Optional.of(country));
      Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.of(networkParticipant));
  }

  @Test(groups = {"integration"})
  public void testEvaluateSubscriptionConditions() throws IOException {

      setUp();
      User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
      User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
      BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
      ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm1.json", ConfirmPendingMessage.class);
      BookingService bookingService = newBookingService();

      request.setChannel(Channel.WEB);
      BookingResult res = bookingService.request(booker, request, null);
      Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

      confirmMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
      confirmMessage.setChannel(Channel.WEB);

      BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
      Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

      Booking booking = confResult.getBooking();

      subscriptionList = new ArrayList<>();

      // Subscription with Place Of Receipt as Condition
      List<Condition> conditionList_POR = getConditionsForPlaceOfReceipt(Arrays.asList("ADSCO"), Arrays.asList("AD"));
      Subscription subscription_POR = Subscription.builder().conditions(conditionList_POR).actions(Collections.emptyList()).build();

      // Subscription with Port of Load as Condition
      List<Condition> conditionList_POL = getConditionsForPortOfLoad(Arrays.asList("CNSHA"), Arrays.asList("AD"));
      Subscription subscription_POL = Subscription.builder().conditions(conditionList_POL).actions(Collections.emptyList()).build();

      // Subscription with Booking Office as Condition
      List<Condition> conditionList_BO = getConditionsForBookingOffice(Arrays.asList("DSC"), Arrays.asList("CN"));
      Subscription subscription_BO = Subscription.builder().conditions(conditionList_BO).actions(Collections.emptyList()).build();

      // Subscription with Booker's Location as Condition
      List<Condition> conditionList_BL = getConditionsForBookersLocation(Arrays.asList("ADS"), Arrays.asList("AD"));
      Subscription subscription_BL = Subscription.builder().conditions(conditionList_BL).actions(Collections.emptyList()).build();
      
      //Context Code 
      List<Condition> requestConntext = Collections.singletonList(getCondition(TargetType.CONTEXT_CODE, Operator.EQ, 
              ValueType.CONTEXT_CODE, Collections.singletonList("requestBooking")));
      Subscription requestConntextSubscription = Subscription.builder().conditions(requestConntext).actions(Collections.emptyList()).build();

      List<Condition> confirmContext = Collections.singletonList(getCondition(TargetType.CONTEXT_CODE, Operator.EQ,
              ValueType.CONTEXT_CODE, Collections.singletonList("confirmBooking")));
      Subscription confirmContextSubscription = Subscription.builder().conditions(confirmContext).actions(Collections.emptyList()).build();
      
      subscriptionList.addAll(Arrays.asList(subscription_POR, subscription_POL, subscription_BO, subscription_BL,
              requestConntextSubscription, confirmContextSubscription));
      
      List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, booking, a -> true);
      Assert.assertNotNull(resultSubscriptionList);
      Assert.assertEquals(resultSubscriptionList.size(),5);

  }

    @Test(groups = {"integration"})
    public void testEvaluateSubscriptionConditions_WithNoCountryInTransaction() throws IOException {

        setUp();
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm5.json", ConfirmPendingMessage.class);
        BookingService bookingService = newBookingService();

        request.getTransactionLocations().forEach(location -> location.setCountry(null));
        confirmMessage.getTransactionLocations().forEach(location -> location.setCountry(null));

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

        confirmMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
        confirmMessage.setChannel(Channel.WEB);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

        Booking booking = confResult.getBooking();

        subscriptionList = new ArrayList<>();
        // Subscription with Place Of Receipt as Condition
        List<Condition> conditionList_POR = getConditionsForPlaceOfReceipt(Arrays.asList("ADSCO"), Arrays.asList("AD"));
        Subscription subscription_POR = Subscription.builder().conditions(conditionList_POR).actions(Collections.emptyList()).build();

        // Subscription with Port of Load as Condition
        List<Condition> conditionList_POL = getConditionsForPortOfLoad(Arrays.asList("CNSHA"), Arrays.asList("AD"));
        Subscription subscription_POL = Subscription.builder().conditions(conditionList_POL).actions(Collections.emptyList()).build();

        // Subscription with Booking Office as Condition
        List<Condition> conditionList_BO = getConditionsForBookingOffice(Arrays.asList("DSC"), Arrays.asList("CN"));
        Subscription subscription_BO = Subscription.builder().conditions(conditionList_BO).actions(Collections.emptyList()).build();

        // Subscription with Booker's Location as Condition
        List<Condition> conditionList_BL = getConditionsForBookersLocation(Arrays.asList("ADS"), Arrays.asList("AD"));
        Subscription subscription_BL = Subscription.builder().conditions(conditionList_BL).actions(Collections.emptyList()).build();

        //Context Code
        List<Condition> requestConntext = Collections.singletonList(getCondition(TargetType.CONTEXT_CODE, Operator.EQ,
            ValueType.CONTEXT_CODE, Collections.singletonList("requestBooking")));
        Subscription requestConntextSubscription = Subscription.builder().conditions(requestConntext).actions(Collections.emptyList()).build();

        List<Condition> confirmContext = Collections.singletonList(getCondition(TargetType.CONTEXT_CODE, Operator.EQ,
            ValueType.CONTEXT_CODE, Collections.singletonList("confirmBooking")));
        Subscription confirmContextSubscription = Subscription.builder().conditions(confirmContext).actions(Collections.emptyList()).build();

        subscriptionList.addAll(Arrays.asList(subscription_POR, subscription_POL, subscription_BO, subscription_BL,
            requestConntextSubscription, confirmContextSubscription));

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),5);

    }

    @Test(groups = {"integration"})
    public void testEvaluateSubscriptionConditions_MixedConditions() throws IOException {

        setUp();
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm2.json", ConfirmPendingMessage.class);
        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

        confirmMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
        confirmMessage.setChannel(Channel.WEB);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

        Booking booking = confResult.getBooking();

        subscriptionList = new ArrayList<>();
        // Subscription with Place Of Receipt as Condition
        List<Condition> conditionList_POR = getConditionsForPlaceOfReceipt(Arrays.asList(TestSupport.genRandomString("UNLOC_"))
            , Arrays.asList("AD"));
        Subscription subscription_POR = Subscription.builder().conditions(conditionList_POR).actions(Collections.emptyList()).build();

        // Subscription with Port of Load as Condition
        List<Condition> conditionList_POL = getConditionsForPortOfLoad(Arrays.asList(TestSupport.genRandomString("UNLOC_"))
            , Arrays.asList("CN"));
        Subscription subscription_POL = Subscription.builder().conditions(conditionList_POL).actions(Collections.emptyList()).build();

        // Subscription with Booking Office as Condition
        List<Condition> conditionList_BO = getConditionsForBookingOffice(Arrays.asList("DSC"), Arrays.asList("CN"));
        Subscription subscription_BO = Subscription.builder().conditions(conditionList_BO).actions(Collections.emptyList()).build();

        // Subscription with Booker's Location as Condition
        List<Condition> conditionList_BL = getConditionsForBookersLocation(Arrays.asList("ADS"), Arrays.asList("AD"));
        Subscription subscription_BL = Subscription.builder().conditions(conditionList_BL).actions(Collections.emptyList()).build();

        subscriptionList.addAll(Arrays.asList(subscription_POR, subscription_POL, subscription_BO, subscription_BL));

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(resultSubscriptionList.size(),2);

    }

    @Test(groups = {"integration"})
    public void testEvaluateSubscriptionConditions_Negative() throws IOException {

        setUp();
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm3.json", ConfirmPendingMessage.class);
        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

        confirmMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
        confirmMessage.setChannel(Channel.WEB);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

        Booking booking = confResult.getBooking();

        subscriptionList = new ArrayList<>();
        // Subscription with Place Of Receipt as Condition
        List<Condition> conditionList_POR = getConditionsForPlaceOfReceipt(Arrays.asList(TestSupport.genRandomString("UNLOC_")),
            Arrays.asList(TestSupport.genRandomString("CC_")));
        Subscription subscription_POR = Subscription.builder().conditions(conditionList_POR).build();

        // Subscription with Port of Load as Condition
        List<Condition> conditionList_POL = getConditionsForPortOfLoad(Arrays.asList(TestSupport.genRandomString("UNLOC_")),
            Arrays.asList(TestSupport.genRandomString("CC_")));
        Subscription subscription_POL = Subscription.builder().conditions(conditionList_POL).build();

        // Subscription with Booking Office as Condition
        List<Condition> conditionList_BO = getConditionsForBookingOffice(Arrays.asList(TestSupport.genRandomString("UNLOC_")),
            Arrays.asList(TestSupport.genRandomString("CC_")));
        Subscription subscription_BO = Subscription.builder().conditions(conditionList_BO).build();

        // Subscription with Booker's Location as Condition
        List<Condition> conditionList_BL = getConditionsForBookersLocation(Arrays.asList(TestSupport.genRandomString("UNLOC_")),
            Arrays.asList(TestSupport.genRandomString("CC_")));
        Subscription subscription_BL = Subscription.builder().conditions(conditionList_BL).build();

        subscriptionList.addAll(Arrays.asList(subscription_POR, subscription_POL, subscription_BO, subscription_BL));


        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(0, resultSubscriptionList.size());

    }

    @Test(groups = {"integration"})
    public void testEvaluateSubscriptionConditions_NoConditions() throws IOException {

        setUp();
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm4.json", ConfirmPendingMessage.class);
        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

        confirmMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
        confirmMessage.setChannel(Channel.WEB);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());
        
        Booking booking = confResult.getBooking();
        subscriptionList = new ArrayList<>();
        subscriptionList.add(Subscription.builder().actions(Collections.emptyList()).build());
        subscriptionList.add(Subscription.builder().actions(Collections.emptyList()).build());

        List<Subscription> resultSubscriptionList = subscriptionConditionEvaluator.evaluateSubscriptionConditions(subscriptionList, booking, a -> true);
        Assert.assertNotNull(resultSubscriptionList);
        Assert.assertEquals(2, resultSubscriptionList.size());

    }

    private List<Condition> getConditionsForPlaceOfReceipt(List<String> unlocValueList, List<String> countryCodeValueList) {
      return Arrays.asList( getCondition(TargetType.PLACE_OF_RECEIPT, Operator.EQ, ValueType.UNLOC, unlocValueList),
          getCondition(TargetType.PLACE_OF_RECEIPT, Operator.EQ, ValueType.COUNTRY_CODE, countryCodeValueList), contextCodeCondition);
    }

    private List<Condition> getConditionsForPortOfLoad(List<String> unlocValueList, List<String> countryCodeValueList) {
        return Arrays.asList( getCondition(TargetType.PORT_OF_LOAD, Operator.IN, ValueType.UNLOC, unlocValueList),
            getCondition(TargetType.PORT_OF_LOAD, Operator.IN, ValueType.COUNTRY_CODE, countryCodeValueList), contextCodeCondition);
    }

    private List<Condition> getConditionsForBookingOffice(List<String> unlocValueList, List<String> countryCodeValueList) {
        return Arrays.asList( getCondition(TargetType.BOOKING_OFFICE, Operator.CONTAINS, ValueType.UNLOC, unlocValueList),
            getCondition(TargetType.BOOKING_OFFICE, Operator.NOT_EQ, ValueType.COUNTRY_CODE, countryCodeValueList), contextCodeCondition);
    }

    private List<Condition> getConditionsForBookersLocation(List<String> unlocValueList, List<String> countryCodeValueList) {
        return Arrays.asList( getCondition(TargetType.BOOKERS_LOCATION, Operator.STARTS_WITH, ValueType.UNLOC, unlocValueList),
            getCondition(TargetType.BOOKERS_LOCATION, Operator.EQ, ValueType.COUNTRY_CODE, countryCodeValueList), contextCodeCondition);
    }


    private Condition getCondition(TargetType targetType, Operator operator, ValueType valueType, List<String> valueList) {
      return Condition.bookingConditionBuilder().targetType(targetType).operator(operator).valueType(valueType).values(valueList).build();
    }

    private BookingService newBookingService() {
        return getInstance(BookingService.class);
    }
}
