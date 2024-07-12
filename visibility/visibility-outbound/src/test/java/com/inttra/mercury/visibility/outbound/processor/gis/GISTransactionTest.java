package com.inttra.mercury.visibility.outbound.processor.gis;

import com.google.common.collect.Sets;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventEnvelopeCode;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.outbound.TestUtil;
import mockit.Expectations;
import mockit.Mocked;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.visibility.outbound.TestUtil.createTransportationLocationGeography;
import static com.inttra.mercury.visibility.outbound.TestUtil.createTransportationLocationWithDetails;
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
    public void excludeNonInttraBookingOnWithMixedBookings() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.sendOnlyInttraBooking.name(), "true");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        Set<MatchedBooking> matchedBookings = Sets.newHashSet(
                MatchedBooking.builder().bookingNumber(TestUtil.carrierRefValue).nonInttraBooking(false).build(),
                MatchedBooking.builder().bookingNumber(TestUtil.carrierRefValue).nonInttraBooking(true).build());
        containerEvent.getEnrichedProperties().setMatchedBookings(matchedBookings);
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
        int expectedLines = 23
                - containerEvent.getContainerEventSubmission().getReferences().size()
                - (int) containerEvent.getEnrichedProperties().getMatchedReferences()
                .stream()
                .filter(reference -> reference.getReferenceType() == ReferenceType.CarrierBookingReference ||
                        reference.getReferenceType() == ReferenceType.ConsigneeReferenceNumber ||
                        reference.getReferenceType() == ReferenceType.ContractPartyReferenceNumber ||
                        reference.getReferenceType() == ReferenceType.ShipperReferenceNumber ||
                        reference.getReferenceType() == ReferenceType.BillOfLadingNumber ||
                        reference.getReferenceType() == ReferenceType.FreightForwarderRefNumber)
                .count();
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 BN")).isEqualTo(1);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 PO")).isEqualTo(1);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 SN")).isEqualTo(3);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 BM")).isEqualTo(0);
    }

    @Test
    public void excludeAllReferences() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTransactionReferences.name(), null);
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String[] result = gisTransaction.build(containerEventOutbound, containerEvent).split("\n");
        int expectedLines = ((containerEvent.getContainerEventSubmission().getReferences().stream().anyMatch(reference -> reference.getReferenceType() == ReferenceType.CarrierBookingReference)) ? 1 : 0) +
                ((containerEvent.getContainerEventSubmission().getReferences().stream().anyMatch(reference -> reference.getReferenceType() == ReferenceType.BillOfLadingNumber)) ? 1 : 0);

        long actualLines = Arrays.stream(result).filter(line -> line.contains("DSTSREF315 BN") || line.contains("DSTSREF315 BM")).count();
        assertEquals(expectedLines, actualLines);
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

    @Test
    public void testTranshipmentPortsWithPreference() {
        ContainerEventOutbound containerEventOutboundEDIFACT =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.EDIFACT);
        testEventWithPreference(containerEventOutboundEDIFACT);

        ContainerEventOutbound containerEventOutboundFF =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.FF);
        testEventWithPreference(containerEventOutboundFF);

        ContainerEventOutbound containerEventOutboundANSI =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.X12);
        testEventWithPreference(containerEventOutboundANSI);

        ContainerEventOutbound containerEventOutboundXML =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.XML);
        testEventWithPreference(containerEventOutboundXML);
    }

    @Test
    public void testTranshipmentPortsWithOutPreference() {
        ContainerEventOutbound containerEventOutboundEDIFACT =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.EDIFACT);
        testEventWithOutPreference(containerEventOutboundEDIFACT);

        ContainerEventOutbound containerEventOutboundFF =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.FF);
        testEventWithOutPreference(containerEventOutboundFF);

        ContainerEventOutbound containerEventOutboundANSI =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.X12);
        testEventWithOutPreference(containerEventOutboundANSI);

        ContainerEventOutbound containerEventOutboundXML =
                TestUtil.createContainerEventOutbound(StatusEventEnvelopeCode.XML);
        testEventWithOutPreference(containerEventOutboundXML);
    }

    private void testEventWithPreference(ContainerEventOutbound containerEventOutbound) {
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(),
                "true");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("USNYC", LocationType.TransshipmentLocation));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);

        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("INCOK", LocationType.TransshipmentLocation));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(2);

        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("USEWR", LocationType.TransshipmentLocation));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(3);

        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("SGSIN", LocationType.TransshipmentLocation));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(4);

        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(),
                "false");
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        if (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()||
                StatusEventEnvelopeCode.FF == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(result).doesNotContain("DTRANLOC31513");
        } else if (StatusEventEnvelopeCode.X12 == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.XML == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(4);
        }
    }

    private void testEventWithOutPreference(ContainerEventOutbound containerEventOutbound) {
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTranshipmentPortsInIFTSTAAndMultipleLocationTypes.name(),
                "false");
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("USTSU", LocationType.PortOfLoad));
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("USEWR", LocationType.TransshipmentLocation));

        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        if (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(result).doesNotContain("DTRANLOC31513");
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.X12 == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.XML == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(2);
        }

        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("INCOK", LocationType.TransshipmentLocation));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        if (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode() ||
                StatusEventEnvelopeCode.FF == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(result).doesNotContain("DTRANLOC31513");
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.X12 == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.XML == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(2);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(2);
        }

        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("DEHAM", LocationType.PortOfDischarge));
        containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().add(createTransportationLocationWithDetails("DEMGN ", LocationType.PortOfDischarge));
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(createTransportationLocationGeography(containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations()));
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        if (StatusEventEnvelopeCode.EDIFACT == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode() ||
                StatusEventEnvelopeCode.FF == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(result).doesNotContain("DTRANLOC31513");
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31511")).isEqualTo(1);
        } else if (StatusEventEnvelopeCode.X12 == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(1);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31511")).isEqualTo(1);

        } else if (StatusEventEnvelopeCode.XML == containerEventOutbound.getGisOutboundDetails().getOutboundEnvelopeCode()) {
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC3159")).isEqualTo(2);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31513")).isEqualTo(2);
            Assertions.assertThat(StringUtils.countMatches(result, "DTRANLOC31511")).isEqualTo(2);
        }
    }

    @Test
    public void testMultipleBLPreference() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeTransactionReferences.name(),""+ReferenceType.CarrierBookingReference.name()+","+ReferenceType.BillOfLadingNumber.name());
        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeMultipleBLReferences.name(),"true");

        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getContainerEventSubmission().getReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL0").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL1").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL2").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL3").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL4").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL5").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL6").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL7").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL8").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL9").build());
        containerEvent.getEnrichedProperties().getMatchedReferences().add(Reference.builder().referenceType(ReferenceType.BillOfLadingNumber).referenceValue("BL10").build());

        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 BM ")).isEqualTo(9);

        containerEventOutbound.getSubscription().getPreferences().put(ContainerEventPreferences.includeMultipleBLReferences.name(),"false");
        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 BM ")).isEqualTo(1);
        Assertions.assertThat(StringUtils.countMatches(result, "DSTSREF315 BM ")).isEqualTo(1);
    }

    @Test
    public void testCarrierAlias() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        new Expectations() {{
            participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
            result = Optional.ofNullable(NetworkParticipant.builder().id(123).build());
            participantService.getAliasForParticipant(123,containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            result = Alias.builder().alias("ABCD Alias").active(true).build();
        }};

        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).doesNotContain("ABCD Alias").contains(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());

        new Expectations() {{
            participantService.getAliasForParticipant(123,containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            result = null;
        }};

        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).doesNotContain("ABCD Alias").contains(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());

        new Expectations() {{
            participantService.getAliasForParticipant(123,containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            result = Alias.builder().alias("ABCD Alias").active(true).prime(true).build();
        }};

        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).contains("ABCD Alias").doesNotContain(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());
    }

    @Test
    public void testLocationAlias() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        new Expectations() {{
            participantService.getByInttraCompanyId(containerEventOutbound.getSubscription().getInttraCompanyId().toString());
            result = Optional.ofNullable(NetworkParticipant.builder().id(123).build());
            participantService.getAliasForParticipant(123,containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getId());
            geographyResolutionService.getAliasByUnlocCodeAndOwner("USNYC",123);
            result = Optional.ofNullable(com.inttra.mercury.visibility.common.networkservices.geography.model.Alias.builder().alias("Location Alias").active(true).build());
        }};

        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).doesNotContain("Location Alia").contains(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());

        new Expectations() {{
            geographyResolutionService.getAliasByUnlocCodeAndOwner("USNYC",123);
            result = Optional.ofNullable(com.inttra.mercury.visibility.common.networkservices.geography.model.Alias.builder().alias("Loc Alias").prime(true).active(true).build());
        }};

        result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).contains("Loc Alias").contains(containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());
    }

    @Test
    public void testCommentsValue() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String testComment = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        containerEvent.getContainerEventSubmission().setComments(List.of(testComment));
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        Assertions.assertThat(result).contains(testComment);
    }
}