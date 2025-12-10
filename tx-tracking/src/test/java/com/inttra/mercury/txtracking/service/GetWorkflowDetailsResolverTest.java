package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import com.inttra.mercury.txtracking.model.Component;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import io.searchbox.core.SearchResult;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class GetWorkflowDetailsResolverTest {

    private GetWorkflowDetailsResolver getWorkflowDetailsResolver;

    @Mock
    private StorageClient storageClient;

    @Mock
    private S3SignatureService s3SignatureService;

    @Before
    public void setUp() {
        getWorkflowDetailsResolver = new GetWorkflowDetailsResolver(s3SignatureService, storageClient);
    }

    @Test
    public void shouldIncludeWorkflowInESRequest() throws Exception {
        //given
        GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest("workflowId");

        //when
        SearchSourceBuilder searchSourceBuilder = getWorkflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);

        //then
        JSONAssert.assertEquals(getFileContents(), searchSourceBuilder.toString(), true);
    }

    @Test
    public void testBuildGetWorkflowDetails_WithStartRunEvent() {
        // given
        SearchResult searchResult = createSearchResult(createStartRunHit());

        // when
        List<Component> result = getWorkflowDetailsResolver.buildGetWorkflowDetails(searchResult);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        Component component = result.get(0);
        assertEquals("component1", component.getName());
        assertEquals("runId1", component.getRunId());
        assertEquals("2023-01-01 10:00:00.00", component.getStartTimestamp());
        assertEquals("eventId1", component.getStartRunEventId());
        assertEquals(2, component.getTokens().size());
    }

    @Test
    public void testBuildGetWorkflowDetails_WithCloseRunEvent_Success() {
        // given
        when(s3SignatureService.getPresignedUrl(anyString(), anyString(), anyString()))
                .thenReturn("https://presigned-url.com");

        SearchResult searchResult = createSearchResult(createCloseRunHitSuccess());

        // when
        List<Component> result = getWorkflowDetailsResolver.buildGetWorkflowDetails(searchResult);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        Component component = result.get(0);
        assertEquals("component2", component.getName());
        assertEquals("runId2", component.getRunId());
        assertEquals("2023-01-01 11:00:00.00", component.getEndTimestamp());
        assertEquals("eventId2", component.getEndRunEventId());
        assertEquals("success", component.getExitStatus());
        assertEquals("https://presigned-url.com", component.getWorkspaceFileUrl());
        verify(s3SignatureService, times(1)).getPresignedUrl("bucket1", "file1.txt", "token-file.txt");
    }

    @Test
    public void testBuildGetWorkflowDetails_WithCloseRunEvent_NoMetadata() {
        // given
        SearchResult searchResult = createSearchResult(createCloseRunHitNoMetadata());

        // when
        List<Component> result = getWorkflowDetailsResolver.buildGetWorkflowDetails(searchResult);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        Component component = result.get(0);
        assertEquals("success", component.getExitStatus());
        assertNull(component.getWorkspaceFileUrl());
    }

    @Test
    public void testBuildGetWorkflowDetails_WithCloseRunEvent_Failure() {
        // given
        String errorJson = "{\"Annotations\":[{\"type\":\"ERROR\",\"code\":\"500\",\"value\":\"Test error\"}]}";
        StorageObject storageObject = mock(StorageObject.class);
        InputStream inputStream = new ByteArrayInputStream(errorJson.getBytes());
        when(storageObject.getContent()).thenReturn(inputStream);
        when(storageClient.getObject("bucket2", "error-file.txt")).thenReturn(storageObject);

        SearchResult searchResult = createSearchResult(createCloseRunHitFailure());

        // when
        List<Component> result = getWorkflowDetailsResolver.buildGetWorkflowDetails(searchResult);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        Component component = result.get(0);
        assertEquals("failure", component.getExitStatus());
        assertNotNull(component.getExceptions());
        assertEquals(1, component.getExceptions().size());
        verify(storageClient, times(1)).getObject("bucket2", "error-file.txt");
    }

    @Test
    public void testBuildGetWorkflowDetails_WithUnknownType() {
        // given
        SearchResult searchResult = createSearchResult(createUnknownTypeHit());

        // when
        List<Component> result = getWorkflowDetailsResolver.buildGetWorkflowDetails(searchResult);

        // then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // Helper methods to create mock SearchResult.Hit objects
    private SearchResult createSearchResult(SearchResult.Hit<Map<String, Object>, Void> hit) {
        return createSearchResult(Collections.singletonList(hit));
    }

    @SuppressWarnings("unchecked")
    private SearchResult createSearchResult(List<SearchResult.Hit<Map<String, Object>, Void>> hits) {
        SearchResult searchResult = mock(SearchResult.class);
        when(searchResult.getHits(Map.class)).thenReturn((List) hits);
        return searchResult;
    }

    @SuppressWarnings("unchecked")
    private SearchResult.Hit<Map<String, Object>, Void> createHitWithSource(Map<String, Object> source) {
        try {
            // Mock the Hit object
            SearchResult.Hit<Map<String, Object>, Void> hit = mock(SearchResult.Hit.class);

            // Set the public source field using reflection
            Field sourceField = SearchResult.Hit.class.getField("source");
            sourceField.setAccessible(true);

            // Remove final modifier if needed (Java 8-11)
            try {
                Field modifiersField = Field.class.getDeclaredField("modifiers");
                modifiersField.setAccessible(true);
                modifiersField.setInt(sourceField, sourceField.getModifiers() & ~Modifier.FINAL);
            } catch (NoSuchFieldException e) {
                // Java 12+ - modifiers field doesn't exist, but we can still set accessible fields
            }

            sourceField.set(hit, source);

            return hit;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Hit with source", e);
        }
    }

    private SearchResult.Hit<Map<String, Object>, Void> createStartRunHit() {
        Map<String, Object> source = new HashMap<>();
        source.put(EventStoreConstants.TYPE, EventStoreConstants.START_RUN_VAL);
        source.put(EventStoreConstants.RUN_ID, "runId1");
        source.put(EventStoreConstants.COMPONENT, "component1");
        source.put(EventStoreConstants.START_TIMESTAMP, "2023-01-01 10:00:00.00");
        source.put(EventStoreConstants.EVENT_ID, "eventId1");

        Map<String, String> tokens = new HashMap<>();
        tokens.put("key1", "value1");
        tokens.put("key2", "value2");
        source.put(EventStoreConstants.TOKENS, tokens);

        return createHitWithSource(source);
    }

    private SearchResult.Hit<Map<String, Object>, Void> createCloseRunHitSuccess() {
        Map<String, Object> source = new HashMap<>();
        source.put(EventStoreConstants.TYPE, EventStoreConstants.CLOSE_RUN_VAL);
        source.put(EventStoreConstants.RUN_ID, "runId2");
        source.put(EventStoreConstants.COMPONENT, "component2");
        source.put(EventStoreConstants.START_TIMESTAMP, "2023-01-01 10:30:00.00");
        source.put(EventStoreConstants.END_TIMESTAMP, "2023-01-01 11:00:00.00");
        source.put(EventStoreConstants.EVENT_ID, "eventId2");

        Map<String, String> tokens = new HashMap<>();
        tokens.put("s3DeliveryFileName", "token-file.txt");
        source.put(EventStoreConstants.TOKENS, tokens);

        Map<String, String> metadata = new HashMap<>();
        metadata.put("exitStatus", "success");
        metadata.put("bucket", "bucket1");
        metadata.put("fileName", "file1.txt");
        source.put(EventStoreConstants.META_DATA, metadata);

        return createHitWithSource(source);
    }

    private SearchResult.Hit<Map<String, Object>, Void> createCloseRunHitNoMetadata() {
        Map<String, Object> source = new HashMap<>();
        source.put(EventStoreConstants.TYPE, EventStoreConstants.CLOSE_RUN_VAL);
        source.put(EventStoreConstants.RUN_ID, "runId4");
        source.put(EventStoreConstants.COMPONENT, "component4");
        source.put(EventStoreConstants.END_TIMESTAMP, "2023-01-01 13:00:00.00");
        source.put(EventStoreConstants.EVENT_ID, "eventId4");
        source.put(EventStoreConstants.TOKENS, null);
        source.put(EventStoreConstants.META_DATA, null);

        return createHitWithSource(source);
    }

    private SearchResult.Hit<Map<String, Object>, Void> createCloseRunHitFailure() {
        Map<String, Object> source = new HashMap<>();
        source.put(EventStoreConstants.TYPE, EventStoreConstants.CLOSE_RUN_VAL);
        source.put(EventStoreConstants.RUN_ID, "runId5");
        source.put(EventStoreConstants.COMPONENT, "component5");
        source.put(EventStoreConstants.END_TIMESTAMP, "2023-01-01 14:00:00.00");
        source.put(EventStoreConstants.EVENT_ID, "eventId5");
        source.put(EventStoreConstants.TOKENS, null);

        Map<String, String> metadata = new HashMap<>();
        metadata.put("exitStatus", "failure");
        metadata.put("bucket", "bucket2");
        metadata.put("fileName", "error-file.txt");
        source.put(EventStoreConstants.META_DATA, metadata);

        return createHitWithSource(source);
    }

    private SearchResult.Hit<Map<String, Object>, Void> createUnknownTypeHit() {
        Map<String, Object> source = new HashMap<>();
        source.put(EventStoreConstants.TYPE, "unknownType");
        source.put(EventStoreConstants.RUN_ID, "runId6");

        return createHitWithSource(source);
    }

    private String getFileContents() throws Exception {
        URI fileLocation = Objects.requireNonNull(this.getClass().getClassLoader().getResource("GetWorkflowDetails.json")).toURI();
        return Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

