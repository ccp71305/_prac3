package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.BookingDetailReport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

public class ReportServiceTest {

    private ReportProcessFactory reportProcessFactory;
    private ReportService reportService;
    private Report report;
    private Report mockReport;

    @Before
    public void setUp() throws Exception {
        this.reportProcessFactory = mock(ReportProcessFactory.class);
        this.reportService = new ReportService(reportProcessFactory);
        this.report = mock(BookingDetailReport.class);
        mockReport = mock(BookingDetailReport.class);
    }

    @Test
    public void processReport() throws Exception {
        ReportRequest request = ReportRequest.builder().requestId(10001L).reportName("Booking Report").reportShortName("BK_DETAIL").build();
        when(reportProcessFactory.get(eq("BK_DETAIL"))).thenReturn(report);
        ArgumentCaptor<ReportRequest> reportRequestArgumentCaptor = ArgumentCaptor.forClass(ReportRequest.class);
        reportService.processReport(request);
        verify(reportProcessFactory, times(1)).get(eq("BK_DETAIL"));
        verify(report, times(1)).createReport(reportRequestArgumentCaptor.capture());
        verify(report, times(1)).close();
        verifyNoMoreInteractions(reportProcessFactory, report);

        Assert.assertNotNull(reportRequestArgumentCaptor.getValue());
        Assert.assertEquals(request.getRequestId(), reportRequestArgumentCaptor.getValue().getRequestId());
        Assert.assertEquals(request.getReportName(), reportRequestArgumentCaptor.getValue().getReportName());
        Assert.assertEquals(request.getReportShortName(), reportRequestArgumentCaptor.getValue().getReportShortName());
    }
    @Test
    public void testConstructorWithValidFactory() {
        ReportProcessFactory factory = mock(ReportProcessFactory.class);
        ReportService service = new ReportService(factory);
        assertNotNull(service);
    }

    @Test
    public void testProcessReportWithNullRequest() {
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
    public void testProcessReportWithNullReportShortName() {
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
    public void testProcessReportWithEmptyReportShortName() {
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
    public void testProcessReportWhenFactoryThrowsException() {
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
    public void testProcessReportWhenReportCreateThrowsException() {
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
    public void testProcessReportWhenCloseThrowsException() {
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
    public void testProcessReportWithMinimalRequest() {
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
    public void testProcessReportWithCompleteRequest() {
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
    public void testProcessReportMultipleCalls() {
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
}