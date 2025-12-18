package com.inttra.mercury.common.util;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.EInvalidMessageException;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.listener.CMessageUtil;
import org.jdom.Document;
import org.jdom.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

/**
 * Test class for CMessageContext
 * Comprehensive tests covering all methods and conditions for full Sonar coverage
 */
class CMessageContextTest {

    private CMessageContext messageContext;

    @BeforeEach
    void setUp() {
        messageContext = new CMessageContext();
    }

    // ==================== Constructor Tests ====================

    @Test
    void testConstructor() {
        CMessageContext ctx = new CMessageContext();
        assertNotNull(ctx);
        assertNotNull(ctx.getPropertiesMap());
        assertTrue(ctx.getPropertiesMap().isEmpty());
    }

    // ==================== Getters and Setters Tests ====================

    @Test
    void testSetAndGetDataFeedType() {
        assertNull(messageContext.getDataFeedType());

        messageContext.setDataFeedType(NDataFeedType.BOOKING);
        assertEquals(NDataFeedType.BOOKING, messageContext.getDataFeedType());

        messageContext.setDataFeedType(NDataFeedType.SI);
        assertEquals(NDataFeedType.SI, messageContext.getDataFeedType());
    }

    @Test
    void testSetAndGetTransactionId() {
        assertNull(messageContext.getTransactionId());

        BigDecimal txnId = new BigDecimal("123456");
        messageContext.setTransactionId(txnId);
        assertEquals(txnId, messageContext.getTransactionId());
    }

    @Test
    void testSetAndGetPropertiesMap() {
        HashMap<String, String> properties = new HashMap<>();
        properties.put("key1", "value1");
        properties.put("key2", "value2");

        messageContext.setPropertiesMap(properties);
        assertEquals(properties, messageContext.getPropertiesMap());
        assertEquals("value1", messageContext.getPropertiesMap().get("key1"));
    }

    @Test
    void testSetAndGetXmlDoc() {
        assertNull(messageContext.getXmlDoc());

        Document doc = new Document(new Element("Root"));
        messageContext.setXmlDoc(doc);
        assertEquals(doc, messageContext.getXmlDoc());
    }

    @Test
    void testGetProperty() {
        HashMap<String, String> properties = new HashMap<>();
        properties.put("testKey", "testValue");
        messageContext.setPropertiesMap(properties);

        assertEquals("testValue", messageContext.getProperty("testKey"));
        assertNull(messageContext.getProperty("nonExistentKey"));
    }

    @Test
    void testSetAndGetPayload() {
        assertNull(messageContext.getPayload());

        String payload = "<payload>test data</payload>";
        messageContext.setPayload(payload);
        assertEquals(payload, messageContext.getPayload());
    }

    @Test
    void testSetAndGetPartnerPayload() {
        assertNull(messageContext.getPartnerPayload());

        String partnerPayload = "<partnerPayload>partner data</partnerPayload>";
        messageContext.setPartnerPayload(partnerPayload);
        assertEquals(partnerPayload, messageContext.getPartnerPayload());
    }

    @Test
    void testSetAndGetDataFeedSubType() {
        assertNull(messageContext.getDataFeedSubType());

        messageContext.setDataFeedSubType(NDataFeedSubType.BOOKING_CUSTOMER);
        assertEquals(NDataFeedSubType.BOOKING_CUSTOMER, messageContext.getDataFeedSubType());

        messageContext.setDataFeedSubType(NDataFeedSubType.SI);
        assertEquals(NDataFeedSubType.SI, messageContext.getDataFeedSubType());
    }

    @Test
    void testSetAndGetLogId() {
        assertNull(messageContext.getLogId());

        // LogId is set through setHeaders, so we need to test it differently
        // It's a package-private field set during initialization
    }

    @Test
    void testSetAndGetValidateSchema() {
        assertFalse(messageContext.isValidateSchema());

        messageContext.setValidateSchema(true);
        assertTrue(messageContext.isValidateSchema());

        messageContext.setValidateSchema(false);
        assertFalse(messageContext.isValidateSchema());
    }

