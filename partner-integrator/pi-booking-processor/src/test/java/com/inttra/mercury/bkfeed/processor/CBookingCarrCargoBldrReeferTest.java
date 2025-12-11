package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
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
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;

/**
 * Test class for CBookingCarrierCargoBuilder reefer details methods.
 * Tests all private reefer-related methods via public populateCargo method.
 */
class CBookingCarrCargoBldrReeferTest {

    private PIBCDetailsType piBCDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        piBCDetailsType = new PIBCDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
    }

    // Tests for populateCargoReeferDetails and getReeferDetailsTemperature
    @Test
    void testReeferDetails_WithNullTemperature_ShouldNotPopulateReeferDetails() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature(null);
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testReeferDetails_WithCelsiusTemperature_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("5.0"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testReeferDetails_WithFahrenheitTemperature_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("41.0");
        reeferVO.setTemperatureUOM("FAH");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(TemperatureUOMTypeValues.FAH, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getUOM());
        assertEquals(new BigDecimal("41.0"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testReeferDetails_WithEmptyTemperatureUOM_ShouldNotPopulateTemperature() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testReeferDetails_WithInvalidTemperatureValue_ShouldHandleException() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("invalid");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Should create reefer details with UOM but no value due to exception
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getUOM());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getValue());
    }

    @Test
    void testReeferDetails_WithNegativeTemperature_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("-18.5");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(new BigDecimal("-18.5"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature().getValue());
    }

    // Tests for getReeferDetailsVentSetting
    @Test
    void testReeferDetails_WithOpenVentSetting_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("Open");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(VentSettingValues.OPEN, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getVentSetting());
    }

    @Test
    void testReeferDetails_WithClosedVentSetting_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("Closed");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(VentSettingValues.CLOSED, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getVentSetting());
    }

    @Test
    void testReeferDetails_WithEmptyVentSetting_ShouldNotPopulateVentSetting() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getVentSetting());
    }

    @Test
    void testReeferDetails_WithUnknownVentSetting_ShouldNotPopulateVentSetting() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("Unknown");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getVentSetting());
    }

    // Helper method to create basic cargo type
    private CargoType createBasicCargoType() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        return cargoType;
    }

    // Tests for getReeferDetailsAirFlow
    @Test
    void testReeferDetails_WithCBFAirFlow_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAirFlow("150");
        reeferVO.setAirFlowUOM("CBF");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBF, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow().getUOM());
        assertEquals(new BigDecimal("150"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow().getValue());
    }

    @Test
    void testReeferDetails_WithCBMAirFlow_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAirFlow("100");
        reeferVO.setAirFlowUOM("CBM");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBM, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow().getUOM());
    }

    @Test
    void testReeferDetails_WithEmptyAirFlow_ShouldNotPopulateAirFlow() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAirFlow("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
    }

    @Test
    void testReeferDetails_WithNullAirFlowUOM_ShouldNotPopulateAirFlow() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAirFlow("150");
        reeferVO.setAirFlowUOM(null);
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
    }

    @Test
    void testReeferDetails_WithInvalidAirFlowValue_ShouldHandleException() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAirFlow("invalid");
        reeferVO.setAirFlowUOM("CBF");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Should create air flow with UOM but no value due to exception
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
        assertEquals(AirFlowUOMTypeValues.CBF, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow().getUOM());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow().getValue());
    }

    // Tests for getReeferDetailsHumidificationRequested
    @Test
    void testReeferDetails_WithHumidificationRequested_True_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setHumidificationRequested("True");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getHumidificationRequested());
    }

    @Test
    void testReeferDetails_WithHumidificationRequested_CaseInsensitive_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setHumidificationRequested("true");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getHumidificationRequested());
    }

    @Test
    void testReeferDetails_WithHumidificationRequested_False_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setHumidificationRequested("False");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getHumidificationRequested());
    }

    @Test
    void testReeferDetails_WithEmptyHumidificationRequested_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setHumidificationRequested("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getHumidificationRequested());
    }

    // Tests for getReeferDetailsPercentHumidity
    @Test
    void testReeferDetails_WithPercentHumidity_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setPercentHumidity("75.5");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity());
        assertEquals(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity().getUOM());
        assertEquals(new BigDecimal("75.5"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity().getValue());
    }

    @Test
    void testReeferDetails_WithEmptyPercentHumidity_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setPercentHumidity("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity());
    }

    @Test
    void testReeferDetails_WithEmptyPercentHumidityUOM_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setPercentHumidity("75");
        reeferVO.setPercentHumidityUOM("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity());
    }

    @Test
    void testReeferDetails_WithInvalidPercentHumidityValue_ShouldHandleException() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setPercentHumidity("invalid");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Should create humidity with UOM but no value due to exception
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity().getValue());
    }

    // Tests for getReeferDetailsGensetRequested
    @Test
    void testReeferDetails_WithGensetRequested_True_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setGensetRequested("True");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getGensetRequested());
    }

    @Test
    void testReeferDetails_WithGensetRequested_False_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setGensetRequested("False");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getGensetRequested());
    }

    // Tests for getReeferDetailsControlledAtmosphereRequested
    @Test
    void testReeferDetails_WithControlledAtmosphereRequested_True_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setControlledAtmosphereRequested("True");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereRequested());
    }

    @Test
    void testReeferDetails_WithControlledAtmosphereRequested_False_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setControlledAtmosphereRequested("False");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereRequested());
    }

    // Tests for getReeferDetailsTemperatureControlInstructions
    @Test
    void testReeferDetails_WithTemperatureControlInstructions_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setTemperatureInstruction("Keep temperature stable");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals("Keep temperature stable", piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperatureControlInstructions());
    }

    @Test
    void testReeferDetails_WithEmptyTemperatureControlInstructions_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setTemperatureInstruction("");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperatureControlInstructions());
    }

    // Tests for getReeferDetailsControlledAtmosphereSettings
    @Test
    void testReeferDetails_WithNitrogenAtmosphereSettings_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO nitrogenSetting = new CAtmosphereSettingsVO();
        nitrogenSetting.setGas("Nitrogen");
        nitrogenSetting.setLevel("78.5");
        nitrogenSetting.setUOM("Percent");
        atmosphereSettings.add(nitrogenSetting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(ControlledAtmosphereGasValues.NITROGEN, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getGas());
        assertEquals(PIControlledAtmosUOMTypeValues.PERCENT, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getUOM());
        assertEquals(new BigDecimal("78.5"), piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    @Test
    void testReeferDetails_WithOxygenAtmosphereSettings_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO oxygenSetting = new CAtmosphereSettingsVO();
        oxygenSetting.setGas("Oxygen");
        oxygenSetting.setLevel("21.0");
        oxygenSetting.setUOM("Percent");
        atmosphereSettings.add(oxygenSetting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(ControlledAtmosphereGasValues.OXYGEN, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getGas());
    }

    @Test
    void testReeferDetails_WithCarbonDioxideAtmosphereSettings_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO co2Setting = new CAtmosphereSettingsVO();
        co2Setting.setGas("CarbonDioxide");
        co2Setting.setLevel("0.5");
        co2Setting.setUOM("Percent");
        atmosphereSettings.add(co2Setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(ControlledAtmosphereGasValues.CARBON_DIOXIDE, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getGas());
    }

    @Test
    void testReeferDetails_WithMultipleAtmosphereSettings_ShouldPopulateAll() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        
        CAtmosphereSettingsVO nitrogenSetting = new CAtmosphereSettingsVO();
        nitrogenSetting.setGas("Nitrogen");
        nitrogenSetting.setLevel("78.0");
        nitrogenSetting.setUOM("Percent");
        atmosphereSettings.add(nitrogenSetting);
        
        CAtmosphereSettingsVO oxygenSetting = new CAtmosphereSettingsVO();
        oxygenSetting.setGas("Oxygen");
        oxygenSetting.setLevel("21.0");
        oxygenSetting.setUOM("Percent");
        atmosphereSettings.add(oxygenSetting);
        
        CAtmosphereSettingsVO co2Setting = new CAtmosphereSettingsVO();
        co2Setting.setGas("CarbonDioxide");
        co2Setting.setLevel("1.0");
        co2Setting.setUOM("Percent");
        atmosphereSettings.add(co2Setting);
        
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertEquals(3, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().size());
    }

    @Test
    void testReeferDetails_WithNullAtmosphereSettings_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(null);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        // JAXB initializes list collections as empty ArrayList, so check for empty list not null
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    void testReeferDetails_WithEmptyAtmosphereSettings_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setAtmosphereSettings(new ArrayList<>());
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        // JAXB initializes list collections as empty ArrayList, so check for empty list not null
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_EmptyGas_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("");
        setting.setLevel("78.0");
        setting.setUOM("Percent");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        // JAXB initializes list collections as empty ArrayList, so check for empty list not null
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_EmptyLevel_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("Nitrogen");
        setting.setLevel("");
        setting.setUOM("Percent");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        // JAXB initializes list collections as empty ArrayList, so check for empty list not null
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_EmptyUOM_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("Nitrogen");
        setting.setLevel("78.0");
        setting.setUOM("");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        // JAXB initializes list collections as empty ArrayList, so check for empty list not null
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_UnknownGas_ShouldContinueToNext() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        
        // Unknown gas - should be skipped
        CAtmosphereSettingsVO unknownSetting = new CAtmosphereSettingsVO();
        unknownSetting.setGas("Argon");
        unknownSetting.setLevel("1.0");
        unknownSetting.setUOM("Percent");
        atmosphereSettings.add(unknownSetting);
        
        // Valid gas - should be added
        CAtmosphereSettingsVO validSetting = new CAtmosphereSettingsVO();
        validSetting.setGas("Nitrogen");
        validSetting.setLevel("78.0");
        validSetting.setUOM("Percent");
        atmosphereSettings.add(validSetting);
        
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(ControlledAtmosphereGasValues.NITROGEN, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getGas());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_InvalidUOM_ShouldContinueToNext() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        
        // Invalid UOM - should be skipped
        CAtmosphereSettingsVO invalidUOMSetting = new CAtmosphereSettingsVO();
        invalidUOMSetting.setGas("Nitrogen");
        invalidUOMSetting.setLevel("78.0");
        invalidUOMSetting.setUOM("PPM");
        atmosphereSettings.add(invalidUOMSetting);
        
        // Valid UOM - should be added
        CAtmosphereSettingsVO validSetting = new CAtmosphereSettingsVO();
        validSetting.setGas("Oxygen");
        validSetting.setLevel("21.0");
        validSetting.setUOM("Percent");
        atmosphereSettings.add(validSetting);
        
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().size());
        assertEquals(ControlledAtmosphereGasValues.OXYGEN, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getGas());
    }

    @Test
    void testReeferDetails_WithAtmosphereSettings_InvalidLevel_ShouldHandleException() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO setting = new CAtmosphereSettingsVO();
        setting.setGas("Nitrogen");
        setting.setLevel("invalid");
        setting.setUOM("Percent");
        atmosphereSettings.add(setting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Should create setting with gas and UOM but no value due to exception
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().size());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().get(0).getValue());
    }

    // Integration test with all reefer details populated
    @Test
    void testReeferDetails_WithCompleteReeferData_ShouldPopulateAllFields() {
        CargoType cargoType = createBasicCargoType();
        detailsType.setCargo(cargoType);
        
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        reeferVO.setVentSetting("Open");
        reeferVO.setAirFlow("150");
        reeferVO.setAirFlowUOM("CBF");
        reeferVO.setHumidificationRequested("True");
        reeferVO.setPercentHumidity("75.5");
        reeferVO.setPercentHumidityUOM("PercentOfMoistureInAir");
        reeferVO.setGensetRequested("True");
        reeferVO.setControlledAtmosphereRequested("True");
        reeferVO.setTemperatureInstruction("Maintain stable temperature");
        
        List<CAtmosphereSettingsVO> atmosphereSettings = new ArrayList<>();
        CAtmosphereSettingsVO nitrogenSetting = new CAtmosphereSettingsVO();
        nitrogenSetting.setGas("Nitrogen");
        nitrogenSetting.setLevel("78.0");
        nitrogenSetting.setUOM("Percent");
        atmosphereSettings.add(nitrogenSetting);
        reeferVO.setAtmosphereSettings(atmosphereSettings);
        
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperature());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getVentSetting());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getAirFlow());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getHumidificationRequested());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getPercentHumidity());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getGensetRequested());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereRequested());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getTemperatureControlInstructions());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails().getControlledAtmosphereSettings().isEmpty());
    }
}
