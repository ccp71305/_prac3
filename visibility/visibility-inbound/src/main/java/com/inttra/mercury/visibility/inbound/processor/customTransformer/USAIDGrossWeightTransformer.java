package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import org.apache.commons.lang3.StringUtils;

public class USAIDGrossWeightTransformer implements InboundTransformer {
    public static final String USAID_CUSTOMER_REFERENCE = "331S4011013";

    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        if (ediContainerEvent != null &&
                StringUtils.isNotBlank(ediContainerEvent.getGrossWeight()) &&
                ediContainerEvent.getReferences() != null ) {
            ediContainerEvent.getReferences()
                    .stream()
                    .filter(reference -> reference != null &&
                            reference.getReferenceIdentifier() != null &&
                            InboundProcessConstants.CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType()) &&
                            USAID_CUSTOMER_REFERENCE.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierValue()))
                    .findFirst()
                    .ifPresent(reference -> {
                        ediContainerEvent.setComment("LBS " + ediContainerEvent.getGrossWeight());
                    });
        }
        return ediContainerEvent;
    }

}
