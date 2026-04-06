package com.inttra.mercury.booking.elasticsearch;

import com.google.gson.Gson;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Get;
import io.searchbox.core.Index;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IndexerUnitTest {

    private Indexer indexer;
    private JestClient mockJestClient;
    private Booking mockBooking;

    @BeforeEach
    void setUp() {
        mockJestClient = mock(JestClient.class);
        indexer = new Indexer(mockJestClient);
        mockBooking = mock(Booking.class);
    }

    @Test
    void index_successfulIndexing() throws IOException {
        IndexedBooking indexedBooking = new IndexedBooking(mockBooking);
        String json = JsonSupport.toJson(indexedBooking);

        when(mockBooking.getInttraReferenceNumber()).thenReturn("INTTRA123");
        when(mockJestClient.execute(any(Index.class))).thenReturn(mock(DocumentResult.class));

        IndexedBooking result = indexer.index(mockBooking);

        assertNotNull(result);
        verify(mockJestClient, times(1)).execute(any(Index.class));
    }

    @Test
    void index_conflictThrowsRuntimeIOException() throws IOException {
        DocumentResult conflictResult = new DocumentResult(new Gson());
        conflictResult.setResponseCode(409);
        when(mockBooking.getInttraReferenceNumber()).thenReturn("INTTRA123");
        when(mockJestClient.execute(any(Index.class))).thenReturn(conflictResult);

        UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> indexer.index(mockBooking));
        assertEquals("Retry again...Conflict!!!", exception.getCause().getMessage());
    }

    @Test
    void index_throwsRuntimeIOExceptionOnIOException() throws IOException {
        when(mockJestClient.execute(any(Index.class))).thenThrow(new IOException("IO error"));

        assertThrows(UncheckedIOException.class, () -> indexer.index(mockBooking));
    }

    @Test
    void get_successfulGet() throws Exception {
        DocumentResult mockResult = new DocumentResult(new Gson());
        mockResult.setSucceeded(true);
        when(mockJestClient.execute(any(Get.class))).thenReturn(mockResult);

        JestResult result = indexer.get("bookingId");

        assertNotNull(result);
        assertTrue(result.isSucceeded());
        verify(mockJestClient, times(1)).execute(any(Get.class));
    }

    @Test
    void get_throwsExceptionOnIOException() throws IOException {
        when(mockJestClient.execute(any(Get.class))).thenThrow(new IOException("IO error"));

        assertThrows(IOException.class, () -> indexer.get("bookingId"));
    }

    @Test
    void delete_successfulDeletion() throws IOException {
        DocumentResult mockResult = new DocumentResult(new Gson());
        mockResult.setSucceeded(true);
        when(mockJestClient.execute(any(Delete.class))).thenReturn(mockResult);

        JestResult result = indexer.delete("bookingId");

        assertNotNull(result);
        assertTrue(result.isSucceeded());
        verify(mockJestClient, times(1)).execute(any(Delete.class));
    }

    @Test
    void delete_throwsRuntimeIOExceptionOnIOException() throws IOException {
        when(mockJestClient.execute(any(Delete.class))).thenThrow(new IOException("IO error"));

        assertThrows(UncheckedIOException.class, () -> indexer.delete("bookingId"));
    }
}