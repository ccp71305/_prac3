package com.inttra.mercury.pi.elasticsearch;

import com.inttra.mercury.pi.model.BLContract;
import com.inttra.mercury.pi.model.types.State;
import io.searchbox.client.JestClient;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Index;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.eclipse.jetty.io.RuntimeIOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Indexer Tests")
class IndexerTest {

    private static final String TEST_INTTRA_REF = "INTTRA-REF-123";
    private static final String TEST_SI_ID = "SI-12345";
    private static final String TEST_SHIPMENT_ID = "SHIPMENT-456";

    @Mock
    private JestClient jestClient;

    @Mock
    private DocumentResult documentResult;

    @Mock
    private SearchResult searchResult;

    private Indexer indexer;
    private BLContract blContract;

    @BeforeEach
    void setUp() {
        indexer = new Indexer(jestClient);
        blContract = new BLContract();
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setReferences(new ArrayList<>());
        blContract.setParties(new ArrayList<>());
    }

    @Test
    @DisplayName("Should create Indexer with JestClient")
    void shouldCreateIndexerWithJestClient() {
        // When
        Indexer indexer = new Indexer(jestClient);

        // Then
        assertNotNull(indexer);
    }

    @Test
    @DisplayName("Should successfully index BL contract")
    void shouldSuccessfullyIndexBLContract() throws IOException {
        // Given
        when(documentResult.isSucceeded()).thenReturn(true);
        when(jestClient.execute(any(Index.class))).thenReturn(documentResult);

        // When
        IndexedBL result = indexer.index(blContract, TEST_SI_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_INTTRA_REF, result.getInttraReferenceNumber());
        assertEquals(TEST_SI_ID, result.getSiId());

        ArgumentCaptor<Index> indexCaptor = ArgumentCaptor.forClass(Index.class);
        verify(jestClient).execute(indexCaptor.capture());
        
        Index capturedIndex = indexCaptor.getValue();
        assertNotNull(capturedIndex);
    }

    @Test
    @DisplayName("Should log error when index operation fails")
    void shouldLogErrorWhenIndexOperationFails() throws IOException {
        // Given
        when(documentResult.isSucceeded()).thenReturn(false);
        when(documentResult.getJsonString()).thenReturn("{\"error\":\"index failed\"}");
        when(jestClient.execute(any(Index.class))).thenReturn(documentResult);

        // When
        IndexedBL result = indexer.index(blContract, TEST_SI_ID);

        // Then
        assertNotNull(result);
        verify(jestClient).execute(any(Index.class));
        verify(documentResult).isSucceeded();
        verify(documentResult).getJsonString();
    }

    @Test
    @DisplayName("Should throw RuntimeIOException when index throws IOException")
    void shouldThrowRuntimeIOExceptionWhenIndexThrowsIOException() throws IOException {
        // Given
        when(jestClient.execute(any(Index.class))).thenThrow(new IOException("Connection failed"));

        // When & Then
        assertThrows(RuntimeIOException.class, () -> {
            indexer.index(blContract, TEST_SI_ID);
        });

        verify(jestClient).execute(any(Index.class));
    }

    @Test
    @DisplayName("Should successfully delete by ID")
    void shouldSuccessfullyDeleteById() throws IOException {
        // Given
        String deleteId = "DELETE-ID-123";
        when(documentResult.isSucceeded()).thenReturn(true);
        when(jestClient.execute(any(Delete.class))).thenReturn(documentResult);

        // When
        indexer.delete(deleteId);

        // Then
        ArgumentCaptor<Delete> deleteCaptor = ArgumentCaptor.forClass(Delete.class);
        verify(jestClient).execute(deleteCaptor.capture());
        
        Delete capturedDelete = deleteCaptor.getValue();
        assertNotNull(capturedDelete);
    }

    @Test
    @DisplayName("Should log error when delete operation fails")
    void shouldLogErrorWhenDeleteOperationFails() throws IOException {
        // Given
        String deleteId = "DELETE-ID-123";
        when(documentResult.isSucceeded()).thenReturn(false);
        when(documentResult.getJsonString()).thenReturn("{\"error\":\"delete failed\"}");
        when(jestClient.execute(any(Delete.class))).thenReturn(documentResult);

        // When
        indexer.delete(deleteId);

        // Then
        verify(jestClient).execute(any(Delete.class));
        verify(documentResult).isSucceeded();
        verify(documentResult).getJsonString();
    }

