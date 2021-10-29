package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.matcher.processor.TestUtil;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


public class TransactionScrollSearchTest {

    @Mocked
    private JestClient jestClient;

    @Mocked
    private Search search;

    private TransactionSearchUtil transactionSearchUtil = new TransactionSearchUtil();
    private TransactionSearchService transactionSearchService;

    @Before
    public void setup() {
        transactionSearchService = new TransactionSearchService(jestClient, transactionSearchUtil);
    }

    @Test
    public void nullContainerEvent(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = null;
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void nullContainerEventSubmission(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void nullReferences(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void emptyReferences(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(new HashSet<>());
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void nullContainerEnrichment(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference()));
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing enrichment properties");
        }};
    }

    @Test
    public void nullReference(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEventSubmission.setReferences(Set.of(new Reference()));
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("101").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("No references were found. Did not build search query");
        }};
    }

    @Test
    public void noResults(@Capturing final Logger logger, @Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.CarrierBookingReference, "bkNum", false)));
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("1").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        new Expectations() {{
            jestClient.execute((Search) any);
            result = jestResult;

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
    public void hasResults(@Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.CarrierBookingReference, "bkNum", false)));
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("1").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        String jsonPayload = TestUtil.loadResource("elasticsearchResults/validResult.json");
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("_scroll_id", "101");
        JsonElement jsonElement = new JsonObject();
        int response = 200;
        new Expectations() {{
            jestClient.execute((Search)any);
            result = jestResult;

            jestResult.getResponseCode();
            result = response;

            jestResult.getSourceAsStringList();
            returns(List.of("has data"), List.of("has data tow"));
            result = null;

            jestResult.getJsonString();
            result = jsonPayload;

            jestResult.getJsonObject();
            result = jsonObject;
        }};
        assertTrue(transactionSearchService.findMatchingTransactions(containerEvent));
        assertEquals(9, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(2, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(1, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertEquals(7, containerEvent.getEnrichedProperties().getRecipientCompanyIds().size());
        assertNotNull(containerEvent.getBkInttraReferenceNumber());
    }
}