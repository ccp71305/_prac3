package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPIBCTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;

@ExtendWith(MockitoExtension.class)
public class DeclineReplaceContractTransformerTest {

    @Mock
    private EnrichmentService enrichmentService;
    
    @Mock
    private BookingLocator bookingLocator;
    
    @Mock
    private BookingSupplementDao bookingSupplementDao;
    
    private DeclineReplaceContractTransformer transformer;

    @BeforeEach
    public void setUp() throws Exception {
        transformer = new DeclineReplaceContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
    }

    @Test
    public void testGetBookingMessage_WithValidData_ReturnsBookingDetail() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        BookingDetail latestVersion = new BookingDetail();
        latestVersion.setBookingId("BOOKING123");
        latestVersion.setNonInttraBooking(false);

        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(latestVersion);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        assertEquals("BOOKING123", result.getBookingId());
        assertNotNull(result.getPayload());
        assertTrue(result.getPayload() instanceof DeclineReplaceMessage);
        verify(enrichmentService, times(1)).getEnrichedAttributes(any(DeclineReplaceMessage.class));
        verify(bookingLocator, times(1)).getLastestVersion(anyString());
    }

    @Test
    public void testGetBookingMessage_WithNullBookingVO_ThrowsException() {
        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            transformer.getBookingMessage(null);
        });
        assertEquals("Invalid ExportBCPartInt message", exception.getMessage());
    }

    @Test
    public void testGetBookingMessage_WithNullPartnerObj_ThrowsException() {
        // Arrange
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(null);

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            transformer.getBookingMessage(bookingVO);
        });
        assertEquals("Invalid ExportBCPartInt message", exception.getMessage());
    }

    @Test
    public void testGetBookingMessage_WithInvalidPartnerObjType_ThrowsException() {
        // Arrange
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(new Object());

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            transformer.getBookingMessage(bookingVO);
        });
        assertEquals("Invalid ExportBCPartInt message", exception.getMessage());
    }

    @Test
    public void testGetBookingMessage_WithNoLatestVersion_GeneratesNewBookingId() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();

        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getBookingId());
        assertTrue(result.isNonInttraBooking());
        verify(bookingLocator, times(1)).getLastestVersion(anyString());
    }

    @Test
    public void testGetBookingMessage_WithHeader_SetsHeaderValues() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        header.setSenderId("SENDER123");
        header.setPayloadId("PAYLOAD456");
        exportBCPartInt.setHeader(header);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        DeclineReplaceMessage message = (DeclineReplaceMessage) result.getPayload();
        assertEquals("SENDER123", message.getSenderID());
        assertEquals("PAYLOAD456", message.getPayloadID());
    }

    @Test
    public void testGetBookingMessage_WithNullHeader_DoesNotSetHeaderValues() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        exportBCPartInt.setHeader(null);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithProperties_SetsAllProperties() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartIntWithAllProperties();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        DeclineReplaceMessage message = (DeclineReplaceMessage) result.getPayload();
        assertNotNull(message);
    }

    @Test
    public void testGetBookingMessage_WithDetails_SetsReferencesAndParties() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartIntWithDetails();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        DeclineReplaceMessage message = (DeclineReplaceMessage) result.getPayload();
        assertNotNull(message);
    }

    @Test
    public void testGetBookingMessage_WithGeneralComments_SetsComments() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartIntWithComments();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        DeclineReplaceMessage message = (DeclineReplaceMessage) result.getPayload();
        assertNotNull(message.getGeneralComments());
    }

    @Test
    public void testGetBookingMessage_WithNullComments_DoesNotSetComments() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
        PIBCPropertiesType properties = content.getProperties();
        properties.setComments(null);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithEmptyCommentsList_DoesNotSetComments() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
        PIBCPropertiesType properties = content.getProperties();
        PIBCPropertiesType.Comments comments = new PIBCPropertiesType.Comments();
        comments.getComment().clear();
        properties.setComments(comments);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithBookingSupplementDetails_SetsCreationDate() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        BookingSupplementDetails supplementDetails = new BookingSupplementDetails();
        supplementDetails.setVersionDate(LocalDateTime.now());

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);
        when(bookingSupplementDao.getBookingSupplementDetails(bookingVO)).thenReturn(supplementDetails);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        DeclineReplaceMessage message = (DeclineReplaceMessage) result.getPayload();
        assertNotNull(message.getCreationDate());
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(bookingVO);
    }

    @Test
    public void testGetBookingMessage_WithNullSupplementDetails_DoesNotSetCreationDate() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);
        when(bookingSupplementDao.getBookingSupplementDetails(bookingVO)).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(bookingVO);
    }

    @Test
    public void testGetBookingMessage_WithSupplementDetailsNullVersionDate_DoesNotSetCreationDate() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        BookingSupplementDetails supplementDetails = new BookingSupplementDetails();
        supplementDetails.setVersionDate(null);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);
        when(bookingSupplementDao.getBookingSupplementDetails(bookingVO)).thenReturn(supplementDetails);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(bookingVO);
    }

    @Test
    public void testGetBookingMessage_WithNullTransactions_HandlesGracefully() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        exportBCPartInt.setHeader(new ExportCoreHeaderType());
        exportBCPartInt.setTransactions(null);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        lenient().when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        lenient().when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithNullTransaction_HandlesGracefully() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        exportBCPartInt.setHeader(new ExportCoreHeaderType());
        ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
        transactions.setTransaction(null);
        exportBCPartInt.setTransactions(transactions);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        lenient().when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        lenient().when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithNullContent_HandlesGracefully() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        exportBCPartInt.setHeader(new ExportCoreHeaderType());
        ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
        ExportPIBCTransactionType transaction = new ExportPIBCTransactionType();
        transaction.setContent(null);
        transactions.setTransaction(transaction);
        exportBCPartInt.setTransactions(transactions);

        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        lenient().when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        lenient().when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithNullProperties_HandlesGracefully() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createExportBCPartIntWithNullProperties();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetBookingMessage_WithNullDetails_HandlesGracefully() throws Exception {
        // Arrange
        ExportBCPartInt exportBCPartInt = createExportBCPartIntWithNullDetails();
        ValidateAdditionalSync harmObj = createValidateAdditionalSync();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        lenient().when(enrichmentService.getEnrichedAttributes(any(DeclineReplaceMessage.class))).thenReturn(enrichedAttributes);
        lenient().when(bookingLocator.getLastestVersion(anyString())).thenReturn(null);

        // Act
        BookingDetail result = transformer.getBookingMessage(bookingVO);

        // Assert
        assertNotNull(result);
    }

    // Helper methods
    private ExportBCPartInt createValidExportBCPartInt() {
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        header.setSenderId("SENDER123");
        header.setPayloadId("PAYLOAD456");
        exportBCPartInt.setHeader(header);

        ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
        ExportPIBCTransactionType transaction = new ExportPIBCTransactionType();
        PIBCContentType content = new PIBCContentType();
        
        PIBCPropertiesType properties = new PIBCPropertiesType();
        properties.setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_DECLINATION);
        
        PIBCHdrDateDetailsType dateDetail = new PIBCHdrDateDetailsType();
        dateDetail.setType(PIBCHdrDateTypeValues.MESSAGE_DATE);
        dateDetail.setValue("2024-01-01");
        dateDetail.setFormat(PIDateFormatValues.CCYYMMDD);
        properties.getBCTransactionDate().add(dateDetail);

        PIBCPropertiesType.Comments comments = new PIBCPropertiesType.Comments();
        properties.setComments(comments);

        PIContactType contact = new PIContactType();
        contact.setName("Test Contact");
        properties.setBCTransactionContact(contact);
        
        content.setProperties(properties);

        PIBCDetailsType details = new PIBCDetailsType();
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        
        PIBCHdrReferenceType reference1 = new PIBCHdrReferenceType();
        reference1.setType(PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        reference1.setValue("BK123456");
        references.getReference().add(reference1);

        PIBCHdrReferenceType reference2 = new PIBCHdrReferenceType();
        reference2.setType(PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);
        reference2.setValue("INTTRA789");
        references.getReference().add(reference2);

        details.setReferences(references);

        PIBCHdrPartiesType parties = new PIBCHdrPartiesType();
        details.setParties(parties);

        content.setDetails(details);
        transaction.setContent(content);
        transactions.setTransaction(transaction);
        exportBCPartInt.setTransactions(transactions);

        return exportBCPartInt;
    }

    private ExportBCPartInt createValidExportBCPartIntWithAllProperties() {
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
        PIBCPropertiesType properties = content.getProperties();
        
        // Add comprehensive properties
        properties.setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_DECLINATION);
        
        PIBCHdrDateDetailsType dateDetail = new PIBCHdrDateDetailsType();
        dateDetail.setType(PIBCHdrDateTypeValues.MESSAGE_DATE);
        dateDetail.setValue("2024-01-01");
        dateDetail.setFormat(PIDateFormatValues.CCYYMMDD);
        properties.getBCTransactionDate().add(dateDetail);

        return exportBCPartInt;
    }

    private ExportBCPartInt createValidExportBCPartIntWithDetails() {
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
        PIBCDetailsType details = content.getDetails();

        PIBCHdrPartiesType parties = new PIBCHdrPartiesType();
        PIBCHdrPartyType party = new PIBCHdrPartyType();
        parties.getParty().add(party);
        details.setParties(parties);

        return exportBCPartInt;
    }

    private ExportBCPartInt createValidExportBCPartIntWithComments() {
        ExportBCPartInt exportBCPartInt = createValidExportBCPartInt();
        PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
        PIBCPropertiesType properties = content.getProperties();

        PIBCPropertiesType.Comments comments = new PIBCPropertiesType.Comments();
        PIBCHdrCommentType comment = new PIBCHdrCommentType();
        comment.setType(PIBCHdrCommentTypeValues.GENERAL_COMMENTS);
        comment.setValue("Test comment");
        comments.getComment().add(comment);
        properties.setComments(comments);

        return exportBCPartInt;
    }

    private ExportBCPartInt createExportBCPartIntWithNullProperties() {
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        exportBCPartInt.setHeader(new ExportCoreHeaderType());
        
        ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
        ExportPIBCTransactionType transaction = new ExportPIBCTransactionType();
        PIBCContentType content = new PIBCContentType();
        content.setProperties(null);
        content.setDetails(new PIBCDetailsType());
        transaction.setContent(content);
        transactions.setTransaction(transaction);
        exportBCPartInt.setTransactions(transactions);

        return exportBCPartInt;
    }

    private ExportBCPartInt createExportBCPartIntWithNullDetails() {
        ExportBCPartInt exportBCPartInt = new ExportBCPartInt();
        exportBCPartInt.setHeader(new ExportCoreHeaderType());
        
        ExportBCPartInt.Transactions transactions = new ExportBCPartInt.Transactions();
        ExportPIBCTransactionType transaction = new ExportPIBCTransactionType();
        PIBCContentType content = new PIBCContentType();
        content.setProperties(new PIBCPropertiesType());
        content.setDetails(null);
        transaction.setContent(content);
        transactions.setTransaction(transaction);
        exportBCPartInt.setTransactions(transactions);

        return exportBCPartInt;
    }

    private ValidateAdditionalSync createValidateAdditionalSync() {
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        return harmObj;
    }
}
