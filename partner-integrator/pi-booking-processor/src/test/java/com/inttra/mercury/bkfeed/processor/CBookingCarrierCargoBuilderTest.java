package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.*;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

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
        com.inttra.mercury.common.schema.bkws.core.v1.CargoType cargoType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.CargoType();
        cargoType.getCargoLine().clear();
        detailsType.setCargo(cargoType);

        CBookingCarrierCargoBuilder.populateCargo(piBCDetailsType, detailsType, bookingVO);

        assertNull(piBCDetailsType.getCargo());
    }

    @Test
    void testPopulateCargo_WithValidCargoLine_ShouldPopulate() {
        com.inttra.mercury.common.schema.bkws.core.v1.CargoType cargoType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.CargoType();
        com.inttra.mercury.common.schema.bkws.core.v1.CargoType.CargoLine cargoLine = 
            new com.inttra.mercury.common.schema.bkws.core.v1.CargoType.CargoLine();
        cargoLine.setLineNumber("1");
        com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType outerPackage = 
            new com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("5");

        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(5, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testPopulateCargoInnerPackageDetailsType_WithNullPackageDetails_ShouldNotPopulate() {
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();

        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);

        assertNull(innerPackage.getPackageDetails());
    }

    // Test populateCargoInnerPackageDetailsType for PIBCInnerInnerPackageType
    @Test
    void testPopulateCargoInnerInnerPackageDetailsType_WithValidPackageDetails_ShouldPopulate() {
        PIBCInnerInnerPackageType innerInnerPackage = new PIBCInnerInnerPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("100");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(100, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testGetCargoPackageCount_WithInvalidNumber_ShouldHandleException() {
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("invalid");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        // Should not throw exception, should handle gracefully
        assertNull(innerPackage.getPackageDetails());
    }

    // Test package type
    @Test
    void testGetCargoPackageType_WithValidPackageType_ShouldPopulate() {
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.getGoodsDescription().add("Electronics");
        packageDetails.setPackageCount("1");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        assertNotNull(innerPackage.getPackageDetails());
        assertEquals("Electronics", innerPackage.getPackageDetails().getGoodsDescription());
    }

    @Test
    void testGetCargoGoodsDescription_WithMultipleDescriptions_ShouldConcatenate() {
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType hazardousDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType();
        com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType hazardousGoods = 
            new com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType();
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
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("0");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(0, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testGetCargoPackageCount_WithNegativeNumber_ShouldParse() {
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("-5");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(-5, innerPackage.getPackageDetails().getPackageCount());
    }

    @Test
    void testGetCargoPackageCount_WithLargeNumber_ShouldParse() {
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType packageDetails = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        packageDetails.setPackageCount("999999");
        
        PIBCInnerPackageType innerPackage = new PIBCInnerPackageType();
        CBookingCarrierCargoBuilder.populateCargoInnerPackageDetailsType(innerPackage, packageDetails);
        
        assertNotNull(innerPackage.getPackageDetails());
        assertEquals(999999, innerPackage.getPackageDetails().getPackageCount());
    }
}
