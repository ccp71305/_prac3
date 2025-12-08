package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentsType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CBookingCarrierEquipmentBuilderTest {

    @Test
    public void testGetObject_WithNullObject_ReturnsNewInstance() {
        // Act
        PIBCEquipmentsType result = CBookingCarrierEquipmentBuilder.getObject(PIBCEquipmentsType.class, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetObject_WithExistingObject_ReturnsSameObject() {
        // Arrange
        PIBCEquipmentsType existing = new PIBCEquipmentsType();

        // Act
        PIBCEquipmentsType result = CBookingCarrierEquipmentBuilder.getObject(PIBCEquipmentsType.class, existing);

        // Assert
        assertSame(existing, result);
    }

    @Test
    public void testPopulateEquipments_WithNullEquipments_DoesNothing() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(keBCDetailsType.getEquipments());
    }

    @Test
    public void testPopulateEquipments_WithValidEquipment_PopulatesEquipments() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("2");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(keBCDetailsType.getEquipments());
        assertNotNull(keBCDetailsType.getEquipments().getEquipment());
        assertEquals(1, keBCDetailsType.getEquipments().getEquipment().size());
    }

    @Test
    public void testPopulateEquipments_WithEquipmentCount_SetsCount() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("5");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(keBCDetailsType.getEquipments());
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(Integer.valueOf(5), resultEquipment.getEquipmentCount());
    }

    @Test
    public void testPopulateEquipments_WithCarrierSupplier_SetsSupplier() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setEquipmentSupplier("CarrierSupplied");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(EquipmentSupplierTypeValues.CARRIER_SUPPLIED, resultEquipment.getEquipmentSupplier());
    }

    @Test
    public void testPopulateEquipments_WithShipperSupplier_SetsSupplier() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setEquipmentSupplier("ShipperSupplied");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(EquipmentSupplierTypeValues.SHIPPER_SUPPLIED, resultEquipment.getEquipmentSupplier());
    }

    @Test
    public void testPopulateEquipments_WithFullIndicatorTrue_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setFullIndicator("True");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getFullIndicator());
    }

    @Test
    public void testPopulateEquipments_WithFullIndicatorFalse_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setFullIndicator("False");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getFullIndicator());
    }

    @Test
    public void testPopulateEquipments_WithNetWeight_SetsWeight() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType weightType = new MeasurementType();
        weightType.setUOM("KGM");
        weightType.setValue("1000");
        equipmentType.setEquipmentNetWeight(weightType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentNetWeight());
    }

    @Test
    public void testPopulateEquipments_WithMultipleEquipments_PopulatesAll() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        
        EquipmentType equipment1 = new EquipmentType();
        equipment1.setEquipmentCount("2");
        
        EquipmentType equipment2 = new EquipmentType();
        equipment2.setEquipmentCount("3");
        
        equipmentsType.getEquipment().add(equipment1);
        equipmentsType.getEquipment().add(equipment2);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(keBCDetailsType.getEquipments());
        assertEquals(2, keBCDetailsType.getEquipments().getEquipment().size());
    }

    @Test
    public void testPopulateEquipments_WithEmptyEquipmentList_DoesNotSetEquipments() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert - should handle empty list gracefully
        assertNull(keBCDetailsType.getEquipments());
    }
}
