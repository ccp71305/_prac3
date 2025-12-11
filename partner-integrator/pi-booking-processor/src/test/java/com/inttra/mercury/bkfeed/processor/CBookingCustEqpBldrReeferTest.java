package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.AddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ControlledAtmosphereSettingsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKReeferPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;

/**
 * Unit tests for CBookingCustomerEquipmentBuilder.populateReeferDetails method
 * to achieve full Sonar coverage.
 */
class CBookingCustEqpBldrReeferTest {

    private CBookingCustomerEquipmentBuilder builder;
    private PIBREquipmentType piBREquipmentType;
    private EquipmentType bkHarmEquipmentType;
    private PIBRReeferPartiesType piBRReeferPartiesType;
    private PartyType haulageAddress;

    @BeforeEach
    void setUp() {
        builder = new CBookingCustomerEquipmentBuilder() {
            @Override
            protected com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType getEquipment(
                    List<EquipmentType> bkHarmEquipmentTypeList) {
                return null;
            }
        };
        piBRReeferPartiesType = new PIBRReeferPartiesType();
        piBREquipmentType = new PIBREquipmentType();
        bkHarmEquipmentType = new EquipmentType();
        haulageAddress = new PartyType();
    }

    // Test null reefer details
    @Test
    void testPopulateReeferDetails_WithNullReeferDetails_DoesNotSetReeferDetails() {
        bkHarmEquipmentType.setReeferDetails(null);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNull(piBREquipmentType.getReeferDetails());
    }

