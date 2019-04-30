package com.inttra.mercury.sefeed.util;

import com.inttra.mercury.common.exception.EInvalidMessageException;
import lombok.extern.slf4j.Slf4j;
import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Set;

// TODO: Auto-generated Javadoc

/**
 * The Class CIntegratorUtil.
 */
@Slf4j
public class CIntegratorUtil {

    /**
     * The Constant _self.
     */
    private static final CIntegratorUtil _self = new CIntegratorUtil();

    // XML tags
    /**
     * The Constant ROOT_ELEMENT.
     */
    private static final String ROOT_ELEMENT = "IntegratorMessage";

    /**
     * The Constant HEADER_ELEMENT.
     */
    private static final String HEADER_ELEMENT = "Header";

    /**
     * The Constant BODY_ELEMENT.
     */
    private static final String BODY_ELEMENT = "Body";

    /**
     * The Constant PROPERTIES_ELEMENT.
     */
    private static final String PROPERTIES_ELEMENT = "Properties";

    /**
     * The Constant PROPERTY_ELEMENT.
     */
    private static final String PROPERTY_ELEMENT = "Property";

    /**
     * The Constant DATAFEED_TYPE_ELEMENT.
     */
    private static final String DATAFEED_TYPE_ELEMENT = "DataFeedType";

    /**
     * The Constant DATAFEED_SUB_TYPE_ELEMENT.
     */
    private static final String DATAFEED_SUB_TYPE_ELEMENT = "DataFeedSubType";

    /**
     * The Constant TRANSACTION_ID_ELEMENT.
     */
    private static final String TRANSACTION_ID_ELEMENT = "TransactionId";

    /**
     * The Constant TYPE_ATTRIBUTE.
     */
    private static final String TYPE_ATTRIBUTE = "Type";
    /**
     * The Constant LOG_ID_ELEMNT.
     */
    private static final String LOG_ID_ELEMNT = "LogId";

    private static final String EMPTY_STRING = "";

    /**
     * Instantiates a new c integrator util.
     */
    private CIntegratorUtil() {
    }

    /**
     * Gets the single instance of CIntegratorUtil.
     *
     * @return single instance of CIntegratorUtil
     */
    public static CIntegratorUtil getInstance() {
        return _self;
    }

    /**
     * Printable form of the stack trace
     *
     * @param e Throwable instance
     * @return StackTrace of the throwable as String
     */
    public static String getStackTrace(Throwable e) {

        String stackTrace = EMPTY_STRING;
        try {
            if (e != null) {
                StringWriter writer = new StringWriter();
                e.printStackTrace(new PrintWriter(writer));
                stackTrace = writer.toString();
            }
        } catch (Throwable t) {
            log.error("Exception in getting stacktrace" + t.getMessage());
        }
        return stackTrace;
    }

    /**
     * Builds the integrator xml.
     *
     * @param datafeedType    the datafeed type
     * @param datafeedSubType the datafeed sub type
     * @param transId         the trans id
     * @param props           the props
     * @param payload         the payload
     * @return the string
     * @throws EInvalidMessageException the e invalid message exception
     */
    public String buildIntegratorXML(String datafeedType, String datafeedSubType, String transId,
                                     HashMap<String, String> props, String payload) throws EInvalidMessageException {
        String integrator_message = null;
        try {
            Element root = new Element(ROOT_ELEMENT);
            root.addContent(createHeader(datafeedType, datafeedSubType, transId, props));
            root.addContent(createElement(BODY_ELEMENT, new CDATA(payload)));
            Document doc = new Document(root);
            XMLOutputter outputter = new XMLOutputter();
            integrator_message = outputter.outputString(doc);
        } catch (Exception e) {
            EInvalidMessageException invalidMessasge = new EInvalidMessageException(
                    "Integrator message constrction failed for transaction id : " + transId);
            invalidMessasge.setStackTrace(e.getStackTrace());
            throw invalidMessasge;
        }

        return integrator_message;

    }

    /**
     * Builds the integrator xml.
     *
     * @param datafeedType the datafeed type
     * @param transId      the trans id
     * @param props        the props
     * @param payload      the payload
     * @return the string
     * @throws EInvalidMessageException the e invalid message exception
     */
    public String buildIntegratorXML(String datafeedType, String transId, HashMap<String, String> props, String payload)
            throws EInvalidMessageException {
        return buildIntegratorXML(datafeedType, null, transId, props, payload);
    }

    /**
     * Creates the header.
     *
     * @param datafeedType    the datafeed type
     * @param datafeedSubType the datafeed sub type
     * @param transId         the trans id
     * @param props           the props
     * @return the element
     */
    private Element createHeader(String datafeedType, String datafeedSubType, String transId, HashMap<String, String> props) {

        Element header = new Element(HEADER_ELEMENT);
        header.addContent(createElement(DATAFEED_TYPE_ELEMENT, datafeedType));
        if (datafeedSubType != null)
            header.addContent(createElement(DATAFEED_SUB_TYPE_ELEMENT, datafeedSubType));
        header.addContent(createElement(TRANSACTION_ID_ELEMENT, transId));
        //header.addContent(createElement(LOG_ID_ELEMNT, iLogId));
        if (props != null)
            header.addContent(createProperties(props));
        return header;
    }

    /**
     * Creates the properties.
     *
     * @param props the props
     * @return the element
     */
    private Element createProperties(HashMap<String, String> props) {
        Element properties = new Element(PROPERTIES_ELEMENT);
        Set<Entry<String, String>> entry = props.entrySet();
        for (Entry<String, String> current : entry) {
            properties.addContent(createElement(PROPERTY_ELEMENT, TYPE_ATTRIBUTE, current.getKey(), current.getValue()));
        }
        return properties;
    }

    /**
     * Creates the element.
     *
     * @param name the name
     * @param text the text
     * @return the element
     */
    private Element createElement(String name, String text) {
        Element element = new Element(name);
        if (isNotEmpty(text))
            element.setText(text);
        return element;
    }

    /**
     * Creates the element.
     *
     * @param name      the name
     * @param attr      the attr
     * @param attrValue the attr value
     * @param text      the text
     * @return the element
     */
    private Element createElement(String name, String attr, String attrValue, String text) {
        Element element = new Element(name);
        element.setAttribute(attr, attrValue);
        element.setText(text);
        return element;
    }

    /**
     * Creates the element.
     *
     * @param name  the name
     * @param cdata the cdata
     * @return the element
     */
    private Element createElement(String name, CDATA cdata) {
        Element element = new Element(name);
        if (cdata != null)
            element.addContent(cdata);
        return element;
    }

    /**
     * Checks if is not empty.
     *
     * @param input the input
     * @return true, if is not empty
     */
    private boolean isNotEmpty(String input) {
        return (null != input) && !input.isEmpty();
    }
}
