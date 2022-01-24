package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetWorkflowDetailsResolverTest {

    private GetWorkflowDetailsResolver getWorkflowDetailsResolver;

    @Test
    public void shouldIncludeWorkflowInESRequest() throws Exception {
        //given
        getWorkflowDetailsResolver = new GetWorkflowDetailsResolver(new S3SignatureService());
        GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest("workflowId");

        //when
        SearchSourceBuilder searchSourceBuilder = getWorkflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);

        //then
        JSONAssert.assertEquals(getFileContents("GetWorkflowDetails.json"), searchSourceBuilder.toString(), true);
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

