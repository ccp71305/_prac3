package com.inttra.mercury.txtracking.report;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchScroll;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class TxElasticSearchServiceTest {
    @Mock
    private JestClient jestClient;
    private TxElasticSearchService service;
    @Mock
    private JestResult jestResult;

    @Before
    public void setUp() {
        service = new TxElasticSearchService(jestClient);
    }

    @Test
    public void testExecute_NormalFlow_SinglePage() throws IOException {
        // Setup mocks for a single page of results
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("_scroll_id", "scrollId1");
        JsonObject hits = new JsonObject();
        JsonArray hitArray = new JsonArray();
        JsonObject hitObj = new JsonObject();
        JsonObject source = new JsonObject();
        source.addProperty("col1", "val1");
        source.addProperty("col2", "val2");
        hitObj.add("_source", source);
        hitArray.add(hitObj);
        hits.add("hits", hitArray);
        jsonObject.add("hits", hits);

        // Mock empty array for scroll result
        JsonObject emptyJsonObject = new JsonObject();
        emptyJsonObject.addProperty("_scroll_id", "scrollId2");
        JsonObject emptyHits = new JsonObject();
        JsonArray emptyHitArray = new JsonArray();
        emptyHits.add("hits", emptyHitArray);
        emptyJsonObject.add("hits", emptyHits);

        JestResult emptyResult = mock(JestResult.class);
        when(emptyResult.getJsonObject()).thenReturn(emptyJsonObject);

        when(jestResult.getJsonObject()).thenReturn(jsonObject);
        doReturn(jestResult).when(jestClient).execute(any(Search.class));
        doReturn(emptyResult).when(jestClient).execute(any(SearchScroll.class));

        List<String> headings = Arrays.asList("col1", "col2");
        String result = service.execute("index", "type", "{}", headings);
        assertThat(result).contains("col1,col2");
        assertThat(result).contains("val1");
        assertThat(result).contains("val2");
    }

    @Test
    public void testExecute_EmptyHitsInitially() throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("_scroll_id", "scrollId1");
        JsonObject hits = new JsonObject();
        JsonArray hitArray = new JsonArray();
        hits.add("hits", hitArray);
        jsonObject.add("hits", hits);
        when(jestResult.getJsonObject()).thenReturn(jsonObject);
        doReturn(jestResult).when(jestClient).execute(any(Search.class));

        List<String> headings = Arrays.asList("col1", "col2");
        String result = service.execute("index", "type", "{}", headings);
        assertThat(result).contains("col1,col2");
        assertThat(result).endsWith("\n");
    }

    @Test
    public void testExecute_IOException() throws IOException {
        when(jestClient.execute(any(Search.class))).thenThrow(new IOException("Connection failed"));
        List<String> headings = Arrays.asList("col1", "col2");

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> service.execute("index", "type", "{}", headings));
        assertThat(ex.getMessage()).contains("Error while invoking Elastic Search");
        assertThat(ex.getCause()).isInstanceOf(IOException.class);
    }
}

