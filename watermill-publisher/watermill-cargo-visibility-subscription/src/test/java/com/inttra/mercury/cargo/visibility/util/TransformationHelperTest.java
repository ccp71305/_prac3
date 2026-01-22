package com.inttra.mercury.cargo.visibility.util;

import com.e2open.watermill.proto.logistics.CWReferenceType;
import com.e2open.watermill.proto.logistics.CWTransportMode;
import com.e2open.watermill.proto.logistics.CargowiseSubscription;
import com.e2open.watermill.proto.logistics.INTTRACWSubscriptionRequestChangeEvent;
import com.e2open.watermill.proto.logistics.SubscriptionMessage;
import com.e2open.watermill.proto.logistics.TransportLeg;
import com.e2open.watermill.proto.logistics.TransportType;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.cargo.visibility.model.Location;
import com.inttra.mercury.cargo.visibility.model.LocationDate;
import com.inttra.mercury.cargo.visibility.model.LocationDateType;
import com.inttra.mercury.cargo.visibility.model.Reference;
import com.inttra.mercury.cargo.visibility.model.ReferenceType;
import com.inttra.mercury.cargo.visibility.model.TransportModeType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
}