    @Test
    @DisplayName("Should throw RuntimeIOException when delete throws IOException")
    void shouldThrowRuntimeIOExceptionWhenDeleteThrowsIOException() throws IOException {
        // Given
        String deleteId = "DELETE-ID-123";
        when(jestClient.execute(any(Delete.class))).thenThrow(new IOException("Connection failed"));

        // When & Then
        assertThrows(RuntimeIOException.class, () -> {
            indexer.delete(deleteId);
        });

        verify(jestClient).execute(any(Delete.class));
    }

    @Test
    @DisplayName("Should handle null ID in delete operation")
    void shouldHandleNullIdInDeleteOperation() throws IOException {
        // When
        indexer.delete(null);

        // Then
        verify(jestClient, never()).execute(any(Delete.class));
    }

    @Test
    @DisplayName("Should execute search query when finding inttra reference by SI ID")
    void shouldExecuteSearchQueryWhenFindingInttraRefBySiId() throws IOException {
        // Given
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // When
        indexer.findInttraRefBySiId(TEST_SI_ID);

        // Then
        ArgumentCaptor<Search> searchCaptor = ArgumentCaptor.forClass(Search.class);
        verify(jestClient).execute(searchCaptor.capture());
        
        Search capturedSearch = searchCaptor.getValue();
        assertNotNull(capturedSearch);
        verify(searchResult).getHits(Map.class);
    }

    @Test
    @DisplayName("Should return null when no hits found")
    void shouldReturnNullWhenNoHitsFound() throws IOException {
        // Given
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // When
        String result = indexer.findInttraRefBySiId(TEST_SI_ID);

        // Then
        assertNull(result);
        verify(jestClient).execute(any(Search.class));
        verify(searchResult).getHits(Map.class);
    }

    @Test
    @DisplayName("Should throw RuntimeIOException when search throws IOException")
    void shouldThrowRuntimeIOExceptionWhenSearchThrowsIOException() throws IOException {
        // Given
        when(jestClient.execute(any(Search.class))).thenThrow(new IOException("Search failed"));

        // When & Then
        assertThrows(RuntimeIOException.class, () -> {
            indexer.findInttraRefBySiId(TEST_SI_ID);
        });

        verify(jestClient).execute(any(Search.class));
    }

    @Test
    @DisplayName("Should use correct index and type names for index operation")
    void shouldUseCorrectIndexAndTypeNamesForIndexOperation() throws IOException {
        // Given
        when(documentResult.isSucceeded()).thenReturn(true);
        when(jestClient.execute(any(Index.class))).thenReturn(documentResult);

        // When
        indexer.index(blContract, TEST_SI_ID);

        // Then
        ArgumentCaptor<Index> indexCaptor = ArgumentCaptor.forClass(Index.class);
        verify(jestClient).execute(indexCaptor.capture());
        
        Index capturedIndex = indexCaptor.getValue();
        String uri = capturedIndex.getURI();
        
        assertTrue(uri.contains(ElasticsearchSupport.INDEX_NAME));
        assertTrue(uri.contains(ElasticsearchSupport.TYPE_NAME));
    }

    @Test
    @DisplayName("Should use correct index and type names for delete operation")
    void shouldUseCorrectIndexAndTypeNamesForDeleteOperation() throws IOException {
        // Given
        String deleteId = "DELETE-ID-123";
        when(documentResult.isSucceeded()).thenReturn(true);
        when(jestClient.execute(any(Delete.class))).thenReturn(documentResult);

        // When
        indexer.delete(deleteId);

        // Then
        ArgumentCaptor<Delete> deleteCaptor = ArgumentCaptor.forClass(Delete.class);
        verify(jestClient).execute(deleteCaptor.capture());
        
        Delete capturedDelete = deleteCaptor.getValue();
        String uri = capturedDelete.getURI();
        
        assertTrue(uri.contains(ElasticsearchSupport.INDEX_NAME));
        assertTrue(uri.contains(ElasticsearchSupport.TYPE_NAME));
    }

    @Test
    @DisplayName("Should use correct index and type names for search operation")
    void shouldUseCorrectIndexAndTypeNamesForSearchOperation() throws IOException {
        // Given
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // When
        indexer.findInttraRefBySiId(TEST_SI_ID);

        // Then
        ArgumentCaptor<Search> searchCaptor = ArgumentCaptor.forClass(Search.class);
        verify(jestClient).execute(searchCaptor.capture());
        
        Search capturedSearch = searchCaptor.getValue();
        String uri = capturedSearch.getURI();
        
        assertTrue(uri.contains(ElasticsearchSupport.INDEX_NAME));
        assertTrue(uri.contains(ElasticsearchSupport.TYPE_NAME));
    }
}
