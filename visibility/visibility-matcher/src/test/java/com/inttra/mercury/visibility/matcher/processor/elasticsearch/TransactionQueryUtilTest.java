package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.matcher.processor.TestUtil;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.Search;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class TransactionQueryUtilTest {
    TransactionQueryUtil transactionQueryUtil;

    @Before
    public void setup() {
        transactionQueryUtil = new TransactionQueryUtil();
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullContainerEvent() {
        transactionQueryUtil.buildSearch(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullEnrichment() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        transactionQueryUtil.buildSearch(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingNetworkParticipantEnrichment() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getEnrichedProperties().setCarrierNetworkParticipant(null);
        transactionQueryUtil.buildSearch(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingContainerEventSubmission() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setContainerEventSubmission(null);
        transactionQueryUtil.buildSearch(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(null);
        transactionQueryUtil.buildSearch(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(Reference.builder().referenceType(ReferenceType.ConsigneeReferenceNumber).referenceValue("a").build()));
        transactionQueryUtil.buildSearch(containerEvent);
    }

    @Test
    public void validSingleRequest() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Search validSearch = transactionQueryUtil.buildSearch(containerEvent);
        Assert.assertNotNull(validSearch);
        Assert.assertEquals("_all/_search?from=0&size=10000&scroll=1m", validSearch.getURI());
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullList() {
        transactionQueryUtil.buildMultiSearch(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyList() {
        transactionQueryUtil.buildMultiSearch(Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidList() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        List<ContainerEvent> events = List.of(containerEvent, TestUtil.newContainerEvent());
        transactionQueryUtil.buildMultiSearch(events);
    }

    @Test
    public void validMultiSearch() {
        List<ContainerEvent> events = List.of(TestUtil.newContainerEvent(), TestUtil.newContainerEvent());
        MultiSearch validSearch = transactionQueryUtil.buildMultiSearch(events);
        System.out.println(validSearch);
        System.out.println(validSearch.getURI());
        Assert.assertNotNull(validSearch);
        Assert.assertEquals("/_msearch", validSearch.getURI());
    }


}