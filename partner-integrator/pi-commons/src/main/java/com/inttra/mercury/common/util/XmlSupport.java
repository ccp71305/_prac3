package com.inttra.mercury.common.util;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

public class XmlSupport {
    public static String getAsString(Object object, boolean omitDeclaration, boolean formatOutput) throws JAXBException {

        JAXBContext context = JAXBContext.newInstance(object.getClass());
        Marshaller marshaller = context.createMarshaller();
        if (Boolean.TRUE.equals(omitDeclaration)) {
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
        }

        if (Boolean.TRUE.equals(formatOutput)) {
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        }

        StringWriter sw = new StringWriter();
        marshaller.marshal(object, sw);
        return sw.toString();
    }

    public static String getAsString(Object object) throws JAXBException {
        return getAsString(object, true, true);
    }

    public static <E> E getAsObject(String xmlStr, Class<E> clazz) throws JAXBException {
        StringReader reader = new StringReader(xmlStr);
        JAXBContext context = JAXBContext.newInstance(clazz);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return clazz.cast(unmarshaller.unmarshal(reader));
    }
}
