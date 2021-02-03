package com.inttra.mercury.visibility.processor.match;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.inttra.mercury.visibility.TestUtil;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.Reference;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchScroll;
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
import static org.junit.Assert.assertTrue;

public class MatchingServiceTest {

    @Mocked
    private JestClient jestClient;

    private MatchingService matchingService;

    @Before
    public void setup() {
        matchingService = new MatchingService(jestClient);
    }

    @Test
    public void nullContainerEvent(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = null;
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void nullContainerEventSubmission(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing references");
        }};
    }

    @Test
    public void nullReferences(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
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
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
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
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Missing enrichment properties");
        }};
    }

    @Test
    public void nullReference(@Capturing final Logger logger) throws IOException {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference()));
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("1").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
        new Verifications() {{
            logger.warn("Did not add any references. Did not perform a search");
        }};
    }

    @Test
    public void noResults(@Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.CarrierBookingReference, "bkNum")));
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("1").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        new Expectations() {{
            jestClient.execute((Search) any);
            result = jestResult;

            jestResult.getSourceAsStringList();
            result = Collections.emptyList();
        }};
        assertFalse(matchingService.findMatchingTransactions(containerEvent));
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
    }

    @Test
    public void hasResults(@Mocked JestResult jestResult) throws Exception {
        ContainerEvent containerEvent = new ContainerEvent();
        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        containerEvent.setContainerEventSubmission(containerEventSubmission);
        containerEventSubmission.setReferences(Set.of(new Reference(ReferenceType.CarrierBookingReference, "bkNum")));
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        enrichedProperties.setCarrierNetworkParticipant(NetworkParticipant.builder().inttraCompanyId("1").build());
        containerEvent.setEnrichedProperties(enrichedProperties);
        String jsonPayload = TestUtil.loadResource("elasticsearchResults/validResult.json");
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("_scroll_id", "101");
        JsonElement jsonElement = new JsonObject();
        new Expectations() {{
            jestClient.execute((Search) any);
            result = jestResult;

            jestResult.getSourceAsStringList();
            returns(List.of("has data"), Collections.emptyList());

            jestResult.getJsonString();
            result = jsonPayload;

            jestResult.getJsonObject();
            result = jsonObject;

            jestClient.execute((SearchScroll) any);
            result = jestResult;
        }};
        assertTrue(matchingService.findMatchingTransactions(containerEvent));
        assertEquals(9, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(2, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(1, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertEquals(7, containerEvent.getEnrichedProperties().getRecipientCompanyIds().size());
    }
}