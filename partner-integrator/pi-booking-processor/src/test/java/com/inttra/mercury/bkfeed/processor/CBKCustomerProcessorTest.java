package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.processor.CProcessorVO;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncContentType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncIPayloadBodyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPIBRTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionTypeValues;

/**
 * Unit tests for CBKCustomerProcessor to achieve full Sonar coverage.
 * Tests process method, populatePartiesWithAccess, and getObject methods.
 */
class CBKCustomerProcessorTest {

    private TestCBKCustomerProcessor processor;
    private boolean populatePropertiesCalled;
    private boolean populateDetailsCalled;

    @BeforeEach
    void setUp() {
        processor = new TestCBKCustomerProcessor();
        populatePropertiesCalled = false;
        populateDetailsCalled = false;
    }

    // ==================== process() Method Tests ====================

    @Test
    void testProcess_WithCBookingVO_ProcessesSuccessfully() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithFullData();
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        assertTrue(result instanceof CBookingVO);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertSame(header, partnerObj.getHeader());
        assertNotNull(partnerObj.getTransactions());
        assertNotNull(partnerObj.getTransactions().getTransaction());
    }

    @Test
    void testProcess_WithNonCBookingVO_ReturnsNull() {
        CProcessorVO processorVO = new CProcessorVO(NDataFeedSubType.BOOKING_CUSTOMER);

        CProcessorVO result = processor.process(processorVO);

        assertNull(result);
    }

    @Test
    void testProcess_WithNullPayloadBody_DoesNotSetTransactions() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        // IPayloadBody is null
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertNull(partnerObj.getTransactions());
    }

    @Test
    void testProcess_WithNullTransactions_DoesNotSetTransactions() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        // Transactions is null
        harmObj.setIPayloadBody(payloadBody);
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertNull(partnerObj.getTransactions());
    }

    @Test
    void testProcess_WithNullTransactionList_DoesNotSetTransactions() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        // Transaction list is null
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertNull(partnerObj.getTransactions());
    }

    @Test
    void testProcess_WithEmptyTransactionList_DoesNotSetTransactions() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        // Transaction list is empty
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertNull(partnerObj.getTransactions());
    }

    @Test
    void testProcess_WithNullTransactionType_DoesNotSetTransactions() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        transactions.getTransaction().add(null);
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        assertNotNull(resultVO.getPartnerObj());
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        assertNull(partnerObj.getTransactions());
    }

    @Test
    void testProcess_WithValidTransactionAndNoPartiesWithAccess_DoesNotSetPartiesWithAccess() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithFullData();
        bookingVO.setHarmObj(harmObj);
        bookingVO.setPartiesWithAccess(null); // No parties
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        ExportPIBRTransactionType transaction = partnerObj.getTransactions().getTransaction();
        assertNull(transaction.getPartiesWithAccess());
    }

    @Test
    void testProcess_WithNullContent_DoesNotSetContent() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        ValidateAdditionalSyncTransactionType transactionType = new ValidateAdditionalSyncTransactionType();
        // Content is null
        transactions.getTransaction().add(transactionType);
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        ExportPIBRTransactionType transaction = partnerObj.getTransactions().getTransaction();
        assertNull(transaction.getContent());
    }

    @Test
    void testProcess_WithValidContent_SetsContent() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithFullData();
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        assertNotNull(result);
        CBookingVO resultVO = (CBookingVO) result;
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        ExportPIBRTransactionType transaction = partnerObj.getTransactions().getTransaction();
        assertNotNull(transaction.getContent());
        assertTrue(populatePropertiesCalled);
        assertTrue(populateDetailsCalled);
    }

    @Test
    void testProcess_SetsCorrectTransactionType() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithFullData();
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        CProcessorVO result = processor.process(bookingVO);

        CBookingVO resultVO = (CBookingVO) result;
        ExportBRPartInt partnerObj = (ExportBRPartInt) resultVO.getPartnerObj();
        ExportPIBRTransactionType transaction = partnerObj.getTransactions().getTransaction();
        assertEquals(PITransactionTypeValues.BOOKING_REQUEST, transaction.getCoreTransactionType());
        assertEquals(IBookingFeedConstants.EXPORT_BR_CONTENT_SCHEMA_VERSION, 
                     transaction.getContentSchemaVersion());
    }

    @Test
    void testProcess_WithNullProperties_DoesNotCallPopulateProperties() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithoutProperties();
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        processor.process(bookingVO);

        assertFalse(populatePropertiesCalled);
    }

    @Test
    void testProcess_WithNullDetails_DoesNotCallPopulateDetails() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        ValidateAdditionalSync harmObj = createValidateAdditionalSyncWithoutDetails();
        bookingVO.setHarmObj(harmObj);
        
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        bookingVO.setExportHeader(header);

        processor.process(bookingVO);

        assertFalse(populateDetailsCalled);
    }

    // ==================== populatePartiesWithAccess() Tests ====================

    @Test
    void testPopulatePartiesWithAccess_WithNullPartiesWithAccess_ReturnsNull() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartiesWithAccess(null);
        ExportBRPartInt exportBRKewill = new ExportBRPartInt();

        PIPartiesWithAccessType result = processor.populatePartiesWithAccess(exportBRKewill, bookingVO);

        assertNull(result);
    }

    @Test
    void testPopulatePartiesWithAccess_WithEmptyPartiesWithAccess_ReturnsNull() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartiesWithAccess(new ArrayList<>());
        ExportBRPartInt exportBRKewill = new ExportBRPartInt();

        PIPartiesWithAccessType result = processor.populatePartiesWithAccess(exportBRKewill, bookingVO);

        assertNull(result);
    }

    @Test
    void testPopulatePartiesWithAccess_WithSingleParty_CreatesCorrectStructure() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        List<Integer> parties = Arrays.asList(12345);
        bookingVO.setPartiesWithAccess(parties);
        ExportBRPartInt exportBRKewill = new ExportBRPartInt();

        PIPartiesWithAccessType result = processor.populatePartiesWithAccess(exportBRKewill, bookingVO);

        assertNotNull(result);
        assertEquals(1, result.getPartyIdentifier().size());
        assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, 
                     result.getPartyIdentifier().get(0).getType());
        assertEquals("12345", result.getPartyIdentifier().get(0).getValue());
    }

    @Test
    void testPopulatePartiesWithAccess_WithMultipleParties_CreatesAllIdentifiers() {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        List<Integer> parties = Arrays.asList(11111, 22222, 33333);
        bookingVO.setPartiesWithAccess(parties);
        ExportBRPartInt exportBRKewill = new ExportBRPartInt();

        PIPartiesWithAccessType result = processor.populatePartiesWithAccess(exportBRKewill, bookingVO);

        assertNotNull(result);
        assertEquals(3, result.getPartyIdentifier().size());
        assertEquals("11111", result.getPartyIdentifier().get(0).getValue());
        assertEquals("22222", result.getPartyIdentifier().get(1).getValue());
        assertEquals("33333", result.getPartyIdentifier().get(2).getValue());
        
        // Verify all have correct type
        result.getPartyIdentifier().forEach(identifier ->
            assertEquals(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID, identifier.getType())
        );
    }

    // ==================== getObject() Tests ====================

    @Test
    void testGetObject_WithNullObject_CreatesNewInstance() {
        PIBRPropertiesType result = processor.getObject(PIBRPropertiesType.class, null);
        
        assertNotNull(result);
        assertInstanceOf(PIBRPropertiesType.class, result);
    }

    @Test
    void testGetObject_WithExistingObject_ReturnsSameObject() {
        PIBRDetailsType existing = new PIBRDetailsType();
        
        PIBRDetailsType result = processor.getObject(PIBRDetailsType.class, existing);
        
        assertSame(existing, result);
    }

    @Test
    void testGetObject_WithAbstractClass_ReturnsNullOnInstantiationError() {
        AbstractTestClass result = processor.getObject(AbstractTestClass.class, null);
        
        assertNull(result);
    }

    @Test
    void testGetObject_WithClassWithoutDefaultConstructor_ReturnsNullOnInstantiationError() {
        ClassWithoutDefaultConstructor result = processor.getObject(ClassWithoutDefaultConstructor.class, null);
        
        assertNull(result);
    }

    // ==================== Helper Methods ====================

    private ValidateAdditionalSync createValidateAdditionalSyncWithFullData() {
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        ValidateAdditionalSyncTransactionType transactionType = new ValidateAdditionalSyncTransactionType();
        ValidateAdditionalSyncContentType contentType = new ValidateAdditionalSyncContentType();
        
        PropertiesType propertiesType = new PropertiesType();
        DetailsType detailsType = new DetailsType();
        
        contentType.setProperties(propertiesType);
        contentType.setDetails(detailsType);
        transactionType.setContent(contentType);
        transactions.getTransaction().add(transactionType);
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        
        return harmObj;
    }

    private ValidateAdditionalSync createValidateAdditionalSyncWithoutProperties() {
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        ValidateAdditionalSyncTransactionType transactionType = new ValidateAdditionalSyncTransactionType();
        ValidateAdditionalSyncContentType contentType = new ValidateAdditionalSyncContentType();
        
        DetailsType detailsType = new DetailsType();
        // Properties is null
        contentType.setDetails(detailsType);
        transactionType.setContent(contentType);
        transactions.getTransaction().add(transactionType);
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        
        return harmObj;
    }

    private ValidateAdditionalSync createValidateAdditionalSyncWithoutDetails() {
        ValidateAdditionalSync harmObj = new ValidateAdditionalSync();
        ValidateAdditionalSyncIPayloadBodyType payloadBody = new ValidateAdditionalSyncIPayloadBodyType();
        ValidateAdditionalSyncIPayloadBodyType.Transactions transactions = new ValidateAdditionalSyncIPayloadBodyType.Transactions();
        ValidateAdditionalSyncTransactionType transactionType = new ValidateAdditionalSyncTransactionType();
        ValidateAdditionalSyncContentType contentType = new ValidateAdditionalSyncContentType();
        
        PropertiesType propertiesType = new PropertiesType();
        // Details is null
        contentType.setProperties(propertiesType);
        transactionType.setContent(contentType);
        transactions.getTransaction().add(transactionType);
        payloadBody.setTransactions(transactions);
        harmObj.setIPayloadBody(payloadBody);
        
        return harmObj;
    }

    // ========== Test helper classes ==========

    /**
     * Concrete implementation of CBKCustomerProcessor for testing purposes
     */
    private class TestCBKCustomerProcessor extends CBKCustomerProcessor {
        
        @Override
        protected void populateProperties(PIBRPropertiesType keBRPropertiesType, 
                                         PropertiesType bkHarmPropertiesType, 
                                         CBookingVO bookingVO) {
            populatePropertiesCalled = true;
            // Simple test implementation
        }

        @Override
        protected void populateDetails(PIBRDetailsType keBRDetailsType, 
                                      DetailsType bkHarmDetailsType, 
                                      CBookingVO bookingVO) {
            populateDetailsCalled = true;
            // Simple test implementation
        }
    }

    /**
     * Abstract class for testing getObject with classes that cannot be instantiated
     */
    private static abstract class AbstractTestClass {
        public abstract void testMethod();
    }

    /**
     * Class without default constructor for testing getObject error handling
     */
    private static class ClassWithoutDefaultConstructor {
        private final String value;
        
        public ClassWithoutDefaultConstructor(String value) {
            this.value = value;
        }
    }
}
