package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.txtracking.model.*;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingServiceTest {
    @Mock
    private JestClient client;
    private TxTrackingService service;

    @Before
    public void setUp(){
        service = new TxTrackingService(client);
    }

    @Test
    public void shouldReturnEmptyRootWorkflowList() throws Exception {
        SearchResult result = new SearchResult(new Gson());
        GetRootWorkflowsRequest request = GetRootWorkflowsRequest.builder().build();
        when(client.execute(any())).thenReturn(result);
        request.setInboundFilename("fileName");
        GetRootWorkflowsResult result1 = service.getRootWorkflows(request);
        assertThat(result1.getRootWorkflows()).isEmpty();
    }

    @Test
    public void shouldReturnEmptyChildWorkflowList() throws Exception {
        SearchResult result = new SearchResult(new Gson());
        GetChildWorkflowsRequest request = new GetChildWorkflowsRequest("test");
        when(client.execute(any())).thenReturn(result);
        GetChildWorkflowsResult result1 = service.getChildWorkflows(request);
        assertThat(result1.getWorkflowIds()).isEmpty();
    }

    @Test
    public void shouldReturnEmptyWorkflowDetails() throws Exception {
        SearchResult result = new SearchResult(new Gson());
        GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest("test");
        when(client.execute(any())).thenReturn(result);
        GetWorkflowDetailsResult result1 = service.getWorkflowDetails(request);
        assertThat(result1.getWorkflow().getComponents()).isEmpty();
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}
