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
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;

/**
 * Unit tests for CSOCustomerEquipmentBuilder class
 * Tests equipment population via the public populateEquipments method
 */
class CSOCustomerEquipmentBuilderTest {

    // Tests for populateEquipments and getEquipment
    
    @Test
    void testPopulateEquipments_WithValidEquipment_PopulatesEquipment() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("5");
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertEquals(1, piBRDetailsType.getEquipments().getEquipment().size());
    }

    @Test
    void testPopulateEquipments_WithNullEquipments_DoesNotPopulate() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        bkHarmDetailsType.setEquipments(null);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments());
    }

    @Test
    void testPopulateEquipments_WithEmptyEquipmentList_DoesNotPopulate() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments());
    }

    @Test
    void testGetEquipment_WithNullEquipmentCount_SkipsEquipment() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount(null);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments());
    }

    @Test
    void testGetEquipment_WithMultipleEquipments_PopulatesAll() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        
        EquipmentType equipment1 = new EquipmentType();
        equipment1.setEquipmentCount("3");
        equipmentsType.getEquipment().add(equipment1);
        
        EquipmentType equipment2 = new EquipmentType();
        equipment2.setEquipmentCount("5");
        equipmentsType.getEquipment().add(equipment2);
        
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertEquals(2, piBRDetailsType.getEquipments().getEquipment().size());
    }

    // Tests for populateEquipmentNetWeight

    @Test
    void testPopulateEquipmentNetWeight_WithKGM_SetsWeightInKGM() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("KGM");
        netWeight.setValue("1500.50");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
        assertEquals(WeightUOMTypeValues.KGM, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getUOM());
        assertEquals(new BigDecimal("1500.50"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithLBR_SetsWeightInLBR() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("LBR");
        netWeight.setValue("3500");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
        assertEquals(WeightUOMTypeValues.LBR, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getUOM());
        assertEquals(new BigDecimal("3500"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithUnknownUOM_DoesNotSetWeight() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("UNKNOWN");
        netWeight.setValue("1500");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithNullWeight_DoesNotSetWeight() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setEquipmentNetWeight(null);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithEmptyUOM_DoesNotSetWeight() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("");
        netWeight.setValue("1500");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithEmptyValue_DoesNotSetWeight() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("KGM");
        netWeight.setValue("");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
    }

    @Test
    void testPopulateEquipmentNetWeight_WithInvalidNumberValue_DoesNotSetWeight() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("KGM");
        netWeight.setValue("invalid123");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert - Exception is caught, weight object is created with UOM but value is null
        assertNotNull(piBRDetailsType.getEquipments());
        PIWeightType weight = piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight();
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.KGM, weight.getUOM());
        assertNull(weight.getValue());
    }

    // Tests for populateEquipmentNetVolume

    @Test
    void testPopulateEquipmentNetVolume_WithMTQ_SetsVolumeInMTQ() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("MTQ");
        netVolume.setValue("45.75");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
        assertEquals(VolumeUOMTypeValues.MTQ, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getUOM());
        assertEquals(new BigDecimal("45.75"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithFTQ_SetsVolumeInFTQ() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("FTQ");
        netVolume.setValue("1615.5");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
        assertEquals(VolumeUOMTypeValues.FTQ, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getUOM());
        assertEquals(new BigDecimal("1615.5"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithUnknownUOM_DoesNotSetVolume() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("UNKNOWN");
        netVolume.setValue("45");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithNullVolume_DoesNotSetVolume() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setEquipmentNetVolume(null);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithEmptyUOM_DoesNotSetVolume() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("");
        netVolume.setValue("45");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithEmptyValue_DoesNotSetVolume() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("MTQ");
        netVolume.setValue("");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
    }

    @Test
    void testPopulateEquipmentNetVolume_WithInvalidNumberValue_DoesNotSetVolume() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("MTQ");
        netVolume.setValue("notANumber");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert - Exception is caught, volume object is created with UOM but value is null
        assertNotNull(piBRDetailsType.getEquipments());
        PIVolumeType volume = piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume();
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.MTQ, volume.getUOM());
        assertNull(volume.getValue());
    }

    // Tests for combined weight and volume

    @Test
    void testPopulateEquipment_WithBothWeightAndVolume_SetsBoth() {
        // Arrange
        CSOCustomerEquipmentBuilder builder = new CSOCustomerEquipmentBuilder();
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("2");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM("KGM");
        netWeight.setValue("2500");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM("MTQ");
        netVolume.setValue("50");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight());
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume());
        assertEquals(WeightUOMTypeValues.KGM, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getUOM());
        assertEquals(new BigDecimal("2500"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue());
        assertEquals(VolumeUOMTypeValues.MTQ, 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getUOM());
        assertEquals(new BigDecimal("50"), 
                piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue());
    }
}

