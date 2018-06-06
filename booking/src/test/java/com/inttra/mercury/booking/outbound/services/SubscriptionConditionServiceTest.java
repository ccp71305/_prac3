package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SubscriptionConditionServiceTest extends AbstractIntegrationTest {

    private BookingService newBookingService() {
        return getInstance(BookingService.class);
    }
    List<Subscription> subscriptionList;
    SubscriptionConditionService subscriptionConditionService;


  @BeforeMethod
  public void setUp() {

  }

  @Test
  public void testEvaluateSubscriptionConditions() throws IOException {
      User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
      BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
      BookingService bookingService = newBookingService();
      BookingResult res = bookingService.request(booker, request, Channel.WEB, null);
      Assert.assertEquals(BookingDisposition.APPLIED, res.getDisposition());

      Booking booking = res.getBooking();



  }
}