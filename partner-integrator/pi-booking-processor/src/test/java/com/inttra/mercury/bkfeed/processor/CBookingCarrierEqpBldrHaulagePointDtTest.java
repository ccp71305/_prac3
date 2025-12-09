package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;

public class CBookingCarrierEqpBldrHaulagePointDtTest {

    // ========================================
    // Tests for populateHaulagePointDate method
    // ========================================

    @Test
    public void testPopulateHaulagePointDate_WithNullFormat_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setType("FullPickUpDateTime");
        date.setValue("20231215");
        // format is null
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().isEmpty());
    }

    @Test
    public void testPopulateHaulagePointDate_WithNullType_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setValue("20231215");
        // type is null
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().isEmpty());
    }

    @Test
    public void testPopulateHaulagePointDate_WithNullValue_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setType("FullPickUpDateTime");
        // value is null
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().isEmpty());
    }

    @Test
    public void testPopulateHaulagePointDate_ShipFromDoor_FullPickUpDateTime_CCYYMMDD() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setType("FullPickUpDateTime");
        date.setValue("20231215");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDD,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231215",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_IntermediateStopOff_FullPickUpDateTime_CCYYMMDDHHMM() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("IntermediateStopOff");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDDHHMM");
        date.setType("FullPickUpDateTime");
        date.setValue("202312151430");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("202312151430",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_ShipToDoor_EstimatedDoorDeliveryDate_CCYYMMDDHHMMSS() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipToDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDDHHMMSS");
        date.setType("EstimatedDoorDeliveryDate");
        date.setValue("20231215143045");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.ESTIMATED_DOOR_DELIVERY_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMMSS,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231215143045",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_ShipFromDoor_EmptyPositioningDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setType("EmptyPositioningDate");
        date.setValue("20231216");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.EMPTY_POSITIONING_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDD,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231216",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_IntermediateStopOff_StopOffPositioningDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("IntermediateStopOff");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDDHHMM");
        date.setType("StopOffPositioningDate");
        date.setValue("202312171000");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.STOP_OFF_POSITIONING_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("202312171000",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_FullDropOff_EarliestDropOffDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("FullDropOFF");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setType("EarliestDropOffDate");
        date.setValue("20231218");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.EARLIEST_DROP_OFF_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDD,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231218",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_EmptyPickUp_EmptyPickUpDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("EmptyPickUp");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDDHHMM");
        date.setType("EmptyPickUpDate");
        date.setValue("202312191500");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.EMPTY_PICKUP_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("202312191500",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_FullDropOff_ClosingDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("FullDropOFF");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("CCYYMMDDHHMMSS");
        date.setType("ClosingDate");
        date.setValue("20231220235959");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        assertEquals(PIBCHaulageDateTypeValues.CLOSING_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMMSS,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231220235959",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_InvalidRoleTypeCombination_DoesNotAddDate() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        // Wrong combination: ShipFromDoor with ClosingDate (should be FullDropOff)
        DateType date = new DateType();
        date.setFormat("CCYYMMDD");
        date.setType("ClosingDate");
        date.setValue("20231220");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().isEmpty());
    }

    @Test
    public void testPopulateHaulagePointDate_InvalidDateFormat_DoesNotSetFormat() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date = new DateType();
        date.setFormat("INVALIDFORMAT");
        date.setType("FullPickUpDateTime");
        date.setValue("20231220");
        haulagePoint.getDate().add(date);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert - Date is added but format is not set when invalid
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(1, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        PIBCHaulageDateType addedDate = resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0);
        assertEquals(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, addedDate.getType());
        assertNull(addedDate.getFormat()); // Format should not be set for invalid format
        assertEquals("20231220", addedDate.getValue());
    }

    @Test
    public void testPopulateHaulagePointDate_MultipleDates_AddsAllValidDates() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        
        PartyType party = new PartyType();
        party.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(party);
        
        DateType date1 = new DateType();
        date1.setFormat("CCYYMMDD");
        date1.setType("FullPickUpDateTime");
        date1.setValue("20231220");
        haulagePoint.getDate().add(date1);
        
        DateType date2 = new DateType();
        date2.setFormat("CCYYMMDDHHMM");
        date2.setType("EmptyPositioningDate");
        date2.setValue("202312191200");
        haulagePoint.getDate().add(date2);
        
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertEquals(2, resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().size());
        
        // Verify first date
        assertEquals(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getType());
        assertEquals(PIDateFormatValues.CCYYMMDD,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getFormat());
        assertEquals("20231220",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(0).getValue());
        
        // Verify second date
        assertEquals(PIBCHaulageDateTypeValues.EMPTY_POSITIONING_DATE, 
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(1).getType());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM,
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(1).getFormat());
        assertEquals("202312191200",
                resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getDate().get(1).getValue());
    }

}
