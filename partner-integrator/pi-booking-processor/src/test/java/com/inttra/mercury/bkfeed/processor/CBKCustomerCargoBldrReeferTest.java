package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;

public class CBKCustomerCargoBldrReeferTest {

    private TestCBKCustomerCargoBuilder builder;

    @BeforeEach
    public void setUp() throws Exception {
        builder = new TestCBKCustomerCargoBuilder();
    }

    // Helper method to create cargo structure and extract reefer details
    private PIBKGoodsReeferDetailsType populateAndGetReeferDetails(CLineItemReeferVO reeferVO) {
        PIBRDetailsType brDetailsType = new PIBRDetailsType();
        DetailsType harmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        
        // Set up reefer details map
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = new HashMap<>();
        reeferDetailsMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferDetailsMap);
        
        // Create cargo structure with package details
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        
        // Outer package must have package details for reeferDetails to be populated
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        // Set at least one required field in package details
        packageDetails.setPackageCount("1");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        
        cargoType.getCargoLine().add(cargoLine);
        harmDetailsType.setCargo(cargoType);
        
        // Populate cargo (this will internally call populateCargoReeferDetails)
        builder.populateCargo(brDetailsType, harmDetailsType, bookingVO);
        
        // Extract and return reefer details
        if (brDetailsType.getCargo() != null && 
            !brDetailsType.getCargo().getCargoLine().isEmpty() &&
            brDetailsType.getCargo().getCargoLine().get(0).getOuterPackage() != null) {
            return brDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails();
        }
        return null;
    }

    // ========================================
    // Tests for populateCargoReeferDetails method (via public API)
    // ========================================

    @Test
    public void testPopulateCargoReeferDetails_WithNullTemperature_DoesNotSetReeferDetails() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature(null);

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNull(reeferDetails, "Should not set reefer details when temperature is null");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyTemperature_DoesNotSetReeferDetails() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNull(reeferDetails, "Should not set reefer details when temperature is empty");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithTemperatureOnly_SetsTemperature() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNotNull(reeferDetails.getTemperature(), "Should set temperature");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithVentSetting_SetsVentSetting() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setVentSetting("Open");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertEquals(VentSettingValues.OPEN, reeferDetails.getVentSetting(), "Should set vent setting to OPEN");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithAirFlow_SetsAirFlow() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setAirFlow("100");
        reeferVO.setAirFlowUOM("CBF");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNotNull(reeferDetails.getAirFlow(), "Should set air flow");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithHumidificationRequested_SetsHumidificationRequested() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setHumidificationRequested("True");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getHumidificationRequested(), "Should set humidification requested");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithPercentHumidity_SetsPercentHumidity() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setPercentHumidity("85");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNotNull(reeferDetails.getPercentHumidity(), "Should set percent humidity");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithGensetRequested_SetsGensetRequested() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setGensetRequested("True");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getGensetRequested(), "Should set genset requested");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithControlledAtmosphereRequested_SetsControlledAtmosphereRequested() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setControlledAtmosphereRequested("True");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getControlledAtmosphereRequested(), "Should set controlled atmosphere requested");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithTemperatureControlInstructions_SetsTemperatureControlInstructions() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureInstruction("Keep refrigerated at all times");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertEquals("Keep refrigerated at all times", reeferDetails.getTemperatureControlInstructions(), "Should set temperature control instructions");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithControlledAtmosphereSettings_SetsControlledAtmosphereSettings() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("Oxygen");
        setting.setLevel("21.0");
        setting.setUOM("Percent");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNotNull(reeferDetails.getControlledAtmosphereSettings(), "Should set controlled atmosphere settings");
        assertFalse(reeferDetails.getControlledAtmosphereSettings().isEmpty(), "Controlled atmosphere settings should not be empty");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithAllFields_SetsAllReeferDetails() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("Closed");
        reeferVO.setAirFlow("100");
        reeferVO.setAirFlowUOM("CBM");
        reeferVO.setHumidificationRequested("True");
        reeferVO.setPercentHumidity("85");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");
        reeferVO.setGensetRequested("True");
        reeferVO.setControlledAtmosphereRequested("True");
        reeferVO.setTemperatureInstruction("Keep refrigerated");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("Oxygen");
        setting.setLevel("21.0");
        setting.setUOM("Percent");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNotNull(reeferDetails.getTemperature(), "Should set temperature");
        assertEquals(VentSettingValues.CLOSED, reeferDetails.getVentSetting(), "Should set vent setting");
        assertNotNull(reeferDetails.getAirFlow(), "Should set air flow");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getHumidificationRequested(), "Should set humidification requested");
        assertNotNull(reeferDetails.getPercentHumidity(), "Should set percent humidity");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getGensetRequested(), "Should set genset requested");
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getControlledAtmosphereRequested(), "Should set controlled atmosphere requested");
        assertEquals("Keep refrigerated", reeferDetails.getTemperatureControlInstructions(), "Should set temperature control instructions");
        assertFalse(reeferDetails.getControlledAtmosphereSettings().isEmpty(), "Should set controlled atmosphere settings");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithNullVentSetting_DoesNotSetVentSetting() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting(null);

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNull(reeferDetails.getVentSetting(), "Should not set vent setting when null");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyTemperatureControlInstructions_DoesNotSetTemperatureControlInstructions() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setTemperatureInstruction("");

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertNull(reeferDetails.getTemperatureControlInstructions(), "Should not set temperature control instructions when empty");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithNullAtmosphereSettings_DoesNotSetControlledAtmosphereSettings() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(null);

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertTrue(reeferDetails.getControlledAtmosphereSettings().isEmpty(), "Should not set controlled atmosphere settings when null");
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyAtmosphereSettings_DoesNotSetControlledAtmosphereSettings() throws Exception {
        // Arrange
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(new ArrayList<>());

        // Act
        PIBKGoodsReeferDetailsType reeferDetails = populateAndGetReeferDetails(reeferVO);

        // Assert
        assertNotNull(reeferDetails, "Should set reefer details");
        assertTrue(reeferDetails.getControlledAtmosphereSettings().isEmpty(), "Should not set controlled atmosphere settings when empty list");
    }

    // ========== Concrete test implementation of abstract class ==========

    /**
     * Concrete implementation of CBKCustomerCargoBuilder for testing purposes
     */
    private static class TestCBKCustomerCargoBuilder extends CBKCustomerCargoBuilder {
        @Override
        protected PIBRHazardousDetailsType getCargoHazardousDetails(PackageDetailsType bkHarmPackageDetailsType) {
            // Simple implementation for testing - return null as we're not testing hazardous details
            return null;
        }
    }
}