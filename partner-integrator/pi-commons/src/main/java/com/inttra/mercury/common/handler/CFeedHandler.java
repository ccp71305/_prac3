/*
 * @author rvk002
 */
package com.inttra.mercury.common.handler;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.ilog.CILogContext;
import com.inttra.mercury.common.schema.shared.v4.LabelValueType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.util.CJAXBContextFactory;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.util.CVisibilityConstants;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.GregorianCalendar;
import java.util.UUID;

/**
 * The Class CIntegratorHandler.
 *
 * @author rvk002
 */
@Slf4j
public abstract class CFeedHandler implements IFeedHandler {

    /**
     * Process message.
     *
     * @param messageContext the message context
     * @param logContext     the log context
     * @throws EException the e exception
     */
    public abstract void processMessage(CMessageContext messageContext, CILogContext logContext) throws EException;

    /**
     * Process message.
     *
     * @param messageContext the message context
     * @param logContext     the log context
     * @return the c message context
     * @throws EException the e exception
     */

    public CMessageContext process(CMessageContext messageContext, CILogContext logContext) throws EException {
        // TODO: Exception handling and logging
        log.debug("[Method Entry][process]");

        processMessage(messageContext, logContext);

        log.debug("[Method Exit][process]");

        return messageContext;
    }

    /**
     * Unmarshal payload to object.
     *
     * @param <T>            the generic type -- to be populated class
     * @param xml            the xml -- payload
     * @param annotatedClass the annotated class
     * @return the t
     * @throws EException the e exception
     */
    public <T> T unmarshalPayloadToObject(String xml, Class<T> annotatedClass, String packageName) throws Exception {
        long start = 0;
        long end = 0;
        T marshalledObject = null;
        StringReader reader = new StringReader(xml);
        start = System.currentTimeMillis();
        JAXBContext context;
        try {
            context = CJAXBContextFactory.getJAXBContext(packageName);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            marshalledObject = annotatedClass.cast(unmarshaller.unmarshal(reader));
            end = System.currentTimeMillis();
        } catch (JAXBException e) {
            // TODO Auto-generated catch block
            throw new ERuntime.EInvalidMessageException("Error in unmarshalling xml");

        }// JAXBContext.newInstance("com.inttra.mercury.common.schema.bkws.validate.v1");

        log.debug("Partner integrator JAXBContext UnMarshaller takes " + (end - start) + " milliseconds ");

        return marshalledObject;

    }

    /**
     * Marshal annotated object.
     *
     * @param annotatedObject the annotated object
     * @return the string
     * @throws EException the e exception
     */
    public String marshalAnnotatedObject(Object annotatedObject) throws EException {
        log.debug("[Method Entry][marshalAnnotatedObject]");

        Boolean formatOutput = true;
        Boolean excludeXmlDeclaration = true;
        long start = 0;
        long end = 0;
        StringWriter payloadWriter = new StringWriter();
        String payload = null;
        JAXBContext context;
        Marshaller marshaller;

        start = System.currentTimeMillis();
        try {
            context = CJAXBContextFactory.getPartnerIntJAXBContext();
            end = System.currentTimeMillis();
            log.debug("JAXBContext Marshaller takes " + (end - start) + " milliseconds ");

            marshaller = context.createMarshaller();
            if (Boolean.TRUE.equals(excludeXmlDeclaration)) {
                marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            }
            if (Boolean.TRUE.equals(formatOutput)) {
                marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            }

            //QC - Encoding declaration is specified explicitly
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");

            start = System.currentTimeMillis();
            marshaller.marshal(annotatedObject, payloadWriter);
            payload = payloadWriter.toString();
            end = System.currentTimeMillis();
        } catch (JAXBException e) {
            log.error("XML Creation failed" + e.getMessage());
        }

        log.debug("Payload generated \n" + payload);
        log.debug("generating partner payload takes " + (end - start) + " milliseconds ");
        log.debug("[Method Entry][marshalAnnotatedObject]");

        return payload;
    }


    /**
     * Generate guid.
     *
     * @return the string
     */
    public final String generateGUID() {
        String guID = UUID.randomUUID().toString();

        return guID;
    }

    /**
     * Generate Header for Payload.
     *
     * @param messageContext the message context
     * @param logContext     the log context
     * @return ExportCoreHeaderType
     */
    public ExportCoreHeaderType getHeader(CMessageContext messageContext, CILogContext logContext) {
        ExportCoreHeaderType header = new ExportCoreHeaderType();

        //header.setExportXlogId(logContext.getLog().getILogId().toString()); JPV
        String guId = generateGUID();
        //logContext.getLog().setGuid(guId);
        header.setPayloadId(guId);
        header.setSenderId(CVisibilityConstants.INTTRA);
        header.setTracingTokens(getTracingTokens(CVisibilityConstants.STR_EMPTY_STRING, CVisibilityConstants.STR_EMPTY_STRING));
        header.setDateTimeStamp(populateDateTimeStamp());

        return header;
    }

    /**
     * Method to generate tracing tokens for generated payload.
     *
     * @param label the label
     * @param value the value
     * @return ExportCoreHeaderType.TracingTokens
     */
    private ExportCoreHeaderType.TracingTokens getTracingTokens(String label, String value) {
        @SuppressWarnings("unused")
        ExportCoreHeaderType.TracingTokens tracingTokens = new ExportCoreHeaderType.TracingTokens();
        LabelValueType labelTypeValue = new LabelValueType();

        labelTypeValue.setLabel(label);
        labelTypeValue.setValue(value);

        // This should not come as empty tag in header, so setting this as null
        return null;
    }

    /**
     * Method to populate current date time stamp.
     *
     * @return XMLGregorianCalendar
     */
    private XMLGregorianCalendar populateDateTimeStamp() {
        GregorianCalendar date = new GregorianCalendar();
        XMLGregorianCalendar xmlGregorianCalendar = null;
        try {
            xmlGregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(date);
        } catch (DatatypeConfigurationException e) {
            log.info(e.getMessage());
        }
        return xmlGregorianCalendar;
    }
}