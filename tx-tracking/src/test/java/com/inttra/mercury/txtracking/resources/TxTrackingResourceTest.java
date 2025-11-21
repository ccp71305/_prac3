package com.inttra.mercury.txtracking.resources;

import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import com.inttra.mercury.txtracking.model.PurgeResponse;
import com.inttra.mercury.txtracking.model.ReprocessResponse;
import com.inttra.mercury.txtracking.report.ReportScheduler;
import com.inttra.mercury.txtracking.report.ReportService;
import com.inttra.mercury.txtracking.service.ModuleType;
import com.inttra.mercury.txtracking.service.ReprocessException;
import com.inttra.mercury.txtracking.service.ReprocessService;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import com.inttra.mercury.txtracking.service.csv.CsvWriterService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.PathSegment;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingResourceTest {
    @Mock
    private TxTrackingService service;
    @Mock
    private ReprocessService reprocessService;
    @Mock
    private ReportService reportService;
    @Mock
    private CsvWriterService csvService;
    @Mock
    private ReportScheduler scheduler;
    @InjectMocks
    private TxTrackingResource resource;

    @Test
    public void shouldInvokeServiceOnGetWorkflowDetails() {
        resource.getWorkflowDetails("test");
        Mockito.verify(service).getWorkflowDetails(any(GetWorkflowDetailsRequest.class));
    }

    @Test(expected = TxTrackingException.class)
    public void shouldThrowTxTrackingExceptionWhenSServiceOnGetWorkflowDetails() {
        Mockito.when(service.getWorkflowDetails(any(GetWorkflowDetailsRequest.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        // When
        resource.getWorkflowDetails("test");

        // Then - exception expected
    }

    @Test(expected = TxTrackingException.class)
    public void invalidModuleType() {
        resource.searchByModuleType("test", null);
    }

    @Test
    public void validModuleType() {
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        UriInfo uriInfo = new UriInfo() {
            @Override
            public String getPath() {
                return null;
            }

            @Override
            public String getPath(boolean b) {
                return null;
            }

            @Override
            public List<PathSegment> getPathSegments() {
                return null;
            }

            @Override
            public List<PathSegment> getPathSegments(boolean b) {
                return null;
            }

            @Override
            public URI getRequestUri() {
                return null;
            }

            @Override
            public UriBuilder getRequestUriBuilder() {
                return null;
            }

            @Override
            public URI getAbsolutePath() {
                return null;
            }

            @Override
            public UriBuilder getAbsolutePathBuilder() {
                return null;
            }

            @Override
            public URI getBaseUri() {
                return null;
            }

            @Override
            public UriBuilder getBaseUriBuilder() {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getPathParameters() {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getPathParameters(boolean b) {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getQueryParameters() {
                return queryParams;
            }

            @Override
            public MultivaluedMap<String, String> getQueryParameters(boolean b) {
                return queryParams;
            }

            @Override
            public List<String> getMatchedURIs() {
                return null;
            }

            @Override
            public List<String> getMatchedURIs(boolean b) {
                return null;
            }

            @Override
            public List<Object> getMatchedResources() {
                return null;
            }

            @Override
            public URI resolve(URI uri) {
                return null;
            }

            @Override
            public URI relativize(URI uri) {
                return null;
            }
        };
        ModuleType moduleType = ModuleType.ContainerEvent;
        resource.searchByModuleType(moduleType.getCode(), uriInfo);
        Mockito.verify(service).performModuleSearch(moduleType, queryParams);
    }

    // Tests for GET /workflow endpoint

    @Test
    public void shouldGetWorkflowsWithMultipleQueryParameters() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("workflowId", "wf-456");
        queryParams.add("component", "shipping");
        queryParams.add("status", "success");
        queryParams.add("from", "0");
        queryParams.add("size", "20");

        UriInfo uriInfo = createMockUriInfo(queryParams);

        // When
        resource.getWorkflows(uriInfo);

        // Then
        Mockito.verify(service).getWorkflows(any(GetWorkflowsRequest.class));
    }

    @Test(expected = TxTrackingException.class)
    public void shouldThrowTxTrackingExceptionWhenServiceFails() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("workflowId", "test-workflow");

        UriInfo uriInfo = createMockUriInfo(queryParams);

        Mockito.when(service.getWorkflows(any(GetWorkflowsRequest.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        // When
        resource.getWorkflows(uriInfo);

        // Then - exception expected
    }

    // Helper method to create mock UriInfo
    private UriInfo createMockUriInfo(MultivaluedMap<String, String> queryParams) {
        return new UriInfo() {
            @Override
            public String getPath() { return null; }

            @Override
            public String getPath(boolean b) { return null; }

            @Override
            public List<PathSegment> getPathSegments() { return null; }

            @Override
            public List<PathSegment> getPathSegments(boolean b) { return null; }

            @Override
            public URI getRequestUri() { return null; }

            @Override
            public UriBuilder getRequestUriBuilder() { return null; }

            @Override
            public URI getAbsolutePath() { return null; }

            @Override
            public UriBuilder getAbsolutePathBuilder() { return null; }

            @Override
            public URI getBaseUri() { return null; }

            @Override
            public UriBuilder getBaseUriBuilder() { return null; }

            @Override
            public MultivaluedMap<String, String> getPathParameters() { return null; }

            @Override
            public MultivaluedMap<String, String> getPathParameters(boolean b) { return null; }

            @Override
            public MultivaluedMap<String, String> getQueryParameters() { return queryParams; }

            @Override
            public MultivaluedMap<String, String> getQueryParameters(boolean b) { return queryParams; }

            @Override
            public List<String> getMatchedURIs() { return null; }

            @Override
            public List<String> getMatchedURIs(boolean b) { return null; }

            @Override
            public List<Object> getMatchedResources() { return null; }

            @Override
            public URI resolve(URI uri) { return null; }

            @Override
            public URI relativize(URI uri) { return null; }
        };
    }

    // Tests for GET /workflow/search endpoint

    @Test
    public void shouldGetWorkflowsByTextSearchWithDefaultValues() {
        // When - using default size=10 and from=0
        resource.getWorkflowsByText("test", 10, 0);

        // Then
        Mockito.verify(service).getWorkflowsByFullText(any(GetWorkflowsTextSearchRequest.class));
    }

    @Test(expected = TxTrackingException.class)
    public void shouldThrowTxTrackingExceptionWhenTextSearchFails() {
        // Given
        Mockito.when(service.getWorkflowsByFullText(any(GetWorkflowsTextSearchRequest.class)))
                .thenThrow(new RuntimeException("Search service unavailable"));

        // When
        resource.getWorkflowsByText("test", 10, 0);
    }

    // Tests for GET /event/{id} endpoint

    @Test
    public void shouldGetEventDetails() {
        // Given
        String eventId = "event-123";
        Map<String, Object> mockEventDetails = new HashMap<>();
        mockEventDetails.put("eventId", eventId);
        mockEventDetails.put("status", "completed");

        Mockito.when(service.getEventDetails(eventId)).thenReturn(mockEventDetails);

        // When
        Map result = resource.getEventDetails(eventId);

        // Then
        Mockito.verify(service).getEventDetails(eventId);
        Assert.assertNotNull(result);
        Assert.assertEquals(mockEventDetails, result);
    }

    @Test(expected = TxTrackingException.class)
    public void shouldThrowTxTrackingExceptionWhenEventDetailsFails() {
        // Given
        Mockito.when(service.getEventDetails(any(String.class)))
                .thenThrow(new RuntimeException("Event not found"));

        // When
        resource.getEventDetails("event-123");
    }

    // Tests for POST /reprocess/{workflowId}/{runId} endpoint

    @Test
    public void shouldReprocessWorkflowSuccessfully() {
        // Given
        String workflowId = "wf-123";
        String runId = "run-456";
        ReprocessResponse mockResponse =
            new ReprocessResponse("tracking-123", java.util.Arrays.asList("Success"));

        Mockito.when(reprocessService.reprocessWorkflow(workflowId, runId)).thenReturn(mockResponse);

        // When
        Response response = resource.reprocessWorkflow(workflowId, runId);

        // Then
        Mockito.verify(reprocessService).reprocessWorkflow(workflowId, runId);
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals(mockResponse, response.getEntity());
    }

    @Test
    public void shouldReturnServerErrorWhenReprocessWorkflowFails() {
        // Given
        String workflowId = "wf-123";
        String runId = "run-456";
        ReprocessResponse errorResponse =
            new ReprocessResponse("tracking-123", Arrays.asList("Reprocess failed"));

        Mockito.when(reprocessService.reprocessWorkflow(workflowId, runId))
                .thenThrow(new ReprocessException(null, errorResponse));

        // When
        Response response = resource.reprocessWorkflow(workflowId, runId);

        // Then
        Assert.assertEquals(500, response.getStatus());
        Assert.assertEquals(errorResponse, response.getEntity());
    }

    // Tests for POST /reprocess/dlq/{id} endpoint

    @Test
    public void shouldReprocessDLQSuccessfully() {
        // Given
        String queueName = "test-dlq";
        String separator = ",";
        ReprocessResponse mockResponse =
            new ReprocessResponse("tracking-789", Arrays.asList("DLQ processed"));

        Mockito.when(reprocessService.reprocessDLQ(queueName, separator)).thenReturn(mockResponse);

        // When
        Response response = resource.reprocessDLQ(queueName, separator);

        // Then
        Mockito.verify(reprocessService).reprocessDLQ(queueName, separator);
        Assert.assertEquals(200, response.getStatus());
    }

    @Test
    public void shouldReturnServerErrorWhenReprocessDLQFails() {
        // Given
        ReprocessResponse errorResponse =
            new ReprocessResponse("tracking-123", Arrays.asList("DLQ reprocess failed"));

        Mockito.when(reprocessService.reprocessDLQ(any(String.class), any()))
                .thenThrow(new ReprocessException(null, errorResponse));

        // When
        Response response = resource.reprocessDLQ("dlq", null);

        // Then
        Assert.assertEquals(500, response.getStatus());
    }

    // Tests for POST /reprocess/dlq/all endpoint

    @Test
    public void shouldReprocessAllDLQSuccessfully() {
        // Given
        ReprocessResponse mockResponse =
            new ReprocessResponse("tracking-999",
                Arrays.asList("Queue1: 5 messages", "Queue2: 3 messages"));

        Mockito.when(reprocessService.reprocessAllDLQ()).thenReturn(mockResponse);

        // When
        Response response = resource.reprocessDLQ();

        // Then
        Mockito.verify(reprocessService).reprocessAllDLQ();
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals(mockResponse, response.getEntity());
    }

    @Test
    public void shouldReturnServerErrorWhenReprocessAllDLQFails() {
        // Given
        ReprocessResponse errorResponse =
            new ReprocessResponse("tracking-999", Arrays.asList("Failed to process all DLQs"));

        Mockito.when(reprocessService.reprocessAllDLQ())
                .thenThrow(new ReprocessException(null, errorResponse));

        // When
        Response response = resource.reprocessDLQ();

        // Then
        Assert.assertEquals(500, response.getStatus());
    }

    // Tests for POST /report endpoint

    @Test
    public void shouldProcessReportSuccessfully() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("report_name", "daily-report");
        queryParams.add("index", "tx-tracking");
        queryParams.add("type", "workflow");

        UriInfo uriInfo = createMockUriInfo(queryParams);
        String mockReportResponse = "Report executed successfully";

        Mockito.when(reportService.executeReport(any(), any(), any(), any(MultivaluedMap.class), any(Boolean.class)))
                .thenReturn(mockReportResponse);

        // When
        Response response = resource.processReport(uriInfo);

        // Then
        Mockito.verify(reportService).executeReport(any(), any(), any(), any(MultivaluedMap.class), any(Boolean.class));
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals(mockReportResponse, response.getEntity());
    }
    // Tests for POST /report/{id} endpoint

    @Test
    public void shouldCreateReportSuccessfully() throws Exception {
        // Given
        String reportName = "new-report";
        InputStream queryFileInputStream = new ByteArrayInputStream("query content".getBytes());
        InputStream columnsFileInputStream = new ByteArrayInputStream("columns content".getBytes());

        Mockito.doNothing().when(reportService).createOrUpdateQuery(reportName, queryFileInputStream, columnsFileInputStream);

        // When
        Response response = resource.createReport(reportName, queryFileInputStream, columnsFileInputStream);

        // Then
        Mockito.verify(reportService).createOrUpdateQuery(reportName, queryFileInputStream, columnsFileInputStream);
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals("Query uploaded successfully !", response.getEntity());
    }

    @Test
    public void shouldReturnServerErrorWhenCreateReportFails() throws Exception {
        // Given
        String reportName = "invalid-report";
        InputStream queryFileInputStream = new ByteArrayInputStream("query".getBytes());
        InputStream columnsFileInputStream = new ByteArrayInputStream("columns".getBytes());

        Mockito.doThrow(new RuntimeException("File upload failed"))
                .when(reportService).createOrUpdateQuery(reportName, queryFileInputStream, columnsFileInputStream);

        // When
        Response response = resource.createReport(reportName, queryFileInputStream, columnsFileInputStream);

        // Then
        Assert.assertEquals(500, response.getStatus());
        Assert.assertEquals("File upload failed", response.getEntity());
    }

    // Tests for POST /purge/dlq/{name}/ endpoint

    @Test
    public void shouldPurgeDLQSuccessfully() {
        // Given
        String dlqName = "test-dlq";
        PurgeResponse mockPurgeResponse =
            new PurgeResponse("https://s3.url/file", "dlq-messages.txt", "10");

        Mockito.when(reprocessService.downloadAndPurgeDLQ(dlqName)).thenReturn(mockPurgeResponse);

        // When
        jakarta.ws.rs.core.Response response = resource.purgeDLQ(dlqName);

        // Then
        Mockito.verify(reprocessService).downloadAndPurgeDLQ(dlqName);
        Assert.assertEquals(200, response.getStatus());
        Assert.assertEquals(mockPurgeResponse, response.getEntity());
    }


    // Tests for GET /export endpoint

    @Test
    public void shouldExportContainerEventToCsv() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("context", "containerEvent");
        queryParams.add("containerId", "CONT123");

        UriInfo uriInfo = createMockUriInfo(queryParams);
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);

        GetWorkflowsResult mockResult = new GetWorkflowsResult();

        Mockito.when(service.performModuleSearch(any(ModuleType.class), any(MultivaluedMap.class)))
                .thenReturn(mockResult);

        // When
        resource.exportToCsv(mockResponse, uriInfo);

        // Then
        Mockito.verify(mockResponse).setHeader(Mockito.eq("Content-Disposition"),
                Mockito.argThat(arg -> arg != null && arg.contains("transactions_containerEvent_") && arg.contains(".csv")));
        Mockito.verify(mockResponse).setHeader("Access-Control-Allow-Origin", "*");
        Mockito.verify(service).performModuleSearch(Mockito.eq(ModuleType.ContainerEvent), any(MultivaluedMap.class));
        Mockito.verify(csvService).csvWriter(mockResponse, "containerEvent", mockResult);
    }

    @Test
    public void shouldExportRequestBookingToCsv() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("context", "requestBooking");
        queryParams.add("workflowId", "wf-123");

        UriInfo uriInfo = createMockUriInfo(queryParams);
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);

        GetWorkflowsResult mockResult = new GetWorkflowsResult();

        Mockito.when(service.getWorkflows(any(GetWorkflowsRequest.class)))
                .thenReturn(mockResult);

        // When
        resource.exportToCsv(mockResponse, uriInfo);

        // Then
        Mockito.verify(mockResponse).setHeader(Mockito.eq("Content-Disposition"),
                Mockito.argThat(arg -> arg != null && arg.contains("transactions_requestBooking_")));
        Mockito.verify(mockResponse).setHeader("Access-Control-Allow-Origin", "*");
        Mockito.verify(service).getWorkflows(any(GetWorkflowsRequest.class));
        Mockito.verify(csvService).csvWriter(mockResponse, "requestBooking", mockResult);
    }

    @Test
    public void shouldExportConfirmBookingToCsv() {
        // Given
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.add("context", "confirmBooking");
        queryParams.add("bookingId", "BK-456");

        UriInfo uriInfo = createMockUriInfo(queryParams);
        HttpServletResponse mockResponse = Mockito.mock(HttpServletResponse.class);

        GetWorkflowsResult mockResult = new GetWorkflowsResult();

        Mockito.when(service.getWorkflows(any(GetWorkflowsRequest.class)))
                .thenReturn(mockResult);

        // When
        resource.exportToCsv(mockResponse, uriInfo);

        // Then
        Mockito.verify(mockResponse).setHeader(Mockito.eq("Content-Disposition"),
                Mockito.argThat(arg -> arg != null && arg.contains("transactions_confirmBooking_")));
        Mockito.verify(mockResponse).setHeader("Access-Control-Allow-Origin", "*");
        Mockito.verify(service).getWorkflows(any(GetWorkflowsRequest.class));
        Mockito.verify(csvService).csvWriter(mockResponse, "confirmBooking", mockResult);
    }
}

