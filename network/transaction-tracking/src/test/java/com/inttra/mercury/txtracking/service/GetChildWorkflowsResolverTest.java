package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetChildWorkflowsResolverTest {

    @Test
    public void shouldIncludeInboundFileNameinESRequest() throws Exception {
        GetChildWorkflowsRequest request = new GetChildWorkflowsRequest("123456");
        GetChildWorkflowsResolver resolver = new GetChildWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestGetChildWorkflows(request);
        JSONAssert.assertEquals(getFileContents("GetChildWorkflowRequest.json"), searchSourceBuilder.toString(), true);
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

