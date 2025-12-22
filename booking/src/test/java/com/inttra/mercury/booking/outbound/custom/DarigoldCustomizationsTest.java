package com.inttra.mercury.booking.outbound.custom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;

/**
* Comprehensive unit tests for Darigold customization in EdiCustomizations class.
* Tests the dariGoldCustomization method with various scenarios.
*/
public class DarigoldCustomizationsTest {
    
    private EdiCustomizations ediCustomizations;
    
    @BeforeEach
    public void setUp() {
        ediCustomizations = new EdiCustomizations();
    }

    
    @Test
    public void testDariGoldCustomization_NoSplitTransaction() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.PENDING);
        BCReference ref1 = new BCReference(BCReferenceType.ShipperReferenceNumber, "REF123");
        contract.setReferences(Arrays.asList(ref1));
        contract.setSplit(false);
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_HasSplitTransactionViaMethod() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.PENDING);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(true);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertFalse(result);
    }
    
    @Test
    public void testDariGoldCustomization_HasCarrierSourceBookingNumber() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        BCReference ref1 = new BCReference(BCReferenceType.CarrierSourceBookingNumber, "SPLIT123");
        contract.setReferences(Arrays.asList(ref1));
        contract.setSplit(false);
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertFalse(result);
    }
    
    @Test
    public void testDariGoldCustomization_CarrierSourceBookingNumberEmptyValue() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        BCReference ref1 = new BCReference(BCReferenceType.CarrierSourceBookingNumber, "");
        contract.setReferences(Arrays.asList(ref1));
        contract.setSplit(false);
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_CarrierSourceBookingNumberNullValue() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        BCReference ref1 = new BCReference(BCReferenceType.CarrierSourceBookingNumber, null);
        contract.setReferences(Arrays.asList(ref1));
        contract.setSplit(false);
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_MultipleReferences() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        BCReference ref1 = new BCReference(BCReferenceType.ShipmentID, "SHIP123");
        BCReference ref2 = new BCReference(BCReferenceType.BookingNumber, "DOC456");
        contract.setReferences(Arrays.asList(ref1, ref2));
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_EmptyTransactionReferences() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_NonCarrierStatus() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_BothSplitChecksActivated() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        BCReference ref1 = new BCReference(BCReferenceType.CarrierSourceBookingNumber, "SPLIT123");
        contract.setReferences(Arrays.asList(ref1));
        contract.setSplit(true);
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertFalse(result);
    }
    
    
    @Test
    public void testDariGoldCustomization_PendingState() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.PENDING);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_ReplaceState() {
        DeclineReplaceMessage contract = new DeclineReplaceMessage();
        contract.setBookingState(BookingState.REPLACE);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    @Test
    public void testDariGoldCustomization_DeclinedState() {
        DeclineReplaceMessage contract = new DeclineReplaceMessage();
        contract.setBookingState(BookingState.DECLINE);
        contract.setReferences(Collections.emptyList());
        contract.setSplit(false);
        
        boolean result = ediCustomizations.dariGoldCustomization(contract, "SCAC123", Collections.emptyList(), Collections.emptyList());
        assertTrue(result);
    }
    
    private Leg buildLeg(TransportStageType stage, String countryName) {
        return Leg.builder()
        .stage(stage)
        .startLocation(Location.builder()
        .country(Country.builder().countryName(countryName).build())
        .build())
        .build();
    }
    
    @Test
    public void testDariGoldCustomization_NoMainCarriage() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setTransportLegs(new LinkedList<>(Collections.singletonList(
            buildLeg(TransportStageType.PreCarriage, "USA")
        )));
        
        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());
        
        // Assert no changes or specific expected behavior
        assertThat(contract.getTransportLegs().size()).isEqualTo(1);
    }
    
    @Test
    public void testDariGoldCustomization_OneMainCarriage() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setTransportLegs(new LinkedList<>(Collections.singletonList(
            buildLeg(TransportStageType.MainCarriage, "USA")
        )));
        
        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());
        
        // Assert expected behavior for one main carriage
        assertThat(contract.getTransportLegs().size()).isEqualTo(1);
        assertThat(contract.getTransportLegs().get(0).getStage()).isEqualTo(TransportStageType.MainCarriage);
    }
    
    @Test
    public void testDariGoldCustomization_MultipleMainCarriage() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setTransportLegs(new LinkedList<>(Arrays.asList(
            buildLeg(TransportStageType.OnCarriage, "USA"),
            buildLeg(TransportStageType.PreCarriage, "IN"),
            buildLeg(TransportStageType.MainCarriage, "USA"),
            buildLeg(TransportStageType.MainCarriage, "CAN")
        )));
        
        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());
        
        // Assert expected behavior for multiple main carriage legs
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.MainCarriage).count()).isEqualTo(1);
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.PreCarriage).count()).isEqualTo(1);
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.OnCarriage).count()).isEqualTo(1);
        
    }
    
    @Test
    public void testDariGoldCustomization_NullOrEmptyLegs() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setTransportLegs(null);
        
        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());
        
        // Should handle null gracefully
        assertThat(contract.getTransportLegs()).isNull();
    }

    //Negative tests

     @Test
    public void testDariGoldCustomization_NotCarrierStatus() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setTransportLegs(new LinkedList<>(Arrays.asList(
            buildLeg(TransportStageType.OnCarriage, "USA"),
            buildLeg(TransportStageType.PreCarriage, "IN"),
            buildLeg(TransportStageType.MainCarriage, "USA"),
            buildLeg(TransportStageType.MainCarriage, "CAN")
        )));
        
        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());
        
        // Assert expected behavior for multiple main carriage legs
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.MainCarriage).count()).isEqualTo(2);
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.PreCarriage).count()).isEqualTo(1);
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.OnCarriage).count()).isEqualTo(1);
   
    }

    @Test
    public void testDariGoldCustomization_NoMainCarriage_Neg() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setTransportLegs(new LinkedList<>(Collections.singletonList(
                buildLeg(TransportStageType.PreCarriage, "USA")
        )));

        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());

        // Assert no changes or specific expected behavior
        assertThat(contract.getTransportLegs().size()).isEqualTo(1);
    }

    @Test
    public void testDariGoldCustomization_OneMainCarriage_Neg() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setTransportLegs(new LinkedList<>(Collections.singletonList(
                buildLeg(TransportStageType.MainCarriage, "USA")
        )));

        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());

        // Assert expected behavior for one main carriage
        assertThat(contract.getTransportLegs().size()).isEqualTo(1);
        assertThat(contract.getTransportLegs().get(0).getStage()).isEqualTo(TransportStageType.MainCarriage);
    }

    @Test
    public void testDariGoldCustomization_MultipleMainCarriage_Neg() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setTransportLegs(new LinkedList<>(Arrays.asList(
                buildLeg(TransportStageType.MainCarriage, "USA"),
                buildLeg(TransportStageType.MainCarriage, "CAN")
        )));

        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());

        // Assert expected behavior for multiple main carriage legs
        assertThat(contract.getTransportLegs().stream().filter(l -> l.getStage() == TransportStageType.MainCarriage).count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    public void testDariGoldCustomization_NullOrEmptyLegs_Neg() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setTransportLegs(null);

        ediCustomizations.dariGoldCustomization(contract, null, Collections.emptyList(), Collections.emptyList());

        // Should handle null gracefully
        assertThat(contract.getTransportLegs()).isNull();
    }
}
