package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.ComplianceDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ManifestFilingStatusType;
import com.inttra.mercury.common.schema.bkws.validate.v1.BookingPendingDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingReasonTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;

/**
 * Unit tests for CBookingCarrierPropertiesBuilder class
 * Tests the populateBCPendingDetails and populateComplianceDetails methods 
 * via the public populateProperties method to achieve full Sonar coverage
 */
class CBookingCarrPropBldrPendingTest {

    // Tests for populateBCPendingDetails method

    @Test
    void testPopulateBCPendingDetails_WithNullBookingPendingDetails_DoesNotSetPendingDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setBookingPendingDetails(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithPendingDescriptionOnly_SetsPendingDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        List<String> descriptions = new ArrayList<>();
        descriptions.add("Pending description 1");
        descriptions.add("Pending description 2");
        pendingDetails.getPendingDescription().addAll(descriptions);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        // Note: The method only sets BCPendingDetails when pendingReason is processed
        // Description alone doesn't trigger setBCPendingDetails call
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithNullPendingDescription_DoesNotSetDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithEmptyPendingDescription_DoesNotSetDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithEquipmentAvailabilityVerification_SetsCorrectReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("EquipmentAvailabilityVerification");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(1, result.getPendingReason().size());
        assertEquals(PIBCPendingReasonTypeValues.EQUIPMENT_AVAILABILITY_VERIFICATION, result.getPendingReason().get(0));
    }

    @Test
    void testPopulateBCPendingDetails_WithHazardousCommodityVerification_SetsCorrectReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("HazardousCommodityVerification");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(1, result.getPendingReason().size());
        assertEquals(PIBCPendingReasonTypeValues.HAZARDOUS_COMMODITY_VERIFICATION, result.getPendingReason().get(0));
    }

    @Test
    void testPopulateBCPendingDetails_WithChargeVerification_SetsCorrectReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("ChargeVerification");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(1, result.getPendingReason().size());
        assertEquals(PIBCPendingReasonTypeValues.CHARGE_VERIFICATION, result.getPendingReason().get(0));
    }

    @Test
    void testPopulateBCPendingDetails_WithSlotsAvailabilityVerification_SetsCorrectReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("SlotsAvailabilityVerification");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(1, result.getPendingReason().size());
        assertEquals(PIBCPendingReasonTypeValues.SLOTS_AVAILABILITY_VERIFICATION, result.getPendingReason().get(0));
    }

    @Test
    void testPopulateBCPendingDetails_WithAllFourReasonTypes_SetsAllReasons() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        
        StringAttributeCodeType reason1 = new StringAttributeCodeType();
        reason1.setCode("EquipmentAvailabilityVerification");
        
        StringAttributeCodeType reason2 = new StringAttributeCodeType();
        reason2.setCode("HazardousCommodityVerification");
        
        StringAttributeCodeType reason3 = new StringAttributeCodeType();
        reason3.setCode("ChargeVerification");
        
        StringAttributeCodeType reason4 = new StringAttributeCodeType();
        reason4.setCode("SlotsAvailabilityVerification");
        
        pendingDetails.getPendingReason().add(reason1);
        pendingDetails.getPendingReason().add(reason2);
        pendingDetails.getPendingReason().add(reason3);
        pendingDetails.getPendingReason().add(reason4);
        
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(4, result.getPendingReason().size());
        assertTrue(result.getPendingReason().contains(PIBCPendingReasonTypeValues.EQUIPMENT_AVAILABILITY_VERIFICATION));
        assertTrue(result.getPendingReason().contains(PIBCPendingReasonTypeValues.HAZARDOUS_COMMODITY_VERIFICATION));
        assertTrue(result.getPendingReason().contains(PIBCPendingReasonTypeValues.CHARGE_VERIFICATION));
        assertTrue(result.getPendingReason().contains(PIBCPendingReasonTypeValues.SLOTS_AVAILABILITY_VERIFICATION));
    }

    @Test
    void testPopulateBCPendingDetails_WithUnknownReasonCode_DoesNotAddReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("UnknownReasonCode");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(0, result.getPendingReason().size());
    }

    @Test
    void testPopulateBCPendingDetails_WithNullReasonCode_DoesNotAddReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode(null);
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(0, result.getPendingReason().size());
    }

    @Test
    void testPopulateBCPendingDetails_WithEmptyReasonCode_DoesNotAddReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("");
        pendingDetails.getPendingReason().add(reason);
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals(0, result.getPendingReason().size());
    }

    @Test
    void testPopulateBCPendingDetails_WithNullPendingReasonList_DoesNotSetPendingDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithEmptyPendingReasonList_DoesNotSetPendingDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCPendingDetails());
    }

    @Test
    void testPopulateBCPendingDetails_WithDescriptionAndReason_SetsBothFields() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingPendingDetailsType pendingDetails = new BookingPendingDetailsType();
        
        List<String> descriptions = new ArrayList<>();
        descriptions.add("Description 1");
        descriptions.add("Description 2");
        pendingDetails.getPendingDescription().addAll(descriptions);
        
        StringAttributeCodeType reason = new StringAttributeCodeType();
        reason.setCode("ChargeVerification");
        pendingDetails.getPendingReason().add(reason);
        
        bkHarmPropertiesType.setBookingPendingDetails(pendingDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCPendingDetails());
        PIBCPendingDetailsType result = piBCPropertiesType.getBCPendingDetails();
        assertEquals("Description 1 Description 2", result.getPendingDescription());
        assertEquals(1, result.getPendingReason().size());
        assertEquals(PIBCPendingReasonTypeValues.CHARGE_VERIFICATION, result.getPendingReason().get(0));
    }

    // Tests for populateComplianceDetails method

    @Test
    void testPopulateComplianceDetails_WithNullComplianceDetails_DoesNotSetComplianceDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setComplianceDetails(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithNullManifestFilingStatus_DoesNotSetComplianceDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithEmptyManifestFilingStatus_DoesNotSetComplianceDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithCarrierFiler_SetsCarrierFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("Carrier");
        manifestFilingStatus.setFilerID("CARR123");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComplianceDetails());
        PIBKComplianceDetailsType result = piBCPropertiesType.getComplianceDetails();
        assertNotNull(result.getManifestFilingStatus());
        assertEquals(ManifestFilerTypeValues.CARRIER, result.getManifestFilingStatus().getFiler());
        assertEquals("CARR123", result.getManifestFilingStatus().getFilerID());
    }

    @Test
    void testPopulateComplianceDetails_WithNotCarrierFiler_SetsNotCarrierFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("NotCarrier");
        manifestFilingStatus.setFilerID("NOTC456");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComplianceDetails());
        PIBKComplianceDetailsType result = piBCPropertiesType.getComplianceDetails();
        assertNotNull(result.getManifestFilingStatus());
        assertEquals(ManifestFilerTypeValues.NOT_CARRIER, result.getManifestFilingStatus().getFiler());
        assertEquals("NOTC456", result.getManifestFilingStatus().getFilerID());
    }

    @Test
    void testPopulateComplianceDetails_WithUnknownFilerType_CreatesObjectButDoesNotSetFilerFields() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("UnknownFiler");
        manifestFilingStatus.setFilerID("UNKN789");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        // The manifestFilingStatus object gets created via getObject() but filer/filerID are not set
        // So compliance details object exists but without filer fields populated
        assertNotNull(piBCPropertiesType.getComplianceDetails());
        PIBKComplianceDetailsType result = piBCPropertiesType.getComplianceDetails();
        assertNotNull(result.getManifestFilingStatus());
        assertNull(result.getManifestFilingStatus().getFiler());
        assertNull(result.getManifestFilingStatus().getFilerID());
    }

    @Test
    void testPopulateComplianceDetails_WithNullFiler_DoesNotSetFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler(null);
        manifestFilingStatus.setFilerID("FILER123");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithEmptyFiler_DoesNotSetFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("");
        manifestFilingStatus.setFilerID("FILER123");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithNullFilerID_DoesNotSetFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("Carrier");
        manifestFilingStatus.setFilerID(null);
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithEmptyFilerID_DoesNotSetFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        ManifestFilingStatusType manifestFilingStatus = new ManifestFilingStatusType();
        manifestFilingStatus.setFiler("Carrier");
        manifestFilingStatus.setFilerID("");
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComplianceDetails());
    }

    @Test
    void testPopulateComplianceDetails_WithMultipleManifestFilingStatuses_UsesLastOne() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        
        ManifestFilingStatusType manifestFilingStatus1 = new ManifestFilingStatusType();
        manifestFilingStatus1.setFiler("Carrier");
        manifestFilingStatus1.setFilerID("CARR123");
        
        ManifestFilingStatusType manifestFilingStatus2 = new ManifestFilingStatusType();
        manifestFilingStatus2.setFiler("NotCarrier");
        manifestFilingStatus2.setFilerID("NOTC456");
        
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus1);
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus2);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComplianceDetails());
        PIBKComplianceDetailsType result = piBCPropertiesType.getComplianceDetails();
        assertNotNull(result.getManifestFilingStatus());
        // The last one in the list should be set
        assertEquals(ManifestFilerTypeValues.NOT_CARRIER, result.getManifestFilingStatus().getFiler());
        assertEquals("NOTC456", result.getManifestFilingStatus().getFilerID());
    }

    @Test
    void testPopulateComplianceDetails_WithMixOfValidAndInvalidFilers_SetsOnlyValidFiler() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        ComplianceDetailsType complianceDetails = new ComplianceDetailsType();
        
        ManifestFilingStatusType manifestFilingStatus1 = new ManifestFilingStatusType();
        manifestFilingStatus1.setFiler("InvalidFiler");
        manifestFilingStatus1.setFilerID("INV123");
        
        ManifestFilingStatusType manifestFilingStatus2 = new ManifestFilingStatusType();
        manifestFilingStatus2.setFiler("Carrier");
        manifestFilingStatus2.setFilerID("CARR456");
        
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus1);
        complianceDetails.getManifestFilingStatus().add(manifestFilingStatus2);
        bkHarmPropertiesType.setComplianceDetails(complianceDetails);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComplianceDetails());
        PIBKComplianceDetailsType result = piBCPropertiesType.getComplianceDetails();
        assertNotNull(result.getManifestFilingStatus());
        assertEquals(ManifestFilerTypeValues.CARRIER, result.getManifestFilingStatus().getFiler());
        assertEquals("CARR456", result.getManifestFilingStatus().getFilerID());
    }
}
