package com.inttra.mercury.booking.outbound.custom;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;


public class EdiCustomizationsTest {

    EdiCustomizations ediCustomizations = new EdiCustomizations();


    @Test
    public void testDiageoCustomization() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("000TestShipMentID").build();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertFalse(ediCustomizations.diageoCustomization(confirmPendingMessage,null, Collections.emptyList(), Collections.emptyList()));


        ConfirmPendingMessage confirmPendingMessage1 = new ConfirmPendingMessage();
        BCReference shipmentID2 = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("TestShipMentID").build();
        confirmPendingMessage1.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage1.setReferences(Collections.singletonList(shipmentID2));

        Assert.assertTrue(ediCustomizations.diageoCustomization(confirmPendingMessage1,null, Collections.emptyList(), Collections.emptyList()));
    }
}
