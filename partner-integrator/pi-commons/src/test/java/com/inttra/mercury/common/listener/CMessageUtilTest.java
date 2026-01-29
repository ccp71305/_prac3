package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EInvalidMessageException;
import org.jdom.Document;
import org.jdom.Element;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CMessageUtilTest {

    @Test
    void buildMessage_WithValidXML_ShouldReturnDocument() throws EInvalidMessageException {
        // Arrange
        String validXml = "<root><element>value</element></root>";

        // Act
        Document document = CMessageUtil.buildMessage(validXml);

        // Assert
        assertNotNull(document);
        assertNotNull(document.getRootElement());
        assertEquals("root", document.getRootElement().getName());
        assertEquals("element", document.getRootElement().getChild("element").getName());
        assertEquals("value", document.getRootElement().getChild("element").getText());
    }

    @Test
    void buildMessage_WithComplexXML_ShouldParseCorrectly() throws EInvalidMessageException {
        // Arrange
        String complexXml = "<Message><Header><DataFeedType>SI</DataFeedType><TransactionId>12345</TransactionId></Header><Body>Test Body</Body></Message>";

        // Act
        Document document = CMessageUtil.buildMessage(complexXml);

        // Assert
        assertNotNull(document);
        Element root = document.getRootElement();
        assertEquals("Message", root.getName());
        
        Element header = root.getChild("Header");
        assertNotNull(header);
        assertEquals("SI", header.getChild("DataFeedType").getText());
        assertEquals("12345", header.getChild("TransactionId").getText());
        
        Element body = root.getChild("Body");
        assertNotNull(body);
        assertEquals("Test Body", body.getText());
    }

    @Test
    void buildMessage_WithXMLAttributes_ShouldParseAttributes() throws EInvalidMessageException {
        // Arrange
        String xmlWithAttributes = "<root id=\"123\" type=\"test\"><element attr=\"value\">text</element></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithAttributes);

        // Assert
        assertNotNull(document);
        Element root = document.getRootElement();
        assertEquals("123", root.getAttributeValue("id"));
        assertEquals("test", root.getAttributeValue("type"));
        assertEquals("value", root.getChild("element").getAttributeValue("attr"));
    }

    @Test
    void buildMessage_WithNestedElements_ShouldParseNesting() throws EInvalidMessageException {
        // Arrange
        String nestedXml = "<level1><level2><level3><level4>deepValue</level4></level3></level2></level1>";

        // Act
        Document document = CMessageUtil.buildMessage(nestedXml);

        // Assert
        assertNotNull(document);
        Element level1 = document.getRootElement();
        Element level2 = level1.getChild("level2");
        Element level3 = level2.getChild("level3");
        Element level4 = level3.getChild("level4");
        assertEquals("deepValue", level4.getText());
    }

    @Test
    void buildMessage_WithEmptyElements_ShouldHandleEmptyElements() throws EInvalidMessageException {
        // Arrange
        String xmlWithEmpty = "<root><empty/><another></another></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithEmpty);

        // Assert
        assertNotNull(document);
        Element root = document.getRootElement();
        assertNotNull(root.getChild("empty"));
        assertNotNull(root.getChild("another"));
        assertEquals("", root.getChild("empty").getText());
        assertEquals("", root.getChild("another").getText());
    }

    @Test
    void buildMessage_WithSpecialCharacters_ShouldHandleSpecialChars() throws EInvalidMessageException {
        // Arrange
        String xmlWithSpecialChars = "<root><element>&lt;test&gt; &amp; special</element></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithSpecialChars);

        // Assert
        assertNotNull(document);
        assertEquals("<test> & special", document.getRootElement().getChild("element").getText());
    }

    @Test
    void buildMessage_WithCDATA_ShouldParseCDATA() throws EInvalidMessageException {
        // Arrange
        String xmlWithCDATA = "<root><![CDATA[Some <data> with <tags>]]></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithCDATA);

        // Assert
        assertNotNull(document);
        assertEquals("Some <data> with <tags>", document.getRootElement().getText());
    }

    @Test
    void buildMessage_WithXMLDeclaration_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        String xmlWithDeclaration = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root><element>value</element></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithDeclaration);

        // Assert
        assertNotNull(document);
        assertEquals("root", document.getRootElement().getName());
        assertEquals("value", document.getRootElement().getChild("element").getText());
    }

    @Test
    void buildMessage_WithMultipleSiblings_ShouldParseAllSiblings() throws EInvalidMessageException {
        // Arrange
        String xmlWithSiblings = "<root><child1>value1</child1><child2>value2</child2><child3>value3</child3></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithSiblings);

        // Assert
        assertNotNull(document);
        Element root = document.getRootElement();
        assertEquals(3, root.getChildren().size());
        assertEquals("value1", root.getChild("child1").getText());
        assertEquals("value2", root.getChild("child2").getText());
        assertEquals("value3", root.getChild("child3").getText());
    }

    @Test
    void buildMessage_WithInvalidXML_ShouldThrowEInvalidMessageException() {
        // Arrange
        String invalidXml = "<root><unclosed>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(invalidXml);
        });

        assertNotNull(exception);
        assertNotNull(exception.getMessage());
    }

    @Test
    void buildMessage_WithMismatchedTags_ShouldThrowEInvalidMessageException() {
        // Arrange
        String mismatchedXml = "<root><element>value</wrong></root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(mismatchedXml);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithMultipleRootElements_ShouldThrowEInvalidMessageException() {
        // Arrange
        String multipleRoots = "<root1>value1</root1><root2>value2</root2>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(multipleRoots);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithEmptyString_ShouldThrowEInvalidMessageException() {
        // Arrange
        String emptyString = "";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(emptyString);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithWhitespaceOnly_ShouldThrowEInvalidMessageException() {
        // Arrange
        String whitespaceOnly = "   \n\t  ";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(whitespaceOnly);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithInvalidCharacters_ShouldThrowEInvalidMessageException() {
        // Arrange
        String invalidChars = "<root>Invalid & character not escaped</root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(invalidChars);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithUnclosedCDATA_ShouldThrowEInvalidMessageException() {
        // Arrange
        String unclosedCDATA = "<root><![CDATA[unclosed cdata</root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(unclosedCDATA);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithOnlyOpeningTag_ShouldThrowEInvalidMessageException() {
        // Arrange
        String onlyOpening = "<root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(onlyOpening);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithOnlyClosingTag_ShouldThrowEInvalidMessageException() {
        // Arrange
        String onlyClosing = "</root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(onlyClosing);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithPlainText_ShouldThrowEInvalidMessageException() {
        // Arrange
        String plainText = "This is not XML";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(plainText);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithInvalidAttributeSyntax_ShouldThrowEInvalidMessageException() {
        // Arrange
        String invalidAttr = "<root attr=noQuotes>value</root>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(invalidAttr);
        });

        assertNotNull(exception);
    }

    @Test
    void buildMessage_WithNamespace_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        String xmlWithNamespace = "<ns:root xmlns:ns=\"http://example.com\"><ns:element>value</ns:element></ns:root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithNamespace);

        // Assert
        assertNotNull(document);
        assertNotNull(document.getRootElement());
        assertEquals("root", document.getRootElement().getName());
    }

    @Test
    void buildMessage_WithComments_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        String xmlWithComments = "<root><!-- This is a comment --><element>value</element></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithComments);

        // Assert
        assertNotNull(document);
        assertEquals("root", document.getRootElement().getName());
        assertEquals("value", document.getRootElement().getChild("element").getText());
    }

    @Test
    void buildMessage_WithNumericContent_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        String xmlWithNumbers = "<root><number>12345</number><decimal>123.45</decimal></root>";

        // Act
        Document document = CMessageUtil.buildMessage(xmlWithNumbers);

        // Assert
        assertNotNull(document);
        assertEquals("12345", document.getRootElement().getChild("number").getText());
        assertEquals("123.45", document.getRootElement().getChild("decimal").getText());
    }

    @Test
    void buildMessage_ExceptionStackTrace_ShouldBePreserved() {
        // Arrange
        String invalidXml = "<root><unclosed>";

        // Act & Assert
        EInvalidMessageException exception = assertThrows(EInvalidMessageException.class, () -> {
            CMessageUtil.buildMessage(invalidXml);
        });

        assertNotNull(exception);
        assertNotNull(exception.getStackTrace());
        assertTrue(exception.getStackTrace().length > 0);
    }

    @Test
    void buildMessage_WithLargeXML_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        StringBuilder largeXml = new StringBuilder("<root>");
        for (int i = 0; i < 100; i++) {
            largeXml.append("<element").append(i).append(">value").append(i).append("</element").append(i).append(">");
        }
        largeXml.append("</root>");

        // Act
        Document document = CMessageUtil.buildMessage(largeXml.toString());

        // Assert
        assertNotNull(document);
        assertEquals(100, document.getRootElement().getChildren().size());
    }

    @Test
    void buildMessage_WithMixedContent_ShouldParseSuccessfully() throws EInvalidMessageException {
        // Arrange
        String mixedContent = "<root>Text before<element>value</element>Text after</root>";

        // Act
        Document document = CMessageUtil.buildMessage(mixedContent);

        // Assert
        assertNotNull(document);
        assertNotNull(document.getRootElement());
    }
}