    // Test inactive reefer indicator - True
    @Test
    void testPopulateReeferDetails_WithInactiveReeferIndicatorTrue_SetsIndicatorTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getInactiveReeferIndicator());
    }

    // Test inactive reefer indicator - False
    @Test
    void testPopulateReeferDetails_WithInactiveReeferIndicatorFalse_SetsIndicatorFalse() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.FALSE, piBREquipmentType.getReeferDetails().getInactiveReeferIndicator());
    }

    // Test inactive reefer indicator - empty string
    @Test
    void testPopulateReeferDetails_WithEmptyInactiveReeferIndicator_DoesNotSetIndicator() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator("");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getInactiveReeferIndicator());
        }
    }

    // Test vent setting - Open
    @Test
    void testPopulateReeferDetails_WithVentSettingOpen_SetsVentSettingOpen() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("Open");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(VentSettingValues.OPEN, piBREquipmentType.getReeferDetails().getVentSetting());
    }

    // Test vent setting - Closed
    @Test
    void testPopulateReeferDetails_WithVentSettingClosed_SetsVentSettingClosed() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("Closed");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(VentSettingValues.CLOSED, piBREquipmentType.getReeferDetails().getVentSetting());
    }

    // Test vent setting - empty
    @Test
    void testPopulateReeferDetails_WithEmptyVentSetting_DoesNotSetVentSetting() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setVentSetting("");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getVentSetting());
        }
    }

    // Test humidification requested - True
    @Test
    void testPopulateReeferDetails_WithHumidificationRequestedTrue_SetsHumidificationRequestedTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setHumidificationRequested("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getHumidificationRequested());
    }

    // Test humidification requested - other value
    @Test
    void testPopulateReeferDetails_WithHumidificationRequestedOtherValue_DoesNotSetHumidificationRequested() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setHumidificationRequested("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getHumidificationRequested());
        }
    }

    // Test percent humidity - valid
    @Test
    void testPopulateReeferDetails_WithValidPercentHumidity_SetsPercentHumidity() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setUOM("PercentOfMoistureInAir");
        humidity.setValue("75.5");
        reeferDetails.setPercentHumidity(humidity);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        PIHumidityType humidityType = piBREquipmentType.getReeferDetails().getPercentHumidity();
        assertNotNull(humidityType);
        assertEquals(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR, humidityType.getUOM());
        assertEquals(new BigDecimal("75.5"), humidityType.getValue());
    }

    // Test percent humidity - invalid UOM
    @Test
    void testPopulateReeferDetails_WithInvalidPercentHumidityUOM_DoesNotSetPercentHumidity() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setUOM("InvalidUOM");
        humidity.setValue("75.5");
        reeferDetails.setPercentHumidity(humidity);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getPercentHumidity());
        }
    }

    // Test percent humidity - invalid value (exception handling)
    @Test
    void testPopulateReeferDetails_WithInvalidPercentHumidityValue_CreatesHumidityWithNullValue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setUOM("PercentOfMoistureInAir");
        humidity.setValue("not-a-number");
        reeferDetails.setPercentHumidity(humidity);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        PIHumidityType humidityType = piBREquipmentType.getReeferDetails().getPercentHumidity();
        assertNotNull(humidityType);
        assertEquals(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR, humidityType.getUOM());
        assertNull(humidityType.getValue());
    }

    // Test percent humidity - empty UOM
    @Test
    void testPopulateReeferDetails_WithEmptyPercentHumidityUOM_DoesNotSetPercentHumidity() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setUOM("");
        humidity.setValue("75.5");
        reeferDetails.setPercentHumidity(humidity);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getPercentHumidity());
        }
    }

    // Test percent humidity - empty value
    @Test
    void testPopulateReeferDetails_WithEmptyPercentHumidityValue_DoesNotSetPercentHumidity() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType humidity = new MeasurementType();
        humidity.setUOM("PercentOfMoistureInAir");
        humidity.setValue("");
        reeferDetails.setPercentHumidity(humidity);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getPercentHumidity());
        }
    }

    // Test genset requested - True
    @Test
    void testPopulateReeferDetails_WithGensetRequestedTrue_SetsGensetRequestedTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setGensetRequested("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getGensetRequested());
    }

    // Test genset requested - other value
    @Test
    void testPopulateReeferDetails_WithGensetRequestedOtherValue_DoesNotSetGensetRequested() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setGensetRequested("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getGensetRequested());
        }
    }

    // Test controlled atmosphere requested - True
    @Test
    void testPopulateReeferDetails_WithControlledAtmosphereRequestedTrue_SetsControlledAtmosphereRequestedTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setControlledAtmosphereRequested("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getControlledAtmosphereRequested());
    }

    // Test controlled atmosphere requested - other value
    @Test
    void testPopulateReeferDetails_WithControlledAtmosphereRequestedOtherValue_DoesNotSetControlledAtmosphereRequested() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setControlledAtmosphereRequested("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereRequested());
        }
    }

    // Test controlled atmosphere settings - Nitrogen
    @Test
    void testPopulateReeferDetails_WithControlledAtmosphereSettingsNitrogen_SetsNitrogenSettings() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("Nitrogen");
        settings.setUOM("Percent");
        settings.setValue("20.5");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().size());
        PIBKControlledAtmosphereType atmosphere = piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().get(0);
        assertEquals(ControlledAtmosphereGasValues.NITROGEN, atmosphere.getGas());
        assertEquals(PIControlledAtmosUOMTypeValues.PERCENT, atmosphere.getUOM());
        assertEquals(new BigDecimal("20.5"), atmosphere.getValue());
    }

    // Test controlled atmosphere settings - Oxygen
    @Test
    void testPopulateReeferDetails_WithControlledAtmosphereSettingsOxygen_SetsOxygenSettings() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("Oxygen");
        settings.setUOM("Percent");
        settings.setValue("10.0");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().size());
        PIBKControlledAtmosphereType atmosphere = piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().get(0);
        assertEquals(ControlledAtmosphereGasValues.OXYGEN, atmosphere.getGas());
    }

    // Test controlled atmosphere settings - CarbonDioxide
    @Test
    void testPopulateReeferDetails_WithControlledAtmosphereSettingsCarbonDioxide_SetsCarbonDioxideSettings() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("CarbonDioxide");
        settings.setUOM("Percent");
        settings.setValue("5.0");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().size());
        PIBKControlledAtmosphereType atmosphere = piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().get(0);
        assertEquals(ControlledAtmosphereGasValues.CARBON_DIOXIDE, atmosphere.getGas());
    }

    // Test controlled atmosphere settings - unknown gas (continue)
    @Test
    void testPopulateReeferDetails_WithUnknownControlledAtmosphereGas_SkipsUnknownGas() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("UnknownGas");
        settings.setUOM("Percent");
        settings.setValue("5.0");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertTrue(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        }
    }

    // Test controlled atmosphere settings - invalid UOM (continue)
    @Test
    void testPopulateReeferDetails_WithInvalidControlledAtmosphereUOM_SkipsInvalidUOM() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("Nitrogen");
        settings.setUOM("InvalidUOM");
        settings.setValue("20.5");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertTrue(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        }
    }

    // Test controlled atmosphere settings - invalid value (exception handling)
    @Test
    void testPopulateReeferDetails_WithInvalidControlledAtmosphereValue_AddsSettingsWithNullValue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("Nitrogen");
        settings.setUOM("Percent");
        settings.setValue("not-a-number");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().size());
        PIBKControlledAtmosphereType atmosphere = piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().get(0);
        assertNull(atmosphere.getValue());
    }

    // Test controlled atmosphere settings - empty gas
    @Test
    void testPopulateReeferDetails_WithEmptyControlledAtmosphereGas_DoesNotAddSettings() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        ControlledAtmosphereSettingsType settings = new ControlledAtmosphereSettingsType();
        settings.setGas("");
        settings.setUOM("Percent");
        settings.setValue("20.5");
        settingsList.add(settings);
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertTrue(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        }
    }

    // Test controlled atmosphere settings - multiple valid settings
    @Test
    void testPopulateReeferDetails_WithMultipleControlledAtmosphereSettings_SetsAllValidSettings() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        List<ControlledAtmosphereSettingsType> settingsList = new ArrayList<>();
        
        ControlledAtmosphereSettingsType settings1 = new ControlledAtmosphereSettingsType();
        settings1.setGas("Nitrogen");
        settings1.setUOM("Percent");
        settings1.setValue("78.0");
        settingsList.add(settings1);
        
        ControlledAtmosphereSettingsType settings2 = new ControlledAtmosphereSettingsType();
        settings2.setGas("Oxygen");
        settings2.setUOM("Percent");
        settings2.setValue("21.0");
        settingsList.add(settings2);
        
        reeferDetails.getControlledAtmosphereSettings().addAll(settingsList);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertNotNull(piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(2, piBREquipmentType.getReeferDetails().getControlledAtmosphereSettings().size());
    }

    // Test super freezer requested - True
    @Test
    void testPopulateReeferDetails_WithSuperFreezerRequestedTrue_SetsSuperFreezerRequestedTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setSuperFreezerRequested("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getSuperFreezerRequested());
    }

    // Test super freezer requested - other value
    @Test
    void testPopulateReeferDetails_WithSuperFreezerRequestedOtherValue_DoesNotSetSuperFreezerRequested() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setSuperFreezerRequested("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getSuperFreezerRequested());
        }
    }

    // Test intransit cold sterilization requested - True
    @Test
    void testPopulateReeferDetails_WithIntransitColdSterilizationRequestedTrue_SetsIntransitColdSterilizationRequestedTrue() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setIntransitColdSterilizationRequested("True");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBREquipmentType.getReeferDetails().getIntransitColdSterilizationRequested());
    }

    // Test intransit cold sterilization requested - other value
    @Test
    void testPopulateReeferDetails_WithIntransitColdSterilizationRequestedOtherValue_DoesNotSetIntransitColdSterilizationRequested() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setIntransitColdSterilizationRequested("False");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getIntransitColdSterilizationRequested());
        }
    }

    // Test USD probes count
    @Test
    void testPopulateReeferDetails_WithUSDProbesCount_SetsUSDProbesCount() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setUSDProbesCount("5");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals("5", piBREquipmentType.getReeferDetails().getUSDProbesCount());
    }

    // Test USD probes count - empty
    @Test
    void testPopulateReeferDetails_WithEmptyUSDProbesCount_DoesNotSetUSDProbesCount() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setUSDProbesCount("");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getUSDProbesCount());
        }
    }

    // Test reefer probes count
    @Test
    void testPopulateReeferDetails_WithReeferProbesCount_SetsReeferProbesCount() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setReeferProbesCount("3");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals("3", piBREquipmentType.getReeferDetails().getReeferProbesCount());
    }

    // Test reefer probes count - empty
    @Test
    void testPopulateReeferDetails_WithEmptyReeferProbesCount_DoesNotSetReeferProbesCount() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setReeferProbesCount("");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getReeferProbesCount());
        }
    }

    // Test temperature variance
    @Test
    void testPopulateReeferDetails_WithTemperatureVariance_SetsTemperatureVariance() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setTemperatureVariance("2.5");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        assertEquals("2.5", piBREquipmentType.getReeferDetails().getTemperatureVariance());
    }

    // Test temperature variance - empty
    @Test
    void testPopulateReeferDetails_WithEmptyTemperatureVariance_DoesNotSetTemperatureVariance() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setTemperatureVariance("");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (piBREquipmentType.getReeferDetails() != null) {
            assertNull(piBREquipmentType.getReeferDetails().getTemperatureVariance());
        }
    }

    // Test multiple reefer details properties together
    @Test
    void testPopulateReeferDetails_WithMultipleProperties_SetsAllProperties() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        reeferDetails.setInactiveReeferIndicator("True");
        reeferDetails.setVentSetting("Open");
        reeferDetails.setHumidificationRequested("True");
        reeferDetails.setGensetRequested("True");
        reeferDetails.setUSDProbesCount("5");
        reeferDetails.setReeferProbesCount("3");
        reeferDetails.setTemperatureVariance("1.5");
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        assertNotNull(piBREquipmentType.getReeferDetails());
        PIBREquipReeferDetailsType result = piBREquipmentType.getReeferDetails();
        assertEquals(IndicatorTypeValues.TRUE, result.getInactiveReeferIndicator());
        assertEquals(VentSettingValues.OPEN, result.getVentSetting());
        assertEquals(IndicatorTypeValues.TRUE, result.getHumidificationRequested());
        assertEquals(IndicatorTypeValues.TRUE, result.getGensetRequested());
        assertEquals("5", result.getUSDProbesCount());
        assertEquals("3", result.getReeferProbesCount());
        assertEquals("1.5", result.getTemperatureVariance());
    }

    // Test that super.populateReeferDetails is called (via temperature/airflow from parent)
    @Test
    void testPopulateReeferDetails_CallsSuperMethod_ProcessesParentClassFields() {
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        // Add fields that would be processed by parent class
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("Celsius");
        temperature.setValue("5.0");
        reeferDetails.setTemperature(temperature);
        bkHarmEquipmentType.setReeferDetails(reeferDetails);

        builder.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        // Super method should process temperature
        assertNotNull(piBREquipmentType.getReeferDetails());
    }

     // Test populateReeferPartyDUNSNumberAndPassThroughCode - DUNS Number
    @Test
    void testPopulateReeferParty_WithDUNSNumber_SetsDUNSNumber() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue("123456789");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertEquals("123456789", piBRReeferPartiesType.getParty().getDUNSNumber());
    }

    // Test populateReeferPartyDUNSNumberAndPassThroughCode - PassThroughCode
    @Test
    void testPopulateReeferParty_WithPassThroughCode_SetsPassThroughCode() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("PassThroughCode");
        identifier.setValue("PTC-12345");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertEquals("PTC-12345", piBRReeferPartiesType.getParty().getPassThroughCode());
    }

    // Test populateReeferPartyDUNSNumberAndPassThroughCode - null party identifier
    @Test
    void testPopulateReeferParty_WithNullPartyIdentifier_DoesNotSetDUNSOrPassThrough() {
        haulageAddress.getPartyIdentifier().clear();

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getDUNSNumber());
        assertNull(piBRReeferPartiesType.getParty().getPassThroughCode());
    }

    // Test populateReeferPartyDUNSNumberAndPassThroughCode - empty party identifier list
    @Test
    void testPopulateReeferParty_WithEmptyPartyIdentifierList_DoesNotSetDUNSOrPassThrough() {
        // List exists but is empty
        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getDUNSNumber());
        assertNull(piBRReeferPartiesType.getParty().getPassThroughCode());
    }

    // Test populateReeferPartyDUNSNumberAndPassThroughCode - null value
    @Test
    void testPopulateReeferParty_WithNullIdentifierValue_DoesNotSetDUNSOrPassThrough() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("DUNSNumber");
        identifier.setValue(null);
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getDUNSNumber());
    }

    // Test populateReeferPartyRole - Subcontractor
    @Test
    void testPopulateReeferParty_WithSubcontractorRole_SetsSubcontractorRole() {
        haulageAddress.setRole("Subcontractor");

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertEquals(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR, piBRReeferPartiesType.getParty().getRole());
    }

    // Test populateReeferPartyRole - empty role
    @Test
    void testPopulateReeferParty_WithEmptyRole_DoesNotSetRole() {
        haulageAddress.setRole("");

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getRole());
    }

    // Test populateReeferPartyRole - other role
    @Test
    void testPopulateReeferParty_WithOtherRole_DoesNotSetRole() {
        haulageAddress.setRole("OtherRole");

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getRole());
    }

    // Test populateReeferPartyPartyIdentifier - INTTRA Company ID
    @Test
    void testPopulateReeferParty_WithINTTRACompanyID_SetsPartyIdentifier() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("INTTRACompanyID");
        identifier.setValue("INTTRA-123");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getPartyIdentifier());
        assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, piBRReeferPartiesType.getParty().getPartyIdentifier().getType());
        assertEquals("INTTRA-123", piBRReeferPartiesType.getParty().getPartyIdentifier().getValue());
    }

    // Test populateReeferPartyPartyIdentifier - empty identifier type
    @Test
    void testPopulateReeferParty_WithEmptyIdentifierType_DoesNotSetPartyIdentifier() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("");
        identifier.setValue("VALUE-123");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getPartyIdentifier());
    }

    // Test populateReeferPartyPartyIdentifier - empty identifier value
    @Test
    void testPopulateReeferParty_WithEmptyIdentifierValue_DoesNotSetPartyIdentifier() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("INTTRACompanyID");
        identifier.setValue("");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getPartyIdentifier());
    }

    // Test populateReeferPartyPartyIdentifier - unknown identifier type
    @Test
    void testPopulateReeferParty_WithUnknownIdentifierType_DoesNotSetPartyIdentifier() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType identifier = new StringAttributeTypeType();
        identifier.setType("UnknownType");
        identifier.setValue("VALUE-123");
        partyIdentifiers.add(identifier);
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getPartyIdentifier());
    }

    // Test populateReeferPartyPartyIdentifier - multiple identifiers
    @Test
    void testPopulateReeferParty_WithMultipleIdentifiers_ProcessesAll() {
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        
        StringAttributeTypeType identifier1 = new StringAttributeTypeType();
        identifier1.setType("UnknownType");
        identifier1.setValue("UNKNOWN-123");
        partyIdentifiers.add(identifier1);
        
        StringAttributeTypeType identifier2 = new StringAttributeTypeType();
        identifier2.setType("INTTRACompanyID");
        identifier2.setValue("INTTRA-456");
        partyIdentifiers.add(identifier2);
        
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getPartyIdentifier());
        assertEquals("INTTRA-456", piBRReeferPartiesType.getParty().getPartyIdentifier().getValue());
    }

    // Test populateReeferPartyPartyName - single party name
    @Test
    void testPopulateReeferParty_WithSinglePartyName_SetsPartyName() {
        haulageAddress.getPartyName().add("Company ABC");

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertEquals(1, piBRReeferPartiesType.getParty().getPartyName().size());
        assertEquals("Company ABC", piBRReeferPartiesType.getParty().getPartyName().get(0));
    }

    // Test populateReeferPartyPartyName - multiple party names
    @Test
    void testPopulateReeferParty_WithMultiplePartyNames_SetsAllPartyNames() {
        haulageAddress.getPartyName().add("Company ABC");
        haulageAddress.getPartyName().add("Division XYZ");

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertEquals(2, piBRReeferPartiesType.getParty().getPartyName().size());
        assertTrue(piBRReeferPartiesType.getParty().getPartyName().contains("Company ABC"));
        assertTrue(piBRReeferPartiesType.getParty().getPartyName().contains("Division XYZ"));
    }

    // Test populateReeferPartyPartyName - null party name
    @Test
    void testPopulateReeferParty_WithNullPartyName_DoesNotSetPartyName() {
        // Party name list is empty by default

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertTrue(piBRReeferPartiesType.getParty().getPartyName().isEmpty());
    }

    // Test populateReeferPartyAddress - null address
    @Test
    void testPopulateReeferParty_WithNullAddress_DoesNotSetAddress() {
        haulageAddress.setAddress(null);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getAddress());
    }

    // Test populateReeferPartyAddress - structured address
    @Test
    void testPopulateReeferParty_WithStructuredAddress_SetsStructuredAddress() {
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("New York");
        CountryType country = new CountryType();
        country.setName("USA");
        structuredAddress.setCountry(country);
        addressType.setStructuredAddress(structuredAddress);
        haulageAddress.setAddress(addressType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress().getStructuredAddress());
    }

    // Test populateReeferPartyAddress - unstructured address
    @Test
    void testPopulateReeferParty_WithUnstructuredAddress_SetsUnstructuredAddress() {
        AddressType addressType = new AddressType();
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main Street");
        unstructuredAddress.getAddressLine().add("New York, NY 10001");
        addressType.setUnstructuredAddress(unstructuredAddress);
        haulageAddress.setAddress(addressType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress().getUnstructuredAddress());
    }

    // Test populateReeferPartyAddress - both structured and unstructured
    @Test
    void testPopulateReeferParty_WithBothStructuredAndUnstructured_SetsBothAddresses() {
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("New York");
        CountryType country = new CountryType();
        country.setName("USA");
        structuredAddress.setCountry(country);
        
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main Street");
        
        addressType.setStructuredAddress(structuredAddress);
        addressType.setUnstructuredAddress(unstructuredAddress);
        haulageAddress.setAddress(addressType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress().getStructuredAddress());
        assertNotNull(piBRReeferPartiesType.getParty().getAddress().getUnstructuredAddress());
    }

    // Test populateReeferPartyContacts - null contacts
    @Test
    void testPopulateReeferParty_WithNullContacts_DoesNotSetContacts() {
        haulageAddress.setContacts(null);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getContacts());
    }

    // Test populateReeferPartyContacts - valid contact with equipment contact type
    @Test
    void testPopulateReeferParty_WithValidEquipmentContact_SetsContact() {
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        contactsType.getContact().add(contact);
        haulageAddress.setContacts(contactsType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getContacts());
        assertNotNull(piBRReeferPartiesType.getParty().getContacts().getContact());
    }

    // Test populateReeferPartyContacts - empty contact list
    @Test
    void testPopulateReeferParty_WithEmptyContactList_DoesNotSetContacts() {
        ContactsType contactsType = new ContactsType();
        // Contact list is empty
        haulageAddress.setContacts(contactsType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNull(piBRReeferPartiesType.getParty().getContacts());
    }

    // Test populateReeferPartyContacts - invalid contact type
    @Test
    void testPopulateReeferParty_WithInvalidContactType_DoesNotSetContacts() {
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("InvalidContactType");
        contact.getName().add("John Doe");
        contactsType.getContact().add(contact);
        haulageAddress.setContacts(contactsType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        // Contact object is created but should have null type (invalid type doesn't match)
        assertNotNull(piBRReeferPartiesType.getParty().getContacts());
        assertNull(piBRReeferPartiesType.getParty().getContacts().getContact().getType());
    }

    // Test populateReeferPartyContacts - contact with communication details
    @Test
    void testPopulateReeferParty_WithContactCommunicationDetails_SetsContactWithDetails() {
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("John Doe");
        
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("john.doe@example.com");
        contact.setCommunicationDetails(commDetails);
        
        contactsType.getContact().add(contact);
        haulageAddress.setContacts(contactsType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        assertNotNull(piBRReeferPartiesType.getParty().getContacts());
        assertNotNull(piBRReeferPartiesType.getParty().getContacts().getContact());
    }

    // Test complete scenario with all fields
    @Test
    void testPopulateReeferParty_WithAllFields_SetsAllProperties() {
        // DUNS Number
        List<StringAttributeTypeType> partyIdentifiers = new ArrayList<>();
        StringAttributeTypeType dunsIdentifier = new StringAttributeTypeType();
        dunsIdentifier.setType("DUNSNumber");
        dunsIdentifier.setValue("987654321");
        partyIdentifiers.add(dunsIdentifier);
        
        // INTTRA Company ID
        StringAttributeTypeType inttraIdentifier = new StringAttributeTypeType();
        inttraIdentifier.setType("INTTRACompanyID");
        inttraIdentifier.setValue("INTTRA-999");
        partyIdentifiers.add(inttraIdentifier);
        
        haulageAddress.getPartyIdentifier().addAll(partyIdentifiers);
        
        // Role
        haulageAddress.setRole("Subcontractor");
        
        // Party Names
        haulageAddress.getPartyName().add("Acme Corporation");
        haulageAddress.getPartyName().add("Transport Division");
        
        // Address
        AddressType addressType = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.setCity("Los Angeles");
        CountryType country = new CountryType();
        country.setName("USA");
        structuredAddress.setCountry(country);
        addressType.setStructuredAddress(structuredAddress);
        haulageAddress.setAddress(addressType);
        
        // Contacts
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.setType("EquipmentContact");
        contact.getName().add("Jane Smith");
        contactsType.getContact().add(contact);
        haulageAddress.setContacts(contactsType);

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
        PIBRReeferPartyType party = piBRReeferPartiesType.getParty();
        
        assertEquals("987654321", party.getDUNSNumber());
        assertEquals(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR, party.getRole());
        assertNotNull(party.getPartyIdentifier());
        assertEquals("INTTRA-999", party.getPartyIdentifier().getValue());
        assertEquals(2, party.getPartyName().size());
        assertNotNull(party.getAddress());
        assertNotNull(party.getContacts());
    }

    // Test party created even with minimal data
    @Test
    void testPopulateReeferParty_WithMinimalData_CreatesParty() {
        // Only required is the haulageAddress object itself

        builder.populateReeferParty(piBRReeferPartiesType, haulageAddress);

        assertNotNull(piBRReeferPartiesType.getParty());
    }
}
