package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import com.inttra.mercury.visibility.inbound.processor.model.Reference;
import joptsimple.internal.Strings;

public class USAIDGrossWeightTransformer implements InboundTransformer {
    public static final String USAID_CUSTOMER_REFERENCE = "331S4011013";

    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        // Only applies to 315 messages
        if (ediContainerEvent != null &&
                DataSourceType.T315 == ediContainerEvent.getDataSourceType() &&
                ediContainerEvent.getReferences() != null) {
            boolean has4F = ediContainerEvent.getReferences().stream()
                    .anyMatch(reference -> reference != null &&
                            reference.getReferenceIdentifier() != null &&
                            InboundProcessConstants.CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType()) &&
                            USAID_CUSTOMER_REFERENCE.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierValue()));
            if (has4F && !Strings.isNullOrEmpty(ediContainerEvent.getGrossWeight())) {
                // This is a hack.
                // It depends on the knowledge of mapping implementation from 315 to Canonical Container Event
                // If the mapping implementation changes, then this may not work as expected.
                // Mapping implementation uses last reference with a comment as the comment for Canonical Container Event
                ediContainerEvent.getReferences().stream()
                        .filter(reference -> reference != null &&
                                reference.getReferenceIdentifier() != null &&
                                !Strings.isNullOrEmpty(reference.getReferenceIdentifier().getIdentifierValue()) &&
                                (InboundProcessConstants.CARRIER_BOOKING_REFERENCE.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType()) ||
                                        InboundProcessConstants.BILL_OF_LADING_NUMBER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType())))
                        .findFirst()
                        .ifPresent(reference -> {
                            Reference dupReference = new Reference();
                            dupReference.setReferenceIdentifier(reference.getReferenceIdentifier());
                            dupReference.setComments("LBS " + ediContainerEvent.getGrossWeight());
                            ediContainerEvent.getReferences().add(dupReference);
                        });
            }
        }
        return ediContainerEvent;
    }

}
