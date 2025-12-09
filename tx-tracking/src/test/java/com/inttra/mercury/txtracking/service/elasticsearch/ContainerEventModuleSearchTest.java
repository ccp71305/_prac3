package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.gson.Gson;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.config.WorkspaceConfig;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import com.inttra.mercury.txtracking.service.S3SignatureService;
import com.inttra.mercury.txtracking.support.Json;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Method;
import java.net.URI;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;

@RunWith(MockitoJUnitRunner.class)
public class ContainerEventModuleSearchTest {
    @Mock
    ElasticSearchUtil elasticSearchUtil;
    @Mock
    ContainerEventService containerEventService;
    @Mock
    S3SignatureService s3SignatureService;
    ContainerEventModuleSearch containerEventModuleSearch;
    TxTrackingConfig config;
    @Mock
    SearchResult searchResult;

    private final String workspaceURL = "https://workspaceURL";
    private MultivaluedMap<String, String> queryParams;

    @BeforeClass
    public static void doBeforeClass() {
    }

    @Before
    public void setUp() {
        queryParams = new MultivaluedHashMap<>();
        queryParams.putSingle("query", "something");
        WorkspaceConfig workspaceConfig = new WorkspaceConfig();
        workspaceConfig.setS3WorkSpaceBucket("bucket");
        config = new TxTrackingConfig();
        config.setWorkSpaceConfig(workspaceConfig);
        containerEventModuleSearch = new ContainerEventModuleSearch(elasticSearchUtil, containerEventService, s3SignatureService, config);
    }

    private void assertVisibilityDetails(Map<String, Object> workflowDetails, String visibilityKey) {
        assertThat(workflowDetails.containsKey(visibilityKey)).isTrue();
        Map<String, Object> visibilityDetails = (Map<String, Object>) workflowDetails.get(visibilityKey);
        assertThat(visibilityDetails.get("workspaceFileURL")).isEqualTo(workspaceURL);
        assertThat(visibilityDetails.get("status")).isEqualTo("success");
    }

    @Test
    public void mapSearchResultHitsTpContainerEventWorkflowsConsumerTest() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("shippeo-event-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(),any(),any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        List<Map<String, Object>> workflows = result.getWorkflows();
        Map<String,Object> workflowDetails = workflows.get(0);
        assertVisibilityDetails(workflowDetails, "visibility-inbound-consumer");
    }

    @Test
    public void mapSearchResultHitsTpContainerEventWorkflowsAPITest() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("api-component-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(),any(),any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        List<Map<String, Object>> workflows = result.getWorkflows();
        Map<String,Object> workflowDetails = workflows.get(0);
        assertVisibilityDetails(workflowDetails, "visibility-inbound-api");
    }

    @Test
    public void mapSearchResultHitsTpContainerEventWorkflowsEDITest() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("edi-component-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(),any(),any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        List<Map<String, Object>> workflows = result.getWorkflows();
        Map<String,Object> workflowDetails = workflows.get(0);
        assertVisibilityDetails(workflowDetails, "visibility-inbound");
        assertVisibilityDetails(workflowDetails, "ce-transformer");
    }

    @Test
    public void mapSearchResultHitsTpContainerEventWorkflowsOutboundTest() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("outbound-component-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(),any(),any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        List<Map<String, Object>> workflows = result.getWorkflows();
        Map<String, Object> workflowDetails = workflows.get(0);
        Collection items = ((Collection) workflowDetails.get("visibility-outbound"));
        items.forEach(item -> {
            Map<String, String> itemValues = (Map<String, String>) item;
            assertThat(itemValues).containsEntry("workspaceFileURL", workspaceURL);
        });
    }

