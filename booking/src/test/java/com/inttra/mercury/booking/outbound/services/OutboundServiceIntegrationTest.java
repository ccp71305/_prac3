package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

public class OutboundServiceIntegrationTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetBookingDetail() throws IOException {
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        booker.setNetworkParticipantId(1409);
        carrier.setNetworkParticipantId(1405);

        BookingService bookingService =  getInstance(BookingService.class);

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.WEB);
        BookingResult resRequest = bookingService.request(booker, request, null);
        Assert.assertEquals(BookingDisposition.APPLIED, resRequest.getDisposition());

        String inttraReferenceNumber = resRequest.getBooking().getInttraReferenceNumber();
        ConfirmPendingMessage confirmMessage = TestSupport.getBookingContractFromResource("confirm6.json", ConfirmPendingMessage.class);
        confirmMessage.setInttraReference(inttraReferenceNumber);
        confirmMessage.setChannel(Channel.WEB);
        BookingResult confResult = bookingService.confirm(carrier, confirmMessage, null);
        Assert.assertEquals(BookingDisposition.APPLIED, confResult.getDisposition());

        OutboundService outboundService = getInstance(OutboundServiceImpl.class);
        BookingDetail bookingDetail = outboundService.getBookingDetail(booker, inttraReferenceNumber,1);
        Assert.assertNotNull(bookingDetail);
        Assert.assertEquals(BookingState.REQUEST, bookingDetail.getState());
        Assert.assertNotNull(bookingDetail.getPayload());

    }
}
