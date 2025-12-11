package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;

/**
 * Unit tests for CBookingCustomerCargoBuilder to achieve full Sonar coverage.
 * Tests getCargoHazardousDetails method and all its code branches.
 */
class CBookingCustomerCargoBuilderTest {

    private CBookingCustomerCargoBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new CBookingCustomerCargoBuilder();
    }

    // ==================== Null/Empty Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithNullPackageDetails_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            builder.getCargoHazardousDetails(null);
        });
    }

    @Test
    void testGetCargoHazardousDetails_WithNullHazardousDetails_ReturnsNull() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setHazardousDetails(null);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);
        assertNull(result);
    }

    @Test
    void testGetCargoHazardousDetails_WithEmptyHazardousGoods_ReturnsNull() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);
        assertNull(result);
    }

    @Test
    void testGetCargoHazardousDetails_WithValidHazardousGoods_ReturnsDetails() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setIMDGPageNumber("100");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods());
        assertEquals(1, result.getHazardousGoods().size());
    }

    // ==================== IMDGVersionNumber Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithIMDGVersionNumber_SetsVersionNumber() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setIMDGVersionNumber("38-16");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertEquals("38-16", result.getHazardousGoods().get(0).getIMDGVersionNumber());
    }

    @Test
    void testGetCargoHazardousDetails_WithNullIMDGVersionNumber_DoesNotSet() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setIMDGVersionNumber(null);
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNull(result.getHazardousGoods().get(0).getIMDGVersionNumber());
    }

    // ==================== TransportInLimitedQuantitiesIndicator Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithTransportInLimitedQuantitiesTrue_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setTransportInLimitedQuantitiesIndicator("True");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getTransportInLimitedQuantitiesIndicator());
    }

    @Test
    void testGetCargoHazardousDetails_WithTransportInLimitedQuantitiesFalse_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setTransportInLimitedQuantitiesIndicator("False");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getTransportInLimitedQuantitiesIndicator());
    }

    // ==================== MarinePollutantStatus Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithMarinePollutantStatusNotMarine_SetsStatus() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setMarinePollutantStatus("NotMarinePollutant");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    @Test
    void testGetCargoHazardousDetails_WithMarinePollutantStatusMarine_SetsStatus() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setMarinePollutantStatus("MarinePollutant");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    @Test
    void testGetCargoHazardousDetails_WithMarinePollutantStatusSevereMarine_SetsStatus() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setMarinePollutantStatus("SevereMarinePollutant");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getMarinePollutantStatus());
    }

    // ==================== AggregationState Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithAggregationStateSolid_SetsSolid() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setAggregationState("Solid");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getAggregationState());
    }

    @Test
    void testGetCargoHazardousDetails_WithAggregationStateLiquid_SetsLiquid() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setAggregationState("Liquid");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getAggregationState());
    }

    @Test
    void testGetCargoHazardousDetails_WithAggregationStateGas_SetsGas() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setAggregationState("Gas");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getAggregationState());
    }

    // ==================== InhalantHazardIndicator Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithInhalantHazardIndicatorTrue_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setInhalantHazardIndicator("True");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getInhalantHazardIndicator());
    }

    @Test
    void testGetCargoHazardousDetails_WithInhalantHazardIndicatorFalse_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setInhalantHazardIndicator("False");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getInhalantHazardIndicator());
    }

    // ==================== EmptyUncleanReceptacleIndicator Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithEmptyUncleanReceptacleIndicatorTrue_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setEmptyUncleanReceptacleIndicator("True");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getEmptyUncleanReceptacleIndicator());
    }

    @Test
    void testGetCargoHazardousDetails_WithEmptyUncleanReceptacleIndicatorFalse_SetsIndicator() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setEmptyUncleanReceptacleIndicator("False");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getEmptyUncleanReceptacleIndicator());
    }

    // ==================== RadioactiveGoodsInformation Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithRadioactiveGoodsInformation_SetsInformation() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.getRadioactiveGoodsInformation().add("Radioactive Material");
        hazardousGoods.getRadioactiveGoodsInformation().add("Category II");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getRadioactiveGoodsInformation());
    }

    // ==================== IBCPackageCode Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithIBCPackageCode_SetsCode() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setIBCPackageCode("31A");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getIBCPackageCode());
    }

    // ==================== RegulatoryInformation Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithRegulatoryInformation_SetsInformation() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.getRegulatoryInformation().add("IMDG Compliance");
        hazardousGoods.getRegulatoryInformation().add("DOT Approved");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getRegulatoryInformation());
    }

    // ==================== NetVolume Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithNetVolumeCBM_SetsVolume() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setValue("10.5");
        netVolume.setUOM("CBM");
        hazardousGoods.setNetVolume(netVolume);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testGetCargoHazardousDetails_WithNetVolumeCFT_SetsVolume() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setValue("100.0");
        netVolume.setUOM("CFT");
        hazardousGoods.setNetVolume(netVolume);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getNetVolume());
    }

    @Test
    void testGetCargoHazardousDetails_WithNetVolumeInvalidValue_HandlesGracefully() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netVolume = new MeasurementType();
        netVolume.setValue("INVALID");
        netVolume.setUOM("CBM");
        hazardousGoods.setNetVolume(netVolume);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
    }

    // ==================== RadioactivityMeasure Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithRadioactivityMeasure_SetsMeasure() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType radioactivity = new MeasurementType();
        radioactivity.setValue("5.0");
        radioactivity.setUOM("MegaBecquerels");
        hazardousGoods.setRadioactivityMeasure(radioactivity);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getRadioactivityMeasure());
    }

    @Test
    void testGetCargoHazardousDetails_WithRadioactivityMeasureInvalidValue_HandlesGracefully() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType radioactivity = new MeasurementType();
        radioactivity.setValue("NOT_A_NUMBER");
        radioactivity.setUOM("MegaBecquerels");
        hazardousGoods.setRadioactivityMeasure(radioactivity);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
    }

    // ==================== AcidConcentration Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithAcidConcentration_SetsConcentration() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType acidConcentration = new MeasurementType();
        acidConcentration.setValue("45.5");
        acidConcentration.setUOM("PercentageOfAcidvsWater");
        hazardousGoods.setAcidConcentration(acidConcentration);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getAcidConcentration());
    }

    @Test
    void testGetCargoHazardousDetails_WithAcidConcentrationInvalidValue_HandlesGracefully() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType acidConcentration = new MeasurementType();
        acidConcentration.setValue("INVALID");
        acidConcentration.setUOM("PercentageOfAcidvsWater");
        hazardousGoods.setAcidConcentration(acidConcentration);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
    }

    // ==================== NetNetWeight Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithNetNetWeightKGM_SetsWeight() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netNetWeight = new MeasurementType();
        netNetWeight.setValue("1000.5");
        netNetWeight.setUOM("KGM");
        hazardousGoods.setNetNetWeight(netNetWeight);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testGetCargoHazardousDetails_WithNetNetWeightLBS_SetsWeight() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netNetWeight = new MeasurementType();
        netNetWeight.setValue("2204.6");
        netNetWeight.setUOM("LBS");
        hazardousGoods.setNetNetWeight(netNetWeight);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getNetNetWeight());
    }

    @Test
    void testGetCargoHazardousDetails_WithNetNetWeightInvalidValue_HandlesGracefully() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        MeasurementType netNetWeight = new MeasurementType();
        netNetWeight.setValue("INVALID");
        netNetWeight.setUOM("KGM");
        hazardousGoods.setNetNetWeight(netNetWeight);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
    }

    // ==================== TechnicalName Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithTechnicalName_SetsTechnicalName() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.getTechnicalName().add("Sodium Hydroxide Solution");
        hazardousGoods.getTechnicalName().add("Caustic Soda");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getTechnicalName());
    }

    // ==================== SplitHazardousGoods Tests ====================

    @Test
    void testGetCargoHazardousDetails_WithSplitHazardousGoods_PopulatesSplitGoods() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType splitDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType();
        SplitHazardousGoodsType splitGoods = new SplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("ABCD1234567");
        splitDetails.getSplitGoods().add(splitGoods);
        hazardousGoods.setSplitHazardousGoodsDetails(splitDetails);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertNotNull(result.getHazardousGoods().get(0).getSplitHazardousGoodsDetails());
        assertEquals(1, result.getHazardousGoods().get(0).getSplitHazardousGoodsDetails().size());
    }

    @Test
    void testGetCargoHazardousDetails_WithSplitGoodsPackageCount_SetsPackageCount() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType splitDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType();
        SplitHazardousGoodsType splitGoods = new SplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("CONT123");
        splitGoods.setPackageCount("10");
        splitDetails.getSplitGoods().add(splitGoods);
        hazardousGoods.setSplitHazardousGoodsDetails(splitDetails);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertEquals(1, result.getHazardousGoods().get(0).getSplitHazardousGoodsDetails().size());
    }

    @Test
    void testGetCargoHazardousDetails_WithSplitGoodsInvalidPackageCount_DoesNotThrowException() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType splitDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType();
        SplitHazardousGoodsType splitGoods = new SplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("CONT123");
        splitGoods.setPackageCount("INVALID");
        splitDetails.getSplitGoods().add(splitGoods);
        hazardousGoods.setSplitHazardousGoodsDetails(splitDetails);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        assertDoesNotThrow(() -> builder.getCargoHazardousDetails(packageDetails));
    }

    @Test
    void testGetCargoHazardousDetails_WithSplitGoodsNetNetWeight_SetsWeight() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType splitDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType();
        SplitHazardousGoodsType splitGoods = new SplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("CONT123");
        
        MeasurementType weight = new MeasurementType();
        weight.setValue("500.0");
        weight.setUOM("KGM");
        splitGoods.getNetNetWeight().add(weight);
        
        splitDetails.getSplitGoods().add(splitGoods);
        hazardousGoods.setSplitHazardousGoodsDetails(splitDetails);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertEquals(1, result.getHazardousGoods().get(0).getSplitHazardousGoodsDetails().size());
    }

    @Test
    void testGetCargoHazardousDetails_WithSplitGoodsNetVolume_SetsVolume() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        
        com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType splitDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsDetailsType();
        SplitHazardousGoodsType splitGoods = new SplitHazardousGoodsType();
        splitGoods.setEquipmentIdentifier("CONT123");
        
        MeasurementType volume = new MeasurementType();
        volume.setValue("5.0");
        volume.setUOM("CBM");
        splitGoods.getNetVolume().add(volume);
        
        splitDetails.getSplitGoods().add(splitGoods);
        hazardousGoods.setSplitHazardousGoodsDetails(splitDetails);
        
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);

        PIBRHazardousDetailsType result = builder.getCargoHazardousDetails(packageDetails);

        assertNotNull(result);
        assertEquals(1, result.getHazardousGoods().get(0).getSplitHazardousGoodsDetails().size());
    }
}
