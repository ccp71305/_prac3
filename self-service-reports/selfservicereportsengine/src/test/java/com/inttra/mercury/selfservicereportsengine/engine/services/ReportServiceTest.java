package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.BookingDetailReport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ReportServiceTest {

    private ReportProcessFactory reportProcessFactory;
    private ReportService reportService;
    private Report report;

    @Before
    public void setUp() throws Exception {
        this.reportProcessFactory = mock(ReportProcessFactory.class);
        this.reportService = new ReportService(reportProcessFactory);
        this.report = mock(BookingDetailReport.class);
    }

    @Test
    public void processReport() {
        ReportRequest request = ReportRequest.builder().requestId(10001L).reportName("Booking Report").reportShortName("BK_DETAIL").build();
        when(reportProcessFactory.get(eq("BK_DETAIL"))).thenReturn(report);
        ArgumentCaptor<ReportRequest> reportRequestArgumentCaptor = ArgumentCaptor.forClass(ReportRequest.class);
        reportService.processReport(request);
        verify(reportProcessFactory, times(1)).get(eq("BK_DETAIL"));
        verify(report, times(1)).createReport(reportRequestArgumentCaptor.capture());
        verifyNoMoreInteractions(reportProcessFactory, report);

        Assert.assertNotNull(reportRequestArgumentCaptor.getValue());
        Assert.assertEquals(request.getRequestId(), reportRequestArgumentCaptor.getValue().getRequestId());
        Assert.assertEquals(request.getReportName(), reportRequestArgumentCaptor.getValue().getReportName());
        Assert.assertEquals(request.getReportShortName(), reportRequestArgumentCaptor.getValue().getReportShortName());
    }
}