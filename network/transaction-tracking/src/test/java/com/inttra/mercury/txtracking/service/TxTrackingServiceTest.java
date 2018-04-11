package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingServiceTest {
    @Mock
    private JestClient client;
    @InjectMocks
    private TxTrackingService service;

    @Test
    public void shouldReturnEmptyRootWorkflowList() throws Exception {
        //given
        SearchResult result = new SearchResult(new Gson());
        GetRootWorkflowsRequest request = GetRootWorkflowsRequest.builder().build();
        when(client.execute(any())).thenReturn(result);
        request.setInboundFilename("fileName");

        //when
        GetRootWorkflowsResult result1 = service.getRootWorkflows(request);

        //then
        assertThat(result1.getRootWorkflows()).isEmpty();
    }

    @Test
    public void shouldReturnEmptyWorkflowList() throws Exception {
        //given
        SearchResult result = new SearchResult(new Gson());
        when(client.execute(any())).thenReturn(result);
        GetWorkflowsRequest request = GetWorkflowsRequest.builder().build();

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
        assertThat(result1.getWorkflow().getComponents()).isEmpty();
    }
}
