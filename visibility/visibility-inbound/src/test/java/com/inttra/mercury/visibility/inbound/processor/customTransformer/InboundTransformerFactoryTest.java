package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;


public class InboundTransformerFactoryTest {
    private InboundTransformer commentUpdate = new InboundTransformer() {
        @Override
        public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
            ediContainerEvent.setComment("comment-1");
            return ediContainerEvent;
        }
    };

    private InboundTransformer dataSourceUpdate = new InboundTransformer() {
        @Override
        public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
            ediContainerEvent.setDataSourceType(DataSourceType.IFTSTA);
            return ediContainerEvent;
        }
    };

    private Map<String, InboundTransformer> transformers = Map.of(
            "commentUpdate", commentUpdate,
            "dataSourceUpdate", dataSourceUpdate
    );
    private InboundTransformerFactory inboundTransformerFactory;

    @BeforeEach
    public void setup() {
        inboundTransformerFactory = new InboundTransformerFactory(transformers);
    }
    @Test
    public void updateComment() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setComment("test");
        inboundTransformerFactory.getTransformer("commentUpdate").customize(ediContainerEvent);
        assertEquals("comment-1", ediContainerEvent.getComment());
    }

    @Test
    public void missingTransformerName() {
        try {
            EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
            ediContainerEvent.setComment("test");
            inboundTransformerFactory.getTransformer("").customize(ediContainerEvent);
            fail("Should have thrown an exception");
        } catch (IllegalArgumentException e) {
            assertEquals("Transformer name must be provided", e.getMessage());
        }
    }

    @Test
    public void invalidTransformerName() {
        try {
            EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
            ediContainerEvent.setComment("test");
            inboundTransformerFactory.getTransformer("bad").customize(ediContainerEvent);
            fail("Should have thrown an exception");
        } catch (IllegalArgumentException e) {
            assertEquals("Invalid transformer name - 'bad'", e.getMessage());
        }
    }
}