package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;

@Slf4j
public class JAXBUtil {
    //threadsafe
    private static JAXBContext context;

    static {
        try {
            context = JAXBContext.newInstance(CARGOSCREENINGINBOUNDV1.class);
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getString(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        return getString(cargoScreeningInbound, false);
    }

    public static String getString(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound, boolean isSingleLine) {
        try {
            Marshaller mar = context.createMarshaller();
            mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter payloadWriter = new StringWriter();
            mar.marshal(cargoScreeningInbound, payloadWriter);
            if (isSingleLine)
                return payloadWriter.toString().replace("\n", "").replace("\r", "");
            else
                return payloadWriter.toString();

        } catch (JAXBException e) {
            throw new RuntimeException("Error in JAXB Transformation", e);
        }
    }
}