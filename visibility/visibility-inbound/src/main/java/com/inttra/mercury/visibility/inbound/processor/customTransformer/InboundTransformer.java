package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;

public interface InboundTransformer {
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent);
}
