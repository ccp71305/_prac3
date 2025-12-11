package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.CargoNatureType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;

/**
 * Unit tests for CBookingCarrierPropertiesBuilder class
 * Tests the populateBCTransactionIdentifier method via the public populateProperties method
 * to achieve full Sonar coverage
 */
class CBookingCarrierPropertiesBuilderTest {

    // Tests for populateBCTransactionIdentifier method (tested via populateProperties)

    @Test
    void testPopulateBCTransactionIdentifier_WithBothVersionIdAndBookingId_AddsAllIdentifiers() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = new BigDecimal("12345");
        BigDecimal bookingId = new BigDecimal("67890");
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertEquals(2, identifiers.size());
        
        // Verify Current Version Identifier
        PITransactionIdentifiersType currentVersionIdentifier = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER)
                .findFirst()
                .orElse(null);
        assertNotNull(currentVersionIdentifier);
        assertEquals(versionId.toString(), currentVersionIdentifier.getValue());
        
        // Verify Inttra Reference
        PITransactionIdentifiersType inttraReference = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.INTTRA_REFERENCE)
                .findFirst()
                .orElse(null);
        assertNotNull(inttraReference);
        assertEquals(bookingId.toString(), inttraReference.getValue());
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithOnlyVersionId_AddsOnlyCurrentVersionIdentifier() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = new BigDecimal("12345");
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(null); // Explicitly null

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
        
        // Verify only Current Version Identifier exists
        PITransactionIdentifiersType currentVersionIdentifier = identifiers.get(0);
        assertEquals(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER, currentVersionIdentifier.getType());
        assertEquals(versionId.toString(), currentVersionIdentifier.getValue());
        
        // Verify Inttra Reference does not exist
        long inttraRefCount = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.INTTRA_REFERENCE)
                .count();
        assertEquals(0, inttraRefCount);
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithOnlyBookingId_AddsOnlyInttraReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal bookingId = new BigDecimal("67890");
        bookingVO.setVersionId(null); // Explicitly null
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
        
        // Verify only Inttra Reference exists
        PITransactionIdentifiersType inttraReference = identifiers.get(0);
        assertEquals(PITransactionIdentifierTypeValues.INTTRA_REFERENCE, inttraReference.getType());
        assertEquals(bookingId.toString(), inttraReference.getValue());
        
        // Verify Current Version Identifier does not exist
        long currentVersionCount = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER)
                .count();
        assertEquals(0, currentVersionCount);
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithNullVersionIdAndNullBookingId_AddsNoIdentifiers() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bookingVO.setVersionId(null);
        bookingVO.setBookingId(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertTrue(identifiers.isEmpty(), "No identifiers should be added when both versionId and bookingId are null");
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithZeroVersionId_AddsCurrentVersionIdentifier() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = BigDecimal.ZERO; // Zero is a valid value
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
        assertEquals(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER, identifiers.get(0).getType());
        assertEquals("0", identifiers.get(0).getValue());
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithZeroBookingId_AddsInttraReference() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal bookingId = BigDecimal.ZERO; // Zero is a valid value
        bookingVO.setVersionId(null);
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertNotNull(identifiers);
        assertEquals(1, identifiers.size());
        assertEquals(PITransactionIdentifierTypeValues.INTTRA_REFERENCE, identifiers.get(0).getType());
        assertEquals("0", identifiers.get(0).getValue());
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithLargeValues_ConvertsToStringCorrectly() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = new BigDecimal(Long.MAX_VALUE);
        BigDecimal bookingId = new BigDecimal(Long.MAX_VALUE - 1);
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertEquals(2, identifiers.size());
        
        PITransactionIdentifiersType currentVersionIdentifier = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER)
                .findFirst()
                .orElse(null);
        assertNotNull(currentVersionIdentifier);
        assertEquals(new BigDecimal(Long.MAX_VALUE).toString(), currentVersionIdentifier.getValue());
        
        PITransactionIdentifiersType inttraReference = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.INTTRA_REFERENCE)
                .findFirst()
                .orElse(null);
        assertNotNull(inttraReference);
        assertEquals(new BigDecimal(Long.MAX_VALUE - 1).toString(), inttraReference.getValue());
    }

    @Test
    void testPopulateBCTransactionIdentifier_WithNegativeValues_ConvertsToStringCorrectly() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = new BigDecimal("-123");
        BigDecimal bookingId = new BigDecimal("-456");
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertEquals(2, identifiers.size());
        
        PITransactionIdentifiersType currentVersionIdentifier = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER)
                .findFirst()
                .orElse(null);
        assertNotNull(currentVersionIdentifier);
        assertEquals("-123", currentVersionIdentifier.getValue());
        
        PITransactionIdentifiersType inttraReference = identifiers.stream()
                .filter(id -> id.getType() == PITransactionIdentifierTypeValues.INTTRA_REFERENCE)
                .findFirst()
                .orElse(null);
        assertNotNull(inttraReference);
        assertEquals("-456", inttraReference.getValue());
    }

    @Test
    void testPopulateBCTransactionIdentifier_OrderOfIdentifiers_CurrentVersionIdentifierFirst() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        BigDecimal versionId = new BigDecimal("111");
        BigDecimal bookingId = new BigDecimal("222");
        bookingVO.setVersionId(versionId);
        bookingVO.setBookingId(bookingId);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        List<PITransactionIdentifiersType> identifiers = piBCPropertiesType.getBCTransactionIdentifiers();
        assertEquals(2, identifiers.size());
        
        // Verify order: CURRENT_VERSION_IDENTIFIER should be added first
        assertEquals(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER, identifiers.get(0).getType());
        assertEquals(PITransactionIdentifierTypeValues.INTTRA_REFERENCE, identifiers.get(1).getType());
    }

    // Tests for populateBKTransactionSequence method (tested via populateProperties)

    @Test
    void testPopulateBKTransactionSequence_WithVersionSeq_SetsTransactionSequence() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        Integer versionSeq = 5;
        bookingVO.setVersionSeq(versionSeq);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBKTransactionSequence());
        assertEquals(versionSeq, piBCPropertiesType.getBKTransactionSequence());
    }

    @Test
    void testPopulateBKTransactionSequence_WithNullVersionSeq_DoesNotSetTransactionSequence() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bookingVO.setVersionSeq(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        // Since BKTransactionSequence is a primitive int, it defaults to 0 and remains 0 when versionSeq is null
        assertEquals(0, piBCPropertiesType.getBKTransactionSequence());
    }

    @Test
    void testPopulateBKTransactionSequence_WithZeroVersionSeq_SetsTransactionSequence() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        Integer versionSeq = 0;
        bookingVO.setVersionSeq(versionSeq);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBKTransactionSequence());
        assertEquals(0, piBCPropertiesType.getBKTransactionSequence());
    }

    @Test
    void testPopulateBKTransactionSequence_WithLargeVersionSeq_SetsTransactionSequence() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        Integer versionSeq = Integer.MAX_VALUE;
        bookingVO.setVersionSeq(versionSeq);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertEquals(Integer.MAX_VALUE, piBCPropertiesType.getBKTransactionSequence());
    }

    // Tests for populateBCTransactionState method (tested via populateProperties)

    @Test
    void testPopulateBCTransactionState_WithBookingConfirmation_SetsCorrectState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("BookingConfirmation");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionState());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues.BOOKING_CONFIRMATION, 
                     piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithBookingDeclination_SetsCorrectState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("BookingDeclination");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionState());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues.BOOKING_DECLINATION, 
                     piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithBookingPending_SetsCorrectState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("BookingPending");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionState());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues.BOOKING_PENDING, 
                     piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithBookingReplace_SetsCorrectState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("BookingReplace");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionState());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues.BOOKING_REPLACE, 
                     piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithNullMessageState_DoesNotSetState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithEmptyMessageState_DoesNotSetState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCTransactionState());
    }

    @Test
    void testPopulateBCTransactionState_WithUnknownMessageState_DoesNotSetState() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMessageState("UnknownState");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCTransactionState());
    }

    // Tests for populateBCResponseType method (tested via populateProperties)

    @Test
    void testPopulateBCResponseType_WithAccepted_SetsCorrectResponseType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setResponseType("Accepted");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCResponseType());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues.ACCEPTED, 
                     piBCPropertiesType.getBCResponseType());
    }

    @Test
    void testPopulateBCResponseType_WithConditionallyAccepted_SetsCorrectResponseType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setResponseType("ConditionallyAccepted");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCResponseType());
        assertEquals(com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues.CONDITIONALLY_ACCEPTED, 
                     piBCPropertiesType.getBCResponseType());
    }

    @Test
    void testPopulateBCResponseType_WithNullResponseType_DoesNotSetResponseType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setResponseType(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCResponseType());
    }

    @Test
    void testPopulateBCResponseType_WithEmptyResponseType_DoesNotSetResponseType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setResponseType("");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCResponseType());
    }

    @Test
    void testPopulateBCResponseType_WithUnknownResponseType_DoesNotSetResponseType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setResponseType("UnknownType");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getBCResponseType());
    }

    // Tests for populateBCTransactionDate method (tested via populateProperties)

    @Test
    void testPopulateBCTransactionDate_WithCreationDate_AddsCreationDateToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        java.util.Date creationDate = new java.util.Date();
        bookingVO.setCreationDate(creationDate);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        assertFalse(piBCPropertiesType.getBCTransactionDate().isEmpty());
        
        long creationDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.CREATION_DATE)
                .count();
        assertEquals(1, creationDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithMessageDate_AddsMessageDateToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        java.util.Date messageDate = new java.util.Date();
        bookingVO.setMessageDate(messageDate);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        assertFalse(piBCPropertiesType.getBCTransactionDate().isEmpty());
        
        long messageDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.MESSAGE_DATE)
                .count();
        assertEquals(1, messageDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithBothDates_AddsBothDatesToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        java.util.Date creationDate = new java.util.Date();
        java.util.Date messageDate = new java.util.Date();
        bookingVO.setCreationDate(creationDate);
        bookingVO.setMessageDate(messageDate);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        assertTrue(piBCPropertiesType.getBCTransactionDate().size() >= 2);
        
        long creationDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.CREATION_DATE)
                .count();
        assertEquals(1, creationDateCount);
        
        long messageDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.MESSAGE_DATE)
                .count();
        assertEquals(1, messageDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithNullDates_DoesNotAddDates() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bookingVO.setCreationDate(null);
        bookingVO.setMessageDate(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long creationDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.CREATION_DATE)
                .count();
        assertEquals(0, creationDateCount);
        
        long messageDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.MESSAGE_DATE)
                .count();
        assertEquals(0, messageDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithSIDueDateInHarmonization_AddsSIDueDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        com.inttra.mercury.common.schema.bkws.validate.v1.DatesType datesType = new com.inttra.mercury.common.schema.bkws.validate.v1.DatesType();
        com.inttra.mercury.common.schema.bkws.core.v1.DateType dateType = new com.inttra.mercury.common.schema.bkws.core.v1.DateType();
        dateType.setType("SIDueDate");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231215");
        datesType.getDate().add(dateType);
        bkHarmPropertiesType.setDates(datesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long siDueDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.SI_DUE_DATE)
                .count();
        assertTrue(siDueDateCount > 0);
    }

    @Test
    void testPopulateBCTransactionDate_WithNullDatesType_DoesNotAddSIDueDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setDates(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long siDueDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.SI_DUE_DATE)
                .count();
        assertEquals(0, siDueDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithEmptyDateList_DoesNotAddSIDueDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        com.inttra.mercury.common.schema.bkws.validate.v1.DatesType datesType = new com.inttra.mercury.common.schema.bkws.validate.v1.DatesType();
        bkHarmPropertiesType.setDates(datesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long siDueDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.SI_DUE_DATE)
                .count();
        assertEquals(0, siDueDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithDateMissingFields_DoesNotAddDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        com.inttra.mercury.common.schema.bkws.validate.v1.DatesType datesType = new com.inttra.mercury.common.schema.bkws.validate.v1.DatesType();
        com.inttra.mercury.common.schema.bkws.core.v1.DateType dateType = new com.inttra.mercury.common.schema.bkws.core.v1.DateType();
        dateType.setType("SIDueDate");
        // Missing format and value
        datesType.getDate().add(dateType);
        bkHarmPropertiesType.setDates(datesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long siDueDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.SI_DUE_DATE)
                .count();
        assertEquals(0, siDueDateCount);
    }

    @Test
    void testPopulateBCTransactionDate_WithNonSIDueDateType_DoesNotAddDate() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        com.inttra.mercury.common.schema.bkws.validate.v1.DatesType datesType = new com.inttra.mercury.common.schema.bkws.validate.v1.DatesType();
        com.inttra.mercury.common.schema.bkws.core.v1.DateType dateType = new com.inttra.mercury.common.schema.bkws.core.v1.DateType();
        dateType.setType("OtherDateType");
        dateType.setFormat("CCYYMMDD");
        dateType.setValue("20231215");
        datesType.getDate().add(dateType);
        bkHarmPropertiesType.setDates(datesType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getBCTransactionDate());
        
        long siDueDateCount = piBCPropertiesType.getBCTransactionDate().stream()
                .filter(d -> d.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues.SI_DUE_DATE)
                .count();
        assertEquals(0, siDueDateCount);
    }

    // Tests for populateComments method (tested via populateProperties)

    @Test
    void testPopulateComments_WithNullComments_DoesNotSetComments() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setComments(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithNullCommentList_DoesNotSetComments() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithEmptyCommentList_DoesNotSetComments() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithGeneralComments_AddsGeneralCommentToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("GeneralComments");
        comment.setValue("Test general comment");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        assertNotNull(piBCPropertiesType.getComments().getComment());
        assertEquals(1, piBCPropertiesType.getComments().getComment().size());
        
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType generalComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.GENERAL_COMMENTS)
                .findFirst()
                .orElse(null);
        assertNotNull(generalComment);
        assertEquals("Test general comment", generalComment.getValue());
    }

    @Test
    void testPopulateComments_WithMultipleGeneralComments_ConcatenatesWithDelimiter() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment1 = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment1.setType("GeneralComments");
        comment1.setValue("First comment");
        commentsType.getComment().add(comment1);
        
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment2 = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment2.setType("GeneralComments");
        comment2.setValue("Second comment");
        commentsType.getComment().add(comment2);
        
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType generalComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.GENERAL_COMMENTS)
                .findFirst()
                .orElse(null);
        assertNotNull(generalComment);
        assertTrue(generalComment.getValue().contains("First comment"));
        assertTrue(generalComment.getValue().contains("Second comment"));
        assertTrue(generalComment.getValue().contains(" ")); // Delimiter
    }

    @Test
    void testPopulateComments_WithVesselRateOfExchange_AddsVesselRateComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("VesselRateOfExchange");
        comment.setValue("Exchange rate info");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType vesselRateComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.VESSEL_RATE_OF_EXCHANGE)
                .findFirst()
                .orElse(null);
        assertNotNull(vesselRateComment);
        assertEquals("Exchange rate info", vesselRateComment.getValue());
    }

    @Test
    void testPopulateComments_WithCarrierCommoditySummary_AddsCommoditySummaryComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("CarrierCommoditySummary");
        comment.setValue("Commodity summary details");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType commodityComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.CARRIER_COMMODITY_SUMMARY)
                .findFirst()
                .orElse(null);
        assertNotNull(commodityComment);
        assertEquals("Commodity summary details", commodityComment.getValue());
    }

    @Test
    void testPopulateComments_WithCarrierHazardousSummary_AddsHazardousSummaryComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("CarrierHazardousSummary");
        comment.setValue("Hazardous materials info");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType hazardousComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.CARRIER_HAZARDOUS_SUMMARY)
                .findFirst()
                .orElse(null);
        assertNotNull(hazardousComment);
        assertEquals("Hazardous materials info", hazardousComment.getValue());
    }

    @Test
    void testPopulateComments_WithCarrierReasonForChange_AddsReasonForChangeComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("CarrierReasonForChange");
        comment.setValue("Change reason explanation");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType reasonComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.CARRIER_REASON_FOR_CHANGE)
                .findFirst()
                .orElse(null);
        assertNotNull(reasonComment);
        assertEquals("Change reason explanation", reasonComment.getValue());
    }

    @Test
    void testPopulateComments_WithCarrierTermsAndConditions_AddsTermsAndConditionsComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("CarrierTermsAndConditions");
        comment.setValue("Terms and conditions text");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType termsComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.CARRIER_TERMS_AND_CONDITIONS)
                .findFirst()
                .orElse(null);
        assertNotNull(termsComment);
        assertEquals("Terms and conditions text", termsComment.getValue());
    }

    @Test
    void testPopulateComments_WithAllCommentTypes_AddsAllCommentsToList() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        
        // Add all comment types
        String[] commentTypes = {"GeneralComments", "VesselRateOfExchange", "CarrierCommoditySummary", 
                                 "CarrierHazardousSummary", "CarrierReasonForChange", "CarrierTermsAndConditions"};
        for (String type : commentTypes) {
            com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                    new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
            comment.setType(type);
            comment.setValue("Comment for " + type);
            commentsType.getComment().add(comment);
        }
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        assertNotNull(piBCPropertiesType.getComments().getComment());
        assertEquals(6, piBCPropertiesType.getComments().getComment().size());
    }

    @Test
    void testPopulateComments_WithNullCommentType_DoesNotAddComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType(null);
        comment.setValue("Test comment");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithEmptyCommentType_DoesNotAddComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("");
        comment.setValue("Test comment");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithNullCommentValue_DoesNotAddComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("GeneralComments");
        comment.setValue(null);
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithEmptyCommentValue_DoesNotAddComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("GeneralComments");
        comment.setValue("");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithUnknownCommentType_DoesNotAddComment() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("UnknownCommentType");
        comment.setValue("Test comment");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getComments());
    }

    @Test
    void testPopulateComments_WithLongComment_TruncatesToMaxLength() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType comment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        comment.setType("GeneralComments");
        
        // Create a very long comment (more than MAX_LENGTH = 3072)
        StringBuilder longComment = new StringBuilder();
        for (int i = 0; i < 400; i++) {
            longComment.append("This is a very long comment text. ");
        }
        comment.setValue(longComment.toString());
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType generalComment = 
                piBCPropertiesType.getComments().getComment().stream()
                .filter(c -> c.getType() == com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues.GENERAL_COMMENTS)
                .findFirst()
                .orElse(null);
        assertNotNull(generalComment);
        assertTrue(generalComment.getValue().length() <= 3072, "Comment should be truncated to MAX_LENGTH");
    }

    @Test
    void testPopulateComments_WithMixedValidAndInvalidComments_AddsOnlyValidComments() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CommentsType commentsType = 
                new CommentsType();
        
        // Valid comment
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType validComment = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        validComment.setType("GeneralComments");
        validComment.setValue("Valid comment");
        commentsType.getComment().add(validComment);
        
        // Invalid comment - null type
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType invalidComment1 = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        invalidComment1.setType(null);
        invalidComment1.setValue("Invalid comment 1");
        commentsType.getComment().add(invalidComment1);
        
        // Invalid comment - empty value
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType invalidComment2 = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        invalidComment2.setType("GeneralComments");
        invalidComment2.setValue("");
        commentsType.getComment().add(invalidComment2);
        
        // Another valid comment
        com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType validComment2 = 
                new com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType();
        validComment2.setType("VesselRateOfExchange");
        validComment2.setValue("Valid vessel rate");
        commentsType.getComment().add(validComment2);
        
        bkHarmPropertiesType.setComments(commentsType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getComments());
        assertEquals(2, piBCPropertiesType.getComments().getComment().size(), "Only valid comments should be added");
    }

    // Tests for populateNatureOfCargo method (tested via populateProperties)

    @Test
    void testPopulateNatureOfCargo_WithNullCargoNature_DoesNotSetNatureOfCargo() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setCargoNature(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getNatureOfCargo());
    }

    @Test
    void testPopulateNatureOfCargo_WithHazardousIndicatorTrue_SetsHazardousIndicatorTrue() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("True");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithHazardousIndicatorFalse_SetsHazardousIndicatorFalse() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithHazardousIndicatorNull_DoesNotSetHazardousIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator(null);
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getNatureOfCargo());
    }

    @Test
    void testPopulateNatureOfCargo_WithHazardousIndicatorEmpty_DoesNotSetHazardousIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getNatureOfCargo());
    }

    @Test
    void testPopulateNatureOfCargo_WithEnvironmentalPollutantIndicatorTrue_SetsEnvironmentalPollutantIndicatorTrue() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setEnvironmentalPollutantIndicator("True");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithEnvironmentalPollutantIndicatorFalse_SetsEnvironmentalPollutantIndicatorFalse() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setEnvironmentalPollutantIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithControlledEnvironmentIndicatorTrue_SetsControlledEnvironmentIndicatorTrue() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setControlledEnvironmentIndicator("True");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithControlledEnvironmentIndicatorFalse_SetsControlledEnvironmentIndicatorFalse() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setControlledEnvironmentIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOutofGaugeIndicatorTrue_SetsOutofGaugeIndicatorTrue() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setOutofGaugeIndicator("True");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOutofGaugeIndicatorFalse_SetsOutofGaugeIndicatorFalse() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setOutofGaugeIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithAllIndicatorsTrue_SetsAllIndicatorsTrue() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("True");
        cargoNatureType.setEnvironmentalPollutantIndicator("True");
        cargoNatureType.setControlledEnvironmentIndicator("True");
        cargoNatureType.setOutofGaugeIndicator("True");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithAllIndicatorsFalse_SetsAllIndicatorsFalse() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("False");
        cargoNatureType.setEnvironmentalPollutantIndicator("False");
        cargoNatureType.setControlledEnvironmentIndicator("False");
        cargoNatureType.setOutofGaugeIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithMixedIndicators_SetsMixedIndicators() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("True");
        cargoNatureType.setEnvironmentalPollutantIndicator("False");
        cargoNatureType.setControlledEnvironmentIndicator("True");
        cargoNatureType.setOutofGaugeIndicator("False");
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.FALSE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOnlyHazardousIndicator_SetsOnlyHazardousIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setHazardousIndicator("True");
        // Other indicators are null
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOnlyEnvironmentalPollutantIndicator_SetsOnlyEnvironmentalPollutantIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setEnvironmentalPollutantIndicator("True");
        // Other indicators are null
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertNull(piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOnlyControlledEnvironmentIndicator_SetsOnlyControlledEnvironmentIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setControlledEnvironmentIndicator("True");
        // Other indicators are null
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertNull(piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithOnlyOutofGaugeIndicator_SetsOnlyOutofGaugeIndicator() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        cargoNatureType.setOutofGaugeIndicator("True");
        // Other indicators are null
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getNatureOfCargo());
        assertNull(piBCPropertiesType.getNatureOfCargo().getHazardousIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getEnvironmentalPollutantIndicator());
        assertNull(piBCPropertiesType.getNatureOfCargo().getControlledEnvironmentIndicator());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues.TRUE, 
                piBCPropertiesType.getNatureOfCargo().getOutofGaugeIndicator());
    }

    @Test
    void testPopulateNatureOfCargo_WithAllIndicatorsNull_DoesNotSetNatureOfCargo() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        CargoNatureType cargoNatureType = new CargoNatureType();
        // All indicators are null
        bkHarmPropertiesType.setCargoNature(cargoNatureType);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getNatureOfCargo());
    }

    // Tests for populateMoveType method (tested via populateProperties)

    @Test
    void testPopulateMoveType_WithNullMoveType_DoesNotSetMoveType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType(null);

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithEmptyMoveType_DoesNotSetMoveType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithDoorToDoor_SetsDoorToDoor() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("DoorToDoor");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getMoveType());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues.DOOR_TO_DOOR, 
                piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithDoorToPort_SetsDoorToPort() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("DoorToPort");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getMoveType());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues.DOOR_TO_PORT, 
                piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithPortToDoor_SetsPortToDoor() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("PortToDoor");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getMoveType());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues.PORT_TO_DOOR, 
                piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithPortToPort_SetsPortToPort() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("PortToPort");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNotNull(piBCPropertiesType.getMoveType());
        assertEquals(com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues.PORT_TO_PORT, 
                piBCPropertiesType.getMoveType());
    }

    @Test
    void testPopulateMoveType_WithUnknownMoveType_DoesNotSetMoveType() {
        // Arrange
        PIBCPropertiesType piBCPropertiesType = new PIBCPropertiesType();
        PropertiesType bkHarmPropertiesType = new PropertiesType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmPropertiesType.setMoveType("UnknownMoveType");

        // Act
        CBookingCarrierPropertiesBuilder.populateProperties(piBCPropertiesType, bkHarmPropertiesType, bookingVO);

        // Assert
        assertNull(piBCPropertiesType.getMoveType());
    }

   

}
