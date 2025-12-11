package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;

/**
 * Unit tests for CBookingCustomerEquipmentBuilder.populateEquipmentOutOfGaugeDetails method
 * to achieve full Sonar coverage.
 */
class CBookingCustEqpBldrOOGTest {

    private CBookingCustomerEquipmentBuilder builder;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new CBookingCustomerEquipmentBuilder();
        equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
    }

    // Test null out of gauge details - should not set OOG details
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithNullOOG_DoesNotSetOOG() {
        equipmentType.setEquipmentOutOfGaugeDetails(null);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result);
        assertNotNull(result.getEquipment());
        assertEquals(1, result.getEquipment().size());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
    }

    // Test all dimensions null - should not set OOG details
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithAllNullDimensions_DoesNotSetOOG() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        outOfGauge.setLength(null);
        outOfGauge.setHeight(null);
        outOfGauge.setWidth(null);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
    }

    // Test only length set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithOnlyLength_SetsLength() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test only height set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithOnlyHeight_SetsHeight() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test only width set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithOnlyWidth_SetsWidth() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setValue("8");
        width.setUOM("Feet");
        outOfGauge.setWidth(width);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test length and height set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithLengthAndHeight_SetsBoth() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);

        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test length and width set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithLengthAndWidth_SetsBoth() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Meter");
        outOfGauge.setLength(length);

        MeasurementType width = new MeasurementType();
        width.setValue("2.5");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test height and width set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithHeightAndWidth_SetsBoth() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("3");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);

        MeasurementType width = new MeasurementType();
        width.setValue("2.5");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test all three dimensions set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithAllDimensions_SetsAll() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("Meter");
        outOfGauge.setLength(length);

        MeasurementType height = new MeasurementType();
        height.setValue("3");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);

        MeasurementType width = new MeasurementType();
        width.setValue("2.5");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with invalid UOM in length - OOG object created but no length dimension set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithInvalidLengthUOM_CreatesOOGWithoutLength() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Inches"); // Invalid UOM - not "Meter" or "Feet"
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        // OOG object is created because length MeasurementType is not null, but no dimension is set
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with null UOM in height - OOG object created but no height dimension set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithNullHeightUOM_CreatesOOGWithoutHeight() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType height = new MeasurementType();
        height.setValue("8");
        height.setUOM(null);
        outOfGauge.setHeight(height);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with invalid value in width - getPIDimensionType catches exception but still returns dimension object
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithInvalidWidthValue_SetsWidthWithoutValue() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType width = new MeasurementType();
        width.setValue("invalid_number");
        width.setUOM("Meter");
        outOfGauge.setWidth(width);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        // Even though value is invalid, object is created with UOM but no value
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with null value in length - OOG object created but no length dimension set
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithNullLengthValue_CreatesOOGWithoutLength() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        MeasurementType length = new MeasurementType();
        length.setValue(null);
        length.setUOM("Feet");
        outOfGauge.setLength(length);
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with one valid dimension and two invalid dimensions (null UOM)
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithOneValidTwoInvalid_SetsOnlyValid() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        // Valid length
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);

        // Invalid height (null value)
        MeasurementType height = new MeasurementType();
        height.setValue(null);
        height.setUOM("Meter");
        outOfGauge.setHeight(height);

        // Invalid width (null UOM)
        MeasurementType width = new MeasurementType();
        width.setValue("2.5");
        width.setUOM(null);
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with two valid dimensions and one invalid (invalid UOM)
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithTwoValidOneInvalid_SetsTwoValid() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        // Valid length
        MeasurementType length = new MeasurementType();
        length.setValue("12");
        length.setUOM("Meter");
        outOfGauge.setLength(length);

        // Valid height
        MeasurementType height = new MeasurementType();
        height.setValue("3");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);

        // Invalid width (invalid UOM)
        MeasurementType width = new MeasurementType();
        width.setValue("2.5");
        width.setUOM("Centimeter");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with different UOMs - Feet for all dimensions
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithAllFeet_SetsAllDimensions() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);

        MeasurementType height = new MeasurementType();
        height.setValue("8.5");
        height.setUOM("Feet");
        outOfGauge.setHeight(height);

        MeasurementType width = new MeasurementType();
        width.setValue("8");
        width.setUOM("Feet");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }

    // Test with mixed UOMs - length in Feet, height in Meter, width in Feet
    @Test
    void testPopulateEquipmentOutOfGaugeDetails_WithMixedUOMs_SetsAllDimensions() {
        OutOfGaugeDetailsType outOfGauge = new OutOfGaugeDetailsType();
        
        MeasurementType length = new MeasurementType();
        length.setValue("40");
        length.setUOM("Feet");
        outOfGauge.setLength(length);

        MeasurementType height = new MeasurementType();
        height.setValue("2.6");
        height.setUOM("Meter");
        outOfGauge.setHeight(height);

        MeasurementType width = new MeasurementType();
        width.setValue("8");
        width.setUOM("Feet");
        outOfGauge.setWidth(width);

        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getLength());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getHeight());
        assertNotNull(result.getEquipment().get(0).getEquipmentOutOfGaugeDetails().getWidth());
    }
}
