/*
 * @author rvk002
 */
package com.inttra.mercury.common.listener;

import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.exception.ESchemaValidationException;
import com.inttra.mercury.common.exception.EStagingException;
import com.inttra.mercury.common.exception.ETransformPayloadException;
import com.inttra.mercury.common.ilog.CILogContext;
import com.inttra.mercury.common.ilog.CILogErrorCodes;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.ilog.NIEventType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.util.CSchemaValidator;
import lombok.extern.slf4j.Slf4j;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.HashMap;

/**
 * The Class CPartnerIntegratorListner.
 *
 * @author rvk002
 */

@Slf4j
public abstract class CPartnerIntegratorListener {


    public final void processMessage(String message, HashMap<String, Object> jmsParamMap) throws EException {
        log.debug("[Method Entry][processMessage]");
        log.debug("[MESSAGE] " + message);

        // Initializing Log Context & message Context

        CILogContext icx = null;
        CMessageContext messageContext = null;
        try {
            /*
             * 1LOG context initialization
			 */
            icx = CILogContext.getInstance();
            /*
			 * 1. Message received(EXTRACT_READ) event is logged after message
			 * wrapper parsing/creating message context
			 */
            messageContext = readMessage(message, icx);
			/*
			 * Transforming the message to partner payload
			 */
            messageContext = transformMessage(icx, messageContext);
			/*
             * Stage the message for FTP routing to partners
             */
            //if (isFTPRoutingEnabled()) {
            //  stageMessageForFTPRouting(icx, messageContext);
            //}
            //else{
            //  log.warn("Partner FTP Routing Disabled.");
            //}
			/*
			 * Stage the message for routing to partners
			 */
            stageMessage(icx, messageContext);
        } catch (ERuntime.EInvalidMessageException e) {
            log.error("Exception occured in Partner integrator " + e.getMessage());
            String[] errorKeyValuePair = new String[]{"feedType", messageContext.getDataFeedType().toString(), "stackTrace",
                    CIntegratorUtil.getStackTrace(e)};
            icx.endEventWithError(CILogErrorCodes.ERROR_IN_PAYLOAD_PARSING, errorKeyValuePair);
            throw e;
        } catch (EStagingException e) {
            log.error("Exception occured in Partner integrator " + e.getMessage());
            String[] errorKeyValuePair = new String[]{"feedType", messageContext.getDataFeedType().toString(), "stackTrace",
                    CIntegratorUtil.getStackTrace(e)};
            icx.endEventWithError(CILogErrorCodes.PARTNER_PAYLOAD_NOT_SENT_TO_STAGING_QUEUE, errorKeyValuePair);
            throw e;
        } catch (ESchemaValidationException e) {
            log.error("Exception occured in Partner integrator " + e.getMessage());
            handleException(icx, messageContext, e, CILogErrorCodes.ERROR_IN_SCHEMA_VALIDATION);
        } catch (EDataSupplementationException e) {
            handleException(icx, messageContext, e, CILogErrorCodes.ERROR_IN_DATA_SUPPLIMENTATION);
        } catch (ETransformPayloadException e) {
            log.error("Exception occured in Partner integrator " + e.getMessage());
            handleException(icx, messageContext, e, CILogErrorCodes.ERROR_CREATING_PARTNER_PAYLOAD);
        } catch (Throwable e) {
            e.printStackTrace();
            log.error("Exception occured in Partner integrator " + e.getMessage());
            handleException(icx, messageContext, e, CILogErrorCodes.UNEXPECTED_EXCEPTION_IN_MDB);
        } finally {
            // Save logging data to DB
            //icx.flush();
        }
        log.debug("[Method Exit][processMessage]");
    }

    /**
     * Handle exception.
     *
     * @param icx            the icx
     * @param messageContext the message context
     * @param e              the e
     * @param errorCode      the error code
     */
    private void handleException(CILogContext icx, CMessageContext messageContext, Throwable e, BigDecimal errorCode) {
        String[] errorKeyValuePair = new String[]{"feedType", messageContext.getDataFeedType().toString(), "stackTrace",
                e.getMessage() + CIntegratorUtil.getStackTrace(e)};
        icx.endEventWithError(errorCode, errorKeyValuePair);
    }

