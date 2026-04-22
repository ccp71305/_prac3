package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    // --- Tests for populateSubscriptionTokens ---

    @Test
    public void testPopulateSubscriptionTokens_allFieldsPopulated() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);
        Action action = Mockito.mock(Action.class);

        when(subscription.getHashKey()).thenReturn("HASH-001");
        when(subscription.getInttraCompanyId()).thenReturn(12345);
        when(subscription.getActions()).thenReturn(Collections.singletonList(action));
        when(action.getActionType()).thenReturn(ActionType.EDI);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-123");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-456");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("HASH-001", result.get(EventGenerator.TOKEN_SUBSCRIPTION));
        Assertions.assertEquals("12345", result.get(EventGenerator.TOKEN_SUBSCRIPTION_COMPANY_ID));
        Assertions.assertEquals("CR-123", result.get(EventGenerator.TOKEN_CARRIER_REF));
        Assertions.assertEquals("IR-456", result.get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER));
        Assertions.assertEquals("EDI", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_nullBooking() {
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-002");
        when(subscription.getInttraCompanyId()).thenReturn(99999);
        when(subscription.getActions()).thenReturn(null);

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(null, subscription);

        Assertions.assertEquals("HASH-002", result.get(EventGenerator.TOKEN_SUBSCRIPTION));
        Assertions.assertEquals("99999", result.get(EventGenerator.TOKEN_SUBSCRIPTION_COMPANY_ID));
        Assertions.assertNull(result.get(EventGenerator.TOKEN_CARRIER_REF));
        Assertions.assertNull(result.get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER));
        Assertions.assertNull(result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_bookingWithBlankCarrierRef() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-003");
        when(subscription.getInttraCompanyId()).thenReturn(100);
        when(subscription.getActions()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn("");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-789");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertNull(result.get(EventGenerator.TOKEN_CARRIER_REF));
        Assertions.assertEquals("IR-789", result.get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER));
    }

    @Test
    public void testPopulateSubscriptionTokens_bookingWithBlankInttraRef() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-004");
        when(subscription.getInttraCompanyId()).thenReturn(200);
        when(subscription.getActions()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-ABC");
        when(booking.getInttraReferenceNumber()).thenReturn("  ");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("CR-ABC", result.get(EventGenerator.TOKEN_CARRIER_REF));
        Assertions.assertNull(result.get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER));
    }

    @Test
    public void testPopulateSubscriptionTokens_bookingWithNullCarrierAndInttraRef() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-005");
        when(subscription.getInttraCompanyId()).thenReturn(300);
        when(subscription.getActions()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn(null);
        when(booking.getInttraReferenceNumber()).thenReturn(null);

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertNull(result.get(EventGenerator.TOKEN_CARRIER_REF));
        Assertions.assertNull(result.get(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER));
    }

    @Test
    public void testPopulateSubscriptionTokens_nullActionsOnSubscription() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-006");
        when(subscription.getInttraCompanyId()).thenReturn(400);
        when(subscription.getActions()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-X");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-X");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertNull(result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_emptyActionsList() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-007");
        when(subscription.getInttraCompanyId()).thenReturn(500);
        when(subscription.getActions()).thenReturn(Collections.emptyList());
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-Y");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-Y");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_actionsWithNullActionType() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);
        Action action = Mockito.mock(Action.class);

        when(subscription.getHashKey()).thenReturn("HASH-008");
        when(subscription.getInttraCompanyId()).thenReturn(600);
        when(subscription.getActions()).thenReturn(Collections.singletonList(action));
        when(action.getActionType()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-Z");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-Z");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_actionsWithNullActionInList() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);

        List<Action> actions = new ArrayList<>();
        actions.add(null);

        when(subscription.getHashKey()).thenReturn("HASH-009");
        when(subscription.getInttraCompanyId()).thenReturn(700);
        when(subscription.getActions()).thenReturn(actions);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-W");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-W");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_multipleActionsJoinedWithComma() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);
        Action action1 = Mockito.mock(Action.class);
        Action action2 = Mockito.mock(Action.class);
        Action action3 = Mockito.mock(Action.class);

        when(subscription.getHashKey()).thenReturn("HASH-010");
        when(subscription.getInttraCompanyId()).thenReturn(800);
        when(subscription.getActions()).thenReturn(Arrays.asList(action1, action2, action3));
        when(action1.getActionType()).thenReturn(ActionType.EDI);
        when(action2.getActionType()).thenReturn(ActionType.EMAIL);
        when(action3.getActionType()).thenReturn(ActionType.WEBHOOK);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-M");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-M");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("EDI, EMAIL, WEBHOOK", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_mixedValidAndNullActions() {
        Booking booking = Mockito.mock(Booking.class);
        Subscription subscription = Mockito.mock(Subscription.class);
        Action validAction = Mockito.mock(Action.class);
        Action nullTypeAction = Mockito.mock(Action.class);

        List<Action> actions = new ArrayList<>();
        actions.add(validAction);
        actions.add(null);
        actions.add(nullTypeAction);

        when(subscription.getHashKey()).thenReturn("HASH-011");
        when(subscription.getInttraCompanyId()).thenReturn(900);
        when(subscription.getActions()).thenReturn(actions);
        when(validAction.getActionType()).thenReturn(ActionType.SQS);
        when(nullTypeAction.getActionType()).thenReturn(null);
        when(booking.getCarrierReferenceNumber()).thenReturn("CR-N");
        when(booking.getInttraReferenceNumber()).thenReturn("IR-N");

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(booking, subscription);

        Assertions.assertEquals("SQS", result.get(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS));
    }

    @Test
    public void testPopulateSubscriptionTokens_alwaysContainsSubscriptionAndCompanyId() {
        Subscription subscription = Mockito.mock(Subscription.class);

        when(subscription.getHashKey()).thenReturn("HASH-012");
        when(subscription.getInttraCompanyId()).thenReturn(1010);
        when(subscription.getActions()).thenReturn(null);

        Map<String, String> result = SupplementationUtil.populateSubscriptionTokens(null, subscription);

        Assertions.assertTrue(result.containsKey(EventGenerator.TOKEN_SUBSCRIPTION));
        Assertions.assertTrue(result.containsKey(EventGenerator.TOKEN_SUBSCRIPTION_COMPANY_ID));
        Assertions.assertEquals(2, result.size());
    }
}