    @Test
    void testSetAndGetValidateSchemaForFTPRouter() {
        assertFalse(messageContext.isValidateSchemaForFTPRouter());

        messageContext.setValidateSchemaForFTPRouter(true);
        assertTrue(messageContext.isValidateSchemaForFTPRouter());

        messageContext.setValidateSchemaForFTPRouter(false);
        assertFalse(messageContext.isValidateSchemaForFTPRouter());
    }

    @Test
    void testSetAndGetPartnerObject() {
        assertNull(messageContext.getPartnerObject());

        Object partnerObject = new Object();
        messageContext.setPartnerObject(partnerObject);
        assertEquals(partnerObject, messageContext.getPartnerObject());

        String stringObject = "test string";
        messageContext.setPartnerObject(stringObject);
        assertEquals(stringObject, messageContext.getPartnerObject());
    }

    // ==================== getMessageContext Tests ====================

    @Test
    void testGetMessageContext_Success() throws Exception {
        String validMessage = buildValidXmlMessage();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildValidDocument();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals(NDataFeedType.BOOKING, ctx.getDataFeedType());
            assertEquals(new BigDecimal("12345"), ctx.getTransactionId());
        }
    }

    @Test
    void testGetMessageContext_WithSubType() throws Exception {
        String validMessage = buildValidXmlMessageWithSubType();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildValidDocumentWithSubType();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals(NDataFeedType.BOOKING, ctx.getDataFeedType());
            assertEquals(NDataFeedSubType.BOOKING_CUSTOMER, ctx.getDataFeedSubType());
        }
    }

    @Test
    void testGetMessageContext_WithLogId() throws Exception {
        String validMessage = buildValidXmlMessageWithLogId();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildValidDocumentWithLogId();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals(new BigDecimal("99999"), ctx.getLogId());
        }
    }

    @Test
    void testGetMessageContext_WithProperties() throws Exception {
        String validMessage = buildValidXmlMessageWithProperties();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildValidDocumentWithProperties();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals("value1", ctx.getProperty("prop1"));
            assertEquals("value2", ctx.getProperty("prop2"));
            assertEquals(2, ctx.getPropertiesMap().size());
        }
    }

    @Test
    void testGetMessageContext_WithBody() throws Exception {
        String validMessage = buildValidXmlMessageWithBody();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildValidDocumentWithBody();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals("Test body content", ctx.getPayload());
        }
    }

    @Test
    void testGetMessageContext_WithAllElements() throws Exception {
        String validMessage = buildCompleteXmlMessage();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildCompleteDocument();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertEquals(NDataFeedType.SI, ctx.getDataFeedType());
            assertEquals(NDataFeedSubType.SI, ctx.getDataFeedSubType());
            assertEquals(new BigDecimal("54321"), ctx.getTransactionId());
            assertEquals(new BigDecimal("88888"), ctx.getLogId());
            assertEquals("Complete body content", ctx.getPayload());
            assertEquals("propValue1", ctx.getProperty("property1"));
            assertEquals("propValue2", ctx.getProperty("property2"));
        }
    }

    @Test
    void testGetMessageContext_NoHeader() throws Exception {
        String validMessage = buildXmlMessageNoHeader();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentNoHeader();
            mockedUtil.when(() -> CMessageUtil.buildMessage(validMessage)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(validMessage);

            assertNotNull(ctx);
            assertNull(ctx.getDataFeedType());
            assertNull(ctx.getTransactionId());
        }
    }

    @Test
    void testGetMessageContext_InvalidMessage() {
        String invalidMessage = "invalid xml message";

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            mockedUtil.when(() -> CMessageUtil.buildMessage(invalidMessage))
                    .thenThrow(new EInvalidMessageException("Invalid XML"));

            assertThrows(EException.class, () -> CMessageContext.getMessageContext(invalidMessage));
        }
    }

    @Test
    void testGetMessageContext_ThrowableException() {
        String message = "test message";

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            mockedUtil.when(() -> CMessageUtil.buildMessage(message))
                    .thenThrow(new RuntimeException("Unexpected error"));

            EException exception = assertThrows(EException.class,
                () -> CMessageContext.getMessageContext(message));
            assertTrue(exception.getMessage().contains("Error occured while initializing context"));
        }
    }

    @Test
    void testGetMessageContext_OnlyDataFeedType() throws Exception {
        String message = buildXmlMessageOnlyDataFeedType();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentOnlyDataFeedType();
            mockedUtil.when(() -> CMessageUtil.buildMessage(message)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(message);

            assertNotNull(ctx);
            assertEquals(NDataFeedType.ALERT, ctx.getDataFeedType());
            assertNull(ctx.getTransactionId());
            assertNull(ctx.getDataFeedSubType());
        }
    }

    @Test
    void testGetMessageContext_OnlyTransactionId() throws Exception {
        String message = buildXmlMessageOnlyTransactionId();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentOnlyTransactionId();
            mockedUtil.when(() -> CMessageUtil.buildMessage(message)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(message);

            assertNotNull(ctx);
            assertNull(ctx.getDataFeedType());
            assertEquals(new BigDecimal("777"), ctx.getTransactionId());
        }
    }

    @Test
    void testGetMessageContext_EmptyProperties() throws Exception {
        String message = buildXmlMessageEmptyProperties();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentEmptyProperties();
            mockedUtil.when(() -> CMessageUtil.buildMessage(message)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(message);

            assertNotNull(ctx);
            assertTrue(ctx.getPropertiesMap().isEmpty());
        }
    }

    @Test
    void testGetMessageContext_NoBody() throws Exception {
        String message = buildXmlMessageNoBody();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentNoBody();
            mockedUtil.when(() -> CMessageUtil.buildMessage(message)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(message);

            assertNotNull(ctx);
            assertNull(ctx.getPayload());
        }
    }

    @Test
    void testGetMessageContext_EmptyBody() throws Exception {
        String message = buildXmlMessageEmptyBody();

        try (MockedStatic<CMessageUtil> mockedUtil = mockStatic(CMessageUtil.class)) {
            Document doc = buildDocumentEmptyBody();
            mockedUtil.when(() -> CMessageUtil.buildMessage(message)).thenReturn(doc);

            CMessageContext ctx = CMessageContext.getMessageContext(message);

            assertNotNull(ctx);
            assertEquals("", ctx.getPayload());
        }
    }

    // ==================== Helper Methods to Build Test Documents ====================

    private String buildValidXmlMessage() {
        return "<Root><Header><DataFeedType>BOOKING</DataFeedType><TransactionId>12345</TransactionId></Header></Root>";
    }

    private Document buildValidDocument() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element dataFeedType = new Element("DataFeedType");
        dataFeedType.setText("BOOKING");
        Element transactionId = new Element("TransactionId");
        transactionId.setText("12345");

        header.addContent(dataFeedType);
        header.addContent(transactionId);
        root.addContent(header);

        return new Document(root);
    }

    private String buildValidXmlMessageWithSubType() {
        return "<Root><Header><DataFeedType>BOOKING</DataFeedType><DataFeedSubType>BOOKING_CUSTOMER</DataFeedSubType></Header></Root>";
    }

    private Document buildValidDocumentWithSubType() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element dataFeedType = new Element("DataFeedType");
        dataFeedType.setText("BOOKING");
        Element dataFeedSubType = new Element("DataFeedSubType");
        dataFeedSubType.setText("BOOKING_CUSTOMER");

        header.addContent(dataFeedType);
        header.addContent(dataFeedSubType);
        root.addContent(header);

        return new Document(root);
    }

    private String buildValidXmlMessageWithLogId() {
        return "<Root><Header><LogId>99999</LogId></Header></Root>";
    }

    private Document buildValidDocumentWithLogId() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element logId = new Element("LogId");
        logId.setText("99999");

        header.addContent(logId);
        root.addContent(header);

        return new Document(root);
    }

    private String buildValidXmlMessageWithProperties() {
        return "<Root><Header><Properties><Property Type=\"prop1\">value1</Property><Property Type=\"prop2\">value2</Property></Properties></Header></Root>";
    }

    private Document buildValidDocumentWithProperties() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element properties = new Element("Properties");

        Element property1 = new Element("Property");
        property1.setAttribute("Type", "prop1");
        property1.setText("value1");

        Element property2 = new Element("Property");
        property2.setAttribute("Type", "prop2");
        property2.setText("value2");

        properties.addContent(property1);
        properties.addContent(property2);
        header.addContent(properties);
        root.addContent(header);

        return new Document(root);
    }

    private String buildValidXmlMessageWithBody() {
        return "<Root><Body>Test body content</Body></Root>";
    }

    private Document buildValidDocumentWithBody() {
        Element root = new Element("Root");
        Element body = new Element("Body");
        body.setText("Test body content");
        root.addContent(body);

        return new Document(root);
    }

    private String buildCompleteXmlMessage() {
        return "<Root><Header><DataFeedType>SI</DataFeedType><DataFeedSubType>SI</DataFeedSubType>" +
               "<TransactionId>54321</TransactionId><LogId>88888</LogId>" +
               "<Properties><Property Type=\"property1\">propValue1</Property>" +
               "<Property Type=\"property2\">propValue2</Property></Properties></Header>" +
               "<Body>Complete body content</Body></Root>";
    }

    private Document buildCompleteDocument() {
        Element root = new Element("Root");
        Element header = new Element("Header");

        Element dataFeedType = new Element("DataFeedType");
        dataFeedType.setText("SI");

        Element dataFeedSubType = new Element("DataFeedSubType");
        dataFeedSubType.setText("SI");

        Element transactionId = new Element("TransactionId");
        transactionId.setText("54321");

        Element logId = new Element("LogId");
        logId.setText("88888");

        Element properties = new Element("Properties");
        Element property1 = new Element("Property");
        property1.setAttribute("Type", "property1");
        property1.setText("propValue1");
        Element property2 = new Element("Property");
        property2.setAttribute("Type", "property2");
        property2.setText("propValue2");
        properties.addContent(property1);
        properties.addContent(property2);

        header.addContent(dataFeedType);
        header.addContent(dataFeedSubType);
        header.addContent(transactionId);
        header.addContent(logId);
        header.addContent(properties);

        Element body = new Element("Body");
        body.setText("Complete body content");

        root.addContent(header);
        root.addContent(body);

        return new Document(root);
    }

    private String buildXmlMessageNoHeader() {
        return "<Root><Body>Body without header</Body></Root>";
    }

    private Document buildDocumentNoHeader() {
        Element root = new Element("Root");
        Element body = new Element("Body");
        body.setText("Body without header");
        root.addContent(body);

        return new Document(root);
    }

    private String buildXmlMessageOnlyDataFeedType() {
        return "<Root><Header><DataFeedType>ALERT</DataFeedType></Header></Root>";
    }

    private Document buildDocumentOnlyDataFeedType() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element dataFeedType = new Element("DataFeedType");
        dataFeedType.setText("ALERT");

        header.addContent(dataFeedType);
        root.addContent(header);

        return new Document(root);
    }

    private String buildXmlMessageOnlyTransactionId() {
        return "<Root><Header><TransactionId>777</TransactionId></Header></Root>";
    }

    private Document buildDocumentOnlyTransactionId() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element transactionId = new Element("TransactionId");
        transactionId.setText("777");

        header.addContent(transactionId);
        root.addContent(header);

        return new Document(root);
    }

    private String buildXmlMessageEmptyProperties() {
        return "<Root><Header><Properties></Properties></Header></Root>";
    }

    private Document buildDocumentEmptyProperties() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element properties = new Element("Properties");

        header.addContent(properties);
        root.addContent(header);

        return new Document(root);
    }

    private String buildXmlMessageNoBody() {
        return "<Root><Header><DataFeedType>BOOKING</DataFeedType></Header></Root>";
    }

    private Document buildDocumentNoBody() {
        Element root = new Element("Root");
        Element header = new Element("Header");
        Element dataFeedType = new Element("DataFeedType");
        dataFeedType.setText("BOOKING");

        header.addContent(dataFeedType);
        root.addContent(header);

        return new Document(root);
    }

    private String buildXmlMessageEmptyBody() {
        return "<Root><Body></Body></Root>";
    }

    private Document buildDocumentEmptyBody() {
        Element root = new Element("Root");
        Element body = new Element("Body");
        body.setText("");
        root.addContent(body);

        return new Document(root);
    }
}

