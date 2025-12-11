package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;

public class CBookingCarrierEqpBldrOOGTest {
    
    // ========================================
    // Tests for getOutOfGuageDetails method
    // ========================================

    @Test
    public void testGetOutOfGuageDetails_WithNullAllDimensions_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        // All dimensions are null
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithLengthMeter_SetsLengthMeter() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("12.5");
        length.setUOM("Meter");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        assertEquals(new BigDecimal("12.5"), resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithLengthFeet_SetsLengthFeet() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        assertEquals(new BigDecimal("40"), resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithLengthInvalidUOM_DoesNotSetLength() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("InvalidUOM");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithLengthNullValue_DoesNotSetLength() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setUOM("Meter");
        // value is null
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithHeightMeter_SetsHeightMeter() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("2.5");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getUOM());
        assertEquals(new BigDecimal("2.5"), resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithHeightFeet_SetsHeightFeet() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getUOM());
        assertEquals(new BigDecimal("8"), resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithHeightInvalidUOM_DoesNotSetHeight() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("2.5");
        height.setUOM("Centimeter");
        outOfGauge.setHeight(height);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithWidthMeter_SetsWidthMeter() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setValue("2.4");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
        assertEquals(new BigDecimal("2.4"), resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithWidthFeet_SetsWidthFeet() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setValue("8");
        width.setUOM("Feet");
        outOfGauge.setWidth(width);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
        assertEquals(new BigDecimal("8"), resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithWidthInvalidUOM_DoesNotSetWidth() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setValue("2.4");
        width.setUOM("Inch");
        outOfGauge.setWidth(width);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithAllDimensionsMeter_SetsAllMeter() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("12.5");
        length.setUOM("Meter");
        outOfGauge.setLength(length);
        
        MeasurementType height = new MeasurementType();
        height.setValue("2.5");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);
        
        MeasurementType width = new MeasurementType();
        width.setValue("2.4");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);
        
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        
        // Verify Length
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        assertEquals(new BigDecimal("12.5"), resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue());
        
        // Verify Height
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getUOM());
        assertEquals(new BigDecimal("2.5"), resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue());
        
        // Verify Width
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
        assertEquals(new BigDecimal("2.4"), resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithAllDimensionsFeet_SetsAllFeet() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);
        
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);
        
        MeasurementType width = new MeasurementType();
        width.setValue("8");
        width.setUOM("Feet");
        outOfGauge.setWidth(width);
        
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        
        // Verify Length
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        assertEquals(new BigDecimal("40"), resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue());
        
        // Verify Height
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getUOM());
        assertEquals(new BigDecimal("8"), resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue());
        
        // Verify Width
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
        assertEquals(new BigDecimal("8"), resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithMixedUOMs_SetsMixedDimensions() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("Meter");
        outOfGauge.setLength(length);
        
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);
        
        MeasurementType width = new MeasurementType();
        width.setValue("2.4");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);
        
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        
        // Verify Length (Meter)
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        assertEquals(new BigDecimal("12"), resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue());
        
        // Verify Height (Feet)
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        assertEquals(PIDimensionUOMTypeValues.FEET, resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getUOM());
        assertEquals(new BigDecimal("8"), resultEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue());
        
        // Verify Width (Meter)
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
        assertEquals(new BigDecimal("2.4"), resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue());
    }

    @Test
    public void testGetOutOfGuageDetails_WithPartialDimensionsValid_SetsOnlyValidDimensions() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("Meter");
        outOfGauge.setLength(length);
        
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("InvalidUOM");
        outOfGauge.setHeight(height);
        
        MeasurementType width = new MeasurementType();
        width.setValue("2.4");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);
        
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
        
        // Verify Length is set
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getLength());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getLength().getUOM());
        
        // Verify Height is not set (invalid UOM)
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails().getHeight());
        
        // Verify Width is set
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails().getWidth());
        assertEquals(PIDimensionUOMTypeValues.METER, resultEquipment.getEquipmentOutOfGaugeDetails().getWidth().getUOM());
    }

    @Test
    public void testGetOutOfGuageDetails_WithEmptyUOM_DoesNotSetDimension() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testGetOutOfGuageDetails_WithEmptyValue_DoesNotSetDimension() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("");
        length.setUOM("Meter");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);
        
        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        
        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

}
