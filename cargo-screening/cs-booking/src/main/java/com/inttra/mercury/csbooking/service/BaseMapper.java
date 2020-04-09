package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.namespace.QName;
import java.io.StringWriter;

import static com.inttra.mercury.csbooking.service.APIConstants.*;

@Slf4j
class BaseMapper {

    protected static CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL buildIntegrationMessageControl(String txId) {
        CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL integrationMessageControl =
                new CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL();
        integrationMessageControl.setACTION(ACTION_VALUE);
        integrationMessageControl.setCOMPANYCODE(COMPANY_CODE);
        integrationMessageControl.setORGCODE(COMPANY_CODE);
        integrationMessageControl.setMESSAGETYPE(MESSAGE_TYPE_VALUE);
        integrationMessageControl.setRECEIVER(new JAXBElement<>(new QName(APIConstants.RECEIVER),
                String.class, RECEIVER_VALUE));
        CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL.BUSKEY busKey =
                new CARGOSCREENINGINBOUNDV1.INTEGRATIONMESSAGECONTROL.BUSKEY();
        busKey.setORGCODE(COMPANY_CODE);
        busKey.setTXID(txId);
        busKey.setTXTYPE(TX_TYPE_VALUE);
        integrationMessageControl.setBUSKEY(busKey);
        return integrationMessageControl;
    }


    protected void print(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        try {
            JAXBContext context = JAXBContext.newInstance(CARGOSCREENINGINBOUNDV1.class);
            Marshaller mar;
            mar = context.createMarshaller();
            mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter payloadWriter = new StringWriter();
            mar.marshal(cargoScreeningInbound, payloadWriter);
            log.info(payloadWriter.toString());
        } catch (JAXBException e) {
            e.printStackTrace();
        }
    }
}
