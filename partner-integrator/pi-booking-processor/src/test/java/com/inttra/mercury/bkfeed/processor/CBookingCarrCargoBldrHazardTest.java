package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.AggregationStateValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MarinePollutantStatusValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;

/**
 * Test class for CBookingCarrierCargoBuilder hazardous goods methods.
 * Tests Batch 1: PackingGroupCode, FlashPointTemperature, TransportInLimitedQuantitiesIndicator,
 * MarinePollutantStatus, AggregationState
 */
class CBookingCarrCargoBldrHazardTest {

    private PIBCDetailsType piBCDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        piBCDetailsType = new PIBCDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
    }

    // ========================================
    // Tests for populateHazardousGoodsPackingGroupCode
    // ========================================

    @Test
    void testPackingGroupCode_WithGreatDanger_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setPackingGroupCode("GreatDanger");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
        assertEquals(PackingGroupCodeTypeValues.GREAT_DANGER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
    }

    @Test
    void testPackingGroupCode_WithMediumDanger_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setPackingGroupCode("MediumDanger");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(PackingGroupCodeTypeValues.MEDIUM_DANGER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
    }

    @Test
    void testPackingGroupCode_WithMinorDanger_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setPackingGroupCode("MinorDanger");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(PackingGroupCodeTypeValues.MINOR_DANGER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
    }

    @Test
    void testPackingGroupCode_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setPackingGroupCode(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
    }

    @Test
    void testPackingGroupCode_WithUnknownValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setPackingGroupCode("UnknownDanger");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPackingGroupCode());
    }

    // ========================================
    // Tests for populateHazardousGoodsFlashPointTemperature
    // ========================================

    @Test
    void testFlashPointTemperature_WithCEL_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("CEL");
        temp.setValue("25.5");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getUOM());
        assertEquals(new BigDecimal("25.5"),
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getValue());
    }

    @Test
    void testFlashPointTemperature_WithFAH_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("FAH");
        temp.setValue("77.9");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
        assertEquals(TemperatureUOMTypeValues.FAH,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getUOM());
        assertEquals(new BigDecimal("77.9"),
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getValue());
    }

    @Test
    void testFlashPointTemperature_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
    }

    @Test
    void testFlashPointTemperature_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM(null);
        temp.setValue("25.5");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
    }

    @Test
    void testFlashPointTemperature_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("CEL");
        temp.setValue(null);
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
    }

    @Test
    void testFlashPointTemperature_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("UNKNOWN");
        temp.setValue("25.5");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
    }

    @Test
    void testFlashPointTemperature_WithInvalidValue_ShouldNotSetValue() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("CEL");
        temp.setValue("INVALID");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setFlashpointTemperature(temp);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature());
        assertEquals(TemperatureUOMTypeValues.CEL,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getUOM());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getFlashpointTemperature().getValue());
    }

    // ========================================
    // Tests for populateHazardousGoodsTransportInLimitedQuantitiesIndicator
    // ========================================

    @Test
    void testTransportInLimitedQuantities_WithTrue_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setTransportInLimitedQuantitiesIndicator("True");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.TRUE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTransportInLimitedQuantitiesIndicator());
    }

    @Test
    void testTransportInLimitedQuantities_WithFalse_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setTransportInLimitedQuantitiesIndicator("False");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.FALSE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTransportInLimitedQuantitiesIndicator());
    }

    @Test
    void testTransportInLimitedQuantities_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setTransportInLimitedQuantitiesIndicator(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTransportInLimitedQuantitiesIndicator());
    }

    // ========================================
    // Tests for populateHazardousGoodsMarinePollutantStatus
    // ========================================

    @Test
    void testMarinePollutantStatus_WithNotMarinePollutant_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setMarinePollutantStatus("NotMarinePollutant");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(MarinePollutantStatusValues.NOT_MARINE_POLLUTANT,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    @Test
    void testMarinePollutantStatus_WithMarinePollutant_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setMarinePollutantStatus("MarinePollutant");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(MarinePollutantStatusValues.MARINE_POLLUTANT,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    @Test
    void testMarinePollutantStatus_WithSevereMarinePollutant_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setMarinePollutantStatus("SevereMarinePollutant");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(MarinePollutantStatusValues.SEVERE_MARINE_POLLUTANT,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    @Test
    void testMarinePollutantStatus_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setMarinePollutantStatus(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    // ========================================
    // Tests for populateHazardousGoodsAggregationState
    // ========================================

    @Test
    void testAggregationState_WithSolid_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAggregationState("Solid");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(AggregationStateValues.SOLID,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAggregationState());
    }

    @Test
    void testAggregationState_WithLiquid_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAggregationState("Liquid");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(AggregationStateValues.LIQUID,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAggregationState());
    }

    @Test
    void testAggregationState_WithGas_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAggregationState("Gas");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(AggregationStateValues.GAS,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAggregationState());
    }

    @Test
    void testAggregationState_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAggregationState(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAggregationState());
    }

    // ========================================
    // Tests for populateHazardousGoodsInhalantHazardIndicator
    // ========================================

    @Test
    void testInhalantHazardIndicator_WithTrue_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setInhalantHazardIndicator("True");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.TRUE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getInhalantHazardIndicator());
    }

    @Test
    void testInhalantHazardIndicator_WithFalse_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setInhalantHazardIndicator("False");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.FALSE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getInhalantHazardIndicator());
    }

    @Test
    void testInhalantHazardIndicator_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setInhalantHazardIndicator(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getInhalantHazardIndicator());
    }

    // ========================================
    // Tests for populateHazardousGoodsEmptyUncleanReceptacleIndicator
    // ========================================

    @Test
    void testEmptyUncleanReceptacleIndicator_WithTrue_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setEmptyUncleanReceptacleIndicator("True");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.TRUE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getEmptyUncleanReceptacleIndicator());
    }

    @Test
    void testEmptyUncleanReceptacleIndicator_WithFalse_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setEmptyUncleanReceptacleIndicator("False");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertEquals(IndicatorTypeValues.FALSE,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getEmptyUncleanReceptacleIndicator());
    }

    @Test
    void testEmptyUncleanReceptacleIndicator_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setEmptyUncleanReceptacleIndicator(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getEmptyUncleanReceptacleIndicator());
    }

    // ========================================
    // Tests for populateHazardousGoodsTechnicalName
    // ========================================

    @Test
    void testTechnicalName_WithValidList_ShouldConcatenate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getTechnicalName().add("Sodium");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getTechnicalName().add("Hydroxide");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTechnicalName());
        assertEquals("Sodium Hydroxide",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTechnicalName());
    }

    @Test
    void testTechnicalName_WithNull_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        // technicalName list is null by default
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTechnicalName());
    }

    @Test
    void testTechnicalName_WithEmptyList_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getTechnicalName().clear();
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getTechnicalName());
    }

    // ========================================
    // Tests for populateHazardousGoodsPlacardInformation
    // ========================================

    @Test
    void testPlacardInformation_WithValidList_ShouldConcatenate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getPlacardInformation().add("Placard");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getPlacardInformation().add("Info");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPlacardInformation());
        assertEquals("Placard Info",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPlacardInformation());
    }

    @Test
    void testPlacardInformation_WithNull_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        // placardInformation list is null by default
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPlacardInformation());
    }

    @Test
    void testPlacardInformation_WithEmptyList_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getPlacardInformation().clear();
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getPlacardInformation());
    }

    // ========================================
    // Tests for populateHazardousGoodsHazardousGoodsComments
    // ========================================

    @Test
    void testHazardousGoodsComments_WithValidList_ShouldConcatenate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getHazardousGoodsComments().add("Handle");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getHazardousGoodsComments().add("With");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getHazardousGoodsComments().add("Care");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getHazardousGoodsComments());
        assertEquals("Handle With Care",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getHazardousGoodsComments());
    }

    @Test
    void testHazardousGoodsComments_WithNull_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        // hazardousGoodsComments list is null by default
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getHazardousGoodsComments());
    }

    @Test
    void testHazardousGoodsComments_WithEmptyList_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getHazardousGoodsComments().clear();
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getHazardousGoodsComments());
    }

    // ========================================
    // Tests for populateHazardousGoodsRadioactiveGoodsInformation
    // ========================================

    @Test
    void testRadioactiveGoodsInformation_WithValidList_ShouldConcatenate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRadioactiveGoodsInformation().add("Radioactive");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRadioactiveGoodsInformation().add("Material");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactiveGoodsInformation());
        assertEquals("Radioactive Material",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactiveGoodsInformation());
    }

    @Test
    void testRadioactiveGoodsInformation_WithNull_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        // radioactiveGoodsInformation list is null by default
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactiveGoodsInformation());
    }

    @Test
    void testRadioactiveGoodsInformation_WithEmptyList_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRadioactiveGoodsInformation().clear();
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactiveGoodsInformation());
    }

    // ========================================
    // Tests for populateHazardousGoodsIBCPackageCode
    // ========================================

    @Test
    void testIBCPackageCode_WithValidValue_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setIBCPackageCode("IBC123");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getIBCPackageCode());
        assertEquals("IBC123",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getIBCPackageCode());
    }

    @Test
    void testIBCPackageCode_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setIBCPackageCode(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getIBCPackageCode());
    }

    // ========================================
    // Tests for populateHazardousGoodsRegulatoryInformation
    // ========================================

    @Test
    void testRegulatoryInformation_WithValidList_ShouldConcatenate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRegulatoryInformation().add("Regulatory");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRegulatoryInformation().add("Information");
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRegulatoryInformation());
        assertEquals("Regulatory Information",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRegulatoryInformation());
    }

    @Test
    void testRegulatoryInformation_WithNull_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        // regulatoryInformation list is null by default
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRegulatoryInformation());
    }

    @Test
    void testRegulatoryInformation_WithEmptyList_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).getRegulatoryInformation().clear();
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRegulatoryInformation());
    }

    // ========================================
    // Tests for populateHazardousGoodsNetNetWeight
    // ========================================

    @Test
    void testNetNetWeight_WithKGM_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue("150.75");
        weightType.setUOM("KGM");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIWeightType resultWeight = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage()
            .getPackageDetails().getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight();
        assertNotNull(resultWeight);
        assertEquals(WeightUOMTypeValues.KGM, resultWeight.getUOM());
        assertEquals(new BigDecimal("150.75"), resultWeight.getValue());
    }

    @Test
    void testNetNetWeight_WithLBR_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue("332.50");
        weightType.setUOM("LBR");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIWeightType resultWeight = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage()
            .getPackageDetails().getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight();
        assertNotNull(resultWeight);
        assertEquals(WeightUOMTypeValues.LBR, resultWeight.getUOM());
        assertEquals(new BigDecimal("332.50"), resultWeight.getValue());
    }

    @Test
    void testNetNetWeight_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testNetNetWeight_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue("150.75");
        weightType.setUOM(null);
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testNetNetWeight_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue(null);
        weightType.setUOM("KGM");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testNetNetWeight_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue("150.75");
        weightType.setUOM("UNKNOWN");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testNetNetWeight_WithInvalidValue_ShouldNotSetValue() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType weightType = new MeasurementType();
        weightType.setValue("INVALID");
        weightType.setUOM("KGM");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetNetWeight(weightType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIWeightType resultWeight = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetNetWeight();
        assertNotNull(resultWeight);
        assertEquals(WeightUOMTypeValues.KGM, resultWeight.getUOM());
        assertNull(resultWeight.getValue());
    }

    // ========================================
    // Tests for populateHazardousGoodsNetVolume
    // ========================================

    @Test
    void testNetVolume_WithMTQ_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue("25.50");
        volumeType.setUOM("MTQ");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIVolumeType resultVolume = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage()
            .getPackageDetails().getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume();
        assertNotNull(resultVolume);
        assertEquals(VolumeUOMTypeValues.MTQ, resultVolume.getUOM());
        assertEquals(new BigDecimal("25.50"), resultVolume.getValue());
    }

    @Test
    void testNetVolume_WithFTQ_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue("900.25");
        volumeType.setUOM("FTQ");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIVolumeType resultVolume = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage()
            .getPackageDetails().getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume();
        assertNotNull(resultVolume);
        assertEquals(VolumeUOMTypeValues.FTQ, resultVolume.getUOM());
        assertEquals(new BigDecimal("900.25"), resultVolume.getValue());
    }

    @Test
    void testNetVolume_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testNetVolume_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue("25.50");
        volumeType.setUOM(null);
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testNetVolume_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue(null);
        volumeType.setUOM("MTQ");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testNetVolume_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue("25.50");
        volumeType.setUOM("UNKNOWN");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testNetVolume_WithInvalidValue_ShouldNotSetValue() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType volumeType = new MeasurementType();
        volumeType.setValue("INVALID");
        volumeType.setUOM("MTQ");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setNetVolume(volumeType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIVolumeType resultVolume = piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getNetVolume();
        assertNotNull(resultVolume);
        assertEquals(VolumeUOMTypeValues.MTQ, resultVolume.getUOM());
        assertNull(resultVolume.getValue());
    }

    // ========================================
    // Tests for populateHazardousGoodsRadiactivityMeasure
    // ========================================

    @Test
    void testRadioactivityMeasure_WithMegaBecquerels_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType radioactivityType = new MeasurementType();
        radioactivityType.setValue("500.75");
        radioactivityType.setUOM("MegaBecquerels");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(radioactivityType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIRadioactivityType resultRadioactivity = piBCDetailsType.getCargo().getCargoLine().get(0)
            .getOuterPackage().getPackageDetails().getHazardousDetails().get(0)
            .getHazardousGoods().get(0).getRadioactivityMeasure();
        assertNotNull(resultRadioactivity);
        assertEquals(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS, resultRadioactivity.getUOM());
        assertEquals(new BigDecimal("500.75"), resultRadioactivity.getValue());
    }

    @Test
    void testRadioactivityMeasure_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactivityMeasure());
    }

    @Test
    void testRadioactivityMeasure_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType radioactivityType = new MeasurementType();
        radioactivityType.setValue("500.75");
        radioactivityType.setUOM(null);
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(radioactivityType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactivityMeasure());
    }

    @Test
    void testRadioactivityMeasure_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType radioactivityType = new MeasurementType();
        radioactivityType.setValue(null);
        radioactivityType.setUOM("MegaBecquerels");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(radioactivityType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactivityMeasure());
    }

    @Test
    void testRadioactivityMeasure_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType radioactivityType = new MeasurementType();
        radioactivityType.setValue("500.75");
        radioactivityType.setUOM("UNKNOWN");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(radioactivityType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getRadioactivityMeasure());
    }

    @Test
    void testRadioactivityMeasure_WithInvalidValue_ShouldNotSetValue() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType radioactivityType = new MeasurementType();
        radioactivityType.setValue("INVALID");
        radioactivityType.setUOM("MegaBecquerels");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setRadioactivityMeasure(radioactivityType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIRadioactivityType resultRadioactivity = piBCDetailsType.getCargo().getCargoLine().get(0)
            .getOuterPackage().getPackageDetails().getHazardousDetails().get(0)
            .getHazardousGoods().get(0).getRadioactivityMeasure();
        assertNotNull(resultRadioactivity);
        assertEquals(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS, resultRadioactivity.getUOM());
        assertNull(resultRadioactivity.getValue());
    }

    // ========================================
    // Tests for populateHazardousGoodsAcidConcentration
    // ========================================

    @Test
    void testAcidConcentration_WithPercentage_ShouldPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType acidConcentrationType = new MeasurementType();
        acidConcentrationType.setValue("75.50");
        acidConcentrationType.setUOM("PercentageOfAcidvsWater");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(acidConcentrationType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIAcidConcentrationType resultAcidConcentration = piBCDetailsType.getCargo().getCargoLine().get(0)
            .getOuterPackage().getPackageDetails().getHazardousDetails().get(0)
            .getHazardousGoods().get(0).getAcidConcentration();
        assertNotNull(resultAcidConcentration);
        assertEquals(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER, 
            resultAcidConcentration.getUOM());
        assertEquals(new BigDecimal("75.50"), resultAcidConcentration.getValue());
    }

    @Test
    void testAcidConcentration_WithNull_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(null);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAcidConcentration());
    }

    @Test
    void testAcidConcentration_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType acidConcentrationType = new MeasurementType();
        acidConcentrationType.setValue("75.50");
        acidConcentrationType.setUOM(null);
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(acidConcentrationType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAcidConcentration());
    }

    @Test
    void testAcidConcentration_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType acidConcentrationType = new MeasurementType();
        acidConcentrationType.setValue(null);
        acidConcentrationType.setUOM("PercentageOfAcidvsWater");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(acidConcentrationType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAcidConcentration());
    }

    @Test
    void testAcidConcentration_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType acidConcentrationType = new MeasurementType();
        acidConcentrationType.setValue("75.50");
        acidConcentrationType.setUOM("UNKNOWN");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(acidConcentrationType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().get(0).getHazardousGoods().get(0).getAcidConcentration());
    }

    @Test
    void testAcidConcentration_WithInvalidValue_ShouldNotSetValue() {
        CargoType cargoType = createCargoWithHazardousGoods();
        MeasurementType acidConcentrationType = new MeasurementType();
        acidConcentrationType.setValue("INVALID");
        acidConcentrationType.setUOM("PercentageOfAcidvsWater");
        cargoType.getCargoLine().get(0).getOuterPackage().getPackageDetails()
            .getHazardousDetails().getHazardousGoods().get(0).setAcidConcentration(acidConcentrationType);
        
        detailsType.setCargo(cargoType);
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        PIAcidConcentrationType resultAcidConcentration = piBCDetailsType.getCargo().getCargoLine().get(0)
            .getOuterPackage().getPackageDetails().getHazardousDetails().get(0)
            .getHazardousGoods().get(0).getAcidConcentration();
        assertNotNull(resultAcidConcentration);
        assertEquals(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER, resultAcidConcentration.getUOM());
        assertNull(resultAcidConcentration.getValue());
    }

    // Helper method
    private CargoType createCargoWithHazardousGoods() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        return cargoType;
    }
}

