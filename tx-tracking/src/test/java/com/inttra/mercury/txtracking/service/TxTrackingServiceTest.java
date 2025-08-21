package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.service.elasticsearch.ModuleSearch;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingServiceTest {
    @Mock
    private JestClient client;

    @Mock
    private IndexPatternBuilder indexPatternBuilder;

    @Mock
    private ModuleSearch moduleSearch;

    @Mock
    private StorageClient storageClient;

    Map<ModuleType, ModuleSearch> moduleSearchMap;

    private TxTrackingService service;

    @Before
    public void setUp() {
        moduleSearchMap = Map.of(ModuleType.ContainerEvent, moduleSearch);
        service = new TxTrackingService(client, new GetWorkflowsResolver(),
                new GetWorkflowDetailsResolver(new S3SignatureService(storageClient), storageClient),
                new GetEventDetailsResolver(), indexPatternBuilder, moduleSearchMap);
        when(indexPatternBuilder.getAggIndexNamePattern()).thenReturn("");
    }

    @Test
    public void shouldReturnEmptyWorkflowList() throws Exception {
        //given
        SearchResult result = new SearchResult(new Gson());
        when(client.execute(any())).thenReturn(result);
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        GetWorkflowsRequest request = GetWorkflowsRequest.builder().queryParams(queryParams).build();

        //when
        GetWorkflowsResult result1 = service.getWorkflows(request);

        //then
        assertThat(result1.getWorkflows()).isEmpty();
    }

    @Test
    public void shouldReturnEmptyWorkflowDetails() throws Exception {
        //given
        SearchResult result = new SearchResult(new Gson());
        GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest("test");
        when(client.execute(any())).thenReturn(result);

        //when
        GetWorkflowDetailsResult result1 = service.getWorkflowDetails(request);

        //then
        assertThat(result1.getWorkflow()).isNull();
    }

    @Test
    public void invalidModuleType() throws Exception {
        //given
        ModuleType invalidModuleType = ModuleType.AIS;
        //when
        GetWorkflowsResult result1 = service.performModuleSearch(invalidModuleType, new MultivaluedHashMap<>());

        //then
        assertThat(result1.getWorkflows()).isNull();
    }

    @Test
    public void validModuleType() throws Exception {
        //given
        ModuleType validModuleType = ModuleType.ContainerEvent;
        GetWorkflowsResult expectedResult = new GetWorkflowsResult(1, new ArrayList<String>());
        when(moduleSearch.getSearchResults(any())).thenReturn(expectedResult);

        //when
        GetWorkflowsResult result1 = service.performModuleSearch(validModuleType, new MultivaluedHashMap<>());

        //then
        assertThat(result1).isEqualTo(expectedResult);
    }
}
