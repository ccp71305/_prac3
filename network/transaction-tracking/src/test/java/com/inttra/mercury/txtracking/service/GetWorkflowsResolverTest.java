package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetWorkflowsResolverTest {

    @Test
    public void shouldIncludeFormatInESRequest() throws Exception {
        //given
        GetWorkflowsRequest request = GetWorkflowsRequest.builder().format("format").build();
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowList(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetWorkflowsRequest.json"), searchSourceBuilder.toString(), true);
    }

    @Test
    public void shouldIncludeRootWorkflowInESRequest() throws Exception {
        //given
        GetWorkflowsRequest request = GetWorkflowsRequest.builder().rootWorkflowId("rootWorkflowId")
                .build();
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowList(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetChildWorkflowRequest.json"), searchSourceBuilder.toString(), true);
    }


    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

