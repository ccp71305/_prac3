/*
 * @author rvk002
 */
package com.inttra.mercury.common.util;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.EInvalidMessageException;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.listener.CMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.jdom.Document;
import org.jdom.Element;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

//import com.inttra.common.log.CLogFactory;
//import com.inttra.common.log.Ilog;
//import com.inttra.mercury.common.exception.ERuntime.EInvalidMessageException;

/**
 * The Class CMessageContext.
 */
@Slf4j
public class CMessageContext {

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
     * The Constant DATAFEED_TYPE_ELEMENT.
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

    /**
     * The _datafeed type.
     */
    private NDataFeedType _dataFeedType = null;
    /**
     * The _datafeed type.
     */
    private NDataFeedSubType _dataFeedSubType = null;
    /**
     * The _transaction id.
     */
    private BigDecimal _transactionId = null;

    /**
     * The _properties map.
     */
    private HashMap<String, String> _propertiesMap = new HashMap<String, String>();

    /**
     * The _payload.
     */
    private String _payload = null;

    /**
     * The _partner payload.
     */
    private String _partnerPayload = null;


    private Object _partnerObject = null;

    /**
     * The _xml doc.
     */
    private Document _xmlDoc = null;

    /**
     * The log id.
     */
    private BigDecimal logId;


    /**
     * The validate schema.
     */
    private boolean validateSchema;

    /**
     * The validate schema for ftp router.
     */
    private boolean validateSchemaForFTPRouter;

    /**
     * Instantiates a new c message context.
     */
    public CMessageContext() {

    }

    /**
     * Gets the message context.
     *
     * @param message the message
     * @return the message context
     * @throws Exception the exception
     */
    public static CMessageContext getMessageContext(String message) throws EException {
        log.debug("[Method Entry] [getMessageContext]");
        CMessageContext ctx = new CMessageContext();
        try {
            ctx.initializeMessageContext(message);
        } catch (EException e) {
            throw new EException("Error occured while initializing context", e);

        }
        log.debug("[Method Exit] [getMessageContext]");
        return ctx;
    }

    /**
     * Gets the datafeed type.
     *
     * @return the datafeed type
     */
    public NDataFeedType getDataFeedType() {
        return _dataFeedType;
    }

    /**
     * Sets the datafeed type.
     *
     * @param datafeedType the new datafeed type
     */
    public void setDataFeedType(NDataFeedType datafeedType) {
        _dataFeedType = datafeedType;
    }

    /**
     * Gets the transaction id.
     *
     * @return the transaction id
     */
    public BigDecimal getTransactionId() {
        return _transactionId;
    }

    /**
     * Sets the transaction id.
     *
     * @param transactionId the new transaction id
     */
    public void setTransactionId(BigDecimal transactionId) {
        _transactionId = transactionId;
    }

    /**
     * Gets the properties map.
     *
     * @return the properties map
     */
    public HashMap<String, String> getPropertiesMap() {
        return _propertiesMap;
    }

    /**
     * Sets the properties map.
     *
     * @param propertiesMap the properties map
     */
    public void setPropertiesMap(HashMap<String, String> propertiesMap) {
        _propertiesMap = propertiesMap;
    }

    /**
     * Gets the xml doc.
     *
     * @return the xml doc
     */
    public Document getXmlDoc() {
        return _xmlDoc;
    }

    /**
     * Sets the xml doc.
     *
     * @param xmlDoc the new xml doc
     */
    public void setXmlDoc(Document xmlDoc) {
        _xmlDoc = xmlDoc;
    }

    /**
     * Gets the property.
     *
     * @param name the name
     * @return the property
     */
    public String getProperty(String name) {
        return _propertiesMap.get(name);
    }

    /**
     * Gets the body.
     *
     * @return the body
     */
    private void setBody() {
        log.debug("[Method Entry] [setBody]");
        if (_xmlDoc.getRootElement().getChild(BODY_ELEMENT) != null)
            _payload = _xmlDoc.getRootElement().getChild(BODY_ELEMENT).getValue();
        log.debug("[Method Exit] [setBody]");
    }

    /**
     * Initialize message context.
     *
     * @param message the message
     * @throws EException the e exception
     */
    private void initializeMessageContext(String message) throws EException {
        log.debug("[Method Entry] [initializeMessageContext]");
        Document doc = null;

        try {
            doc = CMessageUtil.buildMessage(message);
            setHeaders(doc);
            setBody();
        } catch (Throwable e) {
            log.error(" Exception while building Document in parsing wrapper", e);
            EInvalidMessageException invalidMessageException = new EInvalidMessageException("JDOM Exception while building Document in parsing wrapper");
            invalidMessageException.setStackTrace(e.getStackTrace());
            throw invalidMessageException;
        }
        log.debug("[Method Exit] [initializeMessageContext]");
    }

