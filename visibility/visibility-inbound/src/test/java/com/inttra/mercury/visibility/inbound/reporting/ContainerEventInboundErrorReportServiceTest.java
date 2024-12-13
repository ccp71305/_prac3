package com.inttra.mercury.visibility.inbound.reporting;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.inbound.config.ESTrackingConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContainerEventInboundErrorReportServiceTest {
    @Mock
    private RestHighLevelClient restHighLevelClient;

    @Mock
    private SearchResponse response;

    @Mock
    private ClearScrollResponse clearScrollResponse;

    @Mock
    private SearchHits searchHits;

    @Mock
    private SearchHit searchHit;

    private SearchHit[] searchHitsArray = new SearchHit[1];

    private String sourceMapJson = "{\n" +
            " \"eventId\": \"a1fdc658-516f-4cf9-867b-3b75185b24eb\",\n" +
            " \"runId\": \"1d11aac8-b026-404f-803e-89ef73dbb342\",\n" +
            " \"runTag\": \"visibility-inboundRun\",\n" +
            " \"category\": \"system\",\n" +
            " \"component\": \"visibility-inbound\",\n" +
            " \"timestamp\": \"2021-07-19 20:20:10.59\",\n" +
            " \"workflowId\": \"87bbf004-1041-4534-9cb7-9131978977e3\",\n" +
            " \"parentWorkflowId\": \"d2854bfd-95f6-4263-b693-7022aeb081ee\",\n" +
            " \"rootWorkflowId\": \"d2854bfd-95f6-4263-b693-7022aeb081ee\",\n" +
            " \"startTimestamp\": \"2021-07-19 20:20:10.59\",\n" +
            " \"endTimestamp\": \"2021-07-19 20:20:10.60\",\n" +
            " \"type\": \"closeRun\",\n" +
            " \"status\": \"success\",\n" +
            " \"messages\": {\n" +
            "  \"pickUpMessage\": \"{\\\"messageId\\\":\\\"97c0872f-bcd5-4ae9-9d05-87f4c80208ee\\\",\\\"workflowId\\\":\\\"3b6966ce-844e-41b1-ac07-16fb0ffa1c32\\\",\\\"rootWorkflowId\\\":\\\"d2854bfd-95f6-4263-b693-7022aeb081ee\\\",\\\"parentWorkflowId\\\":\\\"d2854bfd-95f6-4263-b693-7022aeb081ee\\\",\\\"bucket\\\":\\\"inttra2-qa-workspace\\\",\\\"fileName\\\":\\\"d2854bfd-95f6-4263-b693-7022aeb081ee/c844b2ef-0e1e-4e7b-8ad2-9e28b4108c22\\\",\\\"component\\\":\\\"ce-transformer\\\",\\\"exitStatus\\\":\\\"success\\\",\\\"timestamp\\\":\\\"2021-07-19 20:20:09.20\\\",\\\"projections\\\":{\\\"originalFileName\\\":\\\"MIN-RequiredData5-T&T.txt\\\",\\\"inboundS3FileName\\\":\\\"315_IFTSTA/20210719/carriers/CA2000/MIN-RequiredData5-T&T.txt\\\",\\\"interchangeControlReferenceNumber\\\":\\\"1000001\\\",\\\"formatCode\\\":\\\"I_TT_IFTSTA_D99B_V_2_0\\\",\\\"mftId\\\":\\\"CA2000\\\",\\\"s3EventCreationTime\\\":\\\"2021-07-19 14:58:52.37\\\",\\\"inftpfilepickuptime\\\":\\\"2021-07-19 14:58:55.00\\\",\\\"contextCode\\\":\\\"publishContainerEvent\\\",\\\"xlogId\\\":\\\"9000000000000000000234092761\\\",\\\"integrationProfileId\\\":\\\"2\\\",\\\"documentControlNumber\\\":\\\"1\\\",\\\"pickupFileName\\\":\\\"315_IFTSTA/20210719/carriers/CA2000/MIN-RequiredData5-T&T.txt\\\",\\\"formatId\\\":\\\"142\\\",\\\"dispatcherStartRunTime\\\":\\\"2021-07-19 14:58:58.22\\\",\\\"ediId\\\":\\\"CA2000\\\",\\\"fileType\\\":\\\"315_IFTSTA\\\",\\\"integrationProfileFormatId\\\":\\\"1726\\\"}}\"\n" +
            " },\n" +
            " \"eventContent\": {\n" +
            "  \"messageId\": \"381f43a4-81a4-4230-8829-663c4ec79454\",\n" +
            "  \"workflowId\": \"87bbf004-1041-4534-9cb7-9131978977e3\",\n" +
            "  \"rootWorkflowId\": \"d2854bfd-95f6-4263-b693-7022aeb081ee\",\n" +
            "  \"parentWorkflowId\": \"d2854bfd-95f6-4263-b693-7022aeb081ee\",\n" +
            "  \"bucket\": \"inttra2-qa-workspace\",\n" +
            "  \"fileName\": \"d2854bfd-95f6-4263-b693-7022aeb081ee/c844b2ef-0e1e-4e7b-8ad2-9e28b4108c22\",\n" +
            "  \"component\": \"visibility-inbound\",\n" +
            "  \"exitStatus\": \"success\",\n" +
            "  \"timestamp\": \"2021-07-19 20:20:10.59\",\n" +
            "  \"projections\": {\n" +
            "   \"originalFileName\": \"MIN-RequiredData5-T&T.txt\",\n" +
            "   \"inboundS3FileName\": \"315_IFTSTA/20210719/carriers/CA2000/MIN-RequiredData5-T&T.txt\",\n" +
            "   \"interchangeControlReferenceNumber\": \"1000001\",\n" +
            "   \"formatCode\": \"I_TT_IFTSTA_D99B_V_2_0\",\n" +
            "   \"mftId\": \"CA2000\",\n" +
            "   \"s3EventCreationTime\": \"2021-07-19 14:58:52.37\",\n" +
            "   \"inftpfilepickuptime\": \"2021-07-19 14:58:55.00\",\n" +
            "   \"contextCode\": \"publishContainerEvent\",\n" +
            "   \"xlogId\": \"9000000000000000000234092761\",\n" +
            "   \"integrationProfileId\": \"2\",\n" +
            "   \"documentControlNumber\": \"1\",\n" +
            "   \"pickupFileName\": \"315_IFTSTA/20210719/carriers/CA2000/MIN-RequiredData5-T&T.txt\",\n" +
            "   \"formatId\": \"142\",\n" +
            "   \"dispatcherStartRunTime\": \"2021-07-19 14:58:58.22\",\n" +
            "   \"ediId\": \"CA2000\",\n" +
            "   \"fileType\": \"315_IFTSTA\",\n" +
            "   \"integrationProfileFormatId\": \"1726\"\n" +
            "  }\n" +
            " },\n" +
            " \"tokens\": {\n" +
            "  \"containerEventId\": \"79e6f0fb-1fc7-4374-89ce-0b86f7cc8b37\",\n" +
            "  \"pickupQueue\": \"https://sqs.us-east-1.amazonaws.com/642960533737/inttra2_qa_sqs_ce_validate\",\n" +
            "  \"statusEventCode\": \"A\",\n" +
            "  \"statusEventDate\": \"202109191815\",\n" +
            "  \"statusEventLocation\": \"INDEL\",\n" +
            "  \"equipmentIdentifier\": \"ABDC123456\",\n" +
            "  \"scac\": \"CA20\",\n" +
            "  \"billOfLadingReferences\": \"BM-SI_JULY1902\",\n" +
            "  \"carrierBookingReference\": \"BK-SI_JULY1902\"\n" +
            " },\n" +
            " \"annotations\": {\n" +
            "  \"Annotations\": [\n" +
            "   {\n" +
            "    \"type\": \"Error\",\n" +
            "    \"code\": \"/exception/transformer/business/messagePipeline/transformationException\",\n" +
            "    \"value\": \"Transformation failed\"\n" +
            "   }\n" +
            "  ]\n" +
            " }\n" +
            "}";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Map<String, Object> sourceMap;
    private ContainerEventInboundErrorReportService containerEventInboundErrorReportService;
    private VisibilityInboundApplicationConfig visibilityInboundApplicationConfig;

    @BeforeEach
    public void setup() throws IOException {
        visibilityInboundApplicationConfig = new VisibilityInboundApplicationConfig();
        ESTrackingConfig esTrackingConfig = new ESTrackingConfig();
        esTrackingConfig.setIndex("index");
        esTrackingConfig.setMaxResults(100);
        esTrackingConfig.setMaxResultSize(100);
        visibilityInboundApplicationConfig.setEsTrackingConfig(esTrackingConfig);
        searchHitsArray[0] = searchHit;
        sourceMap = objectMapper.readValue(sourceMapJson, new TypeReference<Map<String, Object>>(){});
        containerEventInboundErrorReportService = new ContainerEventInboundErrorReportService(restHighLevelClient, visibilityInboundApplicationConfig);
    }

    @Test
    public void validTest() throws IOException {
        when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(response.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(searchHitsArray,null);
        when(response.getScrollId()).thenReturn("1");
        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
        when(restHighLevelClient.scroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(restHighLevelClient.clearScroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
        when(clearScrollResponse.isSucceeded()).thenReturn(true);
        String expected =  String.join(",",
                "MIN-RequiredData5-T&T.txt",
                "2021-07-19 14:58:52.37",
                "1000001",
                "CA2000",
                "2021-07-19 20:20:10.59",
                "CA20",
                "ABDC123456",
                "BK-SI_JULY1902",
                "BM-SI_JULY1902",
                "INDEL",
                "A",
                "2021-09-19 18:15",
                "Transformation failed");
        List<String> result = containerEventInboundErrorReportService.getInboundErrorsByScac("test", LocalDateTime.now(), LocalDateTime.now());
        assertEquals(2, result.size());
        assertEquals(expected, result.get(1));
    }

    @Test
    public void noErrors() throws IOException {
        Map<String, Object> sourceMap = objectMapper.readValue(sourceMapJson, new TypeReference<Map<String, Object>>(){});
        sourceMap.remove("annotations");
        when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(response.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(searchHitsArray,null);
        when(response.getScrollId()).thenReturn("1");
        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
        when(restHighLevelClient.scroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(restHighLevelClient.clearScroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
        when(clearScrollResponse.isSucceeded()).thenReturn(true);
        List<String> result = containerEventInboundErrorReportService.getInboundErrorsByScac("test", LocalDateTime.now(), LocalDateTime.now());
        assertEquals(1, result.size());
    }

    @Test
    public void noResultsErrors() throws IOException {
        when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(response.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(null,null);
        when(response.getScrollId()).thenReturn("1");
        when(restHighLevelClient.clearScroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
        when(clearScrollResponse.isSucceeded()).thenReturn(true);
        List<String> result = containerEventInboundErrorReportService.getInboundErrorsByScac("test", LocalDateTime.now(), LocalDateTime.now());
        assertEquals(1, result.size());
    }

    @Test
    public void validateGetInboundErrorsByEdiId() throws IOException {
        assertThrows(IllegalArgumentException.class, ()->containerEventInboundErrorReportService.getInboundErrorsByEdiId(null, null, null));
        assertThrows(IllegalArgumentException.class, ()->containerEventInboundErrorReportService.getInboundErrorsByEdiId("CA2000", null, null));
        assertThrows(IllegalArgumentException.class, ()->containerEventInboundErrorReportService.getInboundErrorsByEdiId("CA2000", LocalDateTime.now(), null));

        when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(response);
        when(response.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(null,null);
        when(response.getScrollId()).thenReturn("1");
        when(restHighLevelClient.clearScroll(any(), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
        when(clearScrollResponse.isSucceeded()).thenReturn(true);
        assertNotNull(containerEventInboundErrorReportService.getInboundErrorsByEdiId("CA2000", LocalDateTime.now(), LocalDateTime.now()));
    }
}