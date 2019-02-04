package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.testng.annotations.Test;

public class SupplementationUtilTest {
    
    @Test
    public void testSupplementOutboundContractCancelNoCarrierResponse() {
        
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
        
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);
        detail0.setInttraReferenceNumber(inttraReferenceNumber);

        CancelMessage cancel = Mockito.mock(CancelMessage.class);
        Mockito.when(cancel.getBookingState()).thenReturn(BookingState.CANCEL);
        Mockito.when(cancel.getBookingStateValue()).thenReturn(BookingState.CANCEL);
        BookingDetail detail1 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, cancel, new java.util.Date());
        detail1.setState(BookingState.CANCEL);
        detail1.setPayload(cancel);
        detail1.setInttraReferenceNumber(inttraReferenceNumber);

        Booking booking = new Booking(CollectionSupport.list(detail0, detail1));

        SupplementationUtil.supplementOutboundContract(cancel, booking);
        
        Mockito.verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
        Mockito.verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
        Mockito.verify(cancel).getTransactionParties();
        Mockito.verify(cancel).setCarrierReferenceNumber(Mockito.isNull());
        Mockito.verifyNoMoreInteractions(cancel);
        
    }
    
    @Test
    public void testSupplementOutboundContractCancel() {
        
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
        
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, request, new java.util.Date());
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);
        detail0.setInttraReferenceNumber(inttraReferenceNumber);
        
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setCarrierReferenceNumber(carrierReferenceNumber);
        BookingDetail detail1 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, confirm, new java.util.Date());
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);
        detail1.setInttraReferenceNumber(inttraReferenceNumber);
        detail1.setCarrierReferenceNumber(carrierReferenceNumber);

        CancelMessage cancel = Mockito.mock(CancelMessage.class);
        Mockito.when(cancel.getBookingState()).thenReturn(BookingState.CANCEL);
        Mockito.when(cancel.getBookingStateValue()).thenReturn(BookingState.CANCEL);
        BookingDetail detail2 = new BookingDetail(TestSupport.genRandomString("B"), inttraReferenceNumber, cancel, new java.util.Date());
        detail2.setState(BookingState.CANCEL);
        detail2.setPayload(cancel);
        detail2.setInttraReferenceNumber(inttraReferenceNumber);
        
        Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));

        SupplementationUtil.supplementOutboundContract(cancel, booking);
        
        Mockito.verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
        Mockito.verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
        Mockito.verify(cancel).getTransactionParties();
        Mockito.verify(cancel).setCarrierReferenceNumber(Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(cancel);
        
    }
}
