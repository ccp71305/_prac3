package com.inttra.mercury.cargo.visibility.util;

import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.CWTransportMode;
import com.e2open.watermill.proto.logistics.CargowiseSubscription;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.e2open.watermill.proto.logistics.MessageType;
import com.e2open.watermill.proto.logistics.SubscriptionMessage;
import com.e2open.watermill.proto.logistics.TransportLeg;
import com.e2open.watermill.proto.logistics.TransportType;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.ClientType;
import com.inttra.mercury.cargo.visibility.model.Location;
import com.inttra.mercury.cargo.visibility.model.LocationDate;
import com.inttra.mercury.cargo.visibility.model.LocationDateType;
import com.inttra.mercury.cargo.visibility.model.Reference;
import com.inttra.mercury.cargo.visibility.model.ReferenceType;
import com.inttra.mercury.cargo.visibility.model.TransportModeType;
import com.inttra.mercury.cargo.visibility.model.SubscriptionState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransformationHelperTest {

    private CargoVisibilitySubscription createCompleteSubscription() {
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));
        transportLegs.add(createTransportLeg("2", "VESSEL_TWO", "IMO456", "GBLON", "DEHAM",
                LocalDateTime.of(2025, 12, 21, 8, 0),
                LocalDateTime.of(2025, 12, 30, 12, 0)));

        return CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .transportLegs(transportLegs)
                .build();
    }

    private com.inttra.mercury.cargo.visibility.model.TransportLeg createTransportLeg(
            String sequenceNumber, String vesselName, String conveyanceNumber,
            String originUnloc, String destinationUnloc,
            LocalDateTime etd, LocalDateTime eta) {

        LocationDate etdDate = createLocationDate(LocationDateType.EstimatedDepartureDate, etd);
        LocationDate etaDate = createLocationDate(LocationDateType.EstimatedArrivalDate, eta);

        Location startLocation = Location.builder()
                .identifierValue(originUnloc)
                .locationDates(List.of(etdDate))
                .build();

        Location endLocation = Location.builder()
                .identifierValue(destinationUnloc)
                .locationDates(List.of(etaDate))
                .build();

        return com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                .sequenceNumber(sequenceNumber)
                .vesselName(vesselName)
                .mode(TransportModeType.MaritimeTransport)
                .conveyanceNumber(conveyanceNumber)
                .startLocation(startLocation)
                .endLocation(endLocation)
                .build();
    }

    private LocationDate createLocationDate(LocationDateType type, LocalDateTime dateTime) {
        return new LocationDate() {
            @Override
            public LocationDateType getType() {
                return type;
            }

            @Override
            public LocalDateTime getLocalDateTime() {
                return dateTime;
            }
        };
    }

    @Test
    @DisplayName("Should build complete subscription request with all fields")
    void shouldBuildCompleteSubscriptionRequest() {
        // Given
        CargoVisibilitySubscription subscription = createCompleteSubscription();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());

        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        assertNotNull(visibilitySubscription);

        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("TEST_CARRIER", message.getCarrierName());
        assertEquals("SCAC", message.getCarrierCode());
        assertEquals("hash-key-123", message.getClientReference());
        assertEquals(TransportType.TRANSPORT_TYPE_SEA, message.getTransportType());

        assertEquals(1, message.getReferencesCount());
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());
        assertEquals("BKG12345", message.getReferences(0).getReferenceValue());

        assertEquals(2, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should build subscription request without transport legs")
    void shouldBuildSubscriptionRequestWithoutTransportLegs() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .transportLegs(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(0, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should build subscription request with empty transport legs list")
    void shouldBuildSubscriptionRequestWithEmptyTransportLegsList() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .transportLegs(Collections.emptyList())
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(0, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should build DateTime from LocalDateTime")
    void shouldBuildDateTimeFromLocalDateTime() {
        // Given
        LocalDateTime localDateTime = LocalDateTime.of(2025, 12, 10, 14, 30, 45);

        // When
        com.e2open.watermill.proto.common.LocalDateTime result =
                TransformationHelper.buildDateTime(localDateTime);

        // Then
        assertNotNull(result);
        assertEquals(10, result.getDay());
        assertEquals(12, result.getMonth());
        assertEquals(2025, result.getYear());
        assertEquals(14, result.getHour());
        assertEquals(30, result.getMinute());
        assertEquals(45, result.getSecond());
    }

    @Test
    @DisplayName("Should return default instance when LocalDateTime is null")
    void shouldReturnDefaultInstanceWhenLocalDateTimeIsNull() {
        // When
        com.e2open.watermill.proto.common.LocalDateTime result =
                TransformationHelper.buildDateTime(null);

        // Then
        assertNotNull(result);
        assertEquals(com.e2open.watermill.proto.common.LocalDateTime.getDefaultInstance(), result);
    }

    @Test
    @DisplayName("Should handle edge case dates")
    void shouldHandleEdgeCaseDates() {
        // Given - First day of year
        LocalDateTime firstDay = LocalDateTime.of(2025, 1, 1, 0, 0, 0);

        // When
        com.e2open.watermill.proto.common.LocalDateTime result =
                TransformationHelper.buildDateTime(firstDay);

        // Then
        assertEquals(1, result.getDay());
        assertEquals(1, result.getMonth());
        assertEquals(2025, result.getYear());
        assertEquals(0, result.getHour());
        assertEquals(0, result.getMinute());
        assertEquals(0, result.getSecond());
    }

    @Test
    @DisplayName("Should handle leap year date")
    void shouldHandleLeapYearDate() {
        // Given - Leap year date
        LocalDateTime leapDay = LocalDateTime.of(2024, 2, 29, 23, 59, 59);

        // When
        com.e2open.watermill.proto.common.LocalDateTime result =
                TransformationHelper.buildDateTime(leapDay);

        // Then
        assertEquals(29, result.getDay());
        assertEquals(2, result.getMonth());
        assertEquals(2024, result.getYear());
        assertEquals(23, result.getHour());
        assertEquals(59, result.getMinute());
        assertEquals(59, result.getSecond());
    }

    @Test
    @DisplayName("Should build transport legs with complete data")
    void shouldBuildTransportLegsWithCompleteData() {
        // Given
        CargoVisibilitySubscription subscription = createCompleteSubscription();
        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(2, message.getTransportLegsCount());

        TransportLeg firstLeg = message.getTransportLegs(0);
        assertEquals("1", firstLeg.getSequence());
        assertEquals(CWTransportMode.CWTRANSPORT_MODE_SEA, firstLeg.getTransportMode());
        assertEquals("VESSEL_ONE", firstLeg.getVesselName());
        assertEquals("IMO123", firstLeg.getVoyageNumber());
        assertEquals("IMO123", firstLeg.getImoNumber());
        assertEquals("USNYC", firstLeg.getOriginUnloc());
        assertEquals("GBLON", firstLeg.getDestinationUnloc());
        assertTrue(firstLeg.hasEstimatedDepartureDate());
        assertTrue(firstLeg.hasEstimatedArrivalDate());
    }

    @Test
    @DisplayName("Should handle null transport legs")
    void shouldHandleNullTransportLegs() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(null)
                .build();
        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(0, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should handle empty transport legs list")
    void shouldHandleEmptyTransportLegsList() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(Collections.emptyList())
                .build();
        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(0, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should build transport leg without location dates")
    void shouldBuildTransportLegWithoutLocationDates() {
        // Given
        Location startLocation = Location.builder()
                .identifierValue("USNYC")
                .locationDates(null)
                .build();

        Location endLocation = Location.builder()
                .identifierValue("GBLON")
                .locationDates(null)
                .build();

        com.inttra.mercury.cargo.visibility.model.TransportLeg transportLeg =
                com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                        .sequenceNumber("1")
                        .vesselName("VESSEL_ONE")
                        .conveyanceNumber("IMO123")
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(List.of(transportLeg))
                .build();

        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(1, message.getTransportLegsCount());
        TransportLeg leg = message.getTransportLegs(0);
        assertFalse(leg.hasEstimatedDepartureDate());
        assertFalse(leg.hasEstimatedArrivalDate());
    }

    @Test
    @DisplayName("Should build transport leg with empty location dates")
    void shouldBuildTransportLegWithEmptyLocationDates() {
        // Given
        Location startLocation = Location.builder()
                .identifierValue("USNYC")
                .locationDates(Collections.emptyList())
                .build();

        Location endLocation = Location.builder()
                .identifierValue("GBLON")
                .locationDates(Collections.emptyList())
                .build();

        com.inttra.mercury.cargo.visibility.model.TransportLeg transportLeg =
                com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                        .sequenceNumber("1")
                        .vesselName("VESSEL_ONE")
                        .conveyanceNumber("IMO123")
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(List.of(transportLeg))
                .build();

        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(1, message.getTransportLegsCount());
        TransportLeg leg = message.getTransportLegs(0);
        assertFalse(leg.hasEstimatedDepartureDate());
        assertFalse(leg.hasEstimatedArrivalDate());
    }

    @Test
    @DisplayName("Should build transport leg with only ETD")
    void shouldBuildTransportLegWithOnlyETD() {
        // Given
        LocationDate etdDate = createLocationDate(LocationDateType.EstimatedDepartureDate,
                LocalDateTime.of(2025, 12, 10, 10, 0));

        Location startLocation = Location.builder()
                .identifierValue("USNYC")
                .locationDates(List.of(etdDate))
                .build();

        Location endLocation = Location.builder()
                .identifierValue("GBLON")
                .locationDates(Collections.emptyList())
                .build();

        com.inttra.mercury.cargo.visibility.model.TransportLeg transportLeg =
                com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                        .sequenceNumber("1")
                        .vesselName("VESSEL_ONE")
                        .conveyanceNumber("IMO123")
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(List.of(transportLeg))
                .build();

        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        TransportLeg leg = message.getTransportLegs(0);
        assertTrue(leg.hasEstimatedDepartureDate());
        assertFalse(leg.hasEstimatedArrivalDate());
    }

    @Test
    @DisplayName("Should build transport leg with only ETA")
    void shouldBuildTransportLegWithOnlyETA() {
        // Given
        LocationDate etaDate = createLocationDate(LocationDateType.EstimatedArrivalDate,
                LocalDateTime.of(2025, 12, 20, 15, 0));

        Location startLocation = Location.builder()
                .identifierValue("USNYC")
                .locationDates(Collections.emptyList())
                .build();

        Location endLocation = Location.builder()
                .identifierValue("GBLON")
                .locationDates(List.of(etaDate))
                .build();

        com.inttra.mercury.cargo.visibility.model.TransportLeg transportLeg =
                com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                        .sequenceNumber("1")
                        .vesselName("VESSEL_ONE")
                        .conveyanceNumber("IMO123")
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(List.of(transportLeg))
                .build();

        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        TransportLeg leg = message.getTransportLegs(0);
        assertFalse(leg.hasEstimatedDepartureDate());
        assertTrue(leg.hasEstimatedArrivalDate());
    }

    @Test
    @DisplayName("Should filter correct date types from multiple location dates")
    void shouldFilterCorrectDateTypesFromMultipleLocationDates() {
        // Given
        LocationDate etdDate = createLocationDate(LocationDateType.EstimatedDepartureDate,
                LocalDateTime.of(2025, 12, 10, 10, 0));
        LocationDate closingDate = createLocationDate(LocationDateType.ClosingDate,
                LocalDateTime.of(2025, 12, 9, 8, 0));

        LocationDate etaDate = createLocationDate(LocationDateType.EstimatedArrivalDate,
                LocalDateTime.of(2025, 12, 20, 15, 0));
        LocationDate amsDate = createLocationDate(LocationDateType.AMSFilingDueDate,
                LocalDateTime.of(2025, 12, 19, 12, 0));

        Location startLocation = Location.builder()
                .identifierValue("USNYC")
                .locationDates(List.of(etdDate, closingDate))
                .build();

        Location endLocation = Location.builder()
                .identifierValue("GBLON")
                .locationDates(List.of(etaDate, amsDate))
                .build();

        com.inttra.mercury.cargo.visibility.model.TransportLeg transportLeg =
                com.inttra.mercury.cargo.visibility.model.TransportLeg.builder()
                        .sequenceNumber("1")
                        .vesselName("VESSEL_ONE")
                        .conveyanceNumber("IMO123")
                        .startLocation(startLocation)
                        .endLocation(endLocation)
                        .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .transportLegs(List.of(transportLeg))
                .build();

        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        TransportLeg leg = message.getTransportLegs(0);
        assertTrue(leg.hasEstimatedDepartureDate());
        assertTrue(leg.hasEstimatedArrivalDate());
        assertEquals(10, leg.getEstimatedDepartureDate().getDay());
        assertEquals(20, leg.getEstimatedArrivalDate().getDay());
    }

    @Test
    @DisplayName("Should handle multiple transport legs")
    void shouldHandleMultipleTransportLegs() {
        // Given
        CargoVisibilitySubscription subscription = createCompleteSubscription();
        SubscriptionMessage.Builder messageBuilder = SubscriptionMessage.newBuilder();

        // When
        TransformationHelper.buildTransportLegs(subscription, messageBuilder);

        // Then
        SubscriptionMessage message = messageBuilder.build();
        assertEquals(2, message.getTransportLegsCount());
        assertEquals("1", message.getTransportLegs(0).getSequence());
        assertEquals("2", message.getTransportLegs(1).getSequence());
    }

    @Test
    @DisplayName("Should populate single BL reference number")
    void shouldPopulateSingleBLReferenceNumber() {
        // Given
        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .references(List.of(blReference))
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());

        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Should have 2 references: 1 booking + 1 BL
        assertEquals(2, message.getReferencesCount());

        // First reference should be booking number
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());
        assertEquals("BKG12345", message.getReferences(0).getReferenceValue());

        // Second reference should be BL number
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(1).getReferenceType());
        assertEquals("BL123456", message.getReferences(1).getReferenceValue());
    }

    @Test
    @DisplayName("Should populate multiple BL reference numbers")
    void shouldPopulateMultipleBLReferenceNumbers() {
        // Given
        Reference blReference1 = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        Reference blReference2 = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL789012")
                .build();

        Reference blReference3 = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL345678")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .references(List.of(blReference1, blReference2, blReference3))
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Should have 4 references: 1 booking + 3 BL
        assertEquals(4, message.getReferencesCount());

        // First reference should be booking number
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());
        assertEquals("BKG12345", message.getReferences(0).getReferenceValue());

        // Next 3 references should be BL numbers
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(1).getReferenceType());
        assertEquals("BL123456", message.getReferences(1).getReferenceValue());

        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(2).getReferenceType());
        assertEquals("BL789012", message.getReferences(2).getReferenceValue());

        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(3).getReferenceType());
        assertEquals("BL345678", message.getReferences(3).getReferenceValue());
    }

    @Test
    @DisplayName("Should handle no BL reference numbers when references is null")
    void shouldHandleNoBLReferenceNumbersWhenReferencesIsNull() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .references(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Should have only 1 reference: booking number
        assertEquals(1, message.getReferencesCount());
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());
        assertEquals("BKG12345", message.getReferences(0).getReferenceValue());
    }

    @Test
    @DisplayName("Should handle no BL reference numbers when references is empty")
    void shouldHandleNoBLReferenceNumbersWhenReferencesIsEmpty() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .references(Collections.emptyList())
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Should have only 1 reference: booking number
        assertEquals(1, message.getReferencesCount());
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());
        assertEquals("BKG12345", message.getReferences(0).getReferenceValue());
    }

    @Test
    @DisplayName("Should filter only BL reference numbers from mixed references")
    void shouldFilterOnlyBLReferenceNumbersFromMixedReferences() {
        // Given
        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        Reference contractReference = Reference.builder()
                .referenceType(ReferenceType.ContractNumber)
                .referenceValue("CONTRACT789")
                .build();

        Reference consigneeReference = Reference.builder()
                .referenceType(ReferenceType.ConsigneeReferenceNumber)
                .referenceValue("CONSIGNEE456")
                .build();

        Reference anotherBlReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL999999")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .references(List.of(blReference, contractReference, consigneeReference, anotherBlReference))
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Should have 3 references: 1 booking + 2 BL (filtered from 4 total references)
        assertEquals(3, message.getReferencesCount());

        // First reference should be booking number
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_CARRIER_BOOKING_NUMBER,
                message.getReferences(0).getReferenceType());

        // Next 2 references should be BL numbers only
        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(1).getReferenceType());
        assertEquals("BL123456", message.getReferences(1).getReferenceValue());

        assertEquals(CWReferenceType.CWREFERENCE_TYPE_BILL_OF_LADING_NUMBER,
                message.getReferences(2).getReferenceType());
        assertEquals("BL999999", message.getReferences(2).getReferenceValue());
    }

    @Test
    @DisplayName("Should map all ServiceType combinations to correct ContainerModeType")
    void shouldMapAllServiceTypeCombinationsToContainerModeType() {
        // Test case 1: ServiceType.FCLLCL contains both "FCL" and "LCL" -> LCL takes precedence (checked first)
        testServiceTypeMapping(com.inttra.mercury.cargo.visibility.model.ServiceType.FCLLCL.name(),
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_LCL);

        // Test case 2: ServiceType.FCLFCL contains "FCL" but not just "LCL" -> CONTAINER_MODE_TYPE_FCL
        testServiceTypeMapping(com.inttra.mercury.cargo.visibility.model.ServiceType.FCLFCL.name(),
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_FCL);

        // Test case 3: ServiceType.LCL contains "LCL" -> CONTAINER_MODE_TYPE_LCL
        testServiceTypeMapping(com.inttra.mercury.cargo.visibility.model.ServiceType.LCL.name(),
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_LCL);

        // Test case 4: ServiceType.FCL contains "FCL" -> CONTAINER_MODE_TYPE_FCL
        testServiceTypeMapping(com.inttra.mercury.cargo.visibility.model.ServiceType.FCL.name(),
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_FCL);

        // Test case 5: ServiceType is null -> ContainerMode not set (default/unspecified)
        CargoVisibilitySubscription subscriptionWithNullServiceType = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .serviceType(null)
                .build();

        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscriptionWithNullServiceType);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();

        // When serviceType is null, containerMode should not be set (default/unspecified)
        assertEquals(com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED,
                message.getContainerMode(), "Null serviceType should result in UNSPECIFIED ContainerMode");

        // Test case 6: Empty string -> UNSPECIFIED (fails the isEmpty check)
        testServiceTypeMapping("",
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED);

        // Test case 7: Whitespace only -> UNSPECIFIED (fails the trim().isEmpty() check)
        testServiceTypeMapping("   ",
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED);

        // Test case 8: Random string not containing LCL or FCL -> UNSPECIFIED
        testServiceTypeMapping("AIR",
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED);
        testServiceTypeMapping("UNKNOWN",
                com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_UNSPECIFIED);
    }

    private void testServiceTypeMapping(String serviceType, com.e2open.watermill.proto.logistics.ContainerModeType expectedContainerMode) {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .serviceType(serviceType)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request, "Request should not be null for serviceType: " + serviceType);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(expectedContainerMode, message.getContainerMode(),
                String.format("ServiceType '%s' should map to %s", serviceType, expectedContainerMode));
    }

    @Test
    @DisplayName("Should produce unique createdDate timestamps for rapid successive calls")
    void shouldProduceUniqueCreatedDateTimestampsForRapidSuccessiveCalls() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .build();

        int batchSize = 50;
        Set<String> uniqueTimestamps = new HashSet<>();

        // When - simulate rapid batch processing
        for (int i = 0; i < batchSize; i++) {
            INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);
            com.google.protobuf.Timestamp createdDate = request.getUpserts(0).getCreatedDate();
            String timestampKey = createdDate.getSeconds() + ":" + createdDate.getNanos();
            uniqueTimestamps.add(timestampKey);
        }

        // Then - all timestamps must be unique (no duplicate offsets)
        assertEquals(batchSize, uniqueTimestamps.size(),
                "All " + batchSize + " messages should have unique createdDate timestamps, but found only " + uniqueTimestamps.size() + " unique values");
    }

    @Test
    @DisplayName("Should produce monotonically increasing createdDate nanos for same-second calls")
    void shouldProduceMonotonicallyIncreasingNanos() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .build();

        // When - two rapid successive calls
        INTTRACWSubscriptionRequestChangeEvent request1 = TransformationHelper.buildSubscriptionRequest(subscription);
        INTTRACWSubscriptionRequestChangeEvent request2 = TransformationHelper.buildSubscriptionRequest(subscription);

        com.google.protobuf.Timestamp ts1 = request1.getUpserts(0).getCreatedDate();
        com.google.protobuf.Timestamp ts2 = request2.getUpserts(0).getCreatedDate();

        // Then - second timestamp should not be less than first
        long totalNanos1 = ts1.getSeconds() * 1_000_000_000L + ts1.getNanos();
        long totalNanos2 = ts2.getSeconds() * 1_000_000_000L + ts2.getNanos();
        assertTrue(totalNanos2 > totalNanos1,
                "Second call's timestamp (" + totalNanos2 + ") should be greater than first (" + totalNanos1 + ")");
    }

    @Test
    @DisplayName("Should map sourceType to SOURCE_TYPE_INTTRA when type is INTTRA")
    void shouldMapSourceTypeToINTTRAWhenTypeIsINTTRA() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA,
                message.getSourceType(),
                "SubscriptionSource.INTTRA should map to SOURCE_TYPE_INTTRA");
    }

    @Test
    @DisplayName("Should map sourceType to SOURCE_TYPE_CUSTOMER when type is CUSTOMER")
    void shouldMapSourceTypeToCustomerWhenTypeIsCustomer() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_CUSTOMER,
                message.getSourceType(),
                "SubscriptionSource.CUSTOMER should map to SOURCE_TYPE_CUSTOMER");
    }

    @Test
    @DisplayName("Should map sourceType to SOURCE_TYPE_UNSPECIFIED when type is null")
    void shouldMapSourceTypeToUnspecifiedWhenTypeIsNull() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_UNSPECIFIED,
                message.getSourceType(),
                "Null type should map to SOURCE_TYPE_UNSPECIFIED");
    }

    @Test
    @DisplayName("Should populate sourceType with INTTRA along with all other fields")
    void shouldPopulateSourceTypeINTTRAWithAllOtherFields() {
        // Given
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .serviceType("FCL")
                .references(List.of(blReference))
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Verify sourceType is populated correctly
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA,
                message.getSourceType());

        // Verify other fields are also present
        assertEquals("TEST_CARRIER", message.getCarrierName());
        assertEquals("SCAC", message.getCarrierCode());
        assertEquals("hash-key-123", message.getClientReference());
        assertEquals(TransportType.TRANSPORT_TYPE_SEA, message.getTransportType());
        assertEquals(2, message.getReferencesCount()); // 1 booking + 1 BL
        assertEquals(1, message.getTransportLegsCount());
        assertEquals(com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_FCL,
                message.getContainerMode());
    }

    @Test
    @DisplayName("Should populate sourceType with CUSTOMER along with all other fields")
    void shouldPopulateSourceTypeCustomerWithAllOtherFields() {
        // Given
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL789012")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("CUSTOMER_CARRIER")
                .carrierScac("CUST")
                .hashKey("customer-hash-456")
                .carrierBookingNumber("CUST-BKG-678")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .serviceType("LCL")
                .references(List.of(blReference))
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Verify sourceType is populated correctly
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_CUSTOMER,
                message.getSourceType());

        // Verify other fields are also present
        assertEquals("CUSTOMER_CARRIER", message.getCarrierName());
        assertEquals("CUST", message.getCarrierCode());
        assertEquals("customer-hash-456", message.getClientReference());
        assertEquals(TransportType.TRANSPORT_TYPE_SEA, message.getTransportType());
        assertEquals(2, message.getReferencesCount()); // 1 booking + 1 BL
        assertEquals(1, message.getTransportLegsCount());
        assertEquals(com.e2open.watermill.proto.logistics.ContainerModeType.CONTAINER_MODE_TYPE_LCL,
                message.getContainerMode());
    }

    @Test
    @DisplayName("Should always populate sourceType in minimal subscription with INTTRA")
    void shouldAlwaysPopulateSourceTypeInMinimalSubscriptionWithINTTRA() {
        // Given - minimal subscription with only type field
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA,
                message.getSourceType(),
                "sourceType should be populated even when other fields are null");
    }

    @Test
    @DisplayName("Should always populate sourceType in minimal subscription with CUSTOMER")
    void shouldAlwaysPopulateSourceTypeInMinimalSubscriptionWithCustomer() {
        // Given - minimal subscription with only type field
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_CUSTOMER,
                message.getSourceType(),
                "sourceType should be populated even when other fields are null");
    }

    @Test
    @DisplayName("Should always populate sourceType in minimal subscription with null type")
    void shouldAlwaysPopulateSourceTypeInMinimalSubscriptionWithNullType() {
        // Given - minimal subscription without type field
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_UNSPECIFIED,
                message.getSourceType(),
                "sourceType should be populated as UNSPECIFIED when type is null");
    }

    @Test
    @DisplayName("Should map all SubscriptionSource enum values to correct SourceType")
    void shouldMapAllSubscriptionSourceEnumValuesToCorrectSourceType() {
        // Test INTTRA
        CargoVisibilitySubscription inttraSubscription = CargoVisibilitySubscription.builder()
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .build();
        INTTRACWSubscriptionRequestChangeEvent inttraRequest = TransformationHelper.buildSubscriptionRequest(inttraSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA,
                inttraRequest.getUpserts(0).getSubscription().getSourceType(),
                "INTTRA should map to SOURCE_TYPE_INTTRA");

        // Test CUSTOMER
        CargoVisibilitySubscription customerSubscription = CargoVisibilitySubscription.builder()
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .build();
        INTTRACWSubscriptionRequestChangeEvent customerRequest = TransformationHelper.buildSubscriptionRequest(customerSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_CUSTOMER,
                customerRequest.getUpserts(0).getSubscription().getSourceType(),
                "CUSTOMER should map to SOURCE_TYPE_CUSTOMER");

        // Test null
        CargoVisibilitySubscription nullSubscription = CargoVisibilitySubscription.builder()
                .type(null)
                .build();
        INTTRACWSubscriptionRequestChangeEvent nullRequest = TransformationHelper.buildSubscriptionRequest(nullSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_UNSPECIFIED,
                nullRequest.getUpserts(0).getSubscription().getSourceType(),
                "null should map to SOURCE_TYPE_UNSPECIFIED");
    }

    // ========================================
    // Origin and Destination UNLOC Tests
    // ========================================

    @Test
    @DisplayName("Should populate originUnloc and destinationUnloc when both are provided")
    void shouldPopulateOriginAndDestinationUnlocWhenBothProvided() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC("USLAX")
                .destinationUNLOC("CNSHA")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("USLAX", message.getOriginUnloc(), "originUnloc should be set");
        assertEquals("CNSHA", message.getDestinationUnloc(), "destinationUnloc should be set");
    }

    @Test
    @DisplayName("Should not populate originUnloc and destinationUnloc when both are null")
    void shouldNotPopulateOriginAndDestinationUnlocWhenBothNull() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC(null)
                .destinationUNLOC(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("", message.getOriginUnloc(), "originUnloc should be empty when null");
        assertEquals("", message.getDestinationUnloc(), "destinationUnloc should be empty when null");
    }

    @Test
    @DisplayName("Should not populate originUnloc and destinationUnloc when both are empty")
    void shouldNotPopulateOriginAndDestinationUnlocWhenBothEmpty() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC("")
                .destinationUNLOC("")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("", message.getOriginUnloc(), "originUnloc should be empty when blank");
        assertEquals("", message.getDestinationUnloc(), "destinationUnloc should be empty when blank");
    }

    @Test
    @DisplayName("Should not populate originUnloc and destinationUnloc when both are whitespace only")
    void shouldNotPopulateOriginAndDestinationUnlocWhenBothWhitespace() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC("   ")
                .destinationUNLOC("   ")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("", message.getOriginUnloc(), "originUnloc should be empty when whitespace-only");
        assertEquals("", message.getDestinationUnloc(), "destinationUnloc should be empty when whitespace-only");
    }

    @Test
    @DisplayName("Should not populate locations when only originUNLOC is provided")
    void shouldNotPopulateLocationsWhenOnlyOriginProvided() {
        // Given - all-or-nothing: only origin set, destination null
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC("USLAX")
                .destinationUNLOC(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then - StringUtils.isNotBlank check requires BOTH to be non-blank
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("", message.getOriginUnloc(), "originUnloc should not be set when destination is null");
        assertEquals("", message.getDestinationUnloc(), "destinationUnloc should not be set when origin-only");
    }

    @Test
    @DisplayName("Should not populate locations when only destinationUNLOC is provided")
    void shouldNotPopulateLocationsWhenOnlyDestinationProvided() {
        // Given - all-or-nothing: only destination set, origin null
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .originUNLOC(null)
                .destinationUNLOC("CNSHA")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then - StringUtils.isNotBlank check requires BOTH to be non-blank
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals("", message.getOriginUnloc(), "originUnloc should not be set when origin is null");
        assertEquals("", message.getDestinationUnloc(), "destinationUnloc should not be set when destination-only");
    }

    @Test
    @DisplayName("Should not populate locations when origin is blank and destination is provided")
    void shouldNotPopulateLocationsWhenOriginBlankAndDestinationProvided() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .originUNLOC("  ")
                .destinationUNLOC("CNSHA")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertEquals("", message.getOriginUnloc());
        assertEquals("", message.getDestinationUnloc());
    }

    @Test
    @DisplayName("Should populate origin and destination with full subscription fields")
    void shouldPopulateOriginAndDestinationWithFullSubscriptionFields() {
        // Given - complete subscription with locations, references, and transport legs
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("MSC")
                .carrierScac("MSCU")
                .hashKey("hash-key-456")
                .carrierBookingNumber("BKG99999")
                .originUNLOC("DEHAM")
                .destinationUNLOC("SGSIN")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .clientType(ClientType.UNRESTRICTED)
                .serviceType("FCL")
                .references(List.of(blReference))
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();

        // Verify origin and destination
        assertEquals("DEHAM", message.getOriginUnloc());
        assertEquals("SGSIN", message.getDestinationUnloc());

        // Verify other fields are also correctly populated
        assertEquals("MSC", message.getCarrierName());
        assertEquals("MSCU", message.getCarrierCode());
        assertEquals(2, message.getReferencesCount());
        assertEquals(1, message.getTransportLegsCount());
    }

    // ========================================
    // ClientType Mapping Tests
    // ========================================

    @Test
    @DisplayName("Should map clientType to CLIENT_TYPE_RESTRICTED when clientType is RESTRICTED")
    void shouldMapClientTypeToRestrictedWhenClientTypeIsRestricted() {
        // Given - INTTRA-initiated requests should be RESTRICTED
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .clientType(ClientType.RESTRICTED)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_RESTRICTED,
                message.getClientType(),
                "ClientType.RESTRICTED should map to CLIENT_TYPE_RESTRICTED");
    }

    @Test
    @DisplayName("Should map clientType to CLIENT_TYPE_UNRESTRICTED when clientType is UNRESTRICTED")
    void shouldMapClientTypeToUnrestrictedWhenClientTypeIsUnrestricted() {
        // Given - Customer-initiated requests should be UNRESTRICTED
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .clientType(ClientType.UNRESTRICTED)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNRESTRICTED,
                message.getClientType(),
                "ClientType.UNRESTRICTED should map to CLIENT_TYPE_UNRESTRICTED");
    }

    @Test
    @DisplayName("Should map clientType to CLIENT_TYPE_UNSPECIFIED when clientType is null")
    void shouldMapClientTypeToUnspecifiedWhenClientTypeIsNull() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .clientType(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        assertEquals(1, request.getUpsertsCount());
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNSPECIFIED,
                message.getClientType(),
                "Null clientType should map to CLIENT_TYPE_UNSPECIFIED");
    }

    @Test
    @DisplayName("Should set RESTRICTED clientType for INTTRA-initiated subscription with all fields")
    void shouldSetRestrictedClientTypeForInttraInitiatedSubscriptionWithAllFields() {
        // Given - Full INTTRA-initiated subscription
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL123456")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .clientType(ClientType.RESTRICTED)
                .serviceType("FCL")
                .references(List.of(blReference))
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Verify clientType
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_RESTRICTED,
                message.getClientType());
        // Verify sourceType aligns
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA,
                message.getSourceType());
        // Verify other fields are also present
        assertEquals("TEST_CARRIER", message.getCarrierName());
        assertEquals("SCAC", message.getCarrierCode());
        assertEquals(2, message.getReferencesCount());
        assertEquals(1, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should set UNRESTRICTED clientType for CUSTOMER-initiated subscription with all fields")
    void shouldSetUnrestrictedClientTypeForCustomerInitiatedSubscriptionWithAllFields() {
        // Given - Full CUSTOMER-initiated subscription
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        Reference blReference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("BL789012")
                .build();

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("CUSTOMER_CARRIER")
                .carrierScac("CUST")
                .hashKey("customer-hash-456")
                .carrierBookingNumber("CUST-BKG-678")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.CUSTOMER)
                .clientType(ClientType.UNRESTRICTED)
                .serviceType("LCL")
                .references(List.of(blReference))
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();

        // Verify clientType
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNRESTRICTED,
                message.getClientType());
        // Verify sourceType aligns
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_CUSTOMER,
                message.getSourceType());
        // Verify other fields
        assertEquals("CUSTOMER_CARRIER", message.getCarrierName());
        assertEquals("CUST", message.getCarrierCode());
        assertEquals(2, message.getReferencesCount());
        assertEquals(1, message.getTransportLegsCount());
    }

    @Test
    @DisplayName("Should map all ClientType enum values to correct proto ClientType")
    void shouldMapAllClientTypeEnumValuesToCorrectProtoClientType() {
        // Test RESTRICTED
        CargoVisibilitySubscription restrictedSubscription = CargoVisibilitySubscription.builder()
                .clientType(ClientType.RESTRICTED)
                .build();
        INTTRACWSubscriptionRequestChangeEvent restrictedRequest = TransformationHelper.buildSubscriptionRequest(restrictedSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_RESTRICTED,
                restrictedRequest.getUpserts(0).getSubscription().getClientType(),
                "RESTRICTED should map to CLIENT_TYPE_RESTRICTED");

        // Test UNRESTRICTED
        CargoVisibilitySubscription unrestrictedSubscription = CargoVisibilitySubscription.builder()
                .clientType(ClientType.UNRESTRICTED)
                .build();
        INTTRACWSubscriptionRequestChangeEvent unrestrictedRequest = TransformationHelper.buildSubscriptionRequest(unrestrictedSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNRESTRICTED,
                unrestrictedRequest.getUpserts(0).getSubscription().getClientType(),
                "UNRESTRICTED should map to CLIENT_TYPE_UNRESTRICTED");

        // Test null
        CargoVisibilitySubscription nullSubscription = CargoVisibilitySubscription.builder()
                .clientType(null)
                .build();
        INTTRACWSubscriptionRequestChangeEvent nullRequest = TransformationHelper.buildSubscriptionRequest(nullSubscription);
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNSPECIFIED,
                nullRequest.getUpserts(0).getSubscription().getClientType(),
                "null should map to CLIENT_TYPE_UNSPECIFIED");
    }

    @Test
    @DisplayName("Should populate clientType in minimal subscription with RESTRICTED")
    void shouldPopulateClientTypeInMinimalSubscriptionWithRestricted() {
        // Given - minimal subscription with only clientType
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .clientType(ClientType.RESTRICTED)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_RESTRICTED,
                message.getClientType(),
                "clientType should be populated even when other fields are null");
    }

    @Test
    @DisplayName("Should populate clientType in minimal subscription with UNRESTRICTED")
    void shouldPopulateClientTypeInMinimalSubscriptionWithUnrestricted() {
        // Given - minimal subscription with only clientType
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .clientType(ClientType.UNRESTRICTED)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_UNRESTRICTED,
                message.getClientType(),
                "clientType should be populated even when other fields are null");
    }

    // ========================================
    // SubscriptionReference for Cancellation Tests
    // ========================================

    @Test
    @DisplayName("Should populate subscriptionReference in message when state is CANCELLED")
    void shouldPopulateSubscriptionReferenceWhenStateCancelled() {
        // Given - cancelled subscription with subscriptionReference
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .state(SubscriptionState.CANCELLED)
                .subscriptionReference("SR-CANCEL-001")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        CargowiseSubscription visibilitySubscription = request.getUpserts(0);
        SubscriptionMessage message = visibilitySubscription.getSubscription();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_CANCELLED, message.getMessageType(),
                "CANCELLED state should map to MESSAGE_TYPE_SUBSCRIPTION_CANCELLED");
        assertEquals("SR-CANCEL-001", message.getSubscriptionReference(),
                "subscriptionReference should be propagated for cancellation");
    }

    @Test
    @DisplayName("Should not populate subscriptionReference when it is null")
    void shouldNotPopulateSubscriptionReferenceWhenNull() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .state(SubscriptionState.CANCELLED)
                .subscriptionReference(null)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_CANCELLED, message.getMessageType());
        assertEquals("", message.getSubscriptionReference(),
                "subscriptionReference should be empty when null");
    }

    @Test
    @DisplayName("Should not populate subscriptionReference when it is blank")
    void shouldNotPopulateSubscriptionReferenceWhenBlank() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .state(SubscriptionState.SUBMITTED)
                .subscriptionReference("")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertEquals("", message.getSubscriptionReference(),
                "subscriptionReference should be empty when blank");
    }

    @Test
    @DisplayName("Should populate subscriptionReference for non-cancelled state when present")
    void shouldPopulateSubscriptionReferenceForNonCancelledState() {
        // Given - APPROVED subscription with subscriptionReference (accepted response)
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .state(SubscriptionState.APPROVED)
                .subscriptionReference("SR-APPROVED-001")
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED, message.getMessageType());
        assertEquals("SR-APPROVED-001", message.getSubscriptionReference(),
                "subscriptionReference should be populated when present regardless of state");
    }

    // ========================================
    // MessageType Mapping Tests
    // ========================================

    @Test
    @DisplayName("Should map all SubscriptionState values to correct MessageType")
    void shouldMapAllSubscriptionStateValuesToCorrectMessageType() {
        // Test SUBMITTED -> MESSAGE_TYPE_SUBSCRIPTION_REQUESTED
        CargoVisibilitySubscription submitted = CargoVisibilitySubscription.builder()
                .state(SubscriptionState.SUBMITTED)
                .build();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_REQUESTED,
                TransformationHelper.buildSubscriptionRequest(submitted).getUpserts(0).getSubscription().getMessageType());

        // Test APPROVED -> MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED
        CargoVisibilitySubscription approved = CargoVisibilitySubscription.builder()
                .state(SubscriptionState.APPROVED)
                .build();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_ACKNOWLEDGED,
                TransformationHelper.buildSubscriptionRequest(approved).getUpserts(0).getSubscription().getMessageType());

        // Test REJECTED -> MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_REJECTED
        CargoVisibilitySubscription rejected = CargoVisibilitySubscription.builder()
                .state(SubscriptionState.REJECTED)
                .build();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_RESPONSE_REJECTED,
                TransformationHelper.buildSubscriptionRequest(rejected).getUpserts(0).getSubscription().getMessageType());

        // Test CANCELLED -> MESSAGE_TYPE_SUBSCRIPTION_CANCELLED
        CargoVisibilitySubscription cancelled = CargoVisibilitySubscription.builder()
                .state(SubscriptionState.CANCELLED)
                .build();
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_CANCELLED,
                TransformationHelper.buildSubscriptionRequest(cancelled).getUpserts(0).getSubscription().getMessageType());

        // Test null -> MESSAGE_TYPE_UNSPECIFIED
        CargoVisibilitySubscription nullState = CargoVisibilitySubscription.builder()
                .state(null)
                .build();
        assertEquals(MessageType.MESSAGE_TYPE_UNSPECIFIED,
                TransformationHelper.buildSubscriptionRequest(nullState).getUpserts(0).getSubscription().getMessageType());
    }

    // ========================================
    // EnableLocationTracking Tests
    // ========================================

    @Test
    @DisplayName("Should populate enableLocationTracking as true when set")
    void shouldPopulateEnableLocationTrackingAsTrue() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .enableLocationTracking(true)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertTrue(message.getEnableLocationTracking(),
                "enableLocationTracking should be true when set to true");
    }

    @Test
    @DisplayName("Should populate enableLocationTracking as false when not set")
    void shouldPopulateEnableLocationTrackingAsFalse() {
        // Given
        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-123")
                .carrierBookingNumber("BKG12345")
                .enableLocationTracking(false)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();
        assertFalse(message.getEnableLocationTracking(),
                "enableLocationTracking should be false when set to false");
    }

    @Test
    @DisplayName("Should build complete cancellation message with subscriptionReference and all fields")
    void shouldBuildCompleteCancellationMessageWithAllFields() {
        // Given - full cancellation scenario as it happens in decline flow
        List<com.inttra.mercury.cargo.visibility.model.TransportLeg> transportLegs = new ArrayList<>();
        transportLegs.add(createTransportLeg("1", "VESSEL_ONE", "IMO123", "USNYC", "GBLON",
                LocalDateTime.of(2025, 12, 10, 10, 0),
                LocalDateTime.of(2025, 12, 20, 15, 0)));

        CargoVisibilitySubscription subscription = CargoVisibilitySubscription.builder()
                .carrierName("TEST_CARRIER")
                .carrierScac("SCAC")
                .hashKey("hash-key-cancel")
                .carrierBookingNumber("BKG-CANCEL")
                .state(SubscriptionState.CANCELLED)
                .subscriptionReference("SR-CANCEL-FULL")
                .type(com.inttra.mercury.cargo.visibility.model.SubscriptionSource.INTTRA)
                .clientType(ClientType.RESTRICTED)
                .originUNLOC("USNYC")
                .destinationUNLOC("GBLON")
                .enableLocationTracking(false)
                .transportLegs(transportLegs)
                .build();

        // When
        INTTRACWSubscriptionRequestChangeEvent request = TransformationHelper.buildSubscriptionRequest(subscription);

        // Then
        assertNotNull(request);
        SubscriptionMessage message = request.getUpserts(0).getSubscription();

        // Verify cancellation-specific fields
        assertEquals(MessageType.MESSAGE_TYPE_SUBSCRIPTION_CANCELLED, message.getMessageType());
        assertEquals("SR-CANCEL-FULL", message.getSubscriptionReference());

        // Verify other fields are still populated
        assertEquals("TEST_CARRIER", message.getCarrierName());
        assertEquals("SCAC", message.getCarrierCode());
        assertEquals("hash-key-cancel", message.getClientReference());
        assertEquals(com.e2open.watermill.proto.logistics.SourceType.SOURCE_TYPE_INTTRA, message.getSourceType());
        assertEquals(com.e2open.watermill.proto.logistics.ClientType.CLIENT_TYPE_RESTRICTED, message.getClientType());
        assertEquals("USNYC", message.getOriginUnloc());
        assertEquals("GBLON", message.getDestinationUnloc());
        assertFalse(message.getEnableLocationTracking());
        assertEquals(1, message.getReferencesCount());
        assertEquals(1, message.getTransportLegsCount());
    }
}

