package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WHLCStatusTransformerTest {

    @Test
    public void swapStatusCode() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setEventCode("78");
        WHLCStatusTransformer whlcStatusTransformer = new WHLCStatusTransformer();
        whlcStatusTransformer.customize(ediContainerEvent);
        assertEquals("CR", ediContainerEvent.getEventCode());
    }

    @Test
    public void statusCodeNotFound() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setEventCode("78888");
        WHLCStatusTransformer whlcStatusTransformer = new WHLCStatusTransformer();
        whlcStatusTransformer.customize(ediContainerEvent);
        assertEquals("78888", ediContainerEvent.getEventCode());
    }
}