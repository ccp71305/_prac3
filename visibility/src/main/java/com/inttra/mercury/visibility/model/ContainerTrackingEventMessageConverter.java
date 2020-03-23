package com.inttra.mercury.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.util.CJAXBContextFactory;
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
        return unmarshalPayloadToObject(messagePayload, ExportSEPartInt.class, "com.inttra.mercury.common.schema.visibility.export.v1");
    }

    public <T> T unmarshalPayloadToObject(String xml, Class<T> annotatedClass, String packageName) {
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
            throw new ERuntime("Error in unmarshalling xml");
        }
        logger.debug("Partner integrator JAXBContext UnMarshaller takes " + (end - start) + " milliseconds ");
        return marshalledObject;
    }


}
