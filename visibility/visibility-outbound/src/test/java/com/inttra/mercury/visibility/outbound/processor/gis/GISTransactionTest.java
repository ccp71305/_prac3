package com.inttra.mercury.visibility.outbound.processor.gis;

import com.inttra.mercury.subscription.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.outbound.TestUtil;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.visibility.outbound.TestUtil.scac;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GISTransactionTest {
    GISTransaction gisTransaction;
    @Mocked
    private ParticipantService participantService;

    @Mocked
    private GeographyResolutionService geographyResolutionService;

    @Before
    public void setup() {
        gisTransaction = new GISTransaction(participantService, geographyResolutionService);
    }

    @Test
    public void validOutput() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
    }

    @Test
    public void excludeNonInttraBookingOffWithNonInttaBooking() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "false");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().getMatchedBookings().iterator().next().setNonInttraBooking(true);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
    }

    @Test
    public void excludeNonInttraBookingOffWithInttaBooking() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "false");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().getMatchedBookings().iterator().next().setNonInttraBooking(false);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
    }

    @Test
    public void excludeNonInttraBookingOnWithNonInttaBooking() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "true");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().getMatchedBookings().iterator().next().setNonInttraBooking(true);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        assertNull(result);
    }

    @Test
    public void excludeNonInttraBookingOnWithInttaBooking() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "true");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().getMatchedBookings().iterator().next().setNonInttraBooking(false);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
    }

    @Test
    public void noPreferences() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().setPreferences(null);
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        assertNull(result);
    }

    @Test
    public void excludeCarrier() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.excludedCarrierList.name(), scac.toUpperCase() + ",");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        assertNull(result);
    }

    @Test
    public void excludeSealNumbers() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeSealNumbers.name(), "false");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22 - containerEvent.getContainerEventSubmission().getEquipmentDetails().getSealNumbers().size(), transaction.size());
    }

    @Test
    public void includeSpecificReferences() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTransactionReferences.name(), ReferenceType.PurchaseOrderNumber.name());
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        int expectedLines = 22
                - containerEvent.getContainerEventSubmission().getReferences().size()
                - (int) containerEvent.getEnrichedProperties().getMatchedReferences()
                .stream()
                .filter(reference -> {
                    return reference.getReferenceType() == ReferenceType.CarrierBookingReference ||
                            reference.getReferenceType() == ReferenceType.ConsigneeReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.ContractPartyReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.ShipperReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.BillOfLadingNumber ||
                            reference.getReferenceType() == ReferenceType.FreightForwarderRefNumber;
                })
                .count();

        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(expectedLines, transaction.size());
    }

    @Test
    public void excludeAllReferences() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTransactionReferences.name(), null);
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        int expectedLines = 22
                - containerEvent.getContainerEventSubmission().getReferences().size()
                - (int) containerEvent.getEnrichedProperties().getMatchedReferences()
                .stream()
                .filter(reference -> {
                    return reference.getReferenceType() == ReferenceType.CarrierBookingReference ||
                            reference.getReferenceType() == ReferenceType.ConsigneeReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.ContractPartyReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.ShipperReferenceNumber ||
                            reference.getReferenceType() == ReferenceType.BillOfLadingNumber ||
                            reference.getReferenceType() == ReferenceType.PurchaseOrderNumber ||
                            reference.getReferenceType() == ReferenceType.FreightForwarderRefNumber;
                })
                .count();

        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(expectedLines, transaction.size());
    }

    @Test
    public void noTransportDetails() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(null);
        containerEvent.getContainerEventSubmission().setTransportationDetails(null);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(20, transaction.size());
    }

    @Test
    public void transportDetailsNoDates() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()
                .forEach(transportationLocation -> transportationLocation.setTransportationDates(null));
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
        assertTrue(transaction.get(20).startsWith("DTRANLOC3159") &&
                        transaction.get(20).trim().length() == 53);
    }

    @Test
    public void transportDetailsIgnoreDates() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getContainerEventSubmission()
                .getTransportationDetails()
                .getTransportationLocations()
                .iterator()
                .next()
                .getTransportationDates()
                .forEach(transportationDate -> transportationDate.setIgnoreForOutbound(true));
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
        assertTrue(transaction.get(20).startsWith("DTRANLOC3159") &&
                transaction.get(20).trim().length() == 53);
    }
}