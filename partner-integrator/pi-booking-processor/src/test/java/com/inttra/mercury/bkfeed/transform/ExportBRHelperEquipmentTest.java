package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipmentCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePointType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;

/**
 * Unit tests for ExportBRHelper.getEquipment() method
 * Testing all branches to achieve full Sonar coverage
 */
class ExportBRHelperEquipmentTest {

    // ========== Batch 1: Basic Field Tests ==========

    @Test
    void testGetEquipment_WithNullInput_ShouldReturnNull() {
        Equipment result = ExportBRHelper.getEquipment(null);
        
        assertNull(result);
    }

    @Test
    void testGetEquipment_WithBasicFields_ShouldPopulateCount() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentCount(2);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertEquals(2, result.getCount());
    }

    @Test
    void testGetEquipment_WithEquipmentIdentifier_ShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        EquipmentIdentifierType identifier = new EquipmentIdentifierType();
        identifier.setValue("CONT123456");
        identifier.setActual(IndicatorTypeValues.TRUE);
        piEquipment.setEquipmentIdentifier(identifier);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertEquals("CONT123456", result.getIdentifierValue());
        assertTrue(result.isIdentifierIsActual());
    }

    @Test
    void testGetEquipment_WithEquipmentIdentifierActualFalse_ShouldSetFalse() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        EquipmentIdentifierType identifier = new EquipmentIdentifierType();
        identifier.setValue("CONT123456");
        identifier.setActual(IndicatorTypeValues.FALSE);
        piEquipment.setEquipmentIdentifier(identifier);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertEquals("CONT123456", result.getIdentifierValue());
        assertFalse(result.isIdentifierIsActual());
    }

    @Test
    void testGetEquipment_WithEquipmentIdentifierNullActual_ShouldNotSetActual() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        EquipmentIdentifierType identifier = new EquipmentIdentifierType();
        identifier.setValue("CONT123456");
        identifier.setActual(null);
        piEquipment.setEquipmentIdentifier(identifier);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertEquals("CONT123456", result.getIdentifierValue());
        // When actual is null, isIdentifierIsActual returns false (primitive boolean default)
        assertFalse(result.isIdentifierIsActual());
    }

    @Test
    void testGetEquipment_WithNullEquipmentIdentifier_ShouldNotPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentIdentifier(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getIdentifierValue());
    }

    @Test
    void testGetEquipment_WithEquipmentSizeType_ShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIEquipmentTypeType sizeType = new PIEquipmentTypeType();
        sizeType.setDescription("20 Foot Container");
        PIEquipmentCodeType code = new PIEquipmentCodeType();
        code.setType(PIEquipmentCodeTypeValues.ISO);
        code.setValue("22G1");
        sizeType.setCode(code);
        piEquipment.setEquipmentSizeType(sizeType);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getEquipmentSizeCode());
        assertEquals("20 Foot Container", result.getEquipmentSizeCode().getSizeCodeDescription());
        assertEquals("ISO", result.getEquipmentSizeCode().getSizeCodeType().name());
        assertEquals("22G1", result.getEquipmentSizeCode().getSizeCodeValue());
    }

    @Test
    void testGetEquipment_WithEquipmentSizeTypeNullCode_ShouldHandleNulls() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIEquipmentTypeType sizeType = new PIEquipmentTypeType();
        sizeType.setDescription("Container");
        sizeType.setCode(null);
        piEquipment.setEquipmentSizeType(sizeType);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getEquipmentSizeCode());
        assertEquals("Container", result.getEquipmentSizeCode().getSizeCodeDescription());
        assertNull(result.getEquipmentSizeCode().getSizeCodeType());
        assertNull(result.getEquipmentSizeCode().getSizeCodeValue());
    }

    @Test
    void testGetEquipment_WithEquipmentSizeCodeNullType_ShouldHandleNull() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIEquipmentTypeType sizeType = new PIEquipmentTypeType();
        PIEquipmentCodeType code = new PIEquipmentCodeType();
        code.setType(null);
        code.setValue("22G1");
        sizeType.setCode(code);
        piEquipment.setEquipmentSizeType(sizeType);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getEquipmentSizeCode());
        assertNull(result.getEquipmentSizeCode().getSizeCodeType());
        assertEquals("22G1", result.getEquipmentSizeCode().getSizeCodeValue());
    }

    @Test
    void testGetEquipment_WithNullEquipmentSizeType_ShouldNotPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentSizeType(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getEquipmentSizeCode());
    }

    @Test
    void testGetEquipment_WithSupplierAndServiceType_ShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentSupplier(EquipmentSupplierTypeValues.CARRIER_SUPPLIED);
        piEquipment.setServiceType(PIBKServiceTypeValues.FCLFCL);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertEquals("CarrierSupplied", result.getSupplierType());
        assertEquals("FCLFCL", result.getServiceType());
    }

    @Test
    void testGetEquipment_WithNullSupplierAndServiceType_ShouldHandleNull() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentSupplier(null);
        piEquipment.setServiceType(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getSupplierType());
        assertNull(result.getServiceType());
    }

    @Test
    void testGetEquipment_WithFullIndicatorTrue_ShouldSetTrue() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setFullIndicator(IndicatorTypeValues.TRUE);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertTrue(result.getFullIndicator());
    }

    @Test
    void testGetEquipment_WithFullIndicatorFalse_ShouldSetFalse() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setFullIndicator(IndicatorTypeValues.FALSE);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertFalse(result.getFullIndicator());
    }

    @Test
    void testGetEquipment_WithNullFullIndicator_ShouldNotSet() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setFullIndicator(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getFullIndicator());
    }

    @Test
    void testGetEquipment_WithNullReeferDetails_ShouldNotPopulateReefer() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setReeferDetails(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getAirFlow());
        assertNull(result.getAtmosphere());
        assertNull(result.getTemperature());
        assertNull(result.getReeferHandling());
    }

    // ========== Batch 2: Equipment References, Comments Tests ==========

    @Test
    void testGetEquipment_WithEquipmentReferences_ShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipmentType.EquipmentReferences references = new PIBREquipmentType.EquipmentReferences();
        
        PIBREquipReferenceType ref1 = new PIBREquipReferenceType();
        ref1.setValue("REF123");
        ref1.setType(PIBREquipReferenceTypeValues.PURCHASE_ORDER_NUMBER);
        
        PIBREquipReferenceType ref2 = new PIBREquipReferenceType();
        ref2.setValue("PO456");
        ref2.setType(PIBREquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE);
        
        references.getReference().add(ref1);
        references.getReference().add(ref2);
        piEquipment.setEquipmentReferences(references);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getReferences());
        assertEquals(2, result.getReferences().size());
        assertEquals("REF123", result.getReferences().get(0).getEquipmentReferenceValue());
        assertEquals("PurchaseOrderNumber", result.getReferences().get(0).getEquipmentReferenceType());
    }

    @Test
    void testGetEquipment_WithNullEquipmentReferences_ShouldNotPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentReferences(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        // Returns empty list when references are null
        assertNotNull(result.getReferences());
        assertEquals(0, result.getReferences().size());
    }

    @Test
    void testGetEquipment_WithNullReferenceList_ShouldNotPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipmentType.EquipmentReferences references = new PIBREquipmentType.EquipmentReferences();
        // Don't add any references - but getReference() returns empty list
        piEquipment.setEquipmentReferences(references);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        // Empty list in references results in empty list in result
        assertNotNull(result.getReferences());
        assertEquals(0, result.getReferences().size());
    }

    @Test
    void testGetEquipment_WithComments_ShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBKEquipmentCommentType comments = new PIBKEquipmentCommentType();
        comments.setValue("Handle with care");
        piEquipment.setComments(comments);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getComments());
        assertEquals(1, result.getComments().size());
        assertEquals("Handle with care", result.getComments().get(0));
    }

    @Test
    void testGetEquipment_WithNullComments_ShouldNotPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setComments(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getComments());
    }

    @Test
    void testGetEquipment_WithHaulageButNullHaulagePoint_ShouldPopulateWithEmptyPoints() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
        piEquipment.setEquipmentHaulage(haulage);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNotNull(result.getHaulage());
        assertEquals("MerchantMerchant", result.getHaulage().getArrangement());
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(0, result.getHaulage().getPoints().size());
    }

    @Test
    void testGetEquipment_WithNullHaulage_ShouldNotPopulateHaulage() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        piEquipment.setEquipmentHaulage(null);
        
        Equipment result = ExportBRHelper.getEquipment(piEquipment);
        
        assertNotNull(result);
        assertNull(result.getHaulage());
    }

    // ========== Batch 3: Reefer Details Tests ==========

    @Test
    void testGetEquipment_WithAirFlow_ShouldPopulateAirFlow() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        PIAirFlowType airFlow = new PIAirFlowType();
        airFlow.setValue(new BigDecimal("100.5"));
        airFlow.setUOM(AirFlowUOMTypeValues.CBM);
        reeferDetails.setAirFlow(airFlow);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getAirFlow());
        assertEquals(100.5, result.getAirFlow().getValue());
        assertNotNull(result.getAirFlow().getType());
    }

    @Test
    void testGetEquipment_WithNullAirFlowValue_ShouldHandleNull() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        PIAirFlowType airFlow = new PIAirFlowType();
        airFlow.setValue(null);
        airFlow.setUOM(AirFlowUOMTypeValues.CBM);
        reeferDetails.setAirFlow(airFlow);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getAirFlow());
        assertNull(result.getAirFlow().getValue());
    }

    @Test
    void testGetEquipment_WithControlledAtmosphere_ShouldPopulateAtmosphereList() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        List<PIBKControlledAtmosphereType> atmosphereSettings = new ArrayList<>();
        
        PIBKControlledAtmosphereType atm1 = new PIBKControlledAtmosphereType();
        atm1.setValue(new BigDecimal("5.5"));
        atm1.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm1.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphereSettings.add(atm1);

        PIBKControlledAtmosphereType atm2 = new PIBKControlledAtmosphereType();
        atm2.setValue(new BigDecimal("10.0"));
        atm2.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm2.setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
        atmosphereSettings.add(atm2);

        reeferDetails.getControlledAtmosphereSettings().addAll(atmosphereSettings);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(2, result.getAtmosphere().size());
        assertEquals("5.5", result.getAtmosphere().get(0).getSettingValue());
        assertEquals("10.0", result.getAtmosphere().get(1).getSettingValue());
    }

    @Test
    void testGetEquipment_WithPercentHumidity_ShouldAddToAtmosphereList() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        
        // First add controlled atmosphere
        List<PIBKControlledAtmosphereType> atmosphereSettings = new ArrayList<>();
        PIBKControlledAtmosphereType atm1 = new PIBKControlledAtmosphereType();
        atm1.setValue(new BigDecimal("5.5"));
        atm1.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm1.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphereSettings.add(atm1);
        reeferDetails.getControlledAtmosphereSettings().addAll(atmosphereSettings);

        // Then add humidity
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(new BigDecimal("85.5"));
        reeferDetails.setPercentHumidity(humidity);
        
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(2, result.getAtmosphere().size()); // Oxygen + Humidity
        assertEquals("85.5", result.getAtmosphere().get(1).getSettingValue());
        assertEquals(GasType.HUMIDITY, result.getAtmosphere().get(1).getGasType());
    }

    @Test
    void testGetEquipment_WithPercentHumidityOnly_ShouldCreateAtmosphereList() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(new BigDecimal("75.0"));
        reeferDetails.setPercentHumidity(humidity);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(1, result.getAtmosphere().size());
        assertEquals("75.0", result.getAtmosphere().get(0).getSettingValue());
        assertEquals(GasType.HUMIDITY, result.getAtmosphere().get(0).getGasType());
        assertEquals(AtmosphereSettingType.PercentOfMoistureInAir, result.getAtmosphere().get(0).getAtmosphereSettingType());
    }

    @Test
    void testGetEquipment_WithNullPercentHumidityValue_ShouldNotAddToAtmosphere() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(null);
        reeferDetails.setPercentHumidity(humidity);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        // When humidity value is null and no controlled atmosphere, equipment.atmosphere can be empty list from JAXB
        assertTrue(result.getAtmosphere() == null || result.getAtmosphere().isEmpty());
    }

    @Test
    void testGetEquipment_WithInactiveReeferIndicatorTrue_ShouldSetNonActiveReeferTrue() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.TRUE);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertTrue(result.isNonActiveReefer());
    }

    @Test
    void testGetEquipment_WithInactiveReeferIndicatorFalse_ShouldSetNonActiveReeferFalse() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.FALSE);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertFalse(result.isNonActiveReefer());
    }

    @Test
    void testGetEquipment_WithReeferHandling_ShouldPopulateReeferHandling() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        reeferDetails.setTemperatureControlInstructions("Keep frozen at all times");
        reeferDetails.setSuperFreezerRequested(IndicatorTypeValues.TRUE);
        reeferDetails.setGensetRequested(IndicatorTypeValues.FALSE);
        reeferDetails.setVentSetting(VentSettingValues.CLOSED);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertEquals("Keep frozen at all times", result.getReeferHandling().getComments());
        assertTrue(result.getReeferHandling().isSuperFreezerService());
        assertFalse(result.getReeferHandling().isGenSetRequired());
        assertTrue(result.getReeferHandling().isVentClosed());
        assertFalse(result.getReeferHandling().isVentOpened());
    }

    // ========== Batch 4: Haulage Details Tests (Simplified) ==========

    @Test
    void testGetEquipment_WithHaulagePointWithAddress_ShouldPopulateHaulagePoint() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.CARRIER_CARRIER);
        
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        haulageAddress.getPartyName().add("Test Shipper");
        haulagePoint.setHaulageAddress(haulageAddress);
        
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage());
        assertEquals("CarrierCarrier", result.getHaulage().getArrangement());
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(1, result.getHaulage().getPoints().size());
        assertNotNull(result.getHaulage().getPoints().get(0).getHaulageParty());
    }

    @Test
    void testGetEquipment_WithHaulagePointWithContacts_ShouldPopulateContacts() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_CARRIER);
        
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR);
        haulageAddress.getPartyName().add("Test Consignee");
        
        PIEquipmentContactsType contacts = new PIEquipmentContactsType();
        PIEquipmentContactType contact = new PIEquipmentContactType();
        contact.setName("John Doe");
        PICommunicationDetailsType commDetails = new PICommunicationDetailsType();
        commDetails.getPhone().add("555-1234");
        commDetails.getEmail().add("john@example.com");
        contact.setCommunicationDetails(commDetails);
        contacts.setContact(contact);
        haulageAddress.setContacts(contacts);
        
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints().get(0).getHaulageParty().getContacts());
        assertEquals(1, result.getHaulage().getPoints().get(0).getHaulageParty().getContacts().size());
        assertEquals("John Doe", result.getHaulage().getPoints().get(0).getHaulageParty().getContacts().get(0).getName());
    }

    @Test
    void testGetEquipment_WithHaulageDates_ShouldPopulateDates() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
        
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        haulageAddress.getPartyName().add("Test Party");
        haulagePoint.setHaulageAddress(haulageAddress);
        
        PIBRHaulageDateType haulageDate = new PIBRHaulageDateType();
        haulageDate.setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
        haulageDate.setValue("2025-12-15");
        haulageDate.setFormat(PIDateFormatValues.CCYYMMDD);
        haulagePoint.getDate().add(haulageDate);
        
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints().get(0).getDates());
        assertEquals(1, result.getHaulage().getPoints().get(0).getDates().size());
        assertEquals("2025-12-15", result.getHaulage().getPoints().get(0).getDates().get(0).getDateValue());
    }

    @Test
    void testGetEquipment_WithMultipleHaulageDates_ShouldPopulateAllDates() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.CARRIER_MERCHANT);
        
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        haulageAddress.getPartyName().add("Test Shipper");
        haulagePoint.setHaulageAddress(haulageAddress);
        
        PIBRHaulageDateType pickupDate = new PIBRHaulageDateType();
        pickupDate.setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
        pickupDate.setValue("2025-12-15");
        pickupDate.setFormat(PIDateFormatValues.CCYYMMDD);
        haulagePoint.getDate().add(pickupDate);
        
        PIBRHaulageDateType dropoffDate = new PIBRHaulageDateType();
        dropoffDate.setType(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE);
        dropoffDate.setValue("2025-12-20");
        dropoffDate.setFormat(PIDateFormatValues.CCYYMMDD);
        haulagePoint.getDate().add(dropoffDate);
        
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints().get(0).getDates());
        assertEquals(2, result.getHaulage().getPoints().get(0).getDates().size());
    }

    @Test
    void testGetEquipment_WithNullHaulageDateInList_ShouldFilterOut() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
        
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        haulageAddress.getPartyName().add("Test Party");
        haulagePoint.setHaulageAddress(haulageAddress);
        
        PIBRHaulageDateType validDate = new PIBRHaulageDateType();
        validDate.setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
        validDate.setValue("2025-12-15");
        haulagePoint.getDate().add(validDate);
        haulagePoint.getDate().add(null); // Null date should be filtered
        
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints().get(0).getDates());
        assertEquals(1, result.getHaulage().getPoints().get(0).getDates().size());
    }

    @Test
    void testGetEquipment_WithMultipleHaulagePoints_ShouldPopulateAllPoints() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_CARRIER);
        
        PIBRHaulagePointType point1 = new PIBRHaulagePointType();
        PIBRHaulagePartyType address1 = new PIBRHaulagePartyType();
        address1.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        address1.getPartyName().add("Shipper 1");
        point1.setHaulageAddress(address1);
        haulage.getHaulagePoint().add(point1);
        
        PIBRHaulagePointType point2 = new PIBRHaulagePointType();
        PIBRHaulagePartyType address2 = new PIBRHaulagePartyType();
        address2.setRole(PIBRHaulagePartyTypeValues.SHIP_TO_DOOR);
        address2.getPartyName().add("Consignee 1");
        point2.setHaulageAddress(address2);
        haulage.getHaulagePoint().add(point2);
        
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(2, result.getHaulage().getPoints().size());
    }

    @Test
    void testGetEquipment_WithNullHaulagePointInList_ShouldFilterOut() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
        
        PIBRHaulagePointType point1 = new PIBRHaulagePointType();
        PIBRHaulagePartyType address1 = new PIBRHaulagePartyType();
        address1.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        address1.getPartyName().add("Shipper 1");
        point1.setHaulageAddress(address1);
        haulage.getHaulagePoint().add(point1);
        haulage.getHaulagePoint().add(null); // Null point should be filtered
        
        piEquipment.setEquipmentHaulage(haulage);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(1, result.getHaulage().getPoints().size());
    }

    // ========== Batch 5: Simplified Additional Coverage Tests ==========

    @Test
    void testGetEquipment_WithReeferDetailsAndHaulage_BothShouldPopulate() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        
        // Add haulage
        PIBREquipHaulageType haulage = new PIBREquipHaulageType();
        haulage.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
        PIBRHaulagePointType haulagePoint = new PIBRHaulagePointType();
        PIBRHaulagePartyType haulageAddress = new PIBRHaulagePartyType();
        haulageAddress.setRole(PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR);
        haulageAddress.getPartyName().add("Shipper");
        haulagePoint.setHaulageAddress(haulageAddress);
        haulage.getHaulagePoint().add(haulagePoint);
        piEquipment.setEquipmentHaulage(haulage);
        
        // Add reefer details
        PIBREquipReeferDetailsType reeferDetails = new PIBREquipReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.FALSE);
        piEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage());
        assertEquals(1, result.getHaulage().getPoints().size());
        assertFalse(result.isNonActiveReefer());
    }

    @Test
    void testGetEquipment_WithAllBasicFieldsPopulated_ShouldCreateCompleteEquipment() {
        PIBREquipmentType piEquipment = new PIBREquipmentType();
        
        // Set count
        piEquipment.setEquipmentCount(2);
        
        // Set identifier
        EquipmentIdentifierType identifier = new EquipmentIdentifierType();
        identifier.setValue("CONT123456");
        identifier.setActual(IndicatorTypeValues.TRUE);
        piEquipment.setEquipmentIdentifier(identifier);
        
        // Set size type
        PIEquipmentTypeType sizeType = new PIEquipmentTypeType();
        sizeType.setDescription("20 Foot Container");
        PIEquipmentCodeType code = new PIEquipmentCodeType();
        code.setType(PIEquipmentCodeTypeValues.ISO);
        code.setValue("22G1");
        sizeType.setCode(code);
        piEquipment.setEquipmentSizeType(sizeType);
        
        // Set supplier type
        piEquipment.setEquipmentSupplier(EquipmentSupplierTypeValues.CARRIER_SUPPLIED);
        
        // Set service type
        piEquipment.setServiceType(PIBKServiceTypeValues.FCLFCL);
        
        // Set full indicator
        piEquipment.setFullIndicator(IndicatorTypeValues.TRUE);

        Equipment result = ExportBRHelper.getEquipment(piEquipment);

        assertNotNull(result);
        assertEquals(2, result.getCount());
        assertTrue(result.isIdentifierIsActual());
        assertEquals("CONT123456", result.getIdentifierValue());
        assertNotNull(result.getEquipmentSizeCode());
        assertEquals("CarrierSupplied", result.getSupplierType());
        assertEquals("FCLFCL", result.getServiceType());
        assertTrue(result.getFullIndicator());
    }
}