    /**
     * Read message.
     *
     * @param message the message
     * @param icx     the icx
     * @return the c message context
     * @throws EException the e exception
     */
    private CMessageContext readMessage(String message, CILogContext icx) throws EException {
        log.debug("[Method Entry][readMessage]");

        CMessageContext messageContext;
        //icx.startEvent(NIEventType.EXTRACT_READ); JPV
        // Message context initialization
        messageContext = CMessageContext.getMessageContext(message);
        //messageContext.setValidateSchema((!suppressSchemaValidation())); JPV
//        messageContext.setValidateSchema((true));
//		messageContext.setValidateSchemaForFTPRouter((!ftpRouterSuppressSchemaValidation())); JPV
        populateMessageDetails(messageContext, icx);
		/*
		 *
		 * 2. Archive the message Message archiving can be moved to feed handler
		 * as it is data feed type dependent, But original message is not
		 * available in feed handler .
		 */
        archiveMessage(message, icx, messageContext);
        //icx.endEvent();
        // Flushing the initial message events
        //icx.flush();
        log.debug("[Method Exit][readMessage]");
        return messageContext;
    }

    /**
     * Stage message.
     *
     * @param icx            the icx
     * @param messageContext the message context
     * @throws EException the e exception
     */
    private void stageMessage(CILogContext icx, CMessageContext messageContext) throws EException {
        String partnerMsg;

        //icx.startEvent(NIEventType.EXTRACT_STAGED);
        partnerMsg = messageContext.getPartnerPayload();
        // Validating the schema if suppress schema validation is false
        if (messageContext.isValidateSchema()) {
            //validateSchema(partnerMsg, icx);
        } else {
            log.warn("Schema Validation is Suppressed");
        }
        log.info("Partner Message ->" + partnerMsg);
        //sendToStagingQueue(messageContext.getPartnerPayload(), icx);
        //icx.endEvent();
    }

    /**
     * Send the Partner Payload to the Partner FTP Router MQ. If it fails the
     * method will send the same payload to the Error MQ.
     *
     * @param icx
     * @param messageContext
     */
    private void stageMessageForFTPRouting(CILogContext icx, CMessageContext messageContext) {

        String partnerMsg;
        try {
            icx.startEvent(NIEventType.EXTRACT_STAGE_FTP);

            partnerMsg = messageContext.getPartnerPayload();
            // Validating the schema if suppress schema validation is false
            if (messageContext.isValidateSchemaForFTPRouter()) {
                validateSchemaForFTPRouter(partnerMsg, icx);
            } else {
                log.warn("Schema Validation is Suppressed");
            }
            sendToFTPRouterStagingQueue(messageContext.getPartnerPayload(), icx);
            log.debug("########################    PAYLOAD SENT TO FTP ROUTER    ####################################"
                    + " \n============================================================================================== \n"
                    + partnerMsg);
            icx.endEvent();
        } catch (EStagingException e) {
            log.error("Exception occured while sending message payload to Partner FTP Router MQ " + e.getMessage());
            String[] errorKeyValuePair =
                    new String[]{"feedType", messageContext.getDataFeedType().toString(), "stackTrace",
                            CIntegratorUtil.getStackTrace(e)};
            // Send to Partner FTP Router Error MQ
            sendToFTPRouterErrorQueue(messageContext.getPartnerPayload());
            icx.endEventWithError(CILogErrorCodes.PARTNER_PAYLOAD_NOT_SENT_TO_FTP_ROUTER_STAGING_QUEUE,
                    errorKeyValuePair);
        } catch (ESchemaValidationException e) {
            log.error("Exception occured while sending message payload to Partner FTP Router MQ " + e.getMessage());
            handleException(icx, messageContext, e, CILogErrorCodes.ERROR_IN_SCHEMA_VALIDATION_FTP_ROUTER);
        } catch (Throwable e) {
            log.error("An unexpected Exception occured while sending message payload to Partner FTP Router MQ " + e.getMessage());
            handleException(icx, messageContext, e, CILogErrorCodes.PARTNER_PAYLOAD_NOT_SENT_TO_FTP_ROUTER_STAGING_QUEUE);
        }
    }

