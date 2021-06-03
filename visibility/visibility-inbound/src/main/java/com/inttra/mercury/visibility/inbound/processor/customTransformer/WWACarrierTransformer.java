package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;

public class WWACarrierTransformer implements InboundTransformer {
    public static final String WWA_EDI_ID = "WWA";
    public static final String ALTERNATE_SCAC = "SHPT";
    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        if (ediContainerEvent != null &&
                WWA_EDI_ID.equalsIgnoreCase(ediContainerEvent.getEdiId()) &&
                ediContainerEvent.getParticipants() != null &&
                ediContainerEvent.getParticipants().get(0) != null &&
                ediContainerEvent.getParticipants().get(0).getParticipantIdentifier() != null) {
            ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().setIdentifierValue(ALTERNATE_SCAC);
        }
        return ediContainerEvent;
    }
}

