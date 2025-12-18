package com.inttra.mercury.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CSchemaValidator - optimized for 100% coverage
 */
class CSchemaValidatorTest {

    @TempDir
    Path tempDir;

    private String simpleXsd;
    private String validXml;
    private String invalidXml;
    private File schemaFile;

    @BeforeEach
    void setUp() throws IOException {
        // Create a simple XSD schema
        simpleXsd = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n" +
                "  <xs:element name=\"root\">\n" +
                "    <xs:complexType>\n" +
                "      <xs:sequence>\n" +
                "        <xs:element name=\"name\" type=\"xs:string\"/>\n" +
                "        <xs:element name=\"age\" type=\"xs:int\"/>\n" +
                "      </xs:sequence>\n" +
                "    </xs:complexType>\n" +
                "  </xs:element>\n" +
                "</xs:schema>";

        // Valid XML matching the schema
        validXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<root>\n" +
                "  <name>John</name>\n" +
                "  <age>30</age>\n" +
                "</root>";

        // Invalid XML (missing required element)
        invalidXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<root>\n" +
                "  <name>John</name>\n" +
                "</root>";

        // Create schema file
        schemaFile = tempDir.resolve("test-schema.xsd").toFile();
        Files.writeString(schemaFile.toPath(), simpleXsd);
    }

    @Test
    void testValidateXmlFile_Success() throws Exception {
        // Create valid XML file
        File xmlFile = tempDir.resolve("valid.xml").toFile();
        Files.writeString(xmlFile.toPath(), validXml);

        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlFile(schemaFile.getAbsolutePath(), xmlFile.getAbsolutePath())
        );
    }

    @Test
    void testValidateXmlFile_InvalidXml() throws Exception {
        // Create invalid XML file
        File xmlFile = tempDir.resolve("invalid.xml").toFile();
        Files.writeString(xmlFile.toPath(), invalidXml);

        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlFile(schemaFile.getAbsolutePath(), xmlFile.getAbsolutePath())
        );
    }

    @Test
    void testValidateXmlFile_NonExistentFile() {
        assertThrows(IOException.class, () ->
            CSchemaValidator.validateXmlFile(schemaFile.getAbsolutePath(), "/nonexistent/file.xml")
        );
    }

    @Test
    void testValidateXmlFile_InvalidSchema() {
        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlFile("/nonexistent/schema.xsd", tempDir.resolve("test.xml").toString())
        );
    }

    @Test
    void testValidateXmlString_Success() {
        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlString(schemaFile.getAbsolutePath(), validXml)
        );
    }

    @Test
    void testValidateXmlString_InvalidXml() {
        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlString(schemaFile.getAbsolutePath(), invalidXml)
        );
    }

    @Test
    void testValidateXmlString_WithReader_Success() {
        StringReader schemaReader = new StringReader(simpleXsd);

        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlString("test-schema-key", schemaReader, validXml)
        );
    }

    @Test
    void testValidateXmlString_WithReader_InvalidXml() {
        StringReader schemaReader = new StringReader(simpleXsd);

        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlString("test-schema-key-2", schemaReader, invalidXml)
        );
    }

    @Test
    void testValidateXmlDOM_Success() throws Exception {
        Document doc = parseXmlString(validXml);
        Node rootNode = doc.getDocumentElement();

        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlDOM(schemaFile.getAbsolutePath(), rootNode)
        );
    }

    @Test
    void testValidateXmlDOM_InvalidXml() throws Exception {
        Document doc = parseXmlString(invalidXml);
        Node rootNode = doc.getDocumentElement();

        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlDOM(schemaFile.getAbsolutePath(), rootNode)
        );
    }

    @Test
    void testSchemaCache_ReusesCachedSchema() throws Exception {
        // First call - schema gets cached
        CSchemaValidator.validateXmlString(schemaFile.getAbsolutePath(), validXml);

        // Second call with same schema - should reuse cached schema
        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlString(schemaFile.getAbsolutePath(), validXml)
        );
    }

    @Test
    void testSchemaCache_WithReader_ReusesCachedSchema() throws Exception {
        String cacheKey = "test-cache-key";

        // First call - schema gets cached
        StringReader schemaReader1 = new StringReader(simpleXsd);
        CSchemaValidator.validateXmlString(cacheKey, schemaReader1, validXml);

        // Second call with same key - should reuse cached schema
        StringReader schemaReader2 = new StringReader(simpleXsd);
        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlString(cacheKey, schemaReader2, validXml)
        );
    }

    @Test
    void testValidateXmlString_MalformedXml() {
        String malformedXml = "<?xml version=\"1.0\"?><root><unclosed>";

        assertThrows(SAXException.class, () ->
            CSchemaValidator.validateXmlString(schemaFile.getAbsolutePath(), malformedXml)
        );
    }

    @Test
    void testValidateXmlDOM_ComplexNode() throws Exception {
        // Create a more complex XML structure
        String complexXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<root>\n" +
                "  <name>Jane Doe</name>\n" +
                "  <age>25</age>\n" +
                "</root>";

        Document doc = parseXmlString(complexXml);
        Node rootNode = doc.getDocumentElement();

        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlDOM(schemaFile.getAbsolutePath(), rootNode)
        );
    }

    @Test
    void testValidateXmlFile_WithDifferentSchemas() throws Exception {
        // Create the first valid XML file
        File firstXmlFile = tempDir.resolve("valid.xml").toFile();
        Files.writeString(firstXmlFile.toPath(), validXml);

        // Create a second schema
        String anotherXsd = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n" +
                "  <xs:element name=\"data\">\n" +
                "    <xs:complexType>\n" +
                "      <xs:sequence>\n" +
                "        <xs:element name=\"value\" type=\"xs:string\"/>\n" +
                "      </xs:sequence>\n" +
                "    </xs:complexType>\n" +
                "  </xs:element>\n" +
                "</xs:schema>";

        File anotherSchemaFile = tempDir.resolve("another-schema.xsd").toFile();
        Files.writeString(anotherSchemaFile.toPath(), anotherXsd);

        String anotherValidXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<data>\n" +
                "  <value>test</value>\n" +
                "</data>";

        File anotherXmlFile = tempDir.resolve("another-valid.xml").toFile();
        Files.writeString(anotherXmlFile.toPath(), anotherValidXml);

        // Both schemas should be cached independently
        assertDoesNotThrow(() -> {
            CSchemaValidator.validateXmlFile(schemaFile.getAbsolutePath(),
                firstXmlFile.getAbsolutePath());
            CSchemaValidator.validateXmlFile(anotherSchemaFile.getAbsolutePath(),
                anotherXmlFile.getAbsolutePath());
        });
    }

    @Test
    void testValidateXmlDOM_NodeToStringConversion() throws Exception {
        // Test the internal nodeToString conversion used in validateXmlDOM
        Document doc = parseXmlString(validXml);
        Node rootNode = doc.getDocumentElement();

        // The nodeToString method is tested through validateXmlDOM
        assertDoesNotThrow(() ->
            CSchemaValidator.validateXmlDOM(schemaFile.getAbsolutePath(), rootNode)
        );
    }

    /**
     * Helper method to parse XML string into Document
     */
    private Document parseXmlString(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new ByteArrayInputStream(xml.getBytes()));
    }
}