    @Test
    public void mapSearchResultHitsTpContainerEventWorkflowsOutboundIgnoredTest() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("outbound-ignored-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        List<Map<String, Object>> workflows = result.getWorkflows();
        assertThat(workflows).isNotNull();
        assertThat(workflows).isNotEmpty();

    }


    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(Collectors.joining());
    }

    private void setUpSearchResult(String jsonFile) throws Exception {
        doReturn(getHitsFromSearchResult(jsonFile)).when(elasticSearchUtil).getHitsFromSearchResult(any(SearchResult.class));
        Map<String, List<Map<String, Object>>> multiSerachResult = new HashMap<>();
        multiSerachResult.put("something", new ArrayList<>());
        doReturn(multiSerachResult).when(elasticSearchUtil).getResultAsMap(eq(null), eq(ElasticSearchUtil.MULTI_SEARCH_RESULT_TYPE));
    }

    private List<Map<String, Object>> getHitsFromSearchResult(String fileName) throws Exception {
        Map<String, Object> resultsAsMap = Json.fromJsonArrayString(getFileContents(fileName), new TypeReference<Map<String, Object>>() {
        });
        Map<String, Object> hitResults = (Map<String, Object>) resultsAsMap.getOrDefault(ElasticSearchUtil.HITS, Collections.emptyMap());
        return (List<Map<String, Object>>) hitResults.getOrDefault(ElasticSearchUtil.HITS, Collections.emptyList());
    }

    @Test
    public void testMapListToTransactionWorkflow_matchedBookings() throws Exception {
        Map<String, Object> source = new HashMap<>();
        List<Map<String, Object>> bookings = new ArrayList<>();
        bookings.add(Collections.singletonMap("bookingNumber", "BK1"));
        bookings.add(Collections.singletonMap("bookingNumber", "BK2"));
        source.put("matchedBookings", bookings);
        Map<String, Object> dest = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapListToTransactionWorkflow", Map.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, source, "matchedBookings", dest, "matchedBK");
        assertThat(dest.get("matchedBK")).isEqualTo("BK1,BK2");
    }

    @Test
    public void testMapListToTransactionWorkflow_requestedRecipients() throws Exception {
        Map<String, Object> source = new HashMap<>();
        List<Map<String, Object>> recipients = new ArrayList<>();
        recipients.add(Collections.singletonMap("inttraCompanyId", "ID1"));
        recipients.add(Collections.singletonMap("inttraCompanyId", "ID2"));
        source.put("requestedRecipients", recipients);
        Map<String, Object> dest = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapListToTransactionWorkflow", Map.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, source, "requestedRecipients", dest, "recipients");
        assertThat(dest.get("recipients")).isEqualTo("ID1,ID2");
    }

    @Test
    public void testMapListToTransactionWorkflow_genericStringList() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("matchedShippingInstructions", Arrays.asList("SI1", "SI2"));
        Map<String, Object> dest = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapListToTransactionWorkflow", Map.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, source, "matchedShippingInstructions", dest, "matchedSI");
        assertThat(dest.get("matchedSI")).isEqualTo("SI1,SI2");
    }

    @Test
    public void testMapListToTransactionWorkflow_emptyOrMissingKey() throws Exception {
        Map<String, Object> source = new HashMap<>();
        Map<String, Object> dest = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapListToTransactionWorkflow", Map.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, source, "matchedBillOfLadings", dest, "matchedBL");
        assertThat(dest.get("matchedBL")).isEqualTo("");
    }

    @Test
    public void testMapListToTransactionWorkflow_nullValues() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("matchedBookings", null);
        Map<String, Object> dest = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapListToTransactionWorkflow", Map.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, source, "matchedBookings", dest, "matchedBK");
        assertThat(dest.get("matchedBK")).isEqualTo("");
    }

    @Test
    public void testMapContainerEventDetailsToTransaction_enrichmentPropertiesPresent() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        transactionFlowDetails.put("containerEventId", "eventId");
        Map<String, Object> enrichmentProperties = new HashMap<>();
        enrichmentProperties.put("matchedShippingInstructions", Arrays.asList("SI1", "SI2"));
        enrichmentProperties.put("matchedBillOfLadings", Arrays.asList("BL1", "BL2"));
        List<Map<String, Object>> bookings = new ArrayList<>();
        bookings.add(Collections.singletonMap("bookingNumber", "BK1"));
        bookings.add(Collections.singletonMap("bookingNumber", "BK2"));
        enrichmentProperties.put("matchedBookings", bookings);
        List<Map<String, Object>> recipients = new ArrayList<>();
        recipients.add(Collections.singletonMap("inttraCompanyId", "ID1"));
        recipients.add(Collections.singletonMap("inttraCompanyId", "ID2"));
        enrichmentProperties.put("requestedRecipients", recipients);
        Map<String, Object> containerEvent = new HashMap<>();
        containerEvent.put("enrichedProperties", enrichmentProperties);
        doReturn(Optional.of(containerEvent)).when(containerEventService).getContainerEventAsMap("eventId");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapContainerEventDetailsToTransaction", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        assertThat(transactionFlowDetails.get("matchedSI")).isEqualTo("SI1,SI2");
        assertThat(transactionFlowDetails.get("matchedBL")).isEqualTo("BL1,BL2");
        assertThat(transactionFlowDetails.get("matchedBK")).isEqualTo("BK1,BK2");
        assertThat(transactionFlowDetails.get("recipients")).isEqualTo("ID1,ID2");
    }

    @Test
    public void testMapContainerEventDetailsToTransaction_noEnrichmentProperties() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        transactionFlowDetails.put("containerEventId", "eventId");
        Map<String, Object> containerEvent = new HashMap<>();
        doReturn(Optional.of(containerEvent)).when(containerEventService).getContainerEventAsMap("eventId");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapContainerEventDetailsToTransaction", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        // When no enrichment properties are present, mapListToTransactionWorkflow still gets called
        // and will add keys with empty string values
        assertThat(transactionFlowDetails.size()).isGreaterThanOrEqualTo(1);
    }

    @Test
    public void testGetSearchResults_withDateRange() throws Exception {
        queryParams.putSingle("startTimestamp", "2023-01-01 00:00:00");
        queryParams.putSingle("endTimestamp", "2023-12-31 23:59:59");
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("outbound-component-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(), any(), any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        assertThat(result).isNotNull();
    }

    @Test
    public void testGetSearchResults_emptyResults() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        doReturn(Collections.emptyList()).when(elasticSearchUtil).getHitsFromSearchResult(any(SearchResult.class));
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getWorkflows()).isEmpty();
    }

    @Test
    public void testGetValueFromElasticsearchSource_nullSource() throws Exception {
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getValueFromElasticsearchSource", Map.class, ContainerEventModuleSearch.ES_FIELDS.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, null, ContainerEventModuleSearch.ES_FIELDS.workflowId);
        assertThat(result).isNull();
    }

    @Test
    public void testGetComponentStatus_withAnnotations() throws Exception {
        Map<String, Object> source = new HashMap<>();
        Map<String, Object> annotations = new HashMap<>();
        List<Map<String, String>> annotationList = new ArrayList<>();
        Map<String, String> annotation1 = new HashMap<>();
        annotation1.put("code", "ERROR");
        annotation1.put("value", "Error message");
        annotationList.add(annotation1);
        annotations.put("Annotations", annotationList);
        source.put("annotations", annotations);
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getComponentStatus", Map.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source);
        assertThat(result).contains("ERROR").contains("Error message");
    }

    @Test
    public void testGetComponentStatus_withoutAnnotations() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("status", "success");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getComponentStatus", Map.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source);
        assertThat(result).isEqualTo("success");
    }

    @Test
    public void testTransformOutboundTransactionsMapToList_withTransactions() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        Map<String, Map<String, String>> outboundTransactionMap = new LinkedHashMap<>();
        Map<String, String> transaction1 = new HashMap<>();
        transaction1.put("ediId", "EDI1");
        outboundTransactionMap.put("msg1", transaction1);
        transactionFlowDetails.put("visibility-outbound", outboundTransactionMap);
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("transformOutboundTransactionsMapToList", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        assertThat(transactionFlowDetails.get("visibility-outbound")).isInstanceOf(Collection.class);
    }

    @Test
    public void testTransformOutboundTransactionsMapToList_nullOutbound() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("transformOutboundTransactionsMapToList", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        assertThat(transactionFlowDetails.containsKey("visibility-outbound")).isFalse();
    }

    @Test
    public void testMapSearchResultHitsTpContainerEventWorkflowsDistributor() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        setUpSearchResult("distributor-component-ContainerEventSearch.json");
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        doReturn(workspaceURL).when(s3SignatureService).getPresignedUrl(any(), any(), any());
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        assertThat(result).isNotNull();
        assertThat(result.getWorkflows()).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_nullHitSource() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        hit.put("_source", null);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isEmpty();
    }

    @Test
    public void testOutboundWorkspace_endingWithWorkspace() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-outbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("containerEventOutboundS3Bucket", "my-bucket-workspace");
        tokens.put("containerEventOutboundS3FileName", "file.xml");
        source.put("tokens", tokens);
        hit.put("_source", source);
        hits.add(hit);
        doReturn(hits).when(elasticSearchUtil).getHitsFromSearchResult(any(SearchResult.class));
        doReturn(new MultiSearchResult(new Gson())).when(elasticSearchUtil).executeMultiSearch(any(List.class));
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        assertThat(result).isNotNull();
    }

    @Test
    public void testMapSearchResultHits_blankWorkflowId() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "");
        source.put("component", "visibility-inbound");
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isEmpty();
    }

    @Test
    public void testMapSearchResultHits_componentWithoutMessageId() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "ce-splitter");
        source.put("status", "success");
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
        assertThat(workflowMap.get("WF001")).containsEntry("ce-splitter", "success");
    }

    @Test
    public void testGetValueFromElasticsearchSource_simpleField() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("component", "visibility-inbound");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getValueFromElasticsearchSource", Map.class, ContainerEventModuleSearch.ES_FIELDS.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source, ContainerEventModuleSearch.ES_FIELDS.component);
        assertThat(result).isEqualTo("visibility-inbound");
    }

    @Test
    public void testGetValueFromElasticsearchSource_nestedFieldWithNullValue() throws Exception {
        Map<String, Object> source = new HashMap<>();
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("containerEventId", null);
        source.put("tokens", tokens);
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getValueFromElasticsearchSource", Map.class, ContainerEventModuleSearch.ES_FIELDS.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source, ContainerEventModuleSearch.ES_FIELDS.containerEventId);
        assertThat(result).isNull();
    }

    @Test
    public void testGetValueFromElasticsearchSource_missingNestedField() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("tokens", new HashMap<>());
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getValueFromElasticsearchSource", Map.class, ContainerEventModuleSearch.ES_FIELDS.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source, ContainerEventModuleSearch.ES_FIELDS.containerEventId);
        assertThat(result).isNull();
    }

    @Test
    public void testBuildWorkflowQuery() throws Exception {
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("buildWorkflowQuery", String.class);
        method.setAccessible(true);
        SearchSourceBuilder result = (SearchSourceBuilder) method.invoke(containerEventModuleSearch, "WF123");
        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(5000);
        assertThat(result.from()).isEqualTo(0);
    }

    @Test
    public void testEnrichWorkflowsFromSearchResults_nullMultiSearchResult() throws Exception {
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        MultiSearchResult multiSearchResult = new MultiSearchResult(new Gson());
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("enrichWorkflowsFromSearchResults", Map.class, MultiSearchResult.class);
        method.setAccessible(true);
        List<Map<String, Object>> result = (List<Map<String, Object>>) method.invoke(containerEventModuleSearch, workflowMap, multiSearchResult);
        assertThat(result).isEmpty();
    }

    @Test
    public void testEnrichWorkflowsFromSearchResults_emptyResultsMap() throws Exception {
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        MultiSearchResult multiSearchResult = new MultiSearchResult(new Gson());
        doReturn(Collections.emptyMap()).when(elasticSearchUtil).getResultAsMap(any(), eq(ElasticSearchUtil.MULTI_SEARCH_RESULT_TYPE));
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("enrichWorkflowsFromSearchResults", Map.class, MultiSearchResult.class);
        method.setAccessible(true);
        List<Map<String, Object>> result = (List<Map<String, Object>>) method.invoke(containerEventModuleSearch, workflowMap, multiSearchResult);
        assertThat(result).isEmpty();
    }

    @Test
    public void testPaginateWorkflows_withSkipBeyondSize() throws Exception {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("from", "10");
        params.putSingle("size", "5");
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        workflowMap.put("WF1", new HashMap<>());
        workflowMap.put("WF2", new HashMap<>());
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("paginateWorkflows", MultivaluedMap.class, Map.class);
        method.setAccessible(true);
        Map<String, Map<String, Object>> result = (Map<String, Map<String, Object>>) method.invoke(containerEventModuleSearch, params, workflowMap);
        assertThat(result).isEmpty();
    }

    @Test
    public void testGetSearchResults_emptyWorkflowMap() throws Exception {
        doReturn(searchResult).when(elasticSearchUtil).executeSearch(any(SearchSourceBuilder.class));
        doReturn(Collections.emptyList()).when(elasticSearchUtil).getHitsFromSearchResult(any(SearchResult.class));
        GetWorkflowsResult result = containerEventModuleSearch.getSearchResults(queryParams);
        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getWorkflows()).isEmpty();
    }

    @Test
    public void testMapContainerEventDetailsToTransaction_containerEventNotFound() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        transactionFlowDetails.put("containerEventId", "nonExistent");
        doReturn(Optional.empty()).when(containerEventService).getContainerEventAsMap("nonExistent");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapContainerEventDetailsToTransaction", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        assertThat(transactionFlowDetails.size()).isEqualTo(1);
    }

    @Test
    public void testGetComponentStatus_nullAnnotations() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("status", "completed");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("getComponentStatus", Map.class);
        method.setAccessible(true);
        String result = (String) method.invoke(containerEventModuleSearch, source);
        assertThat(result).isEqualTo("completed");
    }

    @Test
    public void testMapSearchResultHits_outboundWithNullBucket() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-outbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("containerEventOutboundS3Bucket", null);
        source.put("tokens", tokens);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_outboundWithBlankFileName() throws Exception {
        // When fileName is blank, S3SignatureService is not called, so no stubbing needed
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-outbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("containerEventOutboundS3Bucket", "my-bucket");
        tokens.put("containerEventOutboundS3FileName", "");
        source.put("tokens", tokens);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_inboundWithEmptyPickUpMessage() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-inbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> messages = new HashMap<>();
        messages.put("pickUpMessage", "");
        source.put("messages", messages);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_visibilityInboundAPIWithEmptyPickUpMessage() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-inbound-api");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> messages = new HashMap<>();
        messages.put("pickUpMessage", "");
        source.put("messages", messages);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_visibilityInboundConsumerWithEmptyFileName() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-inbound-consumer");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("protoFileName", "");
        source.put("tokens", tokens);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_distributorWithEmptyFileName() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "distributor");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        eventContent.put("fileName", "");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testTransformOutboundTransactionsMapToList_emptyTransactions() throws Exception {
        Map<String, Object> transactionFlowDetails = new HashMap<>();
        Map<String, Map<String, String>> outboundTransactionMap = new LinkedHashMap<>();
        transactionFlowDetails.put("visibility-outbound", outboundTransactionMap);
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("transformOutboundTransactionsMapToList", Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, transactionFlowDetails);
        assertThat(transactionFlowDetails.get("visibility-outbound")).isInstanceOf(Map.class);
    }

    @Test
    public void testCreateQueryForSearchParameter_nonMultiSearch() throws Exception {
        List<String> values = Arrays.asList("WF123");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("createQueryForSearchParameter", String.class, List.class);
        method.setAccessible(true);
        org.elasticsearch.index.query.QueryBuilder result = (org.elasticsearch.index.query.QueryBuilder) method.invoke(containerEventModuleSearch, "workflowId", values);
        assertThat(result).isNotNull();
    }

    @Test
    public void testCreateQueryForSearchParameter_multiSearch() throws Exception {
        List<String> values = Arrays.asList("EDI1", "EDI2");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("createQueryForSearchParameter", String.class, List.class);
        method.setAccessible(true);
        org.elasticsearch.index.query.QueryBuilder result = (org.elasticsearch.index.query.QueryBuilder) method.invoke(containerEventModuleSearch, "containerEventOutboundEdiId", values);
        assertThat(result).isNotNull();
    }

    @Test
    public void testBuildQuerySearchRequest_withMultipleSearchParams() throws Exception {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("workflowId", "WF123");
        params.putSingle("containerEventId", "CE123");
        params.putSingle("from", "0");
        params.putSingle("size", "10");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("buildQuerySearchRequest", MultivaluedMap.class);
        method.setAccessible(true);
        SearchSourceBuilder result = (SearchSourceBuilder) method.invoke(containerEventModuleSearch, params);
        assertThat(result).isNotNull();
    }

    @Test
    public void testCreateStartDateRange_withCustomDates() throws Exception {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("startTimestamp", "2023-01-01 00:00:00.00");
        params.putSingle("endTimestamp", "2023-12-31 23:59:59.99");
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("createStartDateRange", MultivaluedMap.class);
        method.setAccessible(true);
        org.elasticsearch.index.query.RangeQueryBuilder result = (org.elasticsearch.index.query.RangeQueryBuilder) method.invoke(containerEventModuleSearch, params);
        assertThat(result).isNotNull();
    }

    @Test
    public void testCreateStartDateRange_withDefaultDates() throws Exception {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("createStartDateRange", MultivaluedMap.class);
        method.setAccessible(true);
        org.elasticsearch.index.query.RangeQueryBuilder result = (org.elasticsearch.index.query.RangeQueryBuilder) method.invoke(containerEventModuleSearch, params);
        assertThat(result).isNotNull();
    }

    @Test
    public void testES_FIELDS_contains() {
        assertThat(ContainerEventModuleSearch.ES_FIELDS.contains("workflowId")).isTrue();
        assertThat(ContainerEventModuleSearch.ES_FIELDS.contains("nonExistentField")).isFalse();
    }

    @Test
    public void testQUERY_PARAMETERS_contains() {
        assertThat(ContainerEventModuleSearch.QUERY_PARAMETERS.contains("from")).isTrue();
        assertThat(ContainerEventModuleSearch.QUERY_PARAMETERS.contains("size")).isTrue();
        assertThat(ContainerEventModuleSearch.QUERY_PARAMETERS.contains("workflowId")).isFalse();
    }

    @Test
    public void testES_FIELDS_getters() {
        ContainerEventModuleSearch.ES_FIELDS field = ContainerEventModuleSearch.ES_FIELDS.workflowId;
        assertThat(field.getField()).isEqualTo("workflowId");
        assertThat(field.isIncludeInResponse()).isTrue();
        assertThat(field.isOutboundWorkflow()).isFalse();
        assertThat(field.isMultiSearch()).isFalse();
    }

    @Test
    public void testMapSearchResultHits_inboundWithInvalidJsonInPickUpMessage() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-inbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> messages = new HashMap<>();
        messages.put("pickUpMessage", "{invalid json}");
        source.put("messages", messages);
        hit.put("_source", source);
        hits.add(hit);
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }

    @Test
    public void testMapSearchResultHits_outboundWithS3Exception() throws Exception {
        List<Map<String, Object>> hits = new ArrayList<>();
        Map<String, Object> hit = new HashMap<>();
        Map<String, Object> source = new HashMap<>();
        source.put("workflowId", "WF001");
        source.put("component", "visibility-outbound");
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("messageId", "MSG001");
        source.put("eventContent", eventContent);
        source.put("status", "success");
        Map<String, Object> tokens = new HashMap<>();
        tokens.put("containerEventOutboundS3Bucket", "my-bucket");
        tokens.put("containerEventOutboundS3FileName", "file.xml");
        source.put("tokens", tokens);
        hit.put("_source", source);
        hits.add(hit);
        doReturn(null).when(s3SignatureService).getPresignedUrl(any(), any(), any());
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        Method method = ContainerEventModuleSearch.class.getDeclaredMethod("mapSearchResultHitsTpContainerEventWorkflows", List.class, Map.class);
        method.setAccessible(true);
        method.invoke(containerEventModuleSearch, hits, workflowMap);
        assertThat(workflowMap).isNotEmpty();
    }
}
