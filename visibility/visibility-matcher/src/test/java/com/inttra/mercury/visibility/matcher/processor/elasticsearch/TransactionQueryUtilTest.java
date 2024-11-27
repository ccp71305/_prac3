package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.google.gson.Gson;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.matcher.processor.TestUtil;
import io.searchbox.core.MultiSearch;
import io.searchbox.core.Search;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class TransactionQueryUtilTest {
    private static Gson GSON = new Gson();
    TransactionQueryUtil transactionQueryUtil;

    @BeforeEach
    public void setup() {
        transactionQueryUtil = new TransactionQueryUtil();
    }

    @Test
    public void nullContainerEvent() {
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(null));
    }

    @Test
    public void nullEnrichment() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(containerEvent));
    }

    @Test
    public void missingNetworkParticipantEnrichment() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getEnrichedProperties().setCarrierNetworkParticipant(null);
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(containerEvent));
    }

    @Test
    public void missingContainerEventSubmission() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setContainerEventSubmission(null);
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(containerEvent));
    }

    @Test
    public void missingReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(null);
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(containerEvent));
    }

    @Test
    public void invalidReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(Reference.builder().referenceType(ReferenceType.ConsigneeReferenceNumber).referenceValue("a").build()));
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildSearch(containerEvent));
    }

    @Test
    public void validSingleRequest() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Search validSearch = transactionQueryUtil.buildSearch(containerEvent);
        assertNotNull(validSearch);
        assertEquals("_all/_search?from=0&size=10000&scroll=1m", validSearch.getURI());
    }

    @Test
    public void nullList() {
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildMultiSearch(null));
    }

    @Test
    public void emptyList() {
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildMultiSearch(Collections.emptyList()));
    }

    @Test
    public void invalidList() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        List<ContainerEvent> events = List.of(containerEvent, TestUtil.newContainerEvent());
        assertThrows(IllegalArgumentException.class, ()->transactionQueryUtil.buildMultiSearch(events));
    }

    @Test
    public void validMultiSearch() {
        List<ContainerEvent> events = List.of(TestUtil.newContainerEvent(), TestUtil.newContainerEvent());
        MultiSearch validSearch = transactionQueryUtil.buildMultiSearch(events);
        assertNotNull(validSearch);
        assertEquals("/_msearch", validSearch.getURI());
    }

    @Test
    public void blOnlySearchSearch() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Reference reference = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("ref")
                .build();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(reference));
        Search search = transactionQueryUtil.buildSearch(containerEvent);
        String query = search.getData(GSON);
        assertTrue(query.contains("\"billOfLadingNumbers\":{\"query\":\"ref\""));
    }

    @Test
    public void bkOnlySearchSearch() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Reference reference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("ref")
                .build();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(reference));
        Search search = transactionQueryUtil.buildSearch(containerEvent);
        String query = search.getData(GSON);
        assertTrue(query.contains("\"carrierBookingNumbers\":{\"query\":\"ref\""));
    }

    @Test
    public void bkAndBlSearchSearch() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Reference bkRef = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("bk")
                .build();
        Reference blRef = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("bl")
                .build();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(bkRef, blRef));
        Search search = transactionQueryUtil.buildSearch(containerEvent);
        String query = search.getData(GSON);
        assertTrue(query.contains("\"carrierBookingNumbers\":{\"query\":\"bk\""));
        assertTrue(query.contains("\"billOfLadingNumbers\":{\"query\":\"bl\""));
    }

    @Test
    public void multipleBkAndBlSearchSearch() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        Reference bkRef = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("bk")
                .build();
        Reference bk1Ref = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("bk1")
                .build();
        Reference blRef = Reference.builder()
                .referenceType(ReferenceType.BillOfLadingNumber)
                .referenceValue("bl")
                .build();
        containerEvent.getContainerEventSubmission().setReferences(Set.of(bkRef, blRef, bk1Ref));
        Search search = transactionQueryUtil.buildSearch(containerEvent);
        String query = search.getData(GSON);
        assertTrue(query.contains("\"carrierBookingNumbers\":{\"query\":\"bk\""));
        assertTrue(query.contains("\"billOfLadingNumbers\":{\"query\":\"bl\""));
        assertTrue(query.contains("\"carrierBookingNumbers\":{\"query\":\"bk1\""));
    }
}