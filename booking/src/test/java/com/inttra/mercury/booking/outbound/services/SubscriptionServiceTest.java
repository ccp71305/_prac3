package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.subscription.SubscriptionProvider;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SubscriptionServiceTest {

    Contract contract;
    EnrichedAttributes enrichedAttributes;
    List<Subscription> subscriptionList;
  @Test
  public void testGetSubscriptions1() throws Exception {

        setUp();

      com.inttra.mercury.booking.networkservices.subscription.SubscriptionService
          networkSubscriptionService =
          Mockito.mock(com.inttra.mercury.booking.networkservices.subscription.SubscriptionService.class);

      Mockito.when(networkSubscriptionService
          .getSubscriptions(Mockito.anyList()
              ,Mockito.eq(contract.getBookingStateValue())))
          .thenReturn(subscriptionList);

      SubscriptionProvider subscriptionProvider = new SubscriptionProvider(networkSubscriptionService);

        SubscriptionService subscriptionService = new SubscriptionService(subscriptionProvider);
        List<Subscription> resultSubcriptionList = subscriptionService.getSubscriptions(contract,enrichedAttributes);

      Assert.assertNotNull(resultSubcriptionList);
      Assert.assertEquals(subscriptionList.size(),resultSubcriptionList.size());




  }


  private void setUp() {
      BookingRequestContract bookingRequestContract = new BookingRequestContract();
      bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
      bookingRequestContract.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_"));

      enrichedAttributes = new EnrichedAttributes();
      subscriptionList = new ArrayList<>();

      TransactionParty party = OutboundSupport.getTransactionParty(
          TestSupport.getRandomNumber().toString(),PartyRole.Booker);
      bookingRequestContract
          .getTransactionParties()
          .add(party);
      enrichedAttributes.addTransactionParty(party);
      subscriptionList.add(OutboundSupport.
          getStubbedSubscription(party.getPartyINTTRACompanyId()
              ,Integer.getInteger(party.getPartyINTTRACompanyId())));


      party = OutboundSupport.getTransactionParty(
          TestSupport.getRandomNumber().toString(),
          PartyRole.Carrier);
      bookingRequestContract
          .getTransactionParties()
          .add(party);
      enrichedAttributes.addTransactionParty(party);
      subscriptionList.add(OutboundSupport.
          getStubbedSubscription(party.getPartyINTTRACompanyId(),
              Integer.getInteger(party.getPartyINTTRACompanyId())));

        party = OutboundSupport.getTransactionParty(
            TestSupport.getRandomNumber().toString(),
            PartyRole.FirstAdditionalNotifyParty);
      bookingRequestContract
          .getTransactionParties()
          .add(party);
      enrichedAttributes.addTransactionParty(party);
      subscriptionList.add(OutboundSupport.
          getStubbedSubscription(party.getPartyINTTRACompanyId(),
              Integer.getInteger(party.getPartyINTTRACompanyId())));


      party = OutboundSupport.getTransactionParty(
          TestSupport.getRandomNumber().toString(),
          PartyRole.Consignee);
      bookingRequestContract
          .getTransactionParties()
          .add(party);
      enrichedAttributes.addTransactionParty(party);
      subscriptionList.add(OutboundSupport.
          getStubbedSubscription(party.getPartyINTTRACompanyId(),
              Integer.getInteger(party.getPartyINTTRACompanyId())));


      contract = bookingRequestContract;

  }
}