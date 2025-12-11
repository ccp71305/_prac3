package com.inttra.mercury.selfservicereportsengine.engine.persistence;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.ReportMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReportRequestDaoTest {

    @Mock
    private ReportMapper mockReportMapper;

    private ReportRequestDao reportRequestDao;

    private final int batchSize = 10;
    private final long testRequestId = 12345L;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        reportRequestDao = new ReportRequestDao(mockReportMapper);
    }

    @Test
    public void testConstructor() {
        // Test constructor with valid mapper
        ReportRequestDao dao = new ReportRequestDao(mockReportMapper);
        assertNotNull(dao);
    }

    @Test
    public void testConstructorWithNullMapper() {
        // Test constructor with null mapper - should not throw exception during construction
        try {
            ReportRequestDao dao = new ReportRequestDao(null);
            assertNotNull(dao);
        } catch (Exception e) {
            fail("Constructor should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testGetNewRequestsWithValidBatchSize() {
        // Test getNewRequests with valid batch size and data
        List<ReportRequest> mockNewRequests = Arrays.asList(
            ReportRequest.builder().requestId(1001L).reportName("Report1").build(),
            ReportRequest.builder().requestId(1002L).reportName("Report2").build()
        );

        List<ReportRequest> mockDetailedRequests = Arrays.asList(
            ReportRequest.builder()
                .requestId(1001L)
                .reportName("Report1")
                .emailAddress("test1@example.com")
                .userId("user1")
                .build(),
            ReportRequest.builder()
                .requestId(1002L)
                .reportName("Report2")
                .emailAddress("test2@example.com")
                .userId("user2")
                .build()
        );

        when(mockReportMapper.getReportRequests(batchSize)).thenReturn(mockNewRequests);
        when(mockReportMapper.getReportRequestDetails(Arrays.asList(1001L, 1002L))).thenReturn(mockDetailedRequests);

        List<ReportRequest> result = reportRequestDao.getNewRequests(batchSize);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(mockDetailedRequests, result);
        
        verify(mockReportMapper, times(1)).getReportRequests(batchSize);
        verify(mockReportMapper, times(1)).updateRequestToQueued(mockNewRequests);
        verify(mockReportMapper, times(1)).getReportRequestDetails(Arrays.asList(1001L, 1002L));
    }

    @Test
    public void testGetNewRequestsWithEmptyResult() {
        // Test getNewRequests when no new requests are found
        when(mockReportMapper.getReportRequests(batchSize)).thenReturn(Collections.emptyList());

        List<ReportRequest> result = reportRequestDao.getNewRequests(batchSize);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(mockReportMapper, times(1)).getReportRequests(batchSize);
        verify(mockReportMapper, never()).updateRequestToQueued(any());
        verify(mockReportMapper, never()).getReportRequestDetails(any());
    }

    @Test
    public void testGetNewRequestsWithNullResult() {
        // Test getNewRequests when mapper returns null
        when(mockReportMapper.getReportRequests(batchSize)).thenReturn(null);

        List<ReportRequest> result = reportRequestDao.getNewRequests(batchSize);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(mockReportMapper, times(1)).getReportRequests(batchSize);
        verify(mockReportMapper, never()).updateRequestToQueued(any());
        verify(mockReportMapper, never()).getReportRequestDetails(any());
    }

    @Test
    public void testGetNewRequestsWithZeroBatchSize() {
        // Test getNewRequests with zero batch size
        when(mockReportMapper.getReportRequests(0)).thenReturn(Collections.emptyList());

        List<ReportRequest> result = reportRequestDao.getNewRequests(0);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockReportMapper, times(1)).getReportRequests(0);
    }

    @Test
    public void testGetNewRequestsWithNegativeBatchSize() {
        // Test getNewRequests with negative batch size
        when(mockReportMapper.getReportRequests(-1)).thenReturn(Collections.emptyList());

        List<ReportRequest> result = reportRequestDao.getNewRequests(-1);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockReportMapper, times(1)).getReportRequests(-1);
    }

    @Test
    public void testGetRequestParameters() {
        // Test getRequestParameters with valid request ID
        RequestParameters expectedParameters = RequestParameters.builder()
            .requestId(testRequestId)
            .reportName("Test Report")
            .reportShortName("TEST_RPT")
            .build();

        when(mockReportMapper.getRequestParameters(testRequestId)).thenReturn(expectedParameters);

        RequestParameters result = reportRequestDao.getRequestParameters(testRequestId);

        assertEquals(expectedParameters, result);
        verify(mockReportMapper, times(1)).getRequestParameters(testRequestId);
    }

    @Test
    public void testGetRequestParametersWithNullResult() {
        // Test getRequestParameters when mapper returns null
        when(mockReportMapper.getRequestParameters(testRequestId)).thenReturn(null);

        RequestParameters result = reportRequestDao.getRequestParameters(testRequestId);

        assertNull(result);
        verify(mockReportMapper, times(1)).getRequestParameters(testRequestId);
    }

    @Test
    public void testUpdateRequestStatusToBeginProcessing() {
        // Test updateRequestStatusToBeginProcessing
        reportRequestDao.updateRequestStatusToBeginProcessing(testRequestId);

        verify(mockReportMapper, times(1)).updateRequestToBeginProcessing(testRequestId);
    }

    @Test
    public void testUpdateRequestStatusToEndProcessing() {
        // Test updateRequestStatusToEndProcessing
        reportRequestDao.updateRequestStatusToEndProcessing(testRequestId);

        verify(mockReportMapper, times(1)).updateRequestToEndProcessing(testRequestId);
    }

    @Test
    public void testUpdateRequestStatusToErrored() {
        // Test updateRequestStatusToErrored
        reportRequestDao.updateRequestStatusToErrored(testRequestId);

        verify(mockReportMapper, times(1)).updateRequestToErrored(testRequestId);
    }

    @Test
    public void testPersistResultsWhenResultExists() {
        // Test persistResults when result already exists (update path)
        String outputType = "PDF";
        long outputSize = 1024L;
        byte[] output = "test output content".getBytes();

        when(mockReportMapper.hasResult(testRequestId)).thenReturn(1);

        reportRequestDao.persistResults(testRequestId, outputType, outputSize, output);

        verify(mockReportMapper, times(1)).hasResult(testRequestId);
        verify(mockReportMapper, times(1)).updateReportResult(testRequestId, outputType, outputSize, output);
        verify(mockReportMapper, never()).insertReportResult(any(Long.class), any(String.class), any(Long.class), any(byte[].class));
    }

    @Test
    public void testPersistResultsWhenResultDoesNotExist() {
        // Test persistResults when result does not exist (insert path)
        String outputType = "EXCEL";
        long outputSize = 2048L;
        byte[] output = "excel output content".getBytes();

        when(mockReportMapper.hasResult(testRequestId)).thenReturn(0);

        reportRequestDao.persistResults(testRequestId, outputType, outputSize, output);

        verify(mockReportMapper, times(1)).hasResult(testRequestId);
        verify(mockReportMapper, times(1)).insertReportResult(testRequestId, outputType, outputSize, output);
        verify(mockReportMapper, never()).updateReportResult(any(Long.class), any(String.class), any(Long.class), any(byte[].class));
    }

    @Test
    public void testPersistResultsWithNullOutput() {
        // Test persistResults with null output
        String outputType = "CSV";
        long outputSize = 0L;
        byte[] output = null;

        when(mockReportMapper.hasResult(testRequestId)).thenReturn(0);

        reportRequestDao.persistResults(testRequestId, outputType, outputSize, output);

        verify(mockReportMapper, times(1)).hasResult(testRequestId);
        verify(mockReportMapper, times(1)).insertReportResult(testRequestId, outputType, outputSize, output);
    }

    @Test
    public void testPersistResultsWithEmptyOutput() {
        // Test persistResults with empty output
        String outputType = "TXT";
        long outputSize = 0L;
        byte[] output = new byte[0];

        when(mockReportMapper.hasResult(testRequestId)).thenReturn(0);

        reportRequestDao.persistResults(testRequestId, outputType, outputSize, output);

        verify(mockReportMapper, times(1)).hasResult(testRequestId);
        verify(mockReportMapper, times(1)).insertReportResult(testRequestId, outputType, outputSize, output);
    }

    @Test
    public void testIsRequestPresentWhenExists() {
        // Test isRequestPresent when request exists
        when(mockReportMapper.getRequestCount(testRequestId)).thenReturn(1);

        boolean result = reportRequestDao.isRequestPresent(testRequestId);

        assertTrue(result);
        verify(mockReportMapper, times(1)).getRequestCount(testRequestId);
    }

    @Test
    public void testIsRequestPresentWhenDoesNotExist() {
        // Test isRequestPresent when request does not exist
        when(mockReportMapper.getRequestCount(testRequestId)).thenReturn(0);

        boolean result = reportRequestDao.isRequestPresent(testRequestId);

        assertFalse(result);
        verify(mockReportMapper, times(1)).getRequestCount(testRequestId);
    }

    @Test
    public void testIsRequestPresentWithMultipleRecords() {
        // Test isRequestPresent when multiple records exist (should still return true)
        when(mockReportMapper.getRequestCount(testRequestId)).thenReturn(5);

        boolean result = reportRequestDao.isRequestPresent(testRequestId);

        assertTrue(result);
        verify(mockReportMapper, times(1)).getRequestCount(testRequestId);
    }

    @Test
    public void testGetReprocessCount() {
        // Test getReprocessCount with valid count
        int expectedCount = 3;
        when(mockReportMapper.getReprocessCount(testRequestId)).thenReturn(expectedCount);

        int result = reportRequestDao.getReprocessCount(testRequestId);

        assertEquals(expectedCount, result);
        verify(mockReportMapper, times(1)).getReprocessCount(testRequestId);
    }

    @Test
    public void testGetReprocessCountWithZero() {
        // Test getReprocessCount when count is zero
        when(mockReportMapper.getReprocessCount(testRequestId)).thenReturn(0);

        int result = reportRequestDao.getReprocessCount(testRequestId);

        assertEquals(0, result);
        verify(mockReportMapper, times(1)).getReprocessCount(testRequestId);
    }

    @Test
    public void testReprocessRequest() {
        // Test reprocessRequest
        reportRequestDao.reprocessRequest(testRequestId);

        verify(mockReportMapper, times(1)).updateRequestToSubmitted(testRequestId);
    }

    @Test
    public void testLogDBError() {
        // Test logDBError with valid message
        String errorMessage = "Database connection timeout";

        reportRequestDao.logDBError(testRequestId, errorMessage);

        verify(mockReportMapper, times(1)).logDBError(testRequestId, errorMessage);
    }

    @Test
    public void testLogDBErrorWithNullMessage() {
        // Test logDBError with null message
        reportRequestDao.logDBError(testRequestId, null);

        verify(mockReportMapper, times(1)).logDBError(testRequestId, null);
    }

    @Test
    public void testLogDBErrorWithEmptyMessage() {
        // Test logDBError with empty message
        String emptyMessage = "";

        reportRequestDao.logDBError(testRequestId, emptyMessage);

        verify(mockReportMapper, times(1)).logDBError(testRequestId, emptyMessage);
    }

    @Test
    public void testCreateReportGeneratedNotificationEvent() {
        // Test createReportGeneratedNotificationEvent
        reportRequestDao.createReportGeneratedNotificationEvent(testRequestId);

        verify(mockReportMapper, times(1)).create_ReportGenerated_NotificationEvent(testRequestId);
    }

    @Test
    public void testGetEmailOverrides() {
        // Test getEmailOverrides with valid override
        String expectedOverride = "admin@company.com,manager@company.com";
        when(mockReportMapper.getEmailOverrides(testRequestId)).thenReturn(expectedOverride);

        String result = reportRequestDao.getEmailOverrides(testRequestId);

        assertEquals(expectedOverride, result);
        verify(mockReportMapper, times(1)).getEmailOverrides(testRequestId);
    }

    @Test
    public void testGetEmailOverridesWithNullResult() {
        // Test getEmailOverrides when no override exists
        when(mockReportMapper.getEmailOverrides(testRequestId)).thenReturn(null);

        String result = reportRequestDao.getEmailOverrides(testRequestId);

        assertNull(result);
        verify(mockReportMapper, times(1)).getEmailOverrides(testRequestId);
    }

    @Test
    public void testGetEmailOverridesWithEmptyResult() {
        // Test getEmailOverrides with empty override
        when(mockReportMapper.getEmailOverrides(testRequestId)).thenReturn("");

        String result = reportRequestDao.getEmailOverrides(testRequestId);

        assertEquals("", result);
        verify(mockReportMapper, times(1)).getEmailOverrides(testRequestId);
    }

    @Test
    public void testGetNewRequestsWhenMapperThrowsException() {
        // Test getNewRequests when mapper throws exception
        RuntimeException expectedException = new RuntimeException("Database error");
        when(mockReportMapper.getReportRequests(batchSize)).thenThrow(expectedException);

        try {
            reportRequestDao.getNewRequests(batchSize);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Database error", e.getMessage());
            verify(mockReportMapper, times(1)).getReportRequests(batchSize);
            verify(mockReportMapper, never()).updateRequestToQueued(any());
            verify(mockReportMapper, never()).getReportRequestDetails(any());
        }
    }

    @Test
    public void testMethodsWithNullMapper() {
        // Test methods when mapper is null
        ReportRequestDao daoWithNullMapper = new ReportRequestDao(null);

        try {
            daoWithNullMapper.getRequestParameters(testRequestId);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected exception
        }

        try {
            daoWithNullMapper.updateRequestStatusToBeginProcessing(testRequestId);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected exception
        }

        try {
            daoWithNullMapper.isRequestPresent(testRequestId);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }

    @Test
    public void testCompleteWorkflow() {
        // Test complete workflow: get new requests, process, and persist results
        List<ReportRequest> mockNewRequests = Arrays.asList(
            ReportRequest.builder().requestId(testRequestId).build()
        );
        List<ReportRequest> mockDetailedRequests = Arrays.asList(
            ReportRequest.builder()
                .requestId(testRequestId)
                .reportName("Test Report")
                .emailAddress("test@example.com")
                .build()
        );

        // Setup mocks
        when(mockReportMapper.getReportRequests(1)).thenReturn(mockNewRequests);
        when(mockReportMapper.getReportRequestDetails(Arrays.asList(testRequestId))).thenReturn(mockDetailedRequests);
        when(mockReportMapper.hasResult(testRequestId)).thenReturn(0);

        // Execute workflow
        List<ReportRequest> newRequests = reportRequestDao.getNewRequests(1);
        reportRequestDao.updateRequestStatusToBeginProcessing(testRequestId);
        reportRequestDao.persistResults(testRequestId, "PDF", 1024L, "content".getBytes());
        reportRequestDao.updateRequestStatusToEndProcessing(testRequestId);

        // Verify
        assertNotNull(newRequests);
        assertEquals(1, newRequests.size());
        
        verify(mockReportMapper, times(1)).getReportRequests(1);
        verify(mockReportMapper, times(1)).updateRequestToQueued(mockNewRequests);
        verify(mockReportMapper, times(1)).getReportRequestDetails(Arrays.asList(testRequestId));
        verify(mockReportMapper, times(1)).updateRequestToBeginProcessing(testRequestId);
        verify(mockReportMapper, times(1)).insertReportResult(eq(testRequestId), eq("PDF"), eq(1024L), any(byte[].class));
        verify(mockReportMapper, times(1)).updateRequestToEndProcessing(testRequestId);
    }
}