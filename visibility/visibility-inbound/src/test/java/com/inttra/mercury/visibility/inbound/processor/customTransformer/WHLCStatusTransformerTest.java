package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@ExtendWith(MockitoExtension.class)
public class WHLCStatusTransformerTest {

    @InjectMocks
    WHLCStatusTransformer transformer;

    @Mock
    ClassLoader classLoader;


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

        assertNull(whlcStatusTransformer.customize(null));
        ediContainerEvent.setEventCode(null);
        assertNotNull(whlcStatusTransformer.customize(ediContainerEvent));
    }
}