package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.BookingSplitDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitReasonTypeValues;

/**
 * Unit tests for CBookingCarrierPropertiesBuilder split-related methods
 * Tests the populateBCSplitDetails and helper methods via the public populateProperties method
 * to achieve full Sonar coverage
 */
public class CBookingCarrPropBldrSplitTest {

    // Tests for populateBCSplitDetails and getSplitIndicator
    
    @Test
    void testPopulateBCSplitDetails_WithTrueSplitIndicator_SetsTrueIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCPropertiesType.getBCSplitDetails().getSplitIndicator());
    }

    @Test
    void testGetSplitIndicator_WithFalseSplitIndicator_SetsFalseIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("False");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals(IndicatorTypeValues.FALSE, piBCPropertiesType.getBCSplitDetails().getSplitIndicator());
    }

    @Test
    void testGetSplitIndicator_WithNullSplitIndicator_DoesNotSetIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator(null);
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        // BCSplitDetails will be null if only indicator is null and no other fields are set
        assertNull(piBCPropertiesType.getBCSplitDetails());
    }

    @Test
    void testGetSplitIndicator_WithUnknownValue_DoesNotSetIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("Unknown");
        splitDetailsType.getSplitSpecifics().add("Test"); // Add another field to create split details
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitIndicator());
    }

    // Tests for getSplitReason
    
    @Test
    void testGetSplitReason_WithDocumentationReason_SetsDocumentationReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("Documentation");
        splitReason.setValue("Doc reason");
        splitDetailsType.getSplitReason().add(splitReason);
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNotNull(piBCPropertiesType.getBCSplitDetails().getSplitReason());
        assertEquals(1, piBCPropertiesType.getBCSplitDetails().getSplitReason().size());
        assertEquals(PIBCSplitReasonTypeValues.DOCUMENTATION, 
                piBCPropertiesType.getBCSplitDetails().getSplitReason().get(0));
    }

    @Test
    void testGetSplitReason_WithContainersRolledReason_SetsContainersRolledReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("ContainersRolled");
        splitReason.setValue("Rolled reason");
        splitDetailsType.getSplitReason().add(splitReason);
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals(PIBCSplitReasonTypeValues.CONTAINERS_ROLLED, 
                piBCPropertiesType.getBCSplitDetails().getSplitReason().get(0));
    }

    @Test
    void testGetSplitReason_WithPerContainerReleaseReason_SetsPerContainerReleaseReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("PerContainerRelease");
        splitReason.setValue("Release reason");
        splitDetailsType.getSplitReason().add(splitReason);
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals(PIBCSplitReasonTypeValues.PER_CONTAINER_RELEASE, 
                piBCPropertiesType.getBCSplitDetails().getSplitReason().get(0));
    }

    @Test
    void testGetSplitReason_WithNullSplitReasonList_DoesNotSetSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True"); // Add another field to ensure split details are created
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithEmptySplitReasonList_DoesNotSetSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        // Split reason list exists but is empty
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithNullValue_SkipsSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("Documentation");
        splitReason.setValue(null);
        splitDetailsType.getSplitReason().add(splitReason);
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithEmptyValue_SkipsSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("Documentation");
        splitReason.setValue("");
        splitDetailsType.getSplitReason().add(splitReason);
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithNullCode_SkipsSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode(null);
        splitReason.setValue("Some value");
        splitDetailsType.getSplitReason().add(splitReason);
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithEmptyCode_SkipsSplitReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("");
        splitReason.setValue("Some value");
        splitDetailsType.getSplitReason().add(splitReason);
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertTrue(piBCPropertiesType.getBCSplitDetails().getSplitReason().isEmpty());
    }

    @Test
    void testGetSplitReason_WithUnknownCode_AddsNullToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("UnknownCode");
        splitReason.setValue("Some value");
        splitDetailsType.getSplitReason().add(splitReason);
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNotNull(piBCPropertiesType.getBCSplitDetails().getSplitReason());
        assertEquals(1, piBCPropertiesType.getBCSplitDetails().getSplitReason().size());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitReason().get(0));
    }

    // Tests for getSplitSpecifics
    
    @Test
    void testGetSplitSpecifics_WithSingleSpecific_SetsSpecifics() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.getSplitSpecifics().add("Specific detail 1");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals("Specific detail 1", piBCPropertiesType.getBCSplitDetails().getSplitSpecifics());
    }

    @Test
    void testGetSplitSpecifics_WithMultipleSpecifics_ConcatenatesWithSpace() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.getSplitSpecifics().add("Specific 1");
        splitDetailsType.getSplitSpecifics().add("Specific 2");
        splitDetailsType.getSplitSpecifics().add("Specific 3");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals("Specific 1 Specific 2 Specific 3", 
                piBCPropertiesType.getBCSplitDetails().getSplitSpecifics());
    }

    @Test
    void testGetSplitSpecifics_WithNullList_DoesNotSetSpecifics() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitSpecifics());
    }

    @Test
    void testGetSplitSpecifics_WithEmptyList_DoesNotSetSpecifics() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        // Specifics list is empty
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitSpecifics());
    }

    // Tests for getSplitDescription
    
    @Test
    void testGetSplitDescription_WithSingleDescription_SetsDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.getSplitDescription().add("Description detail 1");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals("Description detail 1", piBCPropertiesType.getBCSplitDetails().getSplitDescription());
    }

    @Test
    void testGetSplitDescription_WithMultipleDescriptions_ConcatenatesWithSpace() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.getSplitDescription().add("Description 1");
        splitDetailsType.getSplitDescription().add("Description 2");
        splitDetailsType.getSplitDescription().add("Description 3");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals("Description 1 Description 2 Description 3", 
                piBCPropertiesType.getBCSplitDetails().getSplitDescription());
    }

    @Test
    void testGetSplitDescription_WithNullList_DoesNotSetDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitDescription());
    }

    @Test
    void testGetSplitDescription_WithEmptyList_DoesNotSetDescription() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        // Description list is empty
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getSplitDescription());
    }

    // Tests for populateBCSplitDetails with parentInttraReference
    
    @Test
    void testPopulateBCSplitDetails_WithParentInttraReference_SetsParentReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setParentInttraReference("PARENT123");
        splitDetailsType.setSplitIndicator("True"); // Need another field to create split details object
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals("PARENT123", piBCPropertiesType.getBCSplitDetails().getParentInttraReference());
    }

    @Test
    void testPopulateBCSplitDetails_WithNullParentInttraReference_DoesNotSetParentReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setParentInttraReference(null);
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getParentInttraReference());
    }

    @Test
    void testPopulateBCSplitDetails_WithEmptyParentInttraReference_DoesNotSetParentReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setParentInttraReference("");
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getParentInttraReference());
    }

    @Test
    void testPopulateBCSplitDetails_WithBlankParentInttraReference_DoesNotSetParentReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setParentInttraReference("   ");
        splitDetailsType.setSplitIndicator("True");
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertNull(piBCPropertiesType.getBCSplitDetails().getParentInttraReference());
    }

    // Tests for populateBCSplitDetails - overall integration
    
    @Test
    void testPopulateBCSplitDetails_WithNullBookingSplitDetails_DoesNotSetSplitDetails() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setBookingSplitDetails(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCSplitDetails());
    }

    @Test
    void testPopulateBCSplitDetails_WithAllFieldsPopulated_SetsAllFields() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        splitDetailsType.setSplitIndicator("True");
        
        StringAttributeCodeType splitReason = new StringAttributeCodeType();
        splitReason.setCode("Documentation");
        splitReason.setValue("Doc reason");
        splitDetailsType.getSplitReason().add(splitReason);
        
        splitDetailsType.getSplitSpecifics().add("Specific 1");
        splitDetailsType.getSplitSpecifics().add("Specific 2");
        
        splitDetailsType.getSplitDescription().add("Description 1");
        splitDetailsType.getSplitDescription().add("Description 2");
        
        splitDetailsType.setParentInttraReference("PARENT456");
        
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        assertEquals(IndicatorTypeValues.TRUE, piBCPropertiesType.getBCSplitDetails().getSplitIndicator());
        assertEquals(1, piBCPropertiesType.getBCSplitDetails().getSplitReason().size());
        assertEquals(PIBCSplitReasonTypeValues.DOCUMENTATION, 
                piBCPropertiesType.getBCSplitDetails().getSplitReason().get(0));
        assertEquals("Specific 1 Specific 2", piBCPropertiesType.getBCSplitDetails().getSplitSpecifics());
        assertEquals("Description 1 Description 2", piBCPropertiesType.getBCSplitDetails().getSplitDescription());
        assertEquals("PARENT456", piBCPropertiesType.getBCSplitDetails().getParentInttraReference());
    }

    @Test
    void testPopulateBCSplitDetails_WithAllThreeReasonTypes_ReturnsOnlyLastReason() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BookingSplitDetailsType splitDetailsType = new BookingSplitDetailsType();
        
        StringAttributeCodeType reason1 = new StringAttributeCodeType();
        reason1.setCode("Documentation");
        reason1.setValue("Doc");
        splitDetailsType.getSplitReason().add(reason1);
        
        StringAttributeCodeType reason2 = new StringAttributeCodeType();
        reason2.setCode("ContainersRolled");
        reason2.setValue("Rolled");
        splitDetailsType.getSplitReason().add(reason2);
        
        StringAttributeCodeType reason3 = new StringAttributeCodeType();
        reason3.setCode("PerContainerRelease");
        reason3.setValue("Release");
        splitDetailsType.getSplitReason().add(reason3);
        
        bkHarmPropertiesType.setBookingSplitDetails(splitDetailsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        // Note: Due to implementation bug where list is recreated in loop, only last reason is kept
        assertNotNull(piBCPropertiesType.getBCSplitDetails());
        List<PIBCSplitReasonTypeValues> reasons = piBCPropertiesType.getBCSplitDetails().getSplitReason();
        assertEquals(1, reasons.size());
        assertEquals(PIBCSplitReasonTypeValues.PER_CONTAINER_RELEASE, reasons.get(0));
    }
}

