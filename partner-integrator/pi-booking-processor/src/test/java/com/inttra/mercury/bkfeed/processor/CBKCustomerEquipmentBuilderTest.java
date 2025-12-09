package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.AddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentSizeTypeType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipmentCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePointType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;

import java.math.BigDecimal;
import java.util.List;

public class CBKCustomerEquipmentBuilderTest {

    private TestCBKCustomerEquipmentBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new TestCBKCustomerEquipmentBuilder();
    }

    // ========== Tests for getObject method ==========

    @Test
    public void testGetObject_WithNullObject_ShouldCreateNewInstance() {
        PIBREquipmentType result = builder.getObject(PIBREquipmentType.class, null);
        assertNotNull(result);
        assertTrue(result instanceof PIBREquipmentType);
    }

    @Test
    public void testGetObject_WithExistingObject_ShouldReturnSameInstance() {
        PIBREquipmentType existingObject = new PIBREquipmentType();
        PIBREquipmentType result = builder.getObject(PIBREquipmentType.class, existingObject);
        assertSame(existingObject, result);
    }

    @Test
    public void testGetObject_WithDifferentTypes_ShouldCreateCorrectType() {
        PIBREquipHaulageType result1 = builder.getObject(PIBREquipHaulageType.class, null);
        PIBREquipReeferDetailsType result2 = builder.getObject(PIBREquipReeferDetailsType.class, null);
        
        assertNotNull(result1);
        assertNotNull(result2);
        assertTrue(result1 instanceof PIBREquipHaulageType);
        assertTrue(result2 instanceof PIBREquipReeferDetailsType);
    }

    // ========== Tests for populateEquipmentCount method ==========

    @Test
    public void testPopulateEquipmentCount_WithValidNumber_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("10");

        builder.populateEquipmentCount(piBREquipmentType, equipmentType);

        assertEquals(10, piBREquipmentType.getEquipmentCount());
    }

    @Test
    public void testPopulateEquipmentCount_WithInvalidNumber_ShouldHandleException() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("invalid");

        builder.populateEquipmentCount(piBREquipmentType, equipmentType);

        // Exception is caught and logged, field remains at default value (0)
        assertEquals(0, piBREquipmentType.getEquipmentCount());
    }

    @Test
    public void testPopulateEquipmentCount_WithEmptyString_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("");

        builder.populateEquipmentCount(piBREquipmentType, equipmentType);

        // Empty string not processed, remains at default value (0)
        assertEquals(0, piBREquipmentType.getEquipmentCount());
    }

    // ========== Tests for populateEquipmentIdentifier method ==========

    @Test
    public void testPopulateEquipmentIdentifier_WithTrueActual_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType identifier = 
            new com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType();
        identifier.setActual("True");
        identifier.setValue("ABC123");
        equipmentType.setEquipmentIdentifier(identifier);

        builder.populateEquipmentIdentifier(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentIdentifier());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getEquipmentIdentifier().getActual());
        assertEquals("ABC123", piBREquipmentType.getEquipmentIdentifier().getValue());
    }

    @Test
    public void testPopulateEquipmentIdentifier_WithFalseActual_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType identifier = 
            new com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType();
        identifier.setActual("false");
        identifier.setValue("XYZ789");
        equipmentType.setEquipmentIdentifier(identifier);

        builder.populateEquipmentIdentifier(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentIdentifier());
        assertEquals(IndicatorTypeValues.FALSE, piBREquipmentType.getEquipmentIdentifier().getActual());
    }

    @Test
    public void testPopulateEquipmentIdentifier_WithNullIdentifier_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();

        builder.populateEquipmentIdentifier(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentIdentifier());
    }

    // ========== Tests for populateEquipmentSizeType method ==========

    @Test
    public void testPopulateEquipmentSizeType_WithISOCode_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        StringAttributeTypeType code = new StringAttributeTypeType();
        code.setType("ISO");
        code.setValue("20GP");
        sizeType.getCode().add(code);
        sizeType.setDescription("20 Foot General Purpose");
        equipmentType.setEquipmentSizeType(sizeType);

        builder.populateEquipmentSizeType(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentSizeType());
        assertEquals(PIEquipmentCodeTypeValues.ISO, piBREquipmentType.getEquipmentSizeType().getCode().getType());
        assertEquals("20GP", piBREquipmentType.getEquipmentSizeType().getCode().getValue());
        assertEquals("20 Foot General Purpose", piBREquipmentType.getEquipmentSizeType().getDescription());
    }

    @Test
    public void testPopulateEquipmentSizeType_WithNullSizeType_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();

        builder.populateEquipmentSizeType(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentSizeType());
    }

    // ========== Tests for populateEquipmentSupplier method ==========

    @Test
    public void testPopulateEquipmentSupplier_WithShipperSupplied_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentSupplier("ShipperSupplied");

        builder.populateEquipmentSupplier(piBREquipmentType, equipmentType);

        assertEquals(EquipmentSupplierTypeValues.SHIPPER_SUPPLIED, piBREquipmentType.getEquipmentSupplier());
    }

    @Test
    public void testPopulateEquipmentSupplier_WithCarrierSupplied_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentSupplier("CarrierSupplied");

        builder.populateEquipmentSupplier(piBREquipmentType, equipmentType);

        assertEquals(EquipmentSupplierTypeValues.CARRIER_SUPPLIED, piBREquipmentType.getEquipmentSupplier());
    }

    @Test
    public void testPopulateEquipmentSupplier_WithEmptySupplier_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setEquipmentSupplier("");

        builder.populateEquipmentSupplier(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getEquipmentSupplier());
    }

    // ========== Tests for populateServiceType method ==========

    @Test
    public void testPopulateServiceType_WithFCLFCL_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setServiceType("FCL/FCL");

        builder.populateServiceType(piBREquipmentType, equipmentType);

        assertEquals(PIBKServiceTypeValues.FCLFCL, piBREquipmentType.getServiceType());
    }

    @Test
    public void testPopulateServiceType_WithFCLLCL_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setServiceType("FCL/LCL");

        builder.populateServiceType(piBREquipmentType, equipmentType);

        assertEquals(PIBKServiceTypeValues.FCLLCL, piBREquipmentType.getServiceType());
    }

    @Test
    public void testPopulateServiceType_WithEmptyServiceType_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.setServiceType("");

        builder.populateServiceType(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getServiceType());
    }

    // ========== Tests for populateEquipmentComments method ==========

    @Test
    public void testPopulateEquipmentComments_WithValidComments_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType("EquipmentComments");
        comment.setValue("Handle with care");
        commentsType.getComment().add(comment);
        equipmentType.setComments(commentsType);

        builder.populateEquipmentComments(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getComments());
        assertEquals(PIBKEquipCommentTypeValues.EQUIPMENT_COMMENTS, piBREquipmentType.getComments().getType());
        assertEquals("Handle with care", piBREquipmentType.getComments().getValue());
    }

    @Test
    public void testPopulateEquipmentComments_WithMultipleComments_ShouldConcatenate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment1 = new StringAttributeTypeType();
        comment1.setType("EquipmentComments");
        comment1.setValue("Fragile");
        StringAttributeTypeType comment2 = new StringAttributeTypeType();
        comment2.setType("EquipmentComments");
        comment2.setValue("Keep dry");
        commentsType.getComment().add(comment1);
        commentsType.getComment().add(comment2);
        equipmentType.setComments(commentsType);

        builder.populateEquipmentComments(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getComments());
        assertEquals("Fragile Keep dry", piBREquipmentType.getComments().getValue());
    }

    @Test
    public void testPopulateEquipmentComments_WithNullComments_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();

        builder.populateEquipmentComments(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getComments());
    }

    // ========== Tests for populateReeferDetails method ==========

    @Test
    public void testPopulateReeferDetails_WithTemperature_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("-18.5");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("-18.5"), piBREquipmentType.getReeferDetails().getTemperature().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithFahrenheitTemperature_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("FAH");
        temperature.setValue("32.0");
        reeferDetails.setTemperature(temperature);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(TemperatureUOMTypeValues.FAH, piBREquipmentType.getReeferDetails().getTemperature().getUOM());
    }

    @Test
    public void testPopulateReeferDetails_WithAirFlow_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CFT");
        airFlow.setValue("100.0");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBF, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
        assertEquals(new BigDecimal("100.0"), piBREquipmentType.getReeferDetails().getAirFlow().getValue());
    }

    @Test
    public void testPopulateReeferDetails_WithCBMAirFlow_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("CBM");
        airFlow.setValue("50.5");
        reeferDetails.setAirFlow(airFlow);
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(AirFlowUOMTypeValues.CBM, piBREquipmentType.getReeferDetails().getAirFlow().getUOM());
    }

    @Test
    public void testPopulateReeferDetails_WithTemperatureControlInstructions_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.getTemperatureControlInstructions().add("Maintain constant temperature");
        reeferDetails.getTemperatureControlInstructions().add("Monitor regularly");
        equipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getTemperatureControlInstructions());
        assertTrue(piBREquipmentType.getReeferDetails().getTemperatureControlInstructions().contains("Maintain"));
    }

    @Test
    public void testPopulateReeferDetails_WithNullReeferDetails_ShouldNotPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();

        builder.populateReeferDetails(piBREquipmentType, equipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    // ========== Tests for populateReeferParty method ==========

    @Test
    public void testPopulateReeferParty_WithDUNSNumber_ShouldPopulate() {
        PIBRReeferPartiesType reeferPartiesType = new PIBRReeferPartiesType();
        PartyType partyType = new PartyType();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("123456789");
        partyType.getPartyIdentifier().add(identifier);

        builder.populateReeferParty(reeferPartiesType, partyType);

        assertNotNull(reeferPartiesType.getParty());
        assertEquals("123456789", reeferPartiesType.getParty().getDUNSNumber());
    }

    @Test
    public void testPopulateReeferParty_WithPassThroughCode_ShouldPopulate() {
        PIBRReeferPartiesType reeferPartiesType = new PIBRReeferPartiesType();
        PartyType partyType = new PartyType();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("PassThroughCode");
        identifier.setValue("PTC123");
        partyType.getPartyIdentifier().add(identifier);

        builder.populateReeferParty(reeferPartiesType, partyType);

        assertNotNull(reeferPartiesType.getParty());
        assertEquals("PTC123", reeferPartiesType.getParty().getPassThroughCode());
    }

    // ========== Tests for populateEquipmentHaulage method ==========

    @Test
    public void testPopulateEquipmentHaulage_WithCarrierCarrierArrangement_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentHaulageType haulageType = new EquipmentHaulageType();
        haulageType.setHaulageArrangement("CarrierCarrier");
        equipmentType.setEquipmentHaulage(haulageType);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentHaulage());
        assertEquals(HaulageTypeValues.CARRIER_CARRIER, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    public void testPopulateEquipmentHaulage_WithCarrierMerchantArrangement_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentHaulageType haulageType = new EquipmentHaulageType();
        haulageType.setHaulageArrangement("CarrierMerchant");
        equipmentType.setEquipmentHaulage(haulageType);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.CARRIER_MERCHANT, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    public void testPopulateEquipmentHaulage_WithMerchantCarrierArrangement_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentHaulageType haulageType = new EquipmentHaulageType();
        haulageType.setHaulageArrangement("MerchantCarrier");
        equipmentType.setEquipmentHaulage(haulageType);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.MERCHANT_CARRIER, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    public void testPopulateEquipmentHaulage_WithMerchantMerchantArrangement_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentHaulageType haulageType = new EquipmentHaulageType();
        haulageType.setHaulageArrangement("MerchantMerchant");
        equipmentType.setEquipmentHaulage(haulageType);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertEquals(HaulageTypeValues.MERCHANT_MERCHANT, piBREquipmentType.getEquipmentHaulage().getHaulageArrangement());
    }

    @Test
    public void testPopulateEquipmentHaulage_WithHaulagePoint_ShouldPopulate() {
        PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
        EquipmentType equipmentType = new EquipmentType();
        EquipmentHaulageType haulageType = new EquipmentHaulageType();
        HaulagePointType haulagePoint = new HaulagePointType();
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        haulageAddress.getPartyName().add("Test Company");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulageType.getHaulagePoint().add(haulagePoint);
        equipmentType.setEquipmentHaulage(haulageType);

        builder.populateEquipmentHaulage(piBREquipmentType, equipmentType);

        assertNotNull(piBREquipmentType.getEquipmentHaulage());
        assertFalse(piBREquipmentType.getEquipmentHaulage().getHaulagePoint().isEmpty());
    }

    // ========== Tests for getHaulageAddress method ==========

    @Test
    public void testGetHaulageAddress_WithShipFromDoorRole_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        haulageAddress.getPartyName().add("Origin Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertNotNull(result.getHaulageAddress());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR, result.getHaulageAddress().getRole());
        assertTrue(result.getHaulageAddress().getPartyName().contains("Origin Company"));
    }

    @Test
    public void testGetHaulageAddress_WithShipToDoorRole_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipToDoor");
        haulageAddress.getPartyName().add("Destination Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddress_WithIntermediateStopOffRole_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("IntermediateStopOff");

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddress_WithEmptyPickUpRole_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("EmptyPickUp");

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.EMPTY_PICK_UP, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddress_WithFullDropOffRole_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("FullDropOFF");

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.FULL_DROP_OFF, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddress_WithNullRole_ShouldReturnNull() {
        PartyType haulageAddress = new PartyType();

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNull(result);
    }

    @Test
    public void testGetHaulageAddress_WithPartyIdentifier_ShouldPopulateCompanyId() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        haulageAddress.getPartyName().add("Test Company");
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("INTTRACompanyID");
        identifier.setValue("COMP123");
        haulageAddress.getPartyIdentifier().add(identifier);

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertNotNull(result.getHaulageAddress().getPartyIdentifier());
        assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, result.getHaulageAddress().getPartyIdentifier().getType());
        assertEquals("COMP123", result.getHaulageAddress().getPartyIdentifier().getValue());
    }

    @Test
    public void testGetHaulageAddress_WithDUNSNumberIdentifier_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipToDoor");
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("987654321");
        haulageAddress.getPartyIdentifier().add(identifier);

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals("987654321", result.getHaulageAddress().getDUNSNumber());
    }

    @Test
    public void testGetHaulageAddress_WithPassThroughCodeIdentifier_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("PassThroughCode");
        identifier.setValue("PASS999");
        haulageAddress.getPartyIdentifier().add(identifier);

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertEquals("PASS999", result.getHaulageAddress().getPassThroughCode());
    }

    @Test
    public void testGetHaulageAddress_WithContacts_ShouldPopulate() {
        PartyType haulageAddress = new PartyType();
        haulageAddress.setRole("ShipFromDoor");
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        contactsType.getContact().add(contact);
        haulageAddress.setContacts(contactsType);

        PIBRHaulagePointType result = builder.getHaulageAddress(haulageAddress);

        assertNotNull(result);
        assertNotNull(result.getHaulageAddress().getContacts());
    }

    // ========== Tests for getEquipmentContact method ==========

    @Test
    public void testGetEquipmentContact_WithEquipmentContactType_ShouldPopulate() {
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("Jane Smith");
        contactsType.getContact().add(contact);

        PIEquipmentContactType result = builder.getEquipmentContact(contactsType);

        assertNotNull(result);
        assertEquals(PIEquipmentContactTypeValues.EQUIPMENT_CONTACT, result.getType());
        assertEquals("Jane Smith", result.getName());
    }

    @Test
    public void testGetEquipmentContact_WithCommunicationDetails_ShouldPopulate() {
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("555-1234");
        commDetails.getFax().add("555-5678");
        commDetails.getEmail().add("test@example.com");
        contact.setCommunicationDetails(commDetails);
        contactsType.getContact().add(contact);

        PIEquipmentContactType result = builder.getEquipmentContact(contactsType);

        assertNotNull(result);
        assertNotNull(result.getCommunicationDetails());
        assertTrue(result.getCommunicationDetails().getPhone().contains("555-1234"));
        assertTrue(result.getCommunicationDetails().getFax().contains("555-5678"));
        assertTrue(result.getCommunicationDetails().getEmail().contains("test@example.com"));
    }

    @Test
    public void testGetEquipmentContact_WithNullContacts_ShouldReturnNull() {
        ContactsType contactsType = new ContactsType();

        PIEquipmentContactType result = builder.getEquipmentContact(contactsType);

        assertNull(result);
    }

    // ========== Tests for getHaulageAddressRole method (tested via getHaulageAddress) ==========

    @Test
    public void testGetHaulageAddressRole_WithShipFromDoorRole_ShouldReturnCorrectValue() {
        PartyType partyType = new PartyType();
        partyType.setRole("ShipFromDoor");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        assertNotNull(result);
        assertNotNull(result.getHaulageAddress());
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithShipToDoorRole_ShouldReturnCorrectValue() {
        PartyType partyType = new PartyType();
        partyType.setRole("ShipToDoor");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithIntermediateStopOffRole_ShouldReturnCorrectValue() {
        PartyType partyType = new PartyType();
        partyType.setRole("IntermediateStopOff");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithEmptyPickUpRole_ShouldReturnCorrectValue() {
        PartyType partyType = new PartyType();
        partyType.setRole("EmptyPickUp");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.EMPTY_PICK_UP, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithFullDropOffRole_ShouldReturnCorrectValue() {
        PartyType partyType = new PartyType();
        partyType.setRole("FullDropOFF");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        assertNotNull(result);
        assertEquals(PIBRHaulagePartyTypeValues.FULL_DROP_OFF, result.getHaulageAddress().getRole());
    }

    @Test
    public void testGetHaulageAddressRole_WithNullRole_ShouldReturnNull() {
        PartyType partyType = new PartyType();
        partyType.setRole(null);
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        // When role is null, getHaulageAddressRole returns null, so getHaulageAddress returns null
        assertNull(result);
    }

    @Test
    public void testGetHaulageAddressRole_WithUnrecognizedRole_ShouldReturnNull() {
        PartyType partyType = new PartyType();
        partyType.setRole("UnknownRole");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        // When role is not recognized, getHaulageAddressRole returns null, so getHaulageAddress returns null
        assertNull(result);
    }

    @Test
    public void testGetHaulageAddressRole_WithEmptyRole_ShouldReturnNull() {
        PartyType partyType = new PartyType();
        partyType.setRole("");
        partyType.getPartyName().add("Test Company");

        PIBRHaulagePointType result = builder.getHaulageAddress(partyType);

        // When role is empty string, it's not null but doesn't match any constant, so returns null
        assertNull(result);
    }

    // ========== Concrete test implementation of abstract class ==========

    /**
     * Concrete implementation of CBKCustomerEquipmentBuilder for testing purposes
     */
    private static class TestCBKCustomerEquipmentBuilder extends CBKCustomerEquipmentBuilder {
        @Override
        protected PIBREquipmentsType getEquipment(List<EquipmentType> bkHarmEquipmentTypeList) {
            PIBREquipmentsType result = new PIBREquipmentsType();
            if (bkHarmEquipmentTypeList != null && !bkHarmEquipmentTypeList.isEmpty()) {
                for (EquipmentType equipmentType : bkHarmEquipmentTypeList) {
                    PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
                    populateEquipmentCount(piBREquipmentType, equipmentType);
                    result.getEquipment().add(piBREquipmentType);
                }
            }
            return result;
        }
    }
}
