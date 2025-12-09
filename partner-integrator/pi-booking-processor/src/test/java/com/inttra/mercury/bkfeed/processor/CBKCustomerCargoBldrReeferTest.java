package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;

public class CBKCustomerCargoBldrReeferTest {

    private TestCBKCustomerCargoBuilder builder;
    private Method populateCargoReeferDetailsMethod;

    @BeforeEach
    public void setUp() throws Exception {
        builder = new TestCBKCustomerCargoBuilder();
        
        // Get the private method using reflection
        populateCargoReeferDetailsMethod = CBKCustomerCargoBuilder.class.getDeclaredMethod(
            "populateCargoReeferDetails",
            PIBROuterPackageType.class,
            CLineItemReeferVO.class
        );
        populateCargoReeferDetailsMethod.setAccessible(true);
    }

    // ========================================
    // Tests for populateCargoReeferDetails method
    // ========================================

    @Test
    public void testPopulateCargoReeferDetails_WithNullTemperature_DoesNotSetReeferDetails() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature(null);

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNull(outerPackage.getReeferDetails());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyTemperature_DoesNotSetReeferDetails() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNull(outerPackage.getReeferDetails());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithTemperatureOnly_SetsTemperature() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNotNull(outerPackage.getReeferDetails().getTemperature());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithVentSetting_SetsVentSetting() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setVentSetting("Open");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertEquals(VentSettingValues.OPEN, outerPackage.getReeferDetails().getVentSetting());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithAirFlow_SetsAirFlow() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setAirFlow("100");
        reeferVO.setAirFlowUOM("CBF");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNotNull(outerPackage.getReeferDetails().getAirFlow());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithHumidificationRequested_SetsHumidificationRequested() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setHumidificationRequested("True");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, outerPackage.getReeferDetails().getHumidificationRequested());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithPercentHumidity_SetsPercentHumidity() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setPercentHumidity("85");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNotNull(outerPackage.getReeferDetails().getPercentHumidity());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithGensetRequested_SetsGensetRequested() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setGensetRequested("True");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, outerPackage.getReeferDetails().getGensetRequested());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithControlledAtmosphereRequested_SetsControlledAtmosphereRequested() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setControlledAtmosphereRequested("True");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, outerPackage.getReeferDetails().getControlledAtmosphereRequested());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithTemperatureControlInstructions_SetsTemperatureControlInstructions() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureInstruction("Keep refrigerated at all times");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertEquals("Keep refrigerated at all times", outerPackage.getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithControlledAtmosphereSettings_SetsControlledAtmosphereSettings() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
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
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNotNull(outerPackage.getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(outerPackage.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithAllFields_SetsAllReeferDetails() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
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
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        PIBKGoodsReeferDetailsType reeferDetails = outerPackage.getReeferDetails();
        assertNotNull(reeferDetails);
        assertNotNull(reeferDetails.getTemperature());
        assertEquals(VentSettingValues.CLOSED, reeferDetails.getVentSetting());
        assertNotNull(reeferDetails.getAirFlow());
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getHumidificationRequested());
        assertNotNull(reeferDetails.getPercentHumidity());
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getGensetRequested());
        assertEquals(IndicatorTypeValues.TRUE, reeferDetails.getControlledAtmosphereRequested());
        assertEquals("Keep refrigerated", reeferDetails.getTemperatureControlInstructions());
        assertFalse(reeferDetails.getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithNullVentSetting_DoesNotSetVentSetting() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting(null);

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNull(outerPackage.getReeferDetails().getVentSetting());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyTemperatureControlInstructions_DoesNotSetTemperatureControlInstructions() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setTemperatureInstruction("");

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertNull(outerPackage.getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithNullAtmosphereSettings_DoesNotSetControlledAtmosphereSettings() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(null);

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertTrue(outerPackage.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    public void testPopulateCargoReeferDetails_WithEmptyAtmosphereSettings_DoesNotSetControlledAtmosphereSettings() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(new ArrayList<>());

        // Act
        populateCargoReeferDetailsMethod.invoke(builder, outerPackage, reeferVO);

        // Assert
        assertNotNull(outerPackage.getReeferDetails());
        assertTrue(outerPackage.getReeferDetails().getControlledAtmosphereSettings().isEmpty());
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

