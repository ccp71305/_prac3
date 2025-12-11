package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.InnerPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;

class CBookingCarrierCargoBuilderTest {

    private PIBCDetailsType piBCDetailsType;
    private DetailsType detailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        piBCDetailsType = new PIBCDetailsType();
        detailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
    }

    // Test populateCargo method
    @Test
    void testPopulateCargo_WithNullCargo_ShouldNotPopulate() {
        detailsType.setCargo(null);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateCargo_WithEmptyCargoLine_ShouldNotPopulate() {
        CargoType cargoType = new CargoType();
        cargoType.getCargoLine().clear();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateCargo_WithValidCargoLine_ShouldPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
    }

    // Test getObject method
    @Test
    void testGetObject_WithNullObject_ShouldCreateNew() {
        PIBCPackageDetailsType result = CBookingCarrierCargoBuilder.getObject(PIBCPackageDetailsType.class, null);

        assertNotNull(result);
    }

    @Test
    void testGetObject_WithExistingObject_ShouldReturnSame() {
        PIBCPackageDetailsType existing = new PIBCPackageDetailsType();
        existing.setPackageCount(5);

        PIBCPackageDetailsType result = CBookingCarrierCargoBuilder.getObject(PIBCPackageDetailsType.class, existing);

        assertSame(existing, result);
        assertEquals(5, result.getPackageCount());
    }

    // Test populateCargoInnerPackageDetailsType for PIBCInnerPackageType
    @Test
    void testPopulateCargoInnerPackageDetailsType_WithValidPackageDetails_ShouldPopulate() {
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("5");

        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(5, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testPopulateCargoInnerPackageDetailsType_WithNullPackageDetails_ShouldNotPopulate() {
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();

        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNull(innerPackage.getPackageDetails());
    }

    // Test populateCargoInnerPackageDetailsType for PIBCInnerInnerPackageType
    @Test
    void testPopulateCargoInnerInnerPackageDetailsType_WithValidPackageDetails_ShouldPopulate() {
        PIBCInnerInnerPackageType innerInnerPackage = new PIBCInnerInnerPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("3");

        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerInnerPackage, packageDetails);

        assertNotNull(innerInnerPackage.getPackageDetails());
        assertEquals(3, innerInnerPackage.getPackageDetails().getPackageCount());
    }

    // Test constants
    @Test
    void testHazardousGoodsConstants_ShouldHaveCorrectValues() {
        assertEquals("True", IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE);
        assertEquals("GreatDanger", IBookingFeedConstants.EXPORT_BC_BK_HARM_GREAT_DANGER);
        assertEquals("NotMarinePollutant", IBookingFeedConstants.EXPORT_BC_BK_HARM_NOT_MARINE_POLLUTANT);
        assertEquals("Solid", IBookingFeedConstants.EXPORT_BC_BK_HARM_SOLID);
        assertEquals("CEL", IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_CEL);
        assertEquals("FAH", IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_FAH);
    }

    // Test package count parsing
    @Test
    void testGetCargoPackageCount_WithValidNumber_ShouldParse() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("100");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(100, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testGetCargoPackageCount_WithInvalidNumber_ShouldHandleException() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("invalid");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        // Should not throw exception, should handle gracefully
        assertNull(innerPackage.getPackageDetails());
    }

    // Test package type
    @Test
    void testGetCargoPackageType_WithValidPackageType_ShouldPopulate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        StringAttributeCodeType packageType = new StringAttributeCodeType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");
        packageDetails.getPackageType().add(packageType);

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertNotNull(innerPackage.getPackageDetails().getPackageType());
        assertEquals("CTN", innerPackage.getPackageDetails().getPackageType().getCode());
        assertEquals("Carton", innerPackage.getPackageDetails().getPackageType().getValue());
    }

    @Test
    void testGetCargoPackageType_WithEmptyPackageType_ShouldNotPopulate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageType().clear();
        packageDetails.setPackageCount("1");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertNull(innerPackage.getPackageDetails().getPackageType());
    }

    // Test goods description
    @Test
    void testGetCargoGoodsDescription_WithSingleDescription_ShouldPopulate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsDescription().add("Electronics");
        packageDetails.setPackageCount("1");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals("Electronics", innerPackage.getPackageDetails().getGoodsDescription());
    }

    @Test
    void testGetCargoGoodsDescription_WithMultipleDescriptions_ShouldConcatenate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsDescription().add("Electronics");
        packageDetails.getGoodsDescription().add("Computer");
        packageDetails.getGoodsDescription().add("Parts");
        packageDetails.setPackageCount("1");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertTrue(innerPackage.getPackageDetails().getGoodsDescription().contains("Electronics"));
        assertTrue(innerPackage.getPackageDetails().getGoodsDescription().contains("Computer"));
        assertTrue(innerPackage.getPackageDetails().getGoodsDescription().contains("Parts"));
    }

    // Test hazardous details
    @Test
    void testGetCargoHazardousDetails_WithValidHazardousGoods_ShouldPopulate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        HazardousGoodsType hazardousGoods = new HazardousGoodsType();
        hazardousGoods.setUNDGNumber("1234");
        hazardousGoods.setIMDGVersionNumber("38");
        hazardousDetails.getHazardousGoods().add(hazardousGoods);
        packageDetails.setHazardousDetails(hazardousDetails);
        packageDetails.setPackageCount("1");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertNotNull(innerPackage.getPackageDetails().getHazardousDetails());
        assertFalse(innerPackage.getPackageDetails().getHazardousDetails().isEmpty());
    }

    // Edge case tests
    @Test
    void testGetCargoPackageCount_WithZero_ShouldPopulate() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("0");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(0, innerPackage.getPackageDetails().getPackageCount());
    }


    @Test
    void testGetCargoPackageCount_WithLargeNumber_ShouldParse() {
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("999999");

        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(999999, innerPackage.getPackageDetails().getPackageCount());
    }

    // Tests for populateOuterPackage method (via populateCargo)
    @Test
    void testPopulateOuterPackage_WithNullOuterPackage_ShouldNotPopulateCargoLine() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        cargoLine.setOuterPackage(null);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Cargo line should not be added if outer package is null
        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateOuterPackage_WithNullPackageDetails_ShouldNotPopulateCargoLine() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        outerPackage.setPackageDetails(null);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Cargo line should not be added if package details is null
        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateOuterPackage_WithValidPackageDetails_ShouldPopulate() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("25");
        StringAttributeCodeType packageType = new StringAttributeCodeType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");
        packageDetails.getPackageType().add(packageType);
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().isEmpty());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails());
        assertEquals(25, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getPackageCount());
    }

    @Test
    void testPopulateOuterPackage_WithInnerPackages_ShouldPopulateInnerPackages() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType outerPackageDetails = new PackageDetailsType();
        outerPackageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(outerPackageDetails);
        
        // Add inner package
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPackageDetails = new PackageDetailsType();
        innerPackageDetails.setPackageCount("5");
        innerPackage.setPackageDetails(innerPackageDetails);
        outerPackage.getInnerPackage().add(innerPackage);
        
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().isEmpty());
        assertEquals(5, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getPackageDetails().getPackageCount());
    }

    @Test
    void testPopulateOuterPackage_WithEmptyInnerPackageList_ShouldNotPopulateInnerPackages() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        outerPackage.getInnerPackage().clear();
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertTrue(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().isEmpty());
    }

    @Test
    void testPopulateOuterPackage_WithMultipleInnerPackages_ShouldPopulateAll() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType outerPackageDetails = new PackageDetailsType();
        outerPackageDetails.setPackageCount("20");
        outerPackage.setPackageDetails(outerPackageDetails);
        
        // Add multiple inner packages
        InnerPackageType innerPackage1 = new InnerPackageType();
        PackageDetailsType innerPackageDetails1 = new PackageDetailsType();
        innerPackageDetails1.setPackageCount("5");
        innerPackage1.setPackageDetails(innerPackageDetails1);
        
        InnerPackageType innerPackage2 = new InnerPackageType();
        PackageDetailsType innerPackageDetails2 = new PackageDetailsType();
        innerPackageDetails2.setPackageCount("15");
        innerPackage2.setPackageDetails(innerPackageDetails2);
        
        outerPackage.getInnerPackage().add(innerPackage1);
        outerPackage.getInnerPackage().add(innerPackage2);
        
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().size());
        assertEquals(5, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(0).getPackageDetails().getPackageCount());
        assertEquals(15, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().get(1).getPackageDetails().getPackageCount());
    }

    @Test
    void testPopulateOuterPackage_WithReeferDetails_ShouldPopulateReeferDetails() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);
        
        // Add reefer details to booking VO
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testPopulateOuterPackage_WithNullReeferDetailsMap_ShouldNotPopulateReeferDetails() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);
        
        bookingVO.setReeferDetailsMap(null);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testPopulateOuterPackage_WithReeferDetailsNoMatchingLineNumber_ShouldNotPopulateReeferDetails() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);
        
        // Add reefer details with different line number
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("5.0");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(2, reeferVO); // Line number 2, not 1
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testPopulateOuterPackage_WithNullBookingVO_ShouldNotPopulateReeferDetails() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, null);

        assertNotNull(piBCDetailsType.getCargo());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testPopulateOuterPackage_WithEmptyLineNumber_ShouldNotPopulateCargoLine() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("");
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setPackageCount("10");
        outerPackage.setPackageDetails(packageDetails);
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);

        // Should not add cargo line due to empty line number
        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        // Cargo line should not be added due to empty line number
        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateOuterPackage_WithCompleteData_ShouldPopulateAllFields() {
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType outerPackageDetails = new PackageDetailsType();
        outerPackageDetails.setPackageCount("50");
        outerPackageDetails.getGoodsDescription().add("Electronics");
        StringAttributeCodeType packageType = new StringAttributeCodeType();
        packageType.setCode("PLT");
        packageType.setValue("Pallet");
        outerPackageDetails.getPackageType().add(packageType);
        outerPackage.setPackageDetails(outerPackageDetails);
        
        // Add inner package
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPackageDetails = new PackageDetailsType();
        innerPackageDetails.setPackageCount("25");
        innerPackage.setPackageDetails(innerPackageDetails);
        outerPackage.getInnerPackage().add(innerPackage);
        
        cargoLine.setOuterPackage(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.setCargo(cargoType);
        
        // Add reefer details
        CLineItemReeferVO reeferVO = new CLineItemReeferVO();
        reeferVO.setTemperature("-10.0");
        reeferVO.setTemperatureUOM("CEL");
        HashMap<Integer, CLineItemReeferVO> reeferMap = new HashMap<>();
        reeferMap.put(1, reeferVO);
        bookingVO.setReeferDetailsMap(reeferMap);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().isEmpty());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getLineNumber());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails());
        assertEquals(50, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getPackageCount());
        assertFalse(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getInnerPackage().isEmpty());
        assertNotNull(piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getReeferDetails());
    }

    @Test
    void testPopulateOuterPackage_MultipleCargoLines_ShouldPopulateAllLines() {
        CargoType cargoType = new CargoType();
        
        // First cargo line
        CargoType.CargoLine cargoLine1 = new CargoType.CargoLine();
        cargoLine1.setLineNumber("1");
        OuterPackageType outerPackage1 = new OuterPackageType();
        PackageDetailsType packageDetails1 = new PackageDetailsType();
        packageDetails1.setPackageCount("10");
        outerPackage1.setPackageDetails(packageDetails1);
        cargoLine1.setOuterPackage(outerPackage1);
        
        // Second cargo line
        CargoType.CargoLine cargoLine2 = new CargoType.CargoLine();
        cargoLine2.setLineNumber("2");
        OuterPackageType outerPackage2 = new OuterPackageType();
        PackageDetailsType packageDetails2 = new PackageDetailsType();
        packageDetails2.setPackageCount("20");
        outerPackage2.setPackageDetails(packageDetails2);
        cargoLine2.setOuterPackage(outerPackage2);
        
        cargoType.getCargoLine().add(cargoLine1);
        cargoType.getCargoLine().add(cargoLine2);
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNotNull(piBCDetailsType.getCargo());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().size());
        assertEquals(1, piBCDetailsType.getCargo().getCargoLine().get(0).getLineNumber());
        assertEquals(2, piBCDetailsType.getCargo().getCargoLine().get(1).getLineNumber());
        assertEquals(10, piBCDetailsType.getCargo().getCargoLine().get(0).getOuterPackage().getPackageDetails().getPackageCount());
        assertEquals(20, piBCDetailsType.getCargo().getCargoLine().get(1).getOuterPackage().getPackageDetails().getPackageCount());
    }
}
