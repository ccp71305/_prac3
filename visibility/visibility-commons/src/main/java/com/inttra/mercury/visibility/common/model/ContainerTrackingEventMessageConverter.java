package com.inttra.mercury.visibility.common.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.visibility.common.xml.CJAXBContextFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;

public class ContainerTrackingEventMessageConverter implements DynamoDBTypeConverter<String, ExportSEPartInt> {

    private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingEventMessageConverter.class);

    @Override
    public String convert(ExportSEPartInt containerTrackingEventMessage) {
        // TODO : jaxb serializer
        return null;
    }

    @Override
    public ExportSEPartInt unconvert(String messagePayload) {
        logger.debug("container_events message payload: {}", messagePayload);
        try(StringReader reader = new StringReader(messagePayload)) {
            JAXBContext context = CJAXBContextFactory.getJAXBContext(CJAXBContextFactory.CONTEXT_PATH);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (ExportSEPartInt) unmarshaller.unmarshal(reader);
        } catch (JAXBException e) {
            throw new RuntimeException("Error in unmarshalling xml: " + messagePayload, e);
        }
    }

}
