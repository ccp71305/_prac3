package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import joptsimple.internal.Strings;

public class USAIDGrossWeightTransformer implements InboundTransformer {

    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        if (ediContainerEvent != null && !Strings.isNullOrEmpty(ediContainerEvent.getGrossWeight()) ) {
            ediContainerEvent.setComment("LBS " + ediContainerEvent.getGrossWeight());
        }
        return ediContainerEvent;
    }
}
