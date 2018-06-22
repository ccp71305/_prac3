package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.outbound.model.SubscriptionParty;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import java.io.IOException;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OutboundServiceIntegrationTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetBookingDetail() throws IOException {
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        booker.setNetworkParticipantId(1409);
        carrier.setNetworkParticipantId(1405);

        BookingService bookingService =  getInstance(BookingService.class);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        BookingResult resRequest = bookingService.request(booker, request, Channel.WEB, null);
        Assert.assertEquals(BookingDisposition.APPLIED, resRequest.getDisposition());

        String inttraReferenceNumber = resRequest.getBooking().getInttraReferenceNumber();
        ConfirmPendingMessage confirmMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        confirmMessage.setInttraReference(inttraReferenceNumber);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, Channel.WEB, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

        OutboundService outboundService = getInstance(OutboundServiceImpl.class);
        BookingDetail bookingDetail = outboundService.getBookingDetail(booker, inttraReferenceNumber,1);
        Assert.assertNotNull(bookingDetail);
        Assert.assertEquals(BookingState.REQUEST, bookingDetail.getState());
        Assert.assertNotNull(bookingDetail.getPayload());

    }

    @Test(groups = {"integration"})
    public void testForNumberofSubscriptionParties() throws IOException {
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        booker.setNetworkParticipantId(1409);
        carrier.setNetworkParticipantId(1405);

        BookingService bookingService =  getInstance(BookingService.class);
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        ConfirmPendingMessage pending = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);

        BookingResult bookingResult = null;
        bookingResult = bookingService.request(booker, request, Channel.WEB, null);
        Assert.assertEquals(BookingDisposition.APPLIED, bookingResult.getDisposition());

        String inttraReferenceNumber = bookingResult.getBooking().getInttraReferenceNumber();
        pending.setInttraReference(inttraReferenceNumber);
        confirm.setInttraReference(inttraReferenceNumber);

        bookingResult = bookingService.pending(carrier, pending, Channel.WEB, null);
        Assert.assertEquals(BookingDisposition.APPLIED, bookingResult.getDisposition());

        bookingResult = bookingService.confirm(carrier, confirm, Channel.WEB, null);
        Assert.assertEquals(BookingDisposition.APPLIED, bookingResult.getDisposition());

        List<SubscriptionParty> subscriptionPartyList = ServiceHelper.getPartiesForSubscription(bookingResult.getBooking());
        Assert.assertNotNull(subscriptionPartyList);
        Assert.assertEquals(subscriptionPartyList.size(),3);
    }
}
