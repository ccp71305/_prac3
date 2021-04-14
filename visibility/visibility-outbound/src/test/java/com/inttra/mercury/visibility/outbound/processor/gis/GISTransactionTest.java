package com.inttra.mercury.visibility.outbound.processor.gis;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.outbound.TestUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GISTransactionTest {
    GISTransaction gisTransaction;

    @Before
    public void setup() {
        gisTransaction = new GISTransaction();
    }

    @Test
    public void validOutput() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(22, transaction.size());
    }

    @Test
    public void noTransportDetails() {
        ContainerEventOutbound containerEventOutbound = TestUtil.createContainerEventOutbound();
        ContainerEvent containerEvent = TestUtil.createContainerEvent();
        containerEvent.getEnrichedProperties().setTransportationLocationGeography(null);
        containerEvent.getContainerEventSubmission().setTransportationDetails(null);
        String result = gisTransaction.build(containerEventOutbound, containerEvent);
        List<String> transaction = Arrays.asList(result.split("\n"));
        assertEquals(20, transaction.size());
    }
}