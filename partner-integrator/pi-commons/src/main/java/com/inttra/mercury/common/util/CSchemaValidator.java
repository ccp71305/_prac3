package com.inttra.mercury.common.util;

import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Helper class for Schema Validation
 *
 * @author CAO WEI
 * @date 05.July.2010
 */
@Slf4j
public class CSchemaValidator {

    /*
     * Schema creation is expensive, so here cache the schema.
     * Base on my testing,
     * schema validation costs around 30-50 milliseconds.
     * By cache the schema it takes less than 1 milliseconds.
     */
    private static final ConcurrentMap<String, Schema> schemaCache = new ConcurrentHashMap<String, Schema>();

    /**
     * validate XML schema
     *
     * @param schemaLocation full path of schema location
     * @param xmlFile        full path of xml file to be validated
     * @throws SAXException if validation failed
     * @throws IOException
     */
    public static void validateXmlFile(String schemaLocation, String xmlFile) throws SAXException, IOException {

        Schema schema = getSchema(schemaLocation);
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new File(xmlFile)));
    }

    /**
     * Validate XML schema
     *
     * @param schemaLocation full path of schema location
     * @param contents       xml file contents (xml payload)
     * @throws SAXException
     * @throws IOException
     */
    public static void validateXmlString(String schemaLocation, String contents) throws SAXException, IOException {
        Schema schema = getSchema(schemaLocation);
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new StringReader(contents)));
    }

    public static void validateXmlString(String schemaLocation, Reader schemaReader, String contents) throws SAXException, IOException {
        Schema schema = getSchema(schemaLocation, schemaReader);
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new StringReader(contents)));
    }



    public static void validateXmlDOM(String schemaLocation, Node xmlNode) throws SAXException, IOException {
        /*Schema schema = getSchema(schemaLocation);
		Validator validator = schema.newValidator();
		validator.validate(new DOMSource(xmlNode));*/
		
		/*
		 * JBoss SOAP Implementation of Node is not compliance with JDK1.6 Node
		 * some of method is not supported.
		 * 
		 * Here have to convert the Node into String to do the validation which is 
		 * not effective.Base on current testing it takes 0-15 milliseconds to 
         * perform schema validation.Not a bad figure. 
		 * 
		 * Use node directly should be much faster.
		 * Later can try Sun Metro WS implementation.
		 */
        long s = System.currentTimeMillis();
        String payload = nodeToString(xmlNode);
		
		/*if (logger.isDebugEnabled()){
			logger.debug("Payload");
			logger.debug("****************************************************");
			logger.debug(payload);
			logger.debug("****************************************************");
		}*/

        validateXmlString(schemaLocation, payload);
        long e = System.currentTimeMillis();

        log.debug("schema validation takes " + (e - s) + " milliseconds ");

    }

    private static String nodeToString(Node node) {
        StringWriter sw = new StringWriter();
        try {
            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            t.transform(new DOMSource(node), new StreamResult(sw));
        } catch (TransformerException te) {
            System.out.println("nodeToString Transformer Exception");
        }
        return sw.toString();
    }
	
	/*
	 * =========================================================================
	 * Private Implementations
	 * =========================================================================
	 */

	private void method(String path){
        try {
            InputStream resourceAsStream = this.getClass().getClassLoader().getResourceAsStream(path);
            Reader reader = new InputStreamReader(resourceAsStream, "UTF-8");
            StreamSource ss = new StreamSource(reader);
        } catch (Exception ex){

        }
    }
    private static Schema getSchema(String schemaLocation) throws SAXException {
        String language = XMLConstants.W3C_XML_SCHEMA_NS_URI;
        SchemaFactory factory = SchemaFactory.newInstance(language);



        Schema schema = null;
        if (schemaCache.get(schemaLocation) == null) {
            StreamSource ss = new StreamSource(new File(schemaLocation));
            schema = factory.newSchema(ss);
            //Double check because multiple thread are expected
            if (schemaCache.get(schemaLocation) == null)
                schemaCache.put(schemaLocation, schema);

        } else {
            schema = schemaCache.get(schemaLocation);
        }

        return schema;
    }

    private static Schema getSchema(String schemaLocation, Reader schemaReader) throws SAXException {
        String language = XMLConstants.W3C_XML_SCHEMA_NS_URI;
        SchemaFactory factory = SchemaFactory.newInstance(language);

        Schema schema = null;
        if (schemaCache.get(schemaLocation) == null) {
            StreamSource ss = new StreamSource(schemaReader);
            schema = factory.newSchema(ss);
            //Double check because multiple thread are expected
            if (schemaCache.get(schemaLocation) == null)
                schemaCache.put(schemaLocation, schema);

        } else {
            schema = schemaCache.get(schemaLocation);
        }

        return schema;
    }

}