    /**
     * Send the Partner Payload to the MQ for Partner FTP Router.
     */
    protected void sendToFTPRouterStagingQueue(String partnerPayload, CILogContext icx) throws EException {
/*
        log.debug("[Method Entry][sendToFTPRouterStagingQueue]");
        
        // Declarations
        CSenderMom mom = CSenderMom.getInstance();
        CParams params = new CMapParams();
        byte[] bytePayload = null;
        try {
            // send to staging queue
            if (partnerPayload != null) {
                bytePayload = partnerPayload.getBytes();
                if (getFTPRouterQName() != null) {
                    mom.init(getFTPRouterQCF(), getFTPRouterQName());
                }
                else {
                    throw new EJMS("Connection factory JNDI for router queue is not specified");
                }
                mom.send(bytePayload, params);
            }
            log.debug("Partner Message put into FTP Router queue [queue JNDI=" + getFTPRouterQName() + "]");
        } catch (Throwable e) {
            //icx.setArchive(partnerPayload);
            EStagingException stagingException =
                    new EStagingException("UnExpected Exception while sending the message to FTP Router MQ: \n"
                            + e.getMessage());
            stagingException.setStackTrace(e.getStackTrace());
            throw stagingException;
        }
        log.debug("[Method Exit][sendToFTPRouterStagingQueue]");
 */
    }

    /**
     * Send the Partner Payload to the Error MQ for Partner FTP Router.
     */
    protected void sendToFTPRouterErrorQueue(String partnerPayload) {
/*
        log.debug("[Method Entry][sendToFTPRouterErrorQueue]");
        
        // Declarations
        CSenderMom mom = CSenderMom.getInstance();
        CParams params = new CMapParams();
        byte[] bytePayload = null;
        try {
            // send to staging queue
            if (partnerPayload != null) {
                bytePayload = partnerPayload.getBytes();
                if (getFTPRouterBOQName() != null) {
                    mom.init(getFTPRouterBOQCF(), getFTPRouterBOQName());
                }
                else {
                    throw new EJMS("Connection factory JNDI for router queue is not specified");
                }
                mom.send(bytePayload, params);
            }
            log.debug("Partner Message put into FTP Router Error Queue [queue JNDI=" + getFTPRouterBOQName() + "]");
        } catch (Throwable e) {
            log.warn("Partner Message failed to put into FTP Router Error Queue [queue JNDI="
                    + getFTPRouterBOQName() + "]");
        }
        log.debug("[Method Exit][sendToFTPRouterErrorQueue]");
  */
    }

    /**
     * Transform message.
     *
     * @param icx            the icx
     * @param messageContext the message context
     * @return the c message context
     * @throws EException the e exception
     */
    private CMessageContext transformMessage(CILogContext icx, CMessageContext messageContext) throws EException {

        log.debug("[Method Entry][transformMessage]");

        //icx.startEvent(NIEventType.EXTRACT_TRANSFORMED);
        // create Partner payload
        messageContext = process(messageContext, icx);

        //icx.endEvent();
        log.debug("[Method Exit][transformMessage]");
        return messageContext;
    }

    /**
     * Validate schema.
     *
     * @param partnerXml the kewill si export xml
     * @param icx        the icx
     * @throws ESchemaValidationException the e schema validation exception
     */
    private void validateSchema(String partnerXml, CILogContext icx) throws ESchemaValidationException {
        log.debug("[Method Entry][validateSchema]");
        try {
            //String rootPath = CModule.getServerRoot(); JPV
            String schemaPath = "schema/BookingRequest.xsd";
            InputStream resourceAsStream = this.getClass().getClassLoader().getResourceAsStream(schemaPath);
            Reader reader = new InputStreamReader(resourceAsStream, "UTF-8");

            log.debug("schemaFullPath" + schemaPath);
            CSchemaValidator.validateXmlString(schemaPath, reader, partnerXml);

        } catch (SAXException e) {
            icx.setArchive(partnerXml);
            log.error("SaxParser Exception while validating schema ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException(
                    "SaxParser Exception while validating schema " + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());
            throw schemaValidationException;
        } catch (IOException e) {
            icx.setArchive(partnerXml);
            log.error("I/O Exception while validating schema  ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException("I/O Exception while validating schema "
                    + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());

            throw schemaValidationException;
        } catch (Throwable e) {
            icx.setArchive(partnerXml);
            log.error("UnExpected Exception while validating schema ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException(
                    "UnExpected Exception while validating schema " + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());

            throw schemaValidationException;
        }
        log.debug("[Method Exit][validateSchema]");
    }

