package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingServiceTest {
    @Mock
    private JestClient client;

    @Mock
    private IndexPatternBuilder indexPatternBuilder;

    private TxTrackingService service;

    @Before
    public void setUp() {
        service = new TxTrackingService(client, new GetWorkflowsResolver(),
                new GetWorkflowDetailsResolver(new S3SignatureService()),
                new GetEventDetailsResolver(), indexPatternBuilder);
        when(indexPatternBuilder.getEventIndexNamePattern()).thenReturn("");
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
}