    /**
     * Sets the headers.
     *
     * @param doc the new headers
     * @throws EException
     */
    private void setHeaders(Document doc) throws EException {

        log.debug("[Method Entry] [setHeaders]");
        Element root;

        this.setXmlDoc(doc);
        root = doc.getRootElement();
        Element header = root.getChild(HEADER_ELEMENT);
        if (header != null) {

            Element dataFeedTypeElement = header.getChild(DATAFEED_TYPE_ELEMENT);
            Element trnElement = header.getChild(TRANSACTION_ID_ELEMENT);
            Element prptyElement = header.getChild(PROPERTIES_ELEMENT);
            Element dataFeedSubElmnt = header.getChild(DATAFEED_SUB_TYPE_ELEMENT);
            Element logIdElmnt = header.getChild(LOG_ID_ELEMNT);

            if (dataFeedTypeElement != null) {
                String dataFeedTypeStr = dataFeedTypeElement.getValue();
                NDataFeedType dataFeedType = NDataFeedType.resolve(dataFeedTypeStr);
                this.setDataFeedType(dataFeedType);
            }

            if (dataFeedSubElmnt != null) {
                String dataFeedSubTypeStr = dataFeedSubElmnt.getValue();
                NDataFeedSubType dataFeedSubType = NDataFeedSubType.resolve(dataFeedSubTypeStr);
                this.setDataFeedSubType(dataFeedSubType);
            }

            if (trnElement != null) {

                BigDecimal trnId = new BigDecimal(trnElement.getValue());
                this.setTransactionId(trnId);
            }
            if (logIdElmnt != null) {
                BigDecimal logId = new BigDecimal(logIdElmnt.getValue());
                this.logId = logId;
            }
            if (prptyElement != null) {
                @SuppressWarnings("unchecked")
                List<Element> properties = prptyElement.getChildren(PROPERTY_ELEMENT);
                HashMap<String, String> props = this.getPropertiesMap();

                for (Element property : properties) {
                    props.put(property.getAttributeValue(TYPE_ATTRIBUTE), property.getValue());
                }
            }

        }
        log.debug("[Method Exit] [setHeaders]");
    }


    /**
     * Gets the _payload.
     *
     * @return the _payload
     */
    public String getPayload() {
        return _payload;
    }

    /**
     * Sets the _payload.
     *
     * @param _payload the _payload to set
     */
    public void setPayload(String _payload) {
        this._payload = _payload;
    }

    /**
     * Gets the _partner payload.
     *
     * @return the _partnerPayload
     */
    public String getPartnerPayload() {
        return _partnerPayload;
    }

    /**
     * Sets the _partner payload.
     *
     * @param _partnerPayload the _partnerPayload to set
     */
    public void setPartnerPayload(String _partnerPayload) {
        this._partnerPayload = _partnerPayload;
    }

    /**
     * @return the _dataFeedSubType
     */
    public NDataFeedSubType getDataFeedSubType() {
        return _dataFeedSubType;
    }

    /**
     * @param _dataFeedSubType the _dataFeedSubType to set
     */
    public void setDataFeedSubType(NDataFeedSubType _dataFeedSubType) {
        this._dataFeedSubType = _dataFeedSubType;
    }

    /**
     * @return the logId
     */
    public BigDecimal getLogId() {
        return logId;
    }

    /**
     * @return the validateSchema
     */
    public boolean isValidateSchema() {
        return validateSchema;
    }

    /**
     * @param validateSchema the validateSchema to set
     */
    public void setValidateSchema(boolean validateSchema) {
        this.validateSchema = validateSchema;
    }

    /**
     * Checks if is validate schema for ftp router.
     *
     * @return true, if is validate schema for ftp router
     */
    public boolean isValidateSchemaForFTPRouter() {

        return validateSchemaForFTPRouter;
    }

    /**
     * Sets the validate schema for ftp router.
     *
     * @param validateSchemaForFTPRouter the new validate schema for ftp router
     */
    public void setValidateSchemaForFTPRouter(boolean validateSchemaForFTPRouter) {

        this.validateSchemaForFTPRouter = validateSchemaForFTPRouter;
    }

    public Object getPartnerObject() {
        return _partnerObject;
    }

    public void setPartnerObject(Object _partnerObject) {
        this._partnerObject = _partnerObject;
    }
}
