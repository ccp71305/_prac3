package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PartyNameAddressFormatterIntegrationTest extends AbstractIntegrationTest {
    
    @Test(groups = {"integration"})
    public void testFormatterAddress(){
        User booker = TestSupport.genRandomUser(999999, "BOOKING_USER");
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_USER");
        booker.setNetworkParticipantId(1409);
        carrier.setNetworkParticipantId(1405);
    
        BookingService bookingService =  getInstance(BookingService.class);
    
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request-partynameaddress.json", BookingRequestContract.class);
        request.setChannel(Channel.EDI);
        BookingResult resRequest = bookingService.request(booker, request, null);
    
        String inttraReferenceNumber = resRequest.getBooking().getInttraReferenceNumber();
        assertThat(resRequest.getDisposition()).isEqualTo(BookingDisposition.APPLIED);
    
        OutboundService outboundService = getInstance(OutboundServiceImpl.class);
        BookingDetail bookingDetail = outboundService.getBookingDetail(booker, inttraReferenceNumber,1);
        assertThat(bookingDetail).isNotNull();
        assertThat(bookingDetail.getState()).isEqualTo(BookingState.REQUEST);
    }
}
