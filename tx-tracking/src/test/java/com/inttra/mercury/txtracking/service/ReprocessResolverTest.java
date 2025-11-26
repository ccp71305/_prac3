package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.ReprocessData;
import io.searchbox.core.SearchResult;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class ReprocessResolverTest {
    private final ReprocessResolver resolver = new ReprocessResolver();

    @Test
    public void testBuildCloseRunRequest() {
        SearchSourceBuilder builder = resolver.buildCloseRunRequest("wf1", "run1");
        assertNotNull(builder);
        String query = builder.toString();
        assertTrue(query.contains("closeRun"));
        assertTrue(query.contains("wf1"));
        assertTrue(query.contains("run1"));
    }

    @Test
    public void testBuildStartRunRequest() {
        SearchSourceBuilder builder = resolver.buildStartRunRequest("wf2", "run2");
        assertNotNull(builder);
        String query = builder.toString();
        assertTrue(query.contains("startRun"));
        assertTrue(query.contains("wf2"));
        assertTrue(query.contains("run2"));
    }

    @Test
    public void testBuildRequestForIndex() {
        SearchSourceBuilder builder = resolver.buildRequestForIndex("wf3");
        assertNotNull(builder);
        String query = builder.toString();
        assertTrue(query.contains("wf3"));
    }

    @Test
    public void testGetIndexNameNoHit() {
        SearchResult searchResult = mock(SearchResult.class);
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        String indexName = resolver.getIndexName(searchResult);
        assertEquals("", indexName);
    }

    @Test
    public void testBuildSQSContentQueueResponseNoData() {
        SearchResult searchResult = mock(SearchResult.class);
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        ReprocessData data = resolver.buildSQSContentQueueResponse(searchResult);
        assertNull(data.getContent());
        assertNull(data.getQueueName());
    }

    @Test
    public void testBuildContentQueueResponseNoData() {
        SearchResult searchResult = mock(SearchResult.class);
        when(searchResult.getHits(Map.class)).thenReturn(Collections.emptyList());
        ReprocessData data = resolver.buildContentQueueResponse(searchResult);
        assertNull(data.getContent());
        assertNull(data.getQueueName());
    }

}
