package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.*;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.verify;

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
        
        verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
        verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
        verify(cancel).getTransactionParties();
        verify(cancel).setCarrierReferenceNumber(Mockito.isNull());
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
        
        verify(cancel).setInttraReference(Mockito.eq(inttraReferenceNumber));
        verify(cancel, Mockito.atLeastOnce()).getBookingStateValue();
        verify(cancel).getTransactionParties();
        verify(cancel).setCarrierReferenceNumber(Mockito.eq(carrierReferenceNumber));
        Mockito.verifyNoMoreInteractions(cancel);
        
    }


    @Test
    public void testSupplementedReference_fromLatestCarrierAndCustomer() {
        // Prepare
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
            new BRReference(BRReferenceType.BookingNumber, "REQUEST_BN1"),
            new BRReference(BRReferenceType.OutboundBookingAgentRefNumber, "REQUEST_AGE1"),
            new BRReference(BRReferenceType.ContractNumber, "REQUEST_CT1"),
            new BRReference(BRReferenceType.ContractLineItemNumber, "REQUEST_LI1"),
            new BRReference(BRReferenceType.BillOfLadingNumber, "REQUEST_BM1"),
            new BRReference(BRReferenceType.VehicleIdentificationNumber, "REQUEST_AKG1"),
            new BRReference(BRReferenceType.ConsigneeReferenceNumber, "REQUEST_ANT1"),
            new BRReference(BRReferenceType.ShipperReferenceNumber, "REQUEST_SI1"),
            new BRReference(BRReferenceType.FreightForwarderRefNumber, "REQUEST_FF1"),
            new BRReference(BRReferenceType.PurchaseOrderNumber, "REQUEST_ON1"),
            new BRReference(BRReferenceType.ContractPartyReferenceNumber, "REQUEST_AGB1"),
            new BRReference(BRReferenceType.ExportLicenseNumber, "REQUEST_EX1"))
        );
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm1 = new ConfirmPendingMessage();
        confirm1.setBookingState(BookingState.CONFIRM);
        confirm1.setReferences(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "CARRIER_BN1"),
                new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CARRIER_AGE1"),
                new BCReference(BCReferenceType.ContractNumber, "CARRIER_CT1"),
                new BCReference(BCReferenceType.ContractLineItemNumber, "CARRIER_LI1"),
                new BCReference(BCReferenceType.BillOfLadingNumber, "CARRIER_BM1"),
                new BCReference(BCReferenceType.VehicleIdentificationNumber, "CARRIER_AKG1"),
                new BCReference(BCReferenceType.ConsigneeReferenceNumber, "CARRIER_ANT1"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "CARRIER_SI1"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "CARRIER_FF1"),
                new BCReference(BCReferenceType.ContractPartyReferenceNumber, "CARRIER_AGB1"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "CARRIER_ON1"))
        );
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm1);

        BookingRequestContract amend = new BookingRequestContract();
        amend.setBookingState(BookingState.AMEND);
        amend.setReferences(CollectionSupport.list(
            new BRReference(BRReferenceType.FreightForwarderRefNumber, "REQUEST_FF3"))
        );
        BookingDetail detail2 = new BookingDetail();
        detail2.setState(BookingState.AMEND);
        detail2.setPayload(amend);

        ConfirmPendingMessage confirm2 = new ConfirmPendingMessage();
        confirm2.setBookingState(BookingState.CONFIRM);
        confirm2.setReferences(CollectionSupport.list(
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "CARRIER_FF4"))
        );
        BookingDetail detail3 = new BookingDetail();
        detail3.setState(BookingState.CONFIRM);
        detail3.setPayload(confirm2);

        // Run
        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1, detail2, detail3));
        SupplementationUtil.supplementCarrierReferences(confirm2, booking);

        // Check
        List<BCReference> expectedReferences = Arrays.asList(
            new BCReference(BCReferenceType.FreightForwarderRefNumber, "REQUEST_FF3"),
            new BCReference(BCReferenceType.FreightForwarderRefNumber, "CARRIER_FF4")
        );

        Assertions.assertEquals(expectedReferences, confirm2.getReferences());

        Booking booking2 = new Booking();
        booking2.setDetails(CollectionSupport.list(detail0, detail1));
        SupplementationUtil.supplementCarrierReferences(confirm1, booking2);

        // Check
        List<BCReference> expectedReferences2 = Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "CARRIER_BN1"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "REQUEST_SI1"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "REQUEST_FF1"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "REQUEST_ON1"),
                new BCReference(BCReferenceType.ContractPartyReferenceNumber, "REQUEST_AGB1"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "CARRIER_SI1"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "CARRIER_FF1"),
                new BCReference(BCReferenceType.ContractPartyReferenceNumber, "CARRIER_AGB1"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "CARRIER_ON1"),
                new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CARRIER_AGE1"),
                new BCReference(BCReferenceType.ContractNumber, "CARRIER_CT1"),
                new BCReference(BCReferenceType.ContractLineItemNumber, "CARRIER_LI1"),
                new BCReference(BCReferenceType.BillOfLadingNumber, "CARRIER_BM1"),
                new BCReference(BCReferenceType.VehicleIdentificationNumber, "CARRIER_AKG1"),
                new BCReference(BCReferenceType.ConsigneeReferenceNumber, "CARRIER_ANT1")
        );
    }

    @Test
    public void testSupplementedReference_declineContainsOnlyRequiredReferences() {
        // Prepare
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "F1"),
                new BRReference(BRReferenceType.ContractLineItemNumber, "L1"))
        );
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm1 = new ConfirmPendingMessage();
        confirm1.setBookingState(BookingState.CONFIRM);
        confirm1.setReferences(CollectionSupport.list(
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "F2"))
        );
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm1);

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        BookingDetail detail2 = new BookingDetail();
        detail2.setState(BookingState.DECLINE);
        detail2.setPayload(decline);

        // Run
        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1, detail2));
        SupplementationUtil.supplementCarrierReferences(decline, booking);

        // Check - L1 excluded
        List<BCReference> expectedReferences = Arrays.asList(
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "F1"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "F2")
        );

        Assertions.assertEquals(expectedReferences, decline.getReferences());

    }
}
