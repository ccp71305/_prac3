package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.matcher.processor.TestUtil;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


public class TransactionSearchServiceTest {

    @Mocked
    private JestClient jestClient;

    @Mocked
    private Search search;

    private TransactionQueryUtil transactionQueryUtil = new TransactionQueryUtil();
    private TransactionSearchService transactionSearchService;

    @Before
    public void setup() {
        transactionSearchService = new TransactionSearchService(jestClient, transactionQueryUtil);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullContainerEvent() throws IOException {
        transactionSearchService.findMatchingTransactions(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullContainerEventSubmission(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setContainerEventSubmission(null);
        transactionSearchService.findMatchingTransactions(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullReferences(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(null);
        transactionSearchService.findMatchingTransactions(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyReferences(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(Collections.emptySet());
        transactionSearchService.findMatchingTransactions(containerEvent);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullContainerEnrichment(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        transactionSearchService.findMatchingTransactions(containerEvent);
    }

    @Test
    public void noSingleResult(@Capturing final Logger logger, @Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        new Expectations() {{
            jestClient.execute((Action<?>) any);
            result = jestResult;

            jestResult.getSourceAsString();
            result = "[\"some json string\"]";

            jestResult.getResponseCode();
            result = 200;

            jestResult.getSourceAsStringList();
            result = Collections.emptyList();
        }};
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertNull(containerEvent.getBkInttraReferenceNumber());
    }

    @Test
    public void hasSingleResult(@Capturing final Logger logger, @Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        String jsonPayload = TestUtil.loadResource("elasticsearchResults/validResult.json");
        int response = 200;
        new Expectations() {{
            jestClient.execute((Action<?>) any);
            result = jestResult;

            jestResult.getSourceAsString();
            result = "[\"some json string\"]";

            jestResult.getResponseCode();
            result = response;

            jestResult.getSourceAsStringList();
            result = List.of("has data");

            jestResult.getJsonString();
            result = jsonPayload;
        }};
        assertTrue(transactionSearchService.findMatchingTransactions(containerEvent));
        assertEquals(9, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(2, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(1, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertEquals(7, containerEvent.getEnrichedProperties().getRecipientCompanyIds().size());
        assertNotNull(containerEvent.getBkInttraReferenceNumber());
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullListBulkMatch(@Capturing final Logger logger) throws IOException {
        transactionSearchService.bulkMatchTransactions(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyListBulkMatch(@Capturing final Logger logger) throws IOException {
        transactionSearchService.bulkMatchTransactions(Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidCeBulkMatch(@Capturing final Logger logger) throws IOException {
        List<ContainerEvent> containerEvents = new ArrayList<>();
        containerEvents.add(null);
        containerEvents.add(TestUtil.newContainerEvent());
        transactionSearchService.bulkMatchTransactions(containerEvents);
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingEnrichmentBulkMatch(@Capturing final Logger logger) throws IOException {
        List<ContainerEvent> containerEvents = new ArrayList<>();
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        containerEvents.add(TestUtil.newContainerEvent());
        containerEvents.add(containerEvent);
        transactionSearchService.bulkMatchTransactions(containerEvents);
    }

}