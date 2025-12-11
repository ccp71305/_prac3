package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKHazardousGoodsContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRSplitHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;

/**
 * Unit tests for ExportBRHelper.getDangerousGoods method
 * Comprehensive coverage for all branches and conditions
 */
class ExportBRHelperGetDangerousGoodsTest {

    @Test
    void testGetDangerousGoods_WithNullInput_ShouldReturnNull() {
        DangerousGoods result = ExportBRHelper.getDangerousGoods(null);
        assertNull(result);
    }

    @Test
    void testGetDangerousGoods_WithEmptyInput_ShouldReturnEmptyObject() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result);
    }

    @Test
    void testGetDangerousGoods_WithSingleIMOClassCode_ShouldPopulateCodeOnly() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.getIMOClassCode().add("1.4");
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("1.4", result.getCode());
        assertNull(result.getImoCode1());
        assertNull(result.getImoCode2());
    }

    @Test
    void testGetDangerousGoods_WithTwoIMOClassCodes_ShouldPopulateBoth() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.getIMOClassCode().add("1.4");
        piDangerousGoods.getIMOClassCode().add("3");
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("1.4", result.getCode());
        assertEquals("3", result.getImoCode1());
        assertNull(result.getImoCode2());
    }

    @Test
    void testGetDangerousGoods_WithThreeIMOClassCodes_ShouldPopulateAll() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.getIMOClassCode().add("1.4");
        piDangerousGoods.getIMOClassCode().add("3");
        piDangerousGoods.getIMOClassCode().add("8");
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("1.4", result.getCode());
        assertEquals("3", result.getImoCode1());
        assertEquals("8", result.getImoCode2());
    }

    @Test
    void testGetDangerousGoods_WithBasicFields_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setIMDGPageNumber("123");
        piDangerousGoods.setIMDGVersionNumber("39-18");
        piDangerousGoods.setUNDGNumber(BigInteger.valueOf(1234));
        piDangerousGoods.setEMSNumber("F-A, S-B");
        piDangerousGoods.setTremCardNumber("TREM123");
        piDangerousGoods.setProperShippingName("Explosive substances");
        piDangerousGoods.setTechnicalName("Technical name");
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("123", result.getSubstanceNumber());
        assertEquals("39-18", result.getVersionNumber());
        assertEquals("1234", result.getUndgNumber());
        assertEquals("F-A, S-B", result.getEmsNumber());
        assertEquals("TREM123", result.getTermCardNumber());
        assertEquals("Explosive substances", result.getShippingName());
        assertEquals("Technical name", result.getTechnicalName());
    }

    @Test
    void testGetDangerousGoods_WithNullUNDGNumber_ShouldSetNull() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setUNDGNumber(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNull(result.getUndgNumber());
    }

    @Test
    void testGetDangerousGoods_WithFlashpointTemperature_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PITemperatureType flashpoint = new PITemperatureType();
        flashpoint.setValue(BigDecimal.valueOf(60.5));
        flashpoint.setUOM(TemperatureUOMTypeValues.CEL);
        piDangerousGoods.setFlashpointTemperature(flashpoint);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("60.5", result.getShipmentFlashpoint());
        assertNotNull(result.getShipmentFlashPointType());
    }

    @Test
    void testGetDangerousGoods_WithNullFlashpointTemperature_ShouldNotPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setFlashpointTemperature(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNull(result.getShipmentFlashpoint());
    }

    @Test
    void testGetDangerousGoods_WithEmptyUncleanIndicatorTrue_ShouldSetTrue() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.TRUE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertTrue(result.getEmptyUncleanedReceptacle());
    }

    @Test
    void testGetDangerousGoods_WithEmptyUncleanIndicatorFalse_ShouldSetFalse() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.FALSE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertFalse(result.getEmptyUncleanedReceptacle());
    }

    @Test
    void testGetDangerousGoods_WithInhalantHazardTrue_ShouldSetTrue() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setInhalantHazardIndicator(IndicatorTypeValues.TRUE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("true", result.getInhalantHazard());
    }

    @Test
    void testGetDangerousGoods_WithInhalantHazardFalse_ShouldSetFalse() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setInhalantHazardIndicator(IndicatorTypeValues.FALSE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertEquals("false", result.getInhalantHazard());
    }

    @Test
    void testGetDangerousGoods_WithLimitedQuantitiesTrue_ShouldSetTrue() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.TRUE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertTrue(result.getLimitedQuantities());
    }

    @Test
    void testGetDangerousGoods_WithLimitedQuantitiesFalse_ShouldSetFalse() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.FALSE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertFalse(result.getLimitedQuantities());
    }

    @Test
    void testGetDangerousGoods_WithSingleContact_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PIBKHazardousGoodsContactsType contacts = new PIBKHazardousGoodsContactsType();
        PIHazardousGoodsContactType contact = new PIHazardousGoodsContactType();
        contact.setName("John Doe");
        contact.setPhone("555-1234");
        contacts.getContact().add(contact);
        piDangerousGoods.setHazardousGoodsContacts(contacts);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getContacts());
        assertEquals(1, result.getContacts().size());
        assertEquals("John Doe", result.getContacts().get(0).getName());
    }

    @Test
    void testGetDangerousGoods_WithMultipleContacts_ShouldPopulateAll() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PIBKHazardousGoodsContactsType contacts = new PIBKHazardousGoodsContactsType();
        
        PIHazardousGoodsContactType contact1 = new PIHazardousGoodsContactType();
        contact1.setName("John Doe");
        contact1.setPhone("555-1234");
        contacts.getContact().add(contact1);
        
        PIHazardousGoodsContactType contact2 = new PIHazardousGoodsContactType();
        contact2.setName("Jane Smith");
        contact2.setPhone("555-5678");
        contacts.getContact().add(contact2);
        
        piDangerousGoods.setHazardousGoodsContacts(contacts);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getContacts());
        assertEquals(2, result.getContacts().size());
    }

    @Test
    void testGetDangerousGoods_WithNullContactsObject_ShouldNotPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setHazardousGoodsContacts(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNull(result.getContacts());
    }

    @Test
    void testGetDangerousGoods_WithRadioactivityMeasure_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PIRadioactivityType radioactivity = new PIRadioactivityType();
        radioactivity.setValue(BigDecimal.valueOf(1.5));
        radioactivity.setUOM(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS);
        piDangerousGoods.setRadioactivityMeasure(radioactivity);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getRadioactivity());
        assertEquals("1.5", result.getRadioactivity().getValue());
    }

    @Test
    void testGetDangerousGoods_WithNullRadioactivity_ShouldNotPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setRadioactivityMeasure(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNull(result.getRadioactivity());
    }

    @Test
    void testGetDangerousGoods_WithAcidConcentration_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PIAcidConcentrationType acidConcentration = new PIAcidConcentrationType();
        acidConcentration.setValue(BigDecimal.valueOf(75.5));
        acidConcentration.setUOM(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER);
        piDangerousGoods.setAcidConcentration(acidConcentration);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getAcidConcentration());
        assertEquals("75.5", result.getAcidConcentration().getValue());
    }

    @Test
    void testGetDangerousGoods_WithNullAcidConcentration_ShouldNotPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        piDangerousGoods.setAcidConcentration(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNull(result.getAcidConcentration());
    }

    @Test
    void testGetDangerousGoods_WithSingleSplitGoods_ShouldPopulate() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        PIBRSplitHazardousGoodsType splitGoods = new PIBRSplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("CONTAINER123");
        splitGoods.setPackageCount(10);
        piDangerousGoods.getSplitHazardousGoodsDetails().add(splitGoods);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getSplitGoodsDetails());
        assertEquals(1, result.getSplitGoodsDetails().size());
        assertEquals("CONTAINER123", result.getSplitGoodsDetails().get(0).getEquipmentIdentifier());
    }

    @Test
    void testGetDangerousGoods_WithMultipleSplitGoods_ShouldPopulateAll() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        
        PIBRSplitHazardousGoodsType splitGoods1 = new PIBRSplitHazardousGoodsType();
        splitGoods1.setEquipmentIdentifier("CONTAINER123");
        splitGoods1.setPackageCount(10);
        piDangerousGoods.getSplitHazardousGoodsDetails().add(splitGoods1);
        
        PIBRSplitHazardousGoodsType splitGoods2 = new PIBRSplitHazardousGoodsType();
        splitGoods2.setEquipmentIdentifier("CONTAINER456");
        splitGoods2.setPackageCount(20);
        piDangerousGoods.getSplitHazardousGoodsDetails().add(splitGoods2);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getSplitGoodsDetails());
        assertEquals(2, result.getSplitGoodsDetails().size());
    }

    @Test
    void testGetDangerousGoods_WithNullInSplitGoodsList_ShouldFilterOut() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        
        PIBRSplitHazardousGoodsType splitGoods1 = new PIBRSplitHazardousGoodsType();
        splitGoods1.setEquipmentIdentifier("CONTAINER123");
        piDangerousGoods.getSplitHazardousGoodsDetails().add(splitGoods1);
        piDangerousGoods.getSplitHazardousGoodsDetails().add(null);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        assertNotNull(result.getSplitGoodsDetails());
        assertEquals(1, result.getSplitGoodsDetails().size());
    }

    @Test
    void testGetDangerousGoods_WithCompleteData_ShouldPopulateAllFields() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        
        // IMO codes
        piDangerousGoods.getIMOClassCode().add("1.4");
        piDangerousGoods.getIMOClassCode().add("3");
        piDangerousGoods.getIMOClassCode().add("8");
        
        // Basic fields
        piDangerousGoods.setIMDGPageNumber("123");
        piDangerousGoods.setUNDGNumber(BigInteger.valueOf(1234));
        piDangerousGoods.setProperShippingName("Explosive");
        
        // Indicators
        piDangerousGoods.setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.TRUE);
        piDangerousGoods.setInhalantHazardIndicator(IndicatorTypeValues.FALSE);
        piDangerousGoods.setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.TRUE);
        
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        
        // Verify key fields
        assertEquals("1.4", result.getCode());
        assertEquals("3", result.getImoCode1());
        assertEquals("8", result.getImoCode2());
        assertEquals("123", result.getSubstanceNumber());
        assertTrue(result.getEmptyUncleanedReceptacle());
        assertEquals("false", result.getInhalantHazard());
        assertTrue(result.getLimitedQuantities());
    }
}
