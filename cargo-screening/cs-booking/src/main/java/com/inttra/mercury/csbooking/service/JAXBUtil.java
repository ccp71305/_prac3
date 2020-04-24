package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;

@Slf4j
public class JAXBUtil {
    public static String getString(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        try {
            JAXBContext context = JAXBContext.newInstance(CARGOSCREENINGINBOUNDV1.class);
            Marshaller mar = context.createMarshaller();
            mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter payloadWriter = new StringWriter();
            mar.marshal(cargoScreeningInbound, payloadWriter);
            return payloadWriter.toString();
        } catch (JAXBException e) {
            log.error("Error in JAXB Transformation", e);
            throw new RuntimeException("Error in JAXB Transformation", e);
        }
    }
}