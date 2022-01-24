package com.inttra.mercury.txtracking.service;

import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.skyscreamer.jsonassert.JSONAssert;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class GetEventDetailsResolverTest {

    @Test
    public void shouldIncludeWorkflowInESRequest() throws Exception {
        //given
        GetEventDetailsResolver resolver = new GetEventDetailsResolver();

        //when
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetEventDetails("eventId");

        //then
        JSONAssert.assertEquals(getFileContents("GetEventDetails.json"), searchSourceBuilder.toString(), true);
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

