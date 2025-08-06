package com.inttra.mercury.booking.cargoscreen.elasticsearch;

import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

class IndexerTest {

    @Mock
    private JestClient mockClient;

    @Mock
    private JestResult mockResult;

    @Mock
    private Action mockAction;

    private Indexer indexer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        indexer = new Indexer(mockClient);
    }

    @Test
    void testConstructor() {
        assertDoesNotThrow(() -> new Indexer(mockClient));
    }

    @Test
    void testUpdateCargoScreenStatus_Success() throws IOException {
        when(mockClient.execute(any(Action.class))).thenReturn(mockResult);
        when(mockResult.isSucceeded()).thenReturn(true);

        assertDoesNotThrow(() -> indexer.updateCargoScreenStatus("ref123", true));
    }

    @Test
    void testUpdateCargoScreenStatus_Exception() throws IOException {
        when(mockClient.execute(any(Action.class))).thenThrow(new RuntimeException("Test Exception"));

        assertThrows(RuntimeException.class, () -> indexer.updateCargoScreenStatus("ref123", true));
    }

    @Test
    void testSubmit_Success() throws Exception {
        when(mockClient.execute(mockAction)).thenReturn(mockResult);
        when(mockResult.isSucceeded()).thenReturn(true);

        assertDoesNotThrow(() -> indexer.submit(mockAction));
    }

}