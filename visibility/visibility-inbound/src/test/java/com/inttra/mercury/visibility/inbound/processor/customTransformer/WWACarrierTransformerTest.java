package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.Identifier;
import com.inttra.mercury.visibility.inbound.processor.model.Participant;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WWACarrierTransformerTest {

    @Test
    public void replaceScac() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setEdiId(WWACarrierTransformer.WWA_EDI_ID);
        Participant participant = new Participant();
        participant.setParticipantIdentifier(new Identifier("SCAC", "any value"));
        participant.setParticipantType("Carrier");
        ediContainerEvent.setParticipants(List.of(participant));
        WWACarrierTransformer wwaCarrierTransformer = new WWACarrierTransformer();
        assertEquals(WWACarrierTransformer.ALTERNATE_SCAC, wwaCarrierTransformer.customize(ediContainerEvent).getParticipants().get(0).getParticipantIdentifier().getIdentifierValue());
    }

}