package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetWorkflowsResolverTest {

    @Test
    public void shouldIncludeSearchParamsInESRequest() throws Exception {
        //given
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put("integrationProfileName", Arrays.asList("aaa"));
        queryParams.put("ediId", Arrays.asList("bbb"));

        GetWorkflowsRequest request = GetWorkflowsRequest.builder().queryParams(queryParams).build();
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowList(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetWorkflowsRequest.json"), searchSourceBuilder.toString(), true);
    }


    @Test
    public void shouldIncludeWorkflowIdInESRequest() throws Exception {
        //given
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put("workflowId", Arrays.asList("12345"));
        GetWorkflowsRequest request = GetWorkflowsRequest.builder().queryParams(queryParams).build();
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowList(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetWorkflowRequest.json"), searchSourceBuilder.toString(), true);
    }

    @Test
    public void shouldIncludeFullTextParams() throws Exception {
        //given
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowListFullTextSearch(
                new GetWorkflowsTextSearchRequest("test", 0, 10));

        //then
        JSONAssert.assertEquals(getFileContents("GetWorkflowRequestForFullTextSearch.json"), searchSourceBuilder.toString(), true);
    }


    @Test
    public void shouldIncludeMultiValueSearchParamsInESRequest() throws Exception {
        //given
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put("inttraReferenceNumber", Arrays.asList("2005522001;2001321045"));

        GetWorkflowsRequest request = GetWorkflowsRequest.builder().queryParams(queryParams).build();
        GetWorkflowsResolver resolver = new GetWorkflowsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowList(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetMultiValueWorkflowRequest.json"), searchSourceBuilder.toString(), true);
    }


    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

