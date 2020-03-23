package com.inttra.mercury.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.visibility.xml.CJAXBContextFactory;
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
        return unmarshalPayloadToObject(messagePayload);
    }

    public ExportSEPartInt unmarshalPayloadToObject(String xml) {
        try(StringReader reader = new StringReader(xml)) {
            JAXBContext context = CJAXBContextFactory.getJAXBContext("com.inttra.mercury.common.schema.visibility.export.v1");
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (ExportSEPartInt) unmarshaller.unmarshal(reader);
        } catch (JAXBException e) {
            throw new RuntimeException("Error in unmarshalling xml");
        }
    }


}