    /**
     * Validate schema.
     *
     * @param partnerXml the kewill si export xml
     * @param icx        the icx
     * @throws ESchemaValidationException the e schema validation exception
     */
    private void validateSchemaForFTPRouter(String partnerXml, CILogContext icx) throws ESchemaValidationException {
        log.debug("[Method Entry][validateSchema]");
        try {
            //String rootPath = CModule.getServerRoot(); JPV
            String rootPath = null;
            String schemaFullPath = rootPath + File.separator + getSchemaPath();
            log.debug("schemaFullPath" + schemaFullPath);
            CSchemaValidator.validateXmlString(schemaFullPath, partnerXml);

        } catch (SAXException e) {
            //icx.setArchive(partnerXml);
            log.error("SaxParser Exception while validating schema ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException(
                    "SaxParser Exception while validating schema " + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());
            throw schemaValidationException;
        } catch (IOException e) {
            //icx.setArchive(partnerXml);
            log.error("I/O Exception while validating schema  ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException("I/O Exception while validating schema "
                    + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());

            throw schemaValidationException;
        } catch (Throwable e) {
            icx.setArchive(partnerXml);
            log.error("UnExpected Exception while validating schema ", e);
            ESchemaValidationException schemaValidationException = new ESchemaValidationException(
                    "UnExpected Exception while validating schema " + e.getMessage());
            schemaValidationException.setStackTrace(e.getStackTrace());

            throw schemaValidationException;
        }
        log.debug("[Method Exit][validateSchema]");
    }


    /**
     * Archive message happens only if the message is of Booking or SI.
     *
     * @param message        the message
     * @param icx            the icx
     * @param messageContext the message context
     */
    private void archiveMessage(String message, CILogContext icx, CMessageContext messageContext) {
        log.debug("[Method Entry][archiveMessage]");
        NDataFeedType dataFeedType = messageContext.getDataFeedType();

        if (dataFeedType.equals(NDataFeedType.BOOKING) || dataFeedType.equals(NDataFeedType.SI)) {
            //icx.setArchive(message);

        }
        log.debug("[Method Exit][archiveMessage]");
    }

    /**
     * Process.
     *
     * @param messageContext the message context
     * @param icx            the icx
     * @return the c message context
     * @throws EException the e exception
     */
    protected abstract CMessageContext process(CMessageContext messageContext, CILogContext icx) throws EException;

    /**
     * Send to partner.
     *
     * @param partnerPayload the partner payload
     * @param icx            the icx
     * @throws EException the e exception
     */
    protected void sendToStagingQueue(String partnerPayload, CILogContext icx) throws EException {
		/*
		log.debug("[Method Entry][sendToStagingQueue]");
		try
		{

			// Declarations
			CSenderMom mom = CSenderMom.getInstance();
			BigDecimal iLogId = icx.getLog().getILogId();
			CParams params = new CMapParams();
			byte[] bytePayload = null;

			// send to staging queue
			if (partnerPayload != null)
			{
				bytePayload = partnerPayload.getBytes();
				if (iLogId != null)
				{
					// params.setString(IConstants.JMS_PARAM_ILOG_ID,
					// iLogId.toString());
				}
				if (getRouterQName() != null)
				{
					mom.init(getRouterQCF(), getRouterQName());
				}
				else
				{
					throw new EJMS("Connection factory JNDI for router queue is not specified");
				}

				mom.send(bytePayload, params);
			}

			log.debug("Partner Message put into router queue [queue JNDI=" + getRouterQName() + "]");
		}
		catch (Throwable e)
		{
			icx.setArchive(partnerPayload);
			EStagingException stagingException = new EStagingException("UnExpected Exception while validating schema " + e.getMessage());
			stagingException.setStackTrace(e.getStackTrace());
			throw stagingException;
		}

		log.debug("[Method Exit][sendToStagingQueue]");
		*/
    }

