package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.GoodsClassificationType;
import com.inttra.mercury.common.schema.bkws.core.v1.InnerPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;

import java.math.BigDecimal;

/**
 * Test class for CBookingCarrierCargoBuilder inner package and classification methods.
 * Tests populateCargoInnerPackage, getCargoGoodsClassification, and getClassification methods.
 */
class CBookingCarrCargoBldrAddnlTest {

    private PIBCDetailsType piBCDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        piBCDetailsType = new PIBCDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
    }

    // Tests for populateCargoInnerPackage
    @Test
    void testInnerPackage_WithValidPackageDetails_ShouldPopulate() {
        CargoType cargoType = createCargoWithInnerPackage();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().size());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().size());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getPackageDetails());
        assertEquals(5, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getPackageDetails().getPackageCount());
    }

    @Test
    void testInnerPackage_WithNullPackageDetails_ShouldNotPopulateInnerPackage() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        InnerPackageType innerPackage = new InnerPackageType();
        innerPackage.setPackageDetails(null);
        cargoLine.getOuterPackage().getInnerPackage().add(innerPackage);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        // Inner package is added to list but with null package details since source was null
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().size());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getPackageDetails());
    }

    @Test
    void testInnerPackage_WithEmptyInnerPackageList_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        cargoLine.getOuterPackage().getInnerPackage().clear(); // Empty list
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().isEmpty());
    }

    @Test
    void testInnerPackage_WithInnerInnerPackage_ShouldPopulate() {
        CargoType cargoType = createCargoWithInnerInnerPackage();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().size());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getInnerInnerPackage());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getInnerInnerPackage().size());
        assertEquals(3, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getInnerInnerPackage().get(0).getPackageDetails().getPackageCount());
    }

    @Test
    void testInnerPackage_WithMultipleInnerInnerPackages_ShouldPopulateAll() {
        CargoType cargoType = createCargoWithMultipleInnerInnerPackages();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getInnerInnerPackage().size());
    }

    @Test
    void testInnerPackage_WithNullInnerInnerPackageDetails_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPkgDetails = new PackageDetailsType();
        innerPkgDetails.setPackageCount("5");
        innerPackage.setPackageDetails(innerPkgDetails);
        
        // Add inner-inner package with null package details
        com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackage = 
            new com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType();
        innerInnerPackage.setPackageDetails(null);
        innerPackage.getInnerInnerPackage().add(innerInnerPackage);
        
        cargoLine.getOuterPackage().getInnerPackage().add(innerPackage);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        // Inner package should be populated but inner-inner should be empty since package details is null
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().size());
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getInnerInnerPackage().isEmpty());
    }

    // Tests for getCargoGoodsClassification and getClassification
    @Test
    void testGoodsClassification_WithSchedBClassification_ShouldPopulateCorrectly() {
        CargoType cargoType = createCargoWithClassification("SchedB", "1234567890");
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().size());
        assertEquals(PIBKClassificationTypeValues.SCHED_B, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().get(0).getType());
        assertEquals("1234567890", 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().get(0).getValue());
    }

    @Test
    void testGoodsClassification_WithWCOClassification_ShouldPopulateCorrectly() {
        CargoType cargoType = createCargoWithClassification("WCO", "9876543210");
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
        assertEquals(PIBKClassificationTypeValues.WCO, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().get(0).getType());
        assertEquals("9876543210", 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().get(0).getValue());
    }

    @Test
    void testGoodsClassification_WithMultipleClassifications_ShouldPopulateAll() {
        CargoType cargoType = createCargoWithMultipleClassifications();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().size());
    }

    @Test
    void testGoodsClassification_WithNullGoodsClassification_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(null);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
    }

    @Test
    void testGoodsClassification_WithEmptyClassificationList_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        goodsClassification.getClassification().clear(); // Empty list
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
    }

    @Test
    void testClassification_WithNullType_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        StringAttributeTypeType classification = new StringAttributeTypeType();
        classification.setType(null);
        classification.setValue("1234567890");
        goodsClassification.getClassification().add(classification);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
    }

    @Test
    void testClassification_WithNullValue_ShouldSkip() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        StringAttributeTypeType classification = new StringAttributeTypeType();
        classification.setType("SchedB");
        classification.setValue(null);
        goodsClassification.getClassification().add(classification);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
    }

    @Test
    void testClassification_WithUnknownType_ShouldSkipThatClassification() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        
        // Add unknown type - should be skipped
        StringAttributeTypeType unknownClassification = new StringAttributeTypeType();
        unknownClassification.setType("UnknownType");
        unknownClassification.setValue("1111111111");
        goodsClassification.getClassification().add(unknownClassification);
        
        // Add valid type - should be added
        StringAttributeTypeType validClassification = new StringAttributeTypeType();
        validClassification.setType("SchedB");
        validClassification.setValue("2222222222");
        goodsClassification.getClassification().add(validClassification);
        
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification());
        // Should only have 1 classification (the valid one)
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().size());
        assertEquals(PIBKClassificationTypeValues.SCHED_B, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsClassification().getClassification().get(0).getType());
    }

    // Helper methods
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

    private CargoType createCargoWithInnerPackage() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPkgDetails = new PackageDetailsType();
        innerPkgDetails.setPackageCount("5");
        innerPackage.setPackageDetails(innerPkgDetails);
        
        cargoLine.getOuterPackage().getInnerPackage().add(innerPackage);
        return cargoType;
    }

    private CargoType createCargoWithInnerInnerPackage() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPkgDetails = new PackageDetailsType();
        innerPkgDetails.setPackageCount("5");
        innerPackage.setPackageDetails(innerPkgDetails);
        
        com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackage = 
            new com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType();
        PackageDetailsType innerInnerPkgDetails = new PackageDetailsType();
        innerInnerPkgDetails.setPackageCount("3");
        innerInnerPackage.setPackageDetails(innerInnerPkgDetails);
        
        innerPackage.getInnerInnerPackage().add(innerInnerPackage);
        cargoLine.getOuterPackage().getInnerPackage().add(innerPackage);
        return cargoType;
    }

    private CargoType createCargoWithMultipleInnerInnerPackages() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPkgDetails = new PackageDetailsType();
        innerPkgDetails.setPackageCount("5");
        innerPackage.setPackageDetails(innerPkgDetails);
        
        // First inner-inner package
        com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackage1 = 
            new com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType();
        PackageDetailsType innerInnerPkgDetails1 = new PackageDetailsType();
        innerInnerPkgDetails1.setPackageCount("3");
        innerInnerPackage1.setPackageDetails(innerInnerPkgDetails1);
        
        // Second inner-inner package
        com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackage2 = 
            new com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType();
        PackageDetailsType innerInnerPkgDetails2 = new PackageDetailsType();
        innerInnerPkgDetails2.setPackageCount("2");
        innerInnerPackage2.setPackageDetails(innerInnerPkgDetails2);
        
        innerPackage.getInnerInnerPackage().add(innerInnerPackage1);
        innerPackage.getInnerInnerPackage().add(innerInnerPackage2);
        cargoLine.getOuterPackage().getInnerPackage().add(innerPackage);
        return cargoType;
    }

    private CargoType createCargoWithClassification(String type, String value) {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        StringAttributeTypeType classification = new StringAttributeTypeType();
        classification.setType(type);
        classification.setValue(value);
        goodsClassification.getClassification().add(classification);
        
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        return cargoType;
    }

    private CargoType createCargoWithMultipleClassifications() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        
        StringAttributeTypeType classification1 = new StringAttributeTypeType();
        classification1.setType("SchedB");
        classification1.setValue("1234567890");
        goodsClassification.getClassification().add(classification1);
        
        StringAttributeTypeType classification2 = new StringAttributeTypeType();
        classification2.setType("WCO");
        classification2.setValue("9876543210");
        goodsClassification.getClassification().add(classification2);
        
        cargoLine.getOuterPackage().getPackageDetails().setGoodsClassification(goodsClassification);
        return cargoType;
    }

    // ========================================
    // Tests for getCargoGoodsGrossWeight method (via public API)
    // ========================================

    @Test
    void testGetCargoGoodsGrossWeight_WithKGM_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM("KGM");
        weight.setValue("150.75");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
        assertEquals(WeightUOMTypeValues.KGM, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getUOM());
        assertEquals(new BigDecimal("150.75"), 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getValue());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithLBR_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM("LBR");
        weight.setValue("250.50");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
        assertEquals(WeightUOMTypeValues.LBR, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getUOM());
        assertEquals(new BigDecimal("250.50"), 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getValue());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithNullGoodsGrossWeight_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(null);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM(null);
        weight.setValue("100.0");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM("KGM");
        weight.setValue(null);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM("UNKNOWN");
        weight.setValue("100.0");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
    }

    @Test
    void testGetCargoGoodsGrossWeight_WithInvalidNumericValue_ShouldNotSetValue() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType weight = new MeasurementType();
        weight.setUOM("KGM");
        weight.setValue("INVALID_NUMBER");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossWeight(weight);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight());
        assertEquals(WeightUOMTypeValues.KGM, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getUOM());
        // Value should not be set due to exception
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossWeight().getValue());
    }

    // ========================================
    // Tests for getCargoGoodsGrossVolume method (via public API)
    // ========================================

    @Test
    void testGetCargoGoodsGrossVolume_WithMTQ_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM("MTQ");
        volume.setValue("25.75");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
        assertEquals(VolumeUOMTypeValues.MTQ, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getUOM());
        assertEquals(new BigDecimal("25.75"), 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getValue());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithFTQ_ShouldPopulateCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM("FTQ");
        volume.setValue("100.25");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
        assertEquals(VolumeUOMTypeValues.FTQ, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getUOM());
        assertEquals(new BigDecimal("100.25"), 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getValue());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithNullGoodsGrossVolume_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(null);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithNullUOM_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM(null);
        volume.setValue("50.0");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithNullValue_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM("MTQ");
        volume.setValue(null);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithUnknownUOM_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM("UNKNOWN");
        volume.setValue("50.0");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
    }

    @Test
    void testGetCargoGoodsGrossVolume_WithInvalidNumericValue_ShouldNotSetValue() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        MeasurementType volume = new MeasurementType();
        volume.setUOM("MTQ");
        volume.setValue("INVALID_NUMBER");
        cargoLine.getOuterPackage().getPackageDetails().setGoodsGrossVolume(volume);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume());
        assertEquals(VolumeUOMTypeValues.MTQ, 
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getUOM());
        // Value should not be set due to exception
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsGrossVolume().getValue());
    }

    // ========================================
    // Tests for getCargoReference method (via public API)
    // ========================================

    @Test
    void testGetCargoReference_WithNullGoodsReferences_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(null);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
    }

    @Test
    void testGetCargoReference_WithNullReferenceList_ShouldNotPopulate() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        // Don't add any references, list will be empty by default
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
    }

    @Test
    void testGetCargoReference_WithNullType_ShouldSkipReference() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(null);
        reference.setValue("TestValue");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
    }

    @Test
    void testGetCargoReference_WithNullValue_ShouldSkipReference() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue(null);
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
    }

    @Test
    void testGetCargoReference_WithExportLicenseNumberWithExpiryDate_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("LICENSE123");
        reference.setExpiryDate("20251231");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().size());
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
        assertEquals("LICENSE123",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getValue());
        assertEquals("20251231",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getExpiryDate());
        assertEquals(PIDateFormatValues.CCYYMMDD,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getDateFormat());
    }

    @Test
    void testGetCargoReference_WithExportLicenseNumberWithIssueDate_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("LICENSE456");
        reference.setIssueDate("20250101");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
        assertEquals("20250101",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getIssueDate());
        assertEquals(PIDateFormatValues.CCYYMMDD,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getDateFormat());
    }

    @Test
    void testGetCargoReference_WithExportLicenseNumberNoDates_ShouldNotSetType() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("LICENSE789");
        // No dates set
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().size());
        assertEquals("LICENSE789",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getValue());
        // Type should not be set when no dates provided
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }

    @Test
    void testGetCargoReference_WithPurchaseOrderNumber_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("PurchaseOrderNumber");
        reference.setValue("PO123456");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
        assertEquals("PO123456",
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getValue());
    }

    @Test
    void testGetCargoReference_WithStockKeepingUnit_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("StockKeepingUnit");
        reference.setValue("SKU789");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }

    @Test
    void testGetCargoReference_WithUniqueConsignmentNumber_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UniqueConsignmentNumber");
        reference.setValue("UCN123");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }

    @Test
    void testGetCargoReference_WithVehicleIdentificationNumber_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("VehicleIdentificationNumber");
        reference.setValue("VIN456");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }

    @Test
    void testGetCargoReference_WithCanadianCargoControlNumber_ShouldSetCorrectly() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("CanadianCargoControlNumber");
        reference.setValue("CCCN789");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }

    @Test
    void testGetCargoReference_WithUnknownType_ShouldSkipReference() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UnknownReferenceType");
        reference.setValue("VALUE123");
        references.getReference().add(reference);
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        // Should not populate references since unknown type is skipped with continue
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
    }

    @Test
    void testGetCargoReference_WithMultipleValidReferences_ShouldPopulateAll() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("PurchaseOrderNumber");
        ref1.setValue("PO123");
        references.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("StockKeepingUnit");
        ref2.setValue("SKU456");
        references.getReference().add(ref2);
        
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().size());
    }

    @Test
    void testGetCargoReference_WithMixedValidAndInvalidReferences_ShouldPopulateOnlyValid() {
        CargoType cargoType = createBasicCargoType();
        CargoType.CargoLine cargoLine = cargoType.getCargoLine().get(0);
        
        ReferencesType references = new ReferencesType();
        
        // Unknown type - should be skipped
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("UnknownType");
        ref1.setValue("VAL1");
        references.getReference().add(ref1);
        
        // Valid type
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("PurchaseOrderNumber");
        ref2.setValue("PO789");
        references.getReference().add(ref2);
        
        // Null value - should be skipped
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("StockKeepingUnit");
        ref3.setValue(null);
        references.getReference().add(ref3);
        
        cargoLine.getOuterPackage().getPackageDetails().setGoodsReferences(references);
        
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences());
        // Only 1 valid reference should be added
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().size());
        assertEquals(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER,
            piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getGoodsReferences().getReference().get(0).getType());
    }
}
