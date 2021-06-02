package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class USAIDGrossWeightTransformerTest {

    @Test
    public void customizeWithWeight() {
        String grossWeight = "120";
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setGrossWeight(grossWeight);
        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertEquals("LBS " + grossWeight, USAIDGrossWeightTransformer.customize(ediContainerEvent).getComment());
    }

    @Test
    public void customizeWithoutWeight() {
        String grossWeight = "";
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setGrossWeight(grossWeight);
        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertNull(USAIDGrossWeightTransformer.customize(ediContainerEvent).getComment());
    }
}