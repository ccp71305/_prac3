package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.google.common.collect.Lists;
import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.Identifier;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import com.inttra.mercury.visibility.inbound.processor.model.Reference;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class USAIDGrossWeightTransformerTest {

    @Test
    public void customizeWithWeight() {
        String grossWeight = "120";
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent(grossWeight);

        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertEquals(3, USAIDGrossWeightTransformer.customize(ediContainerEvent).getReferences().size());
        assertEquals("LBS " + grossWeight, USAIDGrossWeightTransformer.customize(ediContainerEvent).getReferences().get(2).getComments());
    }

    @Test
    public void customizeWithoutWeight() {
        String grossWeight = "";
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent(grossWeight);

        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertEquals(2, USAIDGrossWeightTransformer.customize(ediContainerEvent).getReferences().size());
    }

    @Test
    public void customizeWithoutCustomerRef() {
        String grossWeight = "120";
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent(grossWeight);
        ediContainerEvent.getReferences().removeIf(reference -> InboundProcessConstants.CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType()));

        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertEquals(1, USAIDGrossWeightTransformer.customize(ediContainerEvent).getReferences().size());
    }

    @Test
    public void customizeIFTSTA() {
        String grossWeight = "120";
        EdiContainerEvent ediContainerEvent = createEdiContainerEvent(grossWeight);
        ediContainerEvent.setDataSourceType(DataSourceType.IFTSTA);

        USAIDGrossWeightTransformer USAIDGrossWeightTransformer = new USAIDGrossWeightTransformer();
        assertEquals(2, USAIDGrossWeightTransformer.customize(ediContainerEvent).getReferences().size());
    }

    private EdiContainerEvent createEdiContainerEvent(String grossWeight) {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        Reference custRef = new Reference();
        custRef.setReferenceIdentifier(new Identifier("331S4011013", InboundProcessConstants.CUSTOMER));

        Reference bnRef = new Reference();
        bnRef.setReferenceIdentifier(new Identifier("a", InboundProcessConstants.CARRIER_BOOKING_REFERENCE));
        ediContainerEvent.setReferences(Lists.newArrayList(custRef, bnRef));
        ediContainerEvent.setGrossWeight(grossWeight);
        ediContainerEvent.setDataSourceType(DataSourceType.T315);
        return ediContainerEvent;
    }

}