package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;

// Used for Evergreen IFTSTA messages.
// Change SCAC Code and Customer Reference when conditions are met.
public class EVGCarrierTransformer implements InboundTransformer {
    public static final String EGLV_SCAC = "EGLV";
    public static final String ALTERNATE_SCAC = "EISU";
    public static final String CUSTOMER_REFERENCE = "METSA";
    public static final String ALTERNATE_CUSTOMER_REFERENCE = "FIM000003";

    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        if (ediContainerEvent != null &&
                ediContainerEvent.getParticipants() != null &&
                ediContainerEvent.getParticipants().get(0) != null &&
                ediContainerEvent.getParticipants().get(0).getParticipantIdentifier() != null &&
                EGLV_SCAC.equalsIgnoreCase(ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().getIdentifierValue()) &&
                ediContainerEvent.getReferences() != null) {
            ediContainerEvent.getReferences()
                    .stream()
                    .filter(reference -> reference != null &&
                            reference.getReferenceIdentifier() != null &&
                            InboundProcessConstants.CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType()) &&
                            CUSTOMER_REFERENCE.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierValue()))
                    .forEach(reference -> {
                        reference.getReferenceIdentifier().setIdentifierValue(ALTERNATE_CUSTOMER_REFERENCE);
                        ediContainerEvent.getParticipants().get(0).getParticipantIdentifier().setIdentifierValue(ALTERNATE_SCAC);
                    });
        }
        return ediContainerEvent;
    }
}

