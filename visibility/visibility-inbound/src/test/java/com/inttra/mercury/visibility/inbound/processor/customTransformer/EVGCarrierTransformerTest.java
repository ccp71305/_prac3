package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.Identifier;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import com.inttra.mercury.visibility.inbound.processor.model.Participant;
import com.inttra.mercury.visibility.inbound.processor.model.Reference;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EVGCarrierTransformerTest {

    @Test
    public void validConversion() {
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent();
        EVGCarrierTransformer evgCarrierTransformer = new EVGCarrierTransformer();
        evgCarrierTransformer.customize(ediContainerEvent);
        assertEquals(EVGCarrierTransformer.ALTERNATE_CUSTOMER_REFERENCE, ediContainerEvent.getReferences().get(0).getReferenceIdentifier().getIdentifierValue());
        assertEquals(EVGCarrierTransformer.ALTERNATE_SCAC, ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().getIdentifierValue());
    }

    @Test
    public void missingCustomerRef() {
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent();
        ediContainerEvent.getReferences().get(0).getReferenceIdentifier().setIdentifierValue("Other");
        EVGCarrierTransformer evgCarrierTransformer = new EVGCarrierTransformer();
        evgCarrierTransformer.customize(ediContainerEvent);
        assertEquals("Other", ediContainerEvent.getReferences().get(0).getReferenceIdentifier().getIdentifierValue());
        assertEquals(EVGCarrierTransformer.EGLV_SCAC, ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().getIdentifierValue());
    }

    @Test
    public void diffScacCustomerRef() {
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent();
        ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().setIdentifierValue("Other");
        EVGCarrierTransformer evgCarrierTransformer = new EVGCarrierTransformer();
        evgCarrierTransformer.customize(ediContainerEvent);
        assertEquals(EVGCarrierTransformer.CUSTOMER_REFERENCE, ediContainerEvent.getReferences().get(0).getReferenceIdentifier().getIdentifierValue());
        assertEquals("Other", ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().getIdentifierValue());
    }

    private EdiContainerEvent createEdiContainerEvent() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        Reference custRef = new Reference();
        custRef.setReferenceIdentifier(new Identifier(EVGCarrierTransformer.CUSTOMER_REFERENCE, InboundProcessConstants.CUSTOMER));
        ediContainerEvent.setReferences(List.of(custRef));
        ediContainerEvent.setDataSourceType(DataSourceType.IFTSTA);

        Participant participant = new Participant();
        participant.setParticipantIdentifier(new Identifier(EVGCarrierTransformer.EGLV_SCAC, "any value"));
        participant.setParticipantType("Carrier");
        ediContainerEvent.setParticipants(List.of(participant));
        return ediContainerEvent;
    }

}