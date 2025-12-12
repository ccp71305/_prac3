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
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKReeferPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;

/**
 * Unit tests for ExportBCHelper.getEquipment() method focusing on valid reefer scenarios
 * to achieve full Sonar coverage for reefer-related lines and conditions.
 * 
 * Note: Null/empty reefer scenarios are already tested in ExportBCHelperTest.java
 */
class ExportBCHelperReeferTest {

    // ========== Air Flow Tests ==========

    @Test
    void testGetEquipment_WithValidAirFlow_SetsAirFlowTypeAndValue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIAirFlowType airFlow = new PIAirFlowType();
        airFlow.setUOM(AirFlowUOMTypeValues.CBM);
        airFlow.setValue(new BigDecimal("100.5"));
        reeferDetails.setAirFlow(airFlow);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAirFlow());
        assertEquals(100.5, result.getAirFlow().getValue());
        assertNotNull(result.getAirFlow().getType());
    }

    @Test
    void testGetEquipment_WithAirFlowNullValue_SetsAirFlowTypeOnly() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIAirFlowType airFlow = new PIAirFlowType();
        airFlow.setUOM(AirFlowUOMTypeValues.CBM);
        airFlow.setValue(null);
        reeferDetails.setAirFlow(airFlow);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAirFlow());
        assertNull(result.getAirFlow().getValue());
        assertNotNull(result.getAirFlow().getType());
    }

    // ========== Controlled Atmosphere Tests ==========

    @Test
    void testGetEquipment_WithSingleControlledAtmosphere_SetsAtmosphereList() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIBKControlledAtmosphereType atmosphere = new PIBKControlledAtmosphereType();
        atmosphere.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atmosphere.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphere.setValue(new BigDecimal("21.0"));
        
        reeferDetails.getControlledAtmosphereSettings().add(atmosphere);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(1, result.getAtmosphere().size());
        assertEquals("21.0", result.getAtmosphere().get(0).getSettingValue());
        assertNotNull(result.getAtmosphere().get(0).getAtmosphereSettingType());
        assertNotNull(result.getAtmosphere().get(0).getGasType());
    }

    @Test
    void testGetEquipment_WithMultipleControlledAtmospheres_SetsAllAtmospheres() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        List<PIBKControlledAtmosphereType> atmosphereList = new ArrayList<>();
        
        PIBKControlledAtmosphereType atm1 = new PIBKControlledAtmosphereType();
        atm1.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm1.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atm1.setValue(new BigDecimal("5.5"));
        atmosphereList.add(atm1);
        
        PIBKControlledAtmosphereType atm2 = new PIBKControlledAtmosphereType();
        atm2.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm2.setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
        atm2.setValue(new BigDecimal("10.0"));
        atmosphereList.add(atm2);
        
        PIBKControlledAtmosphereType atm3 = new PIBKControlledAtmosphereType();
        atm3.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atm3.setGas(ControlledAtmosphereGasValues.NITROGEN);
        atm3.setValue(new BigDecimal("84.5"));
        atmosphereList.add(atm3);
        
        reeferDetails.getControlledAtmosphereSettings().addAll(atmosphereList);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(3, result.getAtmosphere().size());
        assertEquals("5.5", result.getAtmosphere().get(0).getSettingValue());
        assertEquals("10.0", result.getAtmosphere().get(1).getSettingValue());
        assertEquals("84.5", result.getAtmosphere().get(2).getSettingValue());
    }

    // ========== Percent Humidity Tests ==========

    @Test
    void testGetEquipment_WithPercentHumidity_AddsToAtmosphereWhenNull() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(new BigDecimal("65.0"));
        reeferDetails.setPercentHumidity(humidity);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(1, result.getAtmosphere().size());
        assertEquals("65.0", result.getAtmosphere().get(0).getSettingValue());
        assertEquals(GasType.HUMIDITY, result.getAtmosphere().get(0).getGasType());
        assertEquals(AtmosphereSettingType.PercentOfMoistureInAir, result.getAtmosphere().get(0).getAtmosphereSettingType());
    }

    @Test
    void testGetEquipment_WithPercentHumidity_AddsToExistingAtmosphereList() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        // Add controlled atmosphere first
        PIBKControlledAtmosphereType atmosphere = new PIBKControlledAtmosphereType();
        atmosphere.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atmosphere.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphere.setValue(new BigDecimal("21.0"));
        reeferDetails.getControlledAtmosphereSettings().add(atmosphere);
        
        // Add humidity
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(new BigDecimal("70.0"));
        reeferDetails.setPercentHumidity(humidity);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getAtmosphere());
        assertEquals(2, result.getAtmosphere().size());
        assertEquals("21.0", result.getAtmosphere().get(0).getSettingValue());
        assertEquals("70.0", result.getAtmosphere().get(1).getSettingValue());
        assertEquals(GasType.HUMIDITY, result.getAtmosphere().get(1).getGasType());
    }

    // ========== Inactive Reefer Indicator Tests ==========

    @Test
    void testGetEquipment_WithInactiveReeferIndicatorTrue_SetsNonActiveReeferTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.TRUE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertTrue(result.isNonActiveReefer());
    }

    @Test
    void testGetEquipment_WithInactiveReeferIndicatorFalse_SetsNonActiveReeferFalse() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.FALSE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertFalse(result.isNonActiveReefer());
    }

    // ========== Temperature Tests ==========

    @Test
    void testGetEquipment_WithValidTemperature_SetsTemperature() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PITemperatureType temperature = new PITemperatureType();
        temperature.setUOM(TemperatureUOMTypeValues.CEL);
        temperature.setValue(BigDecimal.valueOf(-18.5));
        reeferDetails.setTemperature(temperature);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getTemperature());
        assertEquals("-18.5", result.getTemperature().getValue());
        assertNotNull(result.getTemperature().getType());
    }

    // ========== Reefer Handling Tests ==========

    @Test
    void testGetEquipment_WithTemperatureControlInstructions_SetsComments() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setTemperatureControlInstructions("Maintain temperature at -18°C");
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertEquals("Maintain temperature at -18°C", result.getReeferHandling().getComments());
    }

    @Test
    void testGetEquipment_WithControlledAtmosphere_SetsEquipmentControlledAtmosphereTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIBKControlledAtmosphereType atmosphere = new PIBKControlledAtmosphereType();
        atmosphere.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atmosphere.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphere.setValue(new BigDecimal("5.0"));
        reeferDetails.getControlledAtmosphereSettings().add(atmosphere);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isEquipmentControlledAtmosphere());
    }

    @Test
    void testGetEquipment_WithSuperFreezerRequestedTrue_SetsSuperFreezerServiceTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setSuperFreezerRequested(IndicatorTypeValues.TRUE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isSuperFreezerService());
    }

    @Test
    void testGetEquipment_WithSuperFreezerRequestedFalse_SetsSuperFreezerServiceFalse() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setSuperFreezerRequested(IndicatorTypeValues.FALSE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertFalse(result.getReeferHandling().isSuperFreezerService());
    }

    @Test
    void testGetEquipment_WithGensetRequestedTrue_SetsGenSetRequiredTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setGensetRequested(IndicatorTypeValues.TRUE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isGenSetRequired());
    }

    @Test
    void testGetEquipment_WithGensetRequestedFalse_SetsGenSetRequiredFalse() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setGensetRequested(IndicatorTypeValues.FALSE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertFalse(result.getReeferHandling().isGenSetRequired());
    }

    @Test
    void testGetEquipment_WithHumidificationRequestedTrue_SetsHumidityTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setHumidificationRequested(IndicatorTypeValues.TRUE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isHumidity());
    }

    @Test
    void testGetEquipment_WithHumidificationRequestedFalse_SetsHumidityFalse() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setHumidificationRequested(IndicatorTypeValues.FALSE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertFalse(result.getReeferHandling().isHumidity());
    }

    @Test
    void testGetEquipment_WithValidUSDProbesCount_SetsNumberOfUSDProbes() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setUSDProbesCount("4");
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertEquals(4, result.getReeferHandling().getNumberOfUSDProbesForIctService());
    }

    @Test
    void testGetEquipment_WithIntransitColdSterilizationRequestedTrue_SetsInTransitColdSterilizationTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setIntransitColdSterilizationRequested(IndicatorTypeValues.TRUE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isInTransitColdSterilization());
    }

    @Test
    void testGetEquipment_WithIntransitColdSterilizationRequestedFalse_SetsInTransitColdSterilizationFalse() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setIntransitColdSterilizationRequested(IndicatorTypeValues.FALSE);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertFalse(result.getReeferHandling().isInTransitColdSterilization());
    }

    @Test
    void testGetEquipment_WithValidReeferProbesCount_SetsNumberOfTemperatureProbesRequested() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setReeferProbesCount("7");
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertEquals(7, result.getReeferHandling().getNumberOfTemperatureProbesRequested());
    }

    @Test
    void testGetEquipment_WithTemperatureVariance_SetsTemperatureVariance() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setTemperatureVariance("±2°C");
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertEquals("±2°C", result.getReeferHandling().getTemperatureVariance());
    }

    @Test
    void testGetEquipment_WithVentSettingClosed_SetsVentClosedTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setVentSetting(VentSettingValues.CLOSED);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertTrue(result.getReeferHandling().isVentClosed());
        assertFalse(result.getReeferHandling().isVentOpened());
    }

    @Test
    void testGetEquipment_WithVentSettingOpen_SetsVentOpenedTrue() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        reeferDetails.setVentSetting(VentSettingValues.OPEN);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getReeferHandling());
        assertFalse(result.getReeferHandling().isVentClosed());
        assertTrue(result.getReeferHandling().isVentOpened());
    }

    // ========== Reefer Party Tests ==========

    @Test
    void testGetEquipment_WithReeferParty_AddsToHaulagePoints() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        PIBCReeferPartiesType reeferParties = new PIBCReeferPartiesType();
        PIBCReeferPartyType reeferParty = new PIBCReeferPartyType();
        reeferParty.setRole(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR);
        PIPartyIdentifierType piPartyIdentifierType = new PIPartyIdentifierType();
        piPartyIdentifierType.setValue("REEFER123");
        reeferParty.setPartyIdentifier(piPartyIdentifierType);
        reeferParty.setDUNSNumber("123456789");
        
        reeferParties.setParty(reeferParty);
        reeferDetails.setReeferParties(reeferParties);
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        assertNotNull(result);
        assertNotNull(result.getHaulage());
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(1, result.getHaulage().getPoints().size());
        
        HaulagePoint haulagePoint = result.getHaulage().getPoints().get(0);
        assertNotNull(haulagePoint.getHaulageParty());
        
        TransactionParty party = haulagePoint.getHaulageParty();
        assertNotNull(party.calcPartyRole());
        assertEquals("ReeferSubcontractor", party.calcPartyRole().toString());
    }

    // ========== Combined Feature Tests ==========

    @Test
    void testGetEquipment_WithAllReeferFeatures_SetsAllFields() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        PIBCEquipReeferDetailsType reeferDetails = new PIBCEquipReeferDetailsType();
        
        // Air flow
        PIAirFlowType airFlow = new PIAirFlowType();
        airFlow.setUOM(AirFlowUOMTypeValues.CBM);
        airFlow.setValue(new BigDecimal("150.0"));
        reeferDetails.setAirFlow(airFlow);
        
        // Controlled atmosphere
        PIBKControlledAtmosphereType atmosphere = new PIBKControlledAtmosphereType();
        atmosphere.setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
        atmosphere.setGas(ControlledAtmosphereGasValues.OXYGEN);
        atmosphere.setValue(new BigDecimal("5.0"));
        reeferDetails.getControlledAtmosphereSettings().add(atmosphere);
        
        // Humidity
        PIHumidityType humidity = new PIHumidityType();
        humidity.setValue(new BigDecimal("75.0"));
        reeferDetails.setPercentHumidity(humidity);
        
        // Inactive reefer
        reeferDetails.setInactiveReeferIndicator(IndicatorTypeValues.FALSE);
        
        // Temperature
        PITemperatureType temperature = new PITemperatureType();
        temperature.setUOM(TemperatureUOMTypeValues.CEL);
        temperature.setValue(BigDecimal.valueOf(-20.0));
        reeferDetails.setTemperature(temperature);
        
        // Reefer handling fields
        reeferDetails.setTemperatureControlInstructions("Keep frozen");
        reeferDetails.setSuperFreezerRequested(IndicatorTypeValues.TRUE);
        reeferDetails.setGensetRequested(IndicatorTypeValues.TRUE);
        reeferDetails.setHumidificationRequested(IndicatorTypeValues.TRUE);
        reeferDetails.setUSDProbesCount("3");
        reeferDetails.setIntransitColdSterilizationRequested(IndicatorTypeValues.FALSE);
        reeferDetails.setReeferProbesCount("5");
        reeferDetails.setTemperatureVariance("±1°C");
        reeferDetails.setVentSetting(VentSettingValues.CLOSED);
        
        // Reefer party
        PIBCReeferPartiesType reeferParties = new PIBCReeferPartiesType();
        PIBCReeferPartyType reeferParty = new PIBCReeferPartyType();
        reeferParty.setRole(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR);
         PIPartyIdentifierType piPartyIdentifierType = new PIPartyIdentifierType();
        piPartyIdentifierType.setValue("REEFER999");
        reeferParty.setPartyIdentifier(piPartyIdentifierType);
        reeferParties.setParty(reeferParty);
        reeferDetails.setReeferParties(reeferParties);
        
        pibcEquipment.setReeferDetails(reeferDetails);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);

        // Verify all features are set
        assertNotNull(result);
        
        // Air flow
        assertNotNull(result.getAirFlow());
        assertEquals(150.0, result.getAirFlow().getValue());
        
        // Atmosphere (controlled + humidity)
        assertNotNull(result.getAtmosphere());
        assertEquals(2, result.getAtmosphere().size());
        
        // Inactive reefer
        assertFalse(result.isNonActiveReefer());
        
        // Temperature
        assertNotNull(result.getTemperature());
        assertEquals("-20.0", result.getTemperature().getValue());
        
        // Reefer handling
        ReeferHandling handling = result.getReeferHandling();
        assertNotNull(handling);
        assertEquals("Keep frozen", handling.getComments());
        assertTrue(handling.isEquipmentControlledAtmosphere());
        assertTrue(handling.isSuperFreezerService());
        assertTrue(handling.isGenSetRequired());
        assertTrue(handling.isHumidity());
        assertEquals(3, handling.getNumberOfUSDProbesForIctService());
        assertFalse(handling.isInTransitColdSterilization());
        assertEquals(5, handling.getNumberOfTemperatureProbesRequested());
        assertEquals("±1°C", handling.getTemperatureVariance());
        assertTrue(handling.isVentClosed());
        
        // Reefer party
        assertNotNull(result.getHaulage());
        assertNotNull(result.getHaulage().getPoints());
        assertEquals(1, result.getHaulage().getPoints().size());
    }
}
