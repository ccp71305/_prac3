package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.visibility.common.booking.BookingService;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.processor.exception.RecoverableException;
import com.inttra.mercury.visibility.matcher.processor.TestUtil;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransactionSearchServiceTest {

    @Mock
    private JestClient jestClient;

    @Mock
    JestResult jestResult;

    private final TransactionQueryUtil transactionQueryUtil = new TransactionQueryUtil();
    private TransactionSearchService transactionSearchService;
    @Mock
    private BookingService bookingService;

    @BeforeEach
    public void setup() {
        transactionSearchService = new TransactionSearchService(jestClient, transactionQueryUtil,bookingService);
    }

    @Test
    public void nullContainerEvent() {
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.findMatchingTransactions(null));
    }

    @Test
    public void nullContainerEventSubmission() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setContainerEventSubmission(null);
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.findMatchingTransactions(containerEvent));
    }

    @Test
    public void nullReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(null);
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.findMatchingTransactions(containerEvent));
    }

    @Test
    public void emptyReferences() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.getContainerEventSubmission().setReferences(Collections.emptySet());
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.findMatchingTransactions(containerEvent));
    }

    @Test
    public void nullContainerEnrichment() {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.findMatchingTransactions(containerEvent));
    }

    @Test
    public void noSingleResult() throws Exception {
        String jsonPayload = TestUtil.loadResource("elasticsearchResults/noResults.json");
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        doReturn(jestResult).when(jestClient).execute(any());
        doReturn(jsonPayload).when(jestResult).getJsonString();
        when(jestResult.getResponseCode()).thenReturn(200);
        assertFalse(transactionSearchService.findMatchingTransactions(containerEvent));
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertNull(containerEvent.getBkInttraReferenceNumber());
    }

    @Test
    public void hasSingleResult() throws Exception {
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        String jsonPayload = TestUtil.loadResource("elasticsearchResults/validResult.json");
        int response = 200;
        Booking booking = new Booking();
        List<BookingDetail> bookingDetailList = TestUtil.loadBookingDetails("booking_request_details.json",new BookingRequestContract());
        booking.setDetails(bookingDetailList);
        doReturn(Optional.of(booking)).when(bookingService).getBookingByInttraRef(anyString());
        doReturn(jestResult).when(jestClient).execute(any());
        doReturn(jsonPayload).when(jestResult).getJsonString();
        doReturn(response).when(jestResult).getResponseCode();
        assertTrue(transactionSearchService.findMatchingTransactions(containerEvent));
        assertEquals(9, containerEvent.getEnrichedProperties().getMatchedReferences().size());
        assertEquals(2, containerEvent.getEnrichedProperties().getMatchedBookings().size());
        assertEquals(1, containerEvent.getEnrichedProperties().getMatchedShippingInstructions().size());
        assertEquals(0, containerEvent.getEnrichedProperties().getMatchedBillOfLadings().size());
        assertEquals(7, containerEvent.getEnrichedProperties().getRecipientCompanyIds().size());
        assertNotNull(containerEvent.getBkInttraReferenceNumber());
    }

    @Test
    public void nullListBulkMatch() {
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.bulkMatchTransactions(null));
    }

    @Test
    public void emptyListBulkMatch() {
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.bulkMatchTransactions(Collections.emptyList()));
    }

    @Test
    public void invalidCeBulkMatch() {
        List<ContainerEvent> containerEvents = new ArrayList<>();
        containerEvents.add(null);
        containerEvents.add(TestUtil.newContainerEvent());
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.bulkMatchTransactions(containerEvents));
    }

    @Test
    public void missingEnrichmentBulkMatch() {
        List<ContainerEvent> containerEvents = new ArrayList<>();
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvent.setEnrichedProperties(null);
        containerEvents.add(TestUtil.newContainerEvent());
        containerEvents.add(containerEvent);
        assertThrows(IllegalArgumentException.class, ()->transactionSearchService.bulkMatchTransactions(containerEvents));
    }

    @Test
    public void testElasticBusyErrors() throws Exception {
        List<ContainerEvent> containerEvents = new ArrayList<>();
        ContainerEvent containerEvent = TestUtil.newContainerEvent();
        containerEvents.add(TestUtil.newContainerEvent());
        containerEvents.add(containerEvent);
        doThrow(new IOException("Request POST https://elastic.url/_all/_search?from=0&size=10000&scroll=1m HTTP/1.1 yielded text/plain;charset=ISO-8859-1, should be json: HTTP/1.1 429 Too Many Requests")).when(jestClient).execute(any());
        assertThrows(RecoverableException.class, ()->transactionSearchService.bulkMatchTransactions(containerEvents));
    }
}