package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetWorkflowDetailsResolverTest {

    private GetWorkflowDetailsResolver getWorkflowDetailsResolver;

    @Mock
    private StorageClient storageClient;

    @Before
    public void setUp() {
        getWorkflowDetailsResolver = new GetWorkflowDetailsResolver(new S3SignatureService(storageClient), storageClient);
    }

    @Test
    public void shouldIncludeWorkflowInESRequest() throws Exception {
        //given
        GetWorkflowDetailsRequest request = new GetWorkflowDetailsRequest("workflowId");

        //when
        SearchSourceBuilder searchSourceBuilder = getWorkflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);

        //then
        JSONAssert.assertEquals(getFileContents(), searchSourceBuilder.toString(), true);
    }

    private String getFileContents() throws Exception {
        URI fileLocation = Objects.requireNonNull(this.getClass().getClassLoader().getResource("GetWorkflowDetails.json")).toURI();
        return Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