    /**
     * Populate message details.
     *
     * @param msgCtx the msg ctx
     * @param icx    the icx
     */
    public void populateMessageDetails(CMessageContext msgCtx, CILogContext icx) throws EException {
        log.debug("[Method Entry][populateMessageDetails]");

        NDataFeedSubType dataFeedSubType = msgCtx.getDataFeedSubType();
        NDataFeedType dtaFeedType = msgCtx.getDataFeedType();
        int dataFeedSubTypeId = 0;
        // Added since in the case of SI and SE there is no sub types
        if (dataFeedSubType == null) {
            dataFeedSubTypeId = NDataFeedSubType.resolve(dtaFeedType.toString()).getCode();
        } else {
            dataFeedSubTypeId = dataFeedSubType.getCode();
        }
        BigDecimal logId = msgCtx.getLogId();
        log.info("Log ID : " + logId);

        //icx.getLog().setDataFeedTypeId(dataFeedSubTypeId); JPV
        //icx.getLog().setRecordId(msgCtx.getTransactionId());
        //icx.getLog().setILogId(logId);

        log.debug("[Method Exit][populateMessageDetails]");

    }


    /*
     * (non-Javadoc)
     *
     * @see
     * com.inttra.mercury.shared.async.CListenerBase#handleThrowable(java.lang.Throwable
     * )
     */
    protected boolean handleThrowable(Throwable t, String message) //throws EListenerShutdown
    {
        log.debug("[Method Entry][handleThrowable]");

        log.error("Unexpected Exception occured in partne integrator" + t.getMessage());
		/* JPV
		try
		{
			sendToBackoutQueue(message);

		}
		catch (EJMS e)
		{
			log.warn("Exception encountered while putting poison message in backout queue " + e.getMessage());

			// Allow retry of message processing, exception not propagated out
		}
		*/
        log.debug("[Method Exit][handleThrowable]");

        return true;
    }

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return <b>true</b> if the schema validation to be suppressed.<br>
     * <br>
     *
     * @return <b>true</b> if the schema validation to be suppressed
     */
    protected abstract Boolean suppressSchemaValidation();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the relative path of the schema.<br>
     * <br>
     *
     * @return the relative path of the schema
     */
    protected abstract String getSchemaPath();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the queue of the Router MDB.<br>
     * <br>
     *
     * @return Router queue - JNDI name
     */
    protected abstract String getRouterQName();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the queue Connection factory of Router MDB queue.<br>
     * <br>
     *
     * @return Router queue Connection factory - JNDI name
     */
    protected abstract String getRouterQCF();

    // MQs for FTP Routing

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the queue of the FTP Router MDB.<br>
     * <br>
     *
     * @return FTP Router queue - JNDI name
     */
    protected abstract String getFTPRouterQName();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the queue Connection factory of FTP Router MDB queue.<br>
     * <br>
     *
     * @return FTP Router queue Connection factory - JNDI name
     */

    protected abstract String getFTPRouterQCF();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the back out queue of the FTP Router MDB.<br>
     * <br>
     *
     * @return FTP Router back out queue - JNDI name
     */
    protected abstract String getFTPRouterBOQName();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return the JNDI name of the back out queue Connection factory of Router FTP MDB queue.<br>
     * <br>
     *
     * @return Router back out queue Connection factory - JNDI name
     */
    protected abstract String getFTPRouterBOQCF();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return <b>true</b> if the schema validation to be suppressed for FTP
     * Partners also.<br>
     * <br>
     *
     * @return <b>true</b> if the schema validation to be suppressed
     */
    protected abstract Boolean ftpRouterSuppressSchemaValidation();

    /**
     * This method should be implemented by the implementation MDB subclass to
     * return <b>true</b> the message should send to the  FTP
     * Partners also.<br>
     * <br>
     *
     * @return <b>true</b> if the schema validation to be suppressed
     */
    protected abstract Boolean isFTPRoutingEnabled();

}
