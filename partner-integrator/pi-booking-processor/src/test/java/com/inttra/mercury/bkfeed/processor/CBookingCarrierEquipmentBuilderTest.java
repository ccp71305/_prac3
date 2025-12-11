package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ControlledAtmosphereSettingsType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.SpecialServicesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKServiceTypeValues;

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

    @Test
    public void testPopulateEquipments_WithEquipmentIdentifier_SetsIdentifier() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType identifierType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType();
        identifierType.setActual("True");
        identifierType.setValue("ABCD1234567");
        equipmentType.setEquipmentIdentifier(identifierType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentIdentifier());
        assertFalse(resultEquipment.getEquipmentIdentifier().isEmpty());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getEquipmentIdentifier().get(0).getActual());
        assertEquals("ABCD1234567", resultEquipment.getEquipmentIdentifier().get(0).getValue());
    }

    @Test
    public void testPopulateEquipments_WithEquipmentIdentifierFalse_SetsIdentifierFalse() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType identifierType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType();
        identifierType.setActual("False");
        identifierType.setValue("EFGH9876543");
        equipmentType.setEquipmentIdentifier(identifierType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentIdentifier());
        assertEquals(IndicatorTypeValues.FALSE, resultEquipment.getEquipmentIdentifier().get(0).getActual());
    }

    @Test
    public void testPopulateEquipments_WithEquipmentSizeType_SetsSizeType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentSizeTypeType sizeType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.EquipmentSizeTypeType();
        StringAttributeTypeType codeType = new StringAttributeTypeType();
        codeType.setType("ISO");
        codeType.setValue("22G1");
        sizeType.getCode().add(codeType);
        sizeType.setDescription("20 foot General Purpose Container");
        equipmentType.setEquipmentSizeType(sizeType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentSizeType());
        assertEquals("20 foot General Purpose Container", resultEquipment.getEquipmentSizeType().getDescription());
    }

    @Test
    public void testPopulateEquipments_WithServiceTypeFCLFCL_SetsServiceType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setServiceType("FCL/FCL"); // Matches IBookingFeedConstants.EXPORT_BC_BK_HARM_FCLFCL

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getServiceType());
    }

    @Test
    public void testPopulateEquipments_WithServiceTypeFCLLCL_SetsServiceType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setServiceType("FCL/LCL"); // Matches IBookingFeedConstants.EXPORT_BC_BK_HARM_FCLLCL

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(PIBKServiceTypeValues.FCLLCL, resultEquipment.getServiceType());
    }

    @Test
    public void testPopulateEquipments_WithNetVolume_SetsVolume() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        MeasurementType volumeType = new MeasurementType();
        volumeType.setUOM("MTQ");
        volumeType.setValue("33");
        equipmentType.setEquipmentNetVolume(volumeType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentNetVolume());
    }

    @Test
    public void testPopulateEquipments_WithReferences_SetsReferences() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("CustomerLoadReference"); // Must match IBookingFeedConstants value
        referenceType.setValue("BK123456");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipments_WithComments_SetsComments() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType commentType = new StringAttributeTypeType();
        commentType.setType("EquipmentComments"); // Must match IBookingFeedConstants value
        commentType.setValue("Handle with care");
        commentsType.getComment().add(commentType);
        equipmentType.setComments(commentsType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getComments());
    }

    @Test
    public void testPopulateEquipments_WithReeferDetails_SetsReeferDetails() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setValue("5");
        temperature.setUOM("CEL");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
    }

    @Test
    public void testPopulateEquipments_WithReeferVentSetting_SetsVentSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("Open");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(VentSettingValues.OPEN, resultEquipment.getReeferDetails().getVentSetting());
    }

    @Test
    public void testPopulateEquipments_WithReeferAirFlow_SetsAirFlow() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setValue("100");
        airFlow.setUOM("CBM");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getAirFlow());
    }

    @Test
    public void testPopulateEquipments_WithSpecialServices_SetsSpecialServices() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("AboveDeck"); // Must match IBookingFeedConstants value
        equipmentType.setSpecialServices(specialServices);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getSpecialServices());
    }

    @Test
    public void testPopulateEquipments_WithOutOfGaugeDetails_SetsOutOfGaugeDetails() {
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
        length.setUOM("Meter"); // Must match IBookingFeedConstants value
        outOfGauge.setLength(length); // Builder checks for length, height, or width
        equipmentType.setEquipmentOutOfGaugeDetails(outOfGauge);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentOutOfGaugeDetails());
    }

    @Test
    public void testPopulateEquipments_WithHaulage_SetsHaulage() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        equipmentType.setEquipmentHaulage(haulage);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
    }

    @Test
    public void testPopulateEquipments_WithInvalidEquipmentCount_HandlesGracefully() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("invalid");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert - should handle exception gracefully
        assertNotNull(keBCDetailsType.getEquipments());
    }

    @Test
    public void testPopulateEquipments_WithZeroEquipmentCount_SetsZero() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("0");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(Integer.valueOf(0), resultEquipment.getEquipmentCount());
    }

    @Test
    public void testPopulateEquipments_WithLargeEquipmentCount_HandlesLargeNumbers() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("999999");

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(Integer.valueOf(999999), resultEquipment.getEquipmentCount());
    }

    @Test
    public void testPopulateEquipments_WithCompleteEquipment_PopulatesAllFields() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("2");
        equipmentType.setEquipmentSupplier("CarrierSupplied");
        equipmentType.setFullIndicator("True");
        equipmentType.setServiceType("FCL/FCL"); // Use correct constant format
        
        MeasurementType weightType = new MeasurementType();
        weightType.setUOM("KGM");
        weightType.setValue("2000");
        equipmentType.setEquipmentNetWeight(weightType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertEquals(Integer.valueOf(2), resultEquipment.getEquipmentCount());
        assertEquals(EquipmentSupplierTypeValues.CARRIER_SUPPLIED, resultEquipment.getEquipmentSupplier());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getFullIndicator());
        assertEquals(PIBKServiceTypeValues.FCLFCL, resultEquipment.getServiceType());
        assertNotNull(resultEquipment.getEquipmentNetWeight());
    }

    @Test
    public void testGetObject_WithAbstractClass_HandlesException() {
        // This tests the exception handling in getObject when instantiation fails
        try {
            // Attempting to instantiate an interface/abstract class should be handled
            Object result = CBookingCarrierEquipmentBuilder.getObject(PIBCEquipmentType.EquipmentReferences.class, null);
            // If it doesn't throw, it should return null or handle gracefully
            assertNotNull(result);
        } catch (Exception e) {
            // Exception is expected for abstract/interface types
            assertTrue(e.getMessage().contains("InstantiationException") || 
                      e.getMessage().contains("IllegalAccessException") ||
                      e instanceof RuntimeException);
        }
    }

    @Test
    public void testGetHaulageAddressRole_WithShipFromDoorRole_SetsCorrectRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertNotNull(resultEquipment.getEquipmentHaulage().getHaulagePoint());
        assertFalse(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        assertEquals(PIBCHaulagePartyTypeValues.SHIP_FROM_DOOR, 
                    resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithShipToDoorRole_SetsCorrectRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipToDoor");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertNotNull(resultEquipment.getEquipmentHaulage().getHaulagePoint());
        assertFalse(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        assertEquals(PIBCHaulagePartyTypeValues.SHIP_TO_DOOR, 
                    resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithIntermediateStopOffRole_SetsCorrectRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("IntermediateStopOff");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertNotNull(resultEquipment.getEquipmentHaulage().getHaulagePoint());
        assertFalse(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        assertEquals(PIBCHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF, 
                    resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithFullDropOffRole_SetsCorrectRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("FullDropOFF");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertNotNull(resultEquipment.getEquipmentHaulage().getHaulagePoint());
        assertFalse(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        assertEquals(PIBCHaulagePartyTypeValues.FULL_DROP_OFF, 
                    resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithEmptyPickUpRole_SetsCorrectRole() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("EmptyPickUp");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        assertNotNull(resultEquipment.getEquipmentHaulage().getHaulagePoint());
        assertFalse(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        assertEquals(PIBCHaulagePartyTypeValues.EMPTY_PICK_UP, 
                    resultEquipment.getEquipmentHaulage().getHaulagePoint().get(0).getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithNullRole_DoesNotPopulateHaulagePoint() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole(null);
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        // When role is null, getHaulageAddress should return null, so haulage point list should be empty or null
        if (resultEquipment.getEquipmentHaulage().getHaulagePoint() != null) {
            assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        }
    }

    @Test
    public void testGetHaulageAddressRole_WithUnrecognizedRole_DoesNotPopulateHaulagePoint() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("UnrecognizedRole");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        // When role is unrecognized, getHaulageAddressRole returns null, so haulage point should be empty or null
        if (resultEquipment.getEquipmentHaulage().getHaulagePoint() != null) {
            assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        }
    }

    @Test
    public void testGetHaulageAddressRole_WithEmptyRole_DoesNotPopulateHaulagePoint() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();        equipmentType.setReeferDetails(reeferDetails);        EquipmentHaulageType haulage = new EquipmentHaulageType();
        haulage.setHaulageArrangement("CarrierHaulage");
        
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        
        equipmentType.setEquipmentHaulage(haulage);
        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentHaulage());
        // When role is empty, CBKFeedUtil.isEmpty returns true, so haulage point should be empty or null
        if (resultEquipment.getEquipmentHaulage().getHaulagePoint() != null) {
            assertTrue(resultEquipment.getEquipmentHaulage().getHaulagePoint().isEmpty());
        }
    }

    @Test
    public void testPopulateReeferDetails_WithNullReeferDetails_DoesNotSetReeferDetails() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        equipmentType.setReeferDetails(null);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNull(resultEquipment.getReeferDetails());
    }

    @Test
    public void testPopulateReeferDetails_WithInactiveReeferIndicatorTrue_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getInactiveReeferIndicator());
    }

    @Test
    public void testPopulateReeferDetails_WithTemperatureCelsius_SetsTemperature() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setValue("5");
        temperature.setUOM("CEL");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getTemperature());
        assertEquals(new BigDecimal("5"), resultEquipment.getReeferDetails().getTemperature().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithTemperatureFahrenheit_SetsTemperature() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setValue("41");
        temperature.setUOM("FAH");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getTemperature());
        assertEquals(new BigDecimal("41"), resultEquipment.getReeferDetails().getTemperature().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithVentSettingOpen_SetsVentSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("Open");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(VentSettingValues.OPEN, resultEquipment.getReeferDetails().getVentSetting());
    }

    @Test
    public void testPopulateReeferDetails_WithVentSettingClosed_SetsVentSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("Closed");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(VentSettingValues.CLOSED, resultEquipment.getReeferDetails().getVentSetting());
    }

    @Test
    public void testPopulateReeferDetails_WithAirFlowCBF_SetsAirFlow() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setValue("100");
        airFlow.setUOM("CBF");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getAirFlow());
        assertEquals(new BigDecimal("100"), resultEquipment.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithAirFlowCBM_SetsAirFlow() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setValue("50");
        airFlow.setUOM("CBM");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getAirFlow());
        assertEquals(new BigDecimal("50"), resultEquipment.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithHumidificationRequested_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setHumidificationRequested("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getHumidificationRequested());
    }

    @Test
    public void testPopulateReeferDetails_WithPercentHumidity_SetsHumidity() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setValue("85");
        humidity.setUOM("PercentOfMoistureInAir");
        reeferDetails.setPercentHumidity(humidity);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getPercentHumidity());
        assertEquals(new BigDecimal("85"), resultEquipment.getReeferDetails().getPercentHumidity().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithGensetRequested_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setGensetRequested("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getGensetRequested());
    }

    @Test
    public void testPopulateReeferDetails_WithControlledAtmosphereRequested_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setControlledAtmosphereRequested("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getControlledAtmosphereRequested());
    }

    @Test
    public void testPopulateReeferDetails_WithControlledAtmosphereSettingsNitrogen_SetsSettings() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType atmosphereSettings = new ControlledAtmosphereSettingsType();
        atmosphereSettings.setGas("Nitrogen");
        atmosphereSettings.setValue("78");
        atmosphereSettings.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(atmosphereSettings);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        assertEquals(new BigDecimal("78"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithControlledAtmosphereSettingsOxygen_SetsSettings() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType atmosphereSettings = new ControlledAtmosphereSettingsType();
        atmosphereSettings.setGas("Oxygen");
        atmosphereSettings.setValue("21");
        atmosphereSettings.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(atmosphereSettings);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        assertEquals(new BigDecimal("21"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithControlledAtmosphereSettingsCarbonDioxide_SetsSettings() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType atmosphereSettings = new ControlledAtmosphereSettingsType();
        atmosphereSettings.setGas("CarbonDioxide");
        atmosphereSettings.setValue("5");
        atmosphereSettings.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(atmosphereSettings);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        assertEquals(new BigDecimal("5"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithSuperFreezerRequested_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setSuperFreezerRequested("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getSuperFreezerRequested());
    }

    @Test
    public void testPopulateReeferDetails_WithIntransitColdSterilizationRequested_SetsIndicator() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setIntransitColdSterilizationRequested("True");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, resultEquipment.getReeferDetails().getIntransitColdSterilizationRequested());
    }

    @Test
    public void testPopulateReeferDetails_WithUSDProbesCount_SetsCount() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setUSDProbesCount("3");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals("3", resultEquipment.getReeferDetails().getUSDProbesCount());
    }

    @Test
    public void testPopulateReeferDetails_WithReeferProbesCount_SetsCount() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setReeferProbesCount("2");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals("2", resultEquipment.getReeferDetails().getReeferProbesCount());
    }

    @Test
    public void testPopulateReeferDetails_WithTemperatureVariance_SetVariance() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setTemperatureVariance("2.5");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertEquals("2.5", resultEquipment.getReeferDetails().getTemperatureVariance());
    }

    @Test
    public void testPopulateReeferDetails_WithTemperatureControlInstructions_SetsInstructions() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.getTemperatureControlInstructions().add("Keep temperature stable");
        reeferDetails.getTemperatureControlInstructions().add("Monitor continuously");
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getTemperatureControlInstructions());
        assertTrue(resultEquipment.getReeferDetails().getTemperatureControlInstructions().contains("Keep temperature stable"));
    }

    @Test
    public void testPopulateReeferDetails_WithReeferSubcontractorParty_SetsReeferParties() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setValue("5");
        temperature.setUOM("CEL");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ReeferSubcontractor");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getReeferParties());
    }

    @Test
    public void testPopulateReeferDetails_WithNonSubcontractorParty_DoesNotSetReeferParties() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setValue("5");
        temperature.setUOM("CEL");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);
        
        EquipmentHaulageType haulage = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulage);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNull(resultEquipment.getReeferDetails().getReeferParties());
    }

    @Test
    public void testPopulateEquipmentReference_WithCustomerLoadReference_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("CustomerLoadReference");
        referenceType.setValue("CLR123456");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("CLR123456", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithContainerReleaseNumber_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("ContainerReleaseNumber");
        referenceType.setValue("CRN789012");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("CRN789012", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithVehicleIdentificationNumber_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("VehicleIdentificationNumber");
        referenceType.setValue("VIN1234567890123");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("VIN1234567890123", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithPurchaseOrderNumber_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("PurchaseOrderNumber");
        referenceType.setValue("PO-2024-001");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("PO-2024-001", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithCanadianCargoControlNumber_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("CanadianCargoControlNumber");
        referenceType.setValue("CCCN-CA-12345");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("CCCN-CA-12345", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithUniqueConsignmentNumber_SetsCorrectType() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("UniqueConsignmentNumber");
        referenceType.setValue("UCN-2024-XYZ");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertFalse(resultEquipment.getEquipmentReferences().getReference().isEmpty());
        assertEquals("UCN-2024-XYZ", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithUnrecognizedType_DoesNotAddReference() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("UnknownReferenceType");
        referenceType.setValue("UNKNOWN-123");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Unrecognized types trigger 'continue', so no reference should be added
        assertNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipmentReference_WithNullType_DoesNotAddReference() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType(null);
        referenceType.setValue("VALUE-123");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Null type should be caught by isEmpty check
        assertNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipmentReference_WithEmptyType_DoesNotAddReference() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("");
        referenceType.setValue("VALUE-123");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Empty type should be caught by isEmpty check
        assertNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipmentReference_WithNullValue_DoesNotAddReference() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("CustomerLoadReference");
        referenceType.setValue(null);
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Null value should be caught by isEmpty check
        assertNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipmentReference_WithEmptyValue_DoesNotAddReference() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("CustomerLoadReference");
        referenceType.setValue("");
        referencesType.getReference().add(referenceType);
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Empty value should be caught by isEmpty check
        assertNull(resultEquipment.getEquipmentReferences());
    }

    @Test
    public void testPopulateEquipmentReference_WithMultipleReferences_AddsAllValidReferences() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        
        ReferenceType reference1 = new ReferenceType();
        reference1.setType("CustomerLoadReference");
        reference1.setValue("CLR123");
        referencesType.getReference().add(reference1);
        
        ReferenceType reference2 = new ReferenceType();
        reference2.setType("PurchaseOrderNumber");
        reference2.setValue("PO456");
        referencesType.getReference().add(reference2);
        
        ReferenceType reference3 = new ReferenceType();
        reference3.setType("VehicleIdentificationNumber");
        reference3.setValue("VIN789");
        referencesType.getReference().add(reference3);
        
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        assertEquals(3, resultEquipment.getEquipmentReferences().getReference().size());
        assertEquals("CLR123", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
        assertEquals("PO456", resultEquipment.getEquipmentReferences().getReference().get(1).getValue());
        assertEquals("VIN789", resultEquipment.getEquipmentReferences().getReference().get(2).getValue());
    }

    @Test
    public void testPopulateEquipmentReference_WithMixedValidAndInvalidReferences_AddsOnlyValidReferences() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType referencesType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType();
        
        ReferenceType reference1 = new ReferenceType();
        reference1.setType("CustomerLoadReference");
        reference1.setValue("CLR123");
        referencesType.getReference().add(reference1);
        
        ReferenceType reference2 = new ReferenceType();
        reference2.setType("UnknownType");
        reference2.setValue("UNKNOWN");
        referencesType.getReference().add(reference2);
        
        ReferenceType reference3 = new ReferenceType();
        reference3.setType("PurchaseOrderNumber");
        reference3.setValue("");
        referencesType.getReference().add(reference3);
        
        ReferenceType reference4 = new ReferenceType();
        reference4.setType("VehicleIdentificationNumber");
        reference4.setValue("VIN789");
        referencesType.getReference().add(reference4);
        
        equipmentType.setEquipmentReferences(referencesType);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getEquipmentReferences());
        // Only 2 valid references should be added (reference2 has unknown type, reference3 has empty value)
        assertEquals(2, resultEquipment.getEquipmentReferences().getReference().size());
        assertEquals("CLR123", resultEquipment.getEquipmentReferences().getReference().get(0).getValue());
        assertEquals("VIN789", resultEquipment.getEquipmentReferences().getReference().get(1).getValue());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithEmptySettings_ReturnsNull() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        // Empty list - getControlledAtmosphereSettings() returns empty list by default
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // When no valid settings, reefer details may not be created at all
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithValidNitrogenSetting_AddsSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("78.0");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        assertEquals(1, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(new BigDecimal("78.0"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithValidOxygenSetting_AddsSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Oxygen");
        setting.setValue("21.0");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(new BigDecimal("21.0"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithValidCarbonDioxideSetting_AddsSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("CarbonDioxide");
        setting.setValue("0.04");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(new BigDecimal("0.04"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithUnrecognizedGas_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Argon");
        setting.setValue("1.0");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Unrecognized gas triggers continue, so no settings should be added, and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertTrue(resultEquipment.getReeferDetails().getControlledAtmosphereSettings() == null ||
                      resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithInvalidUOM_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("78.0");
        setting.setUOM("PPM"); // Invalid UOM
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Invalid UOM triggers continue, so no settings should be added, and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertTrue(resultEquipment.getReeferDetails().getControlledAtmosphereSettings() == null ||
                      resultEquipment.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithNullGas_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas(null);
        setting.setValue("78.0");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Null gas caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithEmptyGas_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("");
        setting.setValue("78.0");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Empty gas caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithNullValue_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue(null);
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Null value caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithEmptyValue_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Empty value caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithNullUOM_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("78.0");
        setting.setUOM(null);
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Null UOM caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithEmptyUOM_DoesNotAddSetting() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("78.0");
        setting.setUOM("");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        // Empty UOM caught by isEmpty check, so no settings added and reefer details won't be created
        if (resultEquipment.getReeferDetails() != null) {
            assertNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        }
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithInvalidValue_HandlesException() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        ControlledAtmosphereSettingsType setting = new ControlledAtmosphereSettingsType();
        setting.setGas("Nitrogen");
        setting.setValue("invalid-number");
        setting.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting);
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        // Exception in BigDecimal conversion is caught, but setting is still added with null value
        // The setting will be added to the list even if value conversion fails
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithMultipleValidSettings_AddsAllSettings() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        
        ControlledAtmosphereSettingsType setting1 = new ControlledAtmosphereSettingsType();
        setting1.setGas("Nitrogen");
        setting1.setValue("78.0");
        setting1.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting1);
        
        ControlledAtmosphereSettingsType setting2 = new ControlledAtmosphereSettingsType();
        setting2.setGas("Oxygen");
        setting2.setValue("21.0");
        setting2.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting2);
        
        ControlledAtmosphereSettingsType setting3 = new ControlledAtmosphereSettingsType();
        setting3.setGas("CarbonDioxide");
        setting3.setValue("0.04");
        setting3.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting3);
        
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(3, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(new BigDecimal("78.0"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
        assertEquals(new BigDecimal("21.0"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(1).getValue());
        assertEquals(new BigDecimal("0.04"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(2).getValue());
    }

    @Test
    public void testGetControlledAtmosphereSettings_WithMixedValidAndInvalidSettings_AddsOnlyValidSettings() {
        // Arrange
        PIBCDetailsType keBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);

        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        
        ControlledAtmosphereSettingsType setting1 = new ControlledAtmosphereSettingsType();
        setting1.setGas("Nitrogen");
        setting1.setValue("78.0");
        setting1.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting1);
        
        ControlledAtmosphereSettingsType setting2 = new ControlledAtmosphereSettingsType();
        setting2.setGas("Argon"); // Invalid gas
        setting2.setValue("1.0");
        setting2.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting2);
        
        ControlledAtmosphereSettingsType setting3 = new ControlledAtmosphereSettingsType();
        setting3.setGas("Oxygen");
        setting3.setValue("");  // Empty value
        setting3.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting3);
        
        ControlledAtmosphereSettingsType setting4 = new ControlledAtmosphereSettingsType();
        setting4.setGas("CarbonDioxide");
        setting4.setValue("0.04");
        setting4.setUOM("Percent");
        reeferDetails.getControlledAtmosphereSettings().add(setting4);
        
        equipmentType.setReeferDetails(reeferDetails);

        equipmentsType.getEquipment().add(equipmentType);
        bkHarmDetailsType.setEquipments(equipmentsType);

        // Act
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        PIBCEquipmentType resultEquipment = keBCDetailsType.getEquipments().getEquipment().get(0);
        assertNotNull(resultEquipment.getReeferDetails());
        assertNotNull(resultEquipment.getReeferDetails().getControlledAtmosphereSettings());
        // Only 2 valid settings should be added (setting2 has invalid gas, setting3 has empty value)
        assertEquals(2, resultEquipment.getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(new BigDecimal("78.0"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
        assertEquals(new BigDecimal("0.04"), resultEquipment.getReeferDetails().getControlledAtmosphereSettings().get(1).getValue());
    }

}


