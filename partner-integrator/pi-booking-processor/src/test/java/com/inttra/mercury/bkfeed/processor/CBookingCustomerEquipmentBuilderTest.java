package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;

/**
 * Unit tests for CBookingCustomerEquipmentBuilder.populateEquipments method
 * to achieve full Sonar coverage.
 */
public class CBookingCustomerEquipmentBuilderTest {

    private CBookingCustomerEquipmentBuilder builder;
    private PIBRDetailsType piBRDetailsType;
    private DetailsType bkHarmDetailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    public void setUp() throws Exception {
        builder = new CBookingCustomerEquipmentBuilder();
        piBRDetailsType = new PIBRDetailsType();
        bkHarmDetailsType = new DetailsType();
        bookingVO = null; // Not used in populateEquipments method
    }

    // ========================================
    // Tests for populateEquipments method
    // ========================================

    @Test
    public void testPopulateEquipments_WithNullEquipments_DoesNotSetEquipments() {
        // Arrange
        bkHarmDetailsType.setEquipments(null);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments(), "Should not set equipments when input equipments is null");
    }

    @Test
    public void testPopulateEquipments_WithNullEquipmentList_DoesNotSetEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        // getEquipment() returns a list, can't set it to null directly
        // Just don't add any items to the list
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments(), "Should not set equipments when equipment list is null or empty");
    }

    @Test
    public void testPopulateEquipments_WithEmptyEquipmentList_DoesNotSetEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        // List is already empty by default - no need to add anything
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments(), "Should not set equipments when equipment list is empty");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentWithoutCount_DoesNotSetEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount(null); // No equipment count
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBRDetailsType.getEquipments(), "Should not set equipments when equipment count is null");
    }

    @Test
    public void testPopulateEquipments_WithValidEquipment_SetsEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("2");
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments when valid equipment with count is provided");
        assertEquals(1, piBRDetailsType.getEquipments().getEquipment().size(), "Should have 1 equipment");
        assertEquals(2, piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentCount(), 
            "Equipment count should be 2");
    }

    @Test
    public void testPopulateEquipments_WithMultipleEquipments_SetsAllEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        
        EquipmentType equipment1 = new EquipmentType();
        equipment1.setEquipmentCount("1");
        
        EquipmentType equipment2 = new EquipmentType();
        equipment2.setEquipmentCount("3");
        
        EquipmentType equipment3 = new EquipmentType();
        equipment3.setEquipmentCount("5");
        
        equipmentsType.getEquipment().add(equipment1);
        equipmentsType.getEquipment().add(equipment2);
        equipmentsType.getEquipment().add(equipment3);
        
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertEquals(3, piBRDetailsType.getEquipments().getEquipment().size(), "Should have 3 equipments");
    }

    @Test
    public void testPopulateEquipments_WithMixedEquipmentsWithAndWithoutCount_SetsOnlyValidEquipments() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        
        EquipmentType equipment1 = new EquipmentType();
        equipment1.setEquipmentCount("2");
        
        EquipmentType equipment2 = new EquipmentType();
        equipment2.setEquipmentCount(null); // No count
        
        EquipmentType equipment3 = new EquipmentType();
        equipment3.setEquipmentCount("4");
        
        equipmentsType.getEquipment().add(equipment1);
        equipmentsType.getEquipment().add(equipment2);
        equipmentsType.getEquipment().add(equipment3);
        
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertEquals(2, piBRDetailsType.getEquipments().getEquipment().size(), 
            "Should have only 2 equipments (those with count)");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentNetWeightKGM_SetsNetWeight() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM);
        netWeight.setValue("1000.5");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight(), 
            "Should set equipment net weight");
        assertEquals(new BigDecimal("1000.5"), 
            piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue(),
            "Net weight value should match");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentNetWeightLBS_SetsNetWeight() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBS);
        netWeight.setValue("2200.75");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight(), 
            "Should set equipment net weight");
        assertEquals(new BigDecimal("2200.75"), 
            piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue(),
            "Net weight value should match");
    }

    @Test
    public void testPopulateEquipments_WithInvalidWeightValue_DoesNotThrowException() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netWeight = new MeasurementType();
        netWeight.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM);
        netWeight.setValue("invalid-number");
        equipmentType.setEquipmentNetWeight(netWeight);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act & Assert
        assertDoesNotThrow(() -> builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO),
            "Should handle invalid weight value gracefully");
        assertNotNull(piBRDetailsType.getEquipments(), "Should still set equipments");
        // The weight object is created but value is not set due to exception
        // The production code still sets the EquipmentNetWeight even if parsing fails
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight(),
            "Weight object is set even though value parsing failed");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetWeight().getValue(),
            "Value should be null when parsing fails");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentNetVolumeCFT_SetsNetVolume() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_CFT);
        netVolume.setValue("150.25");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume(), 
            "Should set equipment net volume");
        assertEquals(new BigDecimal("150.25"), 
            piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue(),
            "Net volume value should match");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentNetVolumeCBM_SetsNetVolume() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_CBM);
        netVolume.setValue("45.5");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume(), 
            "Should set equipment net volume");
        assertEquals(new BigDecimal("45.5"), 
            piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue(),
            "Net volume value should match");
    }

    @Test
    public void testPopulateEquipments_WithInvalidVolumeValue_DoesNotThrowException() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setUOM(IBookingFeedConstants.EXPORT_BR_BK_HARM_CBM);
        netVolume.setValue("not-a-number");
        equipmentType.setEquipmentNetVolume(netVolume);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act & Assert
        assertDoesNotThrow(() -> builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO),
            "Should handle invalid volume value gracefully");
        assertNotNull(piBRDetailsType.getEquipments(), "Should still set equipments");
        // The volume object is created but value is not set due to exception
        // The production code still sets the EquipmentNetVolume even if parsing fails
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume(),
            "Volume object is set even though value parsing failed");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentNetVolume().getValue(),
            "Value should be null when parsing fails");
    }

    @Test
    public void testPopulateEquipments_WithFullIndicatorTrue_SetsFullIndicator() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setFullIndicator(IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getFullIndicator(),
            "Should set full indicator");
    }

    @Test
    public void testPopulateEquipments_WithFullIndicatorFalse_SetsFullIndicator() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setFullIndicator(IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE);
        
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getFullIndicator(),
            "Should set full indicator");
    }

    @Test
    public void testPopulateEquipments_WithEquipmentReferences_SetsReferences() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER);
        reference.setValue("VIN123456");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
        assertEquals(1, piBRDetailsType.getEquipments().getEquipment().get(0)
            .getEquipmentReferences().getReference().size(),
            "Should have 1 reference");
    }

    @Test
    public void testPopulateEquipments_WithPurchaseOrderReference_SetsReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER);
        reference.setValue("PO-98765");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
        assertEquals("PO-98765", piBRDetailsType.getEquipments().getEquipment().get(0)
            .getEquipmentReferences().getReference().get(0).getValue(),
            "Reference value should match");
    }

    @Test
    public void testPopulateEquipments_WithUniqueConsignmentNumberReference_SetsReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER);
        reference.setValue("UCN-12345");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
    }

    @Test
    public void testPopulateEquipments_WithCanadianCargoControlNumberReference_SetsReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER);
        reference.setValue("CCCN-789");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
    }

    @Test
    public void testPopulateEquipments_WithCustomerLoadReference_SetsReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCE_CUSTOMER_LOAD_REFERENCE);
        reference.setValue("CLR-456");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
    }

    @Test
    public void testPopulateEquipments_WithUnknownReferenceType_DoesNotAddReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UnknownReferenceType");
        reference.setValue("UNKNOWN-123");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should not set equipment references for unknown type");
    }

    @Test
    public void testPopulateEquipments_WithMultipleReferences_SetsAllValidReferences() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER);
        ref1.setValue("VIN123");
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER);
        ref2.setValue("PO456");
        
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("UnknownType");
        ref3.setValue("UNK789");
        
        referencesType.getReference().add(ref1);
        referencesType.getReference().add(ref2);
        referencesType.getReference().add(ref3);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNotNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should set equipment references");
        assertEquals(2, piBRDetailsType.getEquipments().getEquipment().get(0)
            .getEquipmentReferences().getReference().size(),
            "Should have 2 valid references (unknown type skipped)");
    }

    @Test
    public void testPopulateEquipments_WithReferenceWithNullType_DoesNotAddReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(null);
        reference.setValue("VALUE123");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should not set equipment references when type is null");
    }

    @Test
    public void testPopulateEquipments_WithReferenceWithNullValue_DoesNotAddReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER);
        reference.setValue(null);
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should not set equipment references when value is null");
    }

    @Test
    public void testPopulateEquipments_WithReferenceWithEmptyType_DoesNotAddReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("");
        reference.setValue("VALUE123");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should not set equipment references when type is empty");
    }

    @Test
    public void testPopulateEquipments_WithReferenceWithEmptyValue_DoesNotAddReference() {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER);
        reference.setValue("");
        referencesType.getReference().add(reference);
        
        equipmentType.setEquipmentReferences(referencesType);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        builder.populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBRDetailsType.getEquipments(), "Should set equipments");
        assertNull(piBRDetailsType.getEquipments().getEquipment().get(0).getEquipmentReferences(),
            "Should not set equipment references when value is empty");
    }
}
