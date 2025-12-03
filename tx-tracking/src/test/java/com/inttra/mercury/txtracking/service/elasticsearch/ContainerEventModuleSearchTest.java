package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.gson.Gson;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.config.TxTrackingESConfiguration;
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
    private final String containerOutboundS3FileName = "IGNORED - no outbound generated";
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
}
