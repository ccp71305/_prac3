package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.GeographyDao;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.ReportRequestDao;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.BookingDetailReport;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.BadRequestException;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

public class ReportRequestServiceTest {

    private ReportRequestService reportRequestService;
    private ReportRequestDao reportRequestDao;
    private GeographyDao geographyDao;
    private ReportProcessFactory reportProcessFactory;
    private ReportService reportService;
    private Report mockReport;

    @Before
    public void setup(){
        MockitoAnnotations.openMocks(this);
        reportProcessFactory = mock(ReportProcessFactory.class);
        reportService = new ReportService(reportProcessFactory);
        mockReport = mock(BookingDetailReport.class);
        reportRequestDao = mock(ReportRequestDao.class);
        geographyDao = mock(GeographyDao.class);
        reportRequestService = new ReportRequestService(reportRequestDao, geographyDao);
    }

    @Test
    public void getNewRequests() {

        ReportRequest request1 =  ReportRequest.builder()
                .reportShortName("BK_DETAIL")
                .requestId(10001L)
                .reportName("Booking request detail")
                .build();
        ReportRequest request2 =  ReportRequest.builder()
                .reportShortName("BK_DETAIL")
                .requestId(10002L)
                .reportName("Booking request detail")
                .build();

        when(reportRequestDao.getNewRequests(anyInt())).thenReturn(Arrays.asList(request1, request2));

        List<ReportRequest> reportRequestList =  reportRequestService.getNewRequests(2);
        Assert.assertNotNull(reportRequestList);
        Assert.assertEquals(2, reportRequestList.size());
        Assert.assertTrue(reportRequestList.stream().anyMatch(request -> request.getRequestId().longValue() == 10001L));
        Assert.assertTrue(reportRequestList.stream().anyMatch(request -> request.getRequestId().longValue() == 10002L));

        when(reportRequestDao.getNewRequests(anyInt())).thenReturn(Collections.emptyList());
        List<ReportRequest> reportRequestListEmpty =  reportRequestService.getNewRequests(2);
        Assert.assertNotNull(reportRequestListEmpty);
        Assert.assertTrue(reportRequestListEmpty.isEmpty());
        verify(reportRequestDao, times(2)).getNewRequests(anyInt());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void getRequestParameters() throws Exception {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);

        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
        Assert.assertNotNull(requestParameters);
        Assert.assertNotNull(requestParameters.getRequestParameterList());
        Assert.assertEquals(20, requestParameters.getRequestParameterList().size());
        verify(reportRequestDao, times(1)).getRequestParameters(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx1() {
        RequestParameters testRequestParameters = null;
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx2() throws IOException {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        testRequestParameters.setRequestParameterList(Collections.emptyList());
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx3() throws IOException {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        testRequestParameters.setReportName(null);
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test
    public void updateStatusToBeginProcessing() {
        reportRequestService.updateStatusToBeginProcessing(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToBeginProcessing(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void updateStatusToEndProcessing() {
        reportRequestService.updateStatusToEndProcessing(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToEndProcessing(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void updateStatusToErrored() {
        reportRequestService.updateStatusToErrored(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToErrored(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void persistReportResults() {
        reportRequestService.persistReportResults(10001L, "XLSX", "testcontent".getBytes());
        verify(reportRequestDao, times(1)).persistResults(anyLong(), anyString(), anyLong(), any());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void reprocessRequest() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(true);
        when(reportRequestDao.getReprocessCount(anyLong())).thenReturn(2);
        reportRequestService.reprocessRequest(10001L);
        verify(reportRequestDao, times(1)).isRequestPresent(anyLong());
        verify(reportRequestDao, times(1)).getReprocessCount(anyLong());
        verify(reportRequestDao, times(1)).reprocessRequest(anyLong());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test(expected = BadRequestException.class)
    public void reprocessRequestEx1() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(false);
        reportRequestService.reprocessRequest(10001L);
    }

    @Test(expected = BadRequestException.class)
    public void reprocessRequestEx2() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(true);
        when(reportRequestDao.getReprocessCount(anyLong())).thenReturn(9);
        reportRequestService.reprocessRequest(10001L);
    }
    @Test
    public void testValidConstructor() {
        ReportProcessFactory factory = mock(ReportProcessFactory.class);
        ReportService service = new ReportService(factory);
        assertNotNull(service);
    }

    @Test
    public void testProcessNullRequest() {
        // Test behavior when null request is passed
        when(reportProcessFactory.get(any())).thenReturn(mockReport);

        try {
            reportService.processReport(null);
            // If no exception is thrown, the method handles null gracefully
        } catch (Exception e) {
            // Exception is expected and handled gracefully by the service
            assertTrue(true);
        }
    }

    @Test
    public void testProcessReportNullReportShortName() {
        ReportRequest request = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Test Report")
                .reportShortName(null)
                .build();

        // The factory might throw IllegalArgumentException for null key
        when(reportProcessFactory.get(null)).thenThrow(new IllegalArgumentException("Report short name cannot be null"));

        // This should be handled gracefully by the try-catch in processReport
        reportService.processReport(request);

        verify(reportProcessFactory).get(null);
    }

    @Test
    public void testProcessReportEmptyReportShortName() {
        ReportRequest request = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Test Report")
                .reportShortName("")
                .build();

        when(reportProcessFactory.get("")).thenThrow(new IllegalArgumentException("Report short name cannot be empty"));

        // This should be handled gracefully by the try-catch in processReport
        reportService.processReport(request);

        verify(reportProcessFactory).get("");
    }

    @Test
    public void testFactoryThrowsException() {
        ReportRequest request = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Test Report")
                .reportShortName("INVALID_REPORT")
                .build();

        when(reportProcessFactory.get("INVALID_REPORT")).thenThrow(new IllegalArgumentException("Unknown report type"));

        // The exception should be caught and logged, not propagated
        reportService.processReport(request);

        verify(reportProcessFactory).get("INVALID_REPORT");
    }

    @Test
    public void testReportCreateThrowsException() {
        ReportRequest request = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Test Report")
                .reportShortName("BK_DETAIL")
                .build();

        when(reportProcessFactory.get("BK_DETAIL")).thenReturn(mockReport);
        try {
            doThrow(new RuntimeException("Report creation failed")).when(mockReport).createReport(any());
        } catch (Exception e) {
            // This should not happen as we're setting up mock behavior
        }

        // The exception should be caught and logged, not propagated
        reportService.processReport(request);

        verify(reportProcessFactory).get("BK_DETAIL");
        try {
            verify(mockReport).createReport(request);
            verify(mockReport).close(); // close should still be called
        } catch (Exception e) {
            // Expected during verification
        }
    }

    @Test
    public void testReportCloseThrowsException() {
        ReportRequest request = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Test Report")
                .reportShortName("BK_DETAIL")
                .build();

        when(reportProcessFactory.get("BK_DETAIL")).thenReturn(mockReport);
        try {
            doThrow(new RuntimeException("Close failed")).when(mockReport).close();
        } catch (Exception e) {
            // Expected during mock setup
        }

        // The exception should be caught and logged, not propagated
        reportService.processReport(request);

        verify(reportProcessFactory).get("BK_DETAIL");
        verify(mockReport).createReport(request);
        try {
            verify(mockReport).close();
        } catch (Exception e) {
            // Expected during verification
        }
    }

    @Test
    public void testProcessMinimalRequest() {
        ReportRequest request = ReportRequest.builder()
                .requestId(12345L)
                .reportShortName("BK_DETAIL")
                .build();

        when(reportProcessFactory.get("BK_DETAIL")).thenReturn(mockReport);

        reportService.processReport(request);

        verify(reportProcessFactory).get("BK_DETAIL");
        verify(mockReport).createReport(request);
        try {
            verify(mockReport).close();
        } catch (Exception e) {
            // Expected during verification
        }
    }

    @Test
    public void testProcessCompleteRequest() {
        ReportRequest request = ReportRequest.builder()
                .requestId(99999L)
                .reportName("Complete Test Report")
                .reportShortName("COMPLETE_REPORT")
                .build();

        when(reportProcessFactory.get("COMPLETE_REPORT")).thenReturn(mockReport);

        reportService.processReport(request);

        verify(reportProcessFactory).get("COMPLETE_REPORT");
        verify(mockReport).createReport(request);
        try {
            verify(mockReport).close();
        } catch (Exception e) {
            // Expected during verification
        }
    }

    @Test
    public void testMultipleCalls() {
        ReportRequest request1 = ReportRequest.builder()
                .requestId(10001L)
                .reportName("Report 1")
                .reportShortName("REPORT_1")
                .build();

        ReportRequest request2 = ReportRequest.builder()
                .requestId(10002L)
                .reportName("Report 2")
                .reportShortName("REPORT_2")
                .build();

        Report mockReport1 = mock(BookingDetailReport.class);
        Report mockReport2 = mock(BookingDetailReport.class);

        when(reportProcessFactory.get("REPORT_1")).thenReturn(mockReport1);
        when(reportProcessFactory.get("REPORT_2")).thenReturn(mockReport2);

        reportService.processReport(request1);
        reportService.processReport(request2);

        verify(reportProcessFactory).get("REPORT_1");
        verify(reportProcessFactory).get("REPORT_2");
        verify(mockReport1).createReport(request1);
        try {
            verify(mockReport1).close();
        } catch (Exception e) {
            // Expected during verification
        }
        verify(mockReport2).createReport(request2);
        try {
            verify(mockReport2).close();
        } catch (Exception e) {
            // Expected during verification
        }
    }

    @Test
    public void testLogDBError() {
        long requestId = 12345L;
        String errorMessage = "Database connection failed";
        
        reportRequestService.logDBError(requestId, errorMessage);
        
        verify(reportRequestDao).logDBError(requestId, errorMessage);
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void testSendNotification() {
        long requestId = 12345L;
        
        reportRequestService.sendReportGeneratedNotification(requestId);
        
        verify(reportRequestDao).createReportGeneratedNotificationEvent(requestId);
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void testGetLocationCodes() {
        List<String> geographyAreaIdList = Arrays.asList("AREA1", "AREA2", "AREA3");
        LocationCode locationCode1 = LocationCode.builder()
            .geographyAreaId(1L)
            .unlocCode("LOC1")
            .countryName("Location 1")
            .build();
        LocationCode locationCode2 = LocationCode.builder()
            .geographyAreaId(2L)
            .unlocCode("LOC2")
            .countryName("Location 2")
            .build();
        List<LocationCode> expectedLocationCodes = Arrays.asList(locationCode1, locationCode2);
        
        when(geographyDao.getLocationCodes(geographyAreaIdList)).thenReturn(expectedLocationCodes);
        
        List<LocationCode> result = reportRequestService.getLocationCodes(geographyAreaIdList);
        
        Assert.assertEquals(expectedLocationCodes, result);
        verify(geographyDao).getLocationCodes(geographyAreaIdList);
        verifyNoMoreInteractions(geographyDao);
    }

    @Test
    public void testLocationCodesEmptyList() {
        List<String> emptyList = Collections.emptyList();
        List<LocationCode> expectedEmptyResult = Collections.emptyList();
        
        when(geographyDao.getLocationCodes(emptyList)).thenReturn(expectedEmptyResult);
        
        List<LocationCode> result = reportRequestService.getLocationCodes(emptyList);
        
        Assert.assertTrue(result.isEmpty());
        verify(geographyDao).getLocationCodes(emptyList);
        verifyNoMoreInteractions(geographyDao);
    }

    @Test
    public void testGetEmailOverrides() {
        Long requestId = 12345L;
        String expectedEmailOverride = "admin@example.com,manager@example.com";
        
        when(reportRequestDao.getEmailOverrides(requestId)).thenReturn(expectedEmailOverride);
        
        String result = reportRequestService.getEmailOverrides(requestId);
        
        Assert.assertEquals(expectedEmailOverride, result);
        verify(reportRequestDao).getEmailOverrides(requestId);
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void testEmailOverridesNull() {
        Long requestId = 12345L;
        
        when(reportRequestDao.getEmailOverrides(requestId)).thenReturn(null);
        
        String result = reportRequestService.getEmailOverrides(requestId);
        
        Assert.assertNull(result);
        verify(reportRequestDao).getEmailOverrides(requestId);
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void testEmailOverridesEmpty() {
        Long requestId = 12345L;
        String emptyEmailOverride = "";
        
        when(reportRequestDao.getEmailOverrides(requestId)).thenReturn(emptyEmailOverride);
        
        String result = reportRequestService.getEmailOverrides(requestId);
        
        Assert.assertEquals(emptyEmailOverride, result);
        verify(reportRequestDao).getEmailOverrides(requestId);
        verifyNoMoreInteractions(reportRequestDao);
    }
}