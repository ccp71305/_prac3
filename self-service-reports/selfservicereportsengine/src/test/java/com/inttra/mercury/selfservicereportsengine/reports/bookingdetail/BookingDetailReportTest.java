package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class BookingDetailReportTest {

    private BookingDetailDao bookingDetailDao;
    private ReportRequestService reportRequestService;
    private BookingDetailReport bookingDetailReport;

    @Before
    public void setUp() throws Exception {
        bookingDetailDao = mock(BookingDetailDao.class);
        reportRequestService = mock(ReportRequestService.class);
        bookingDetailReport = new BookingDetailReport(reportRequestService, bookingDetailDao);
    }

    @Test
    public void getNewInstance() {
        Report newReportInstance = bookingDetailReport.getNewInstance();
        Assert.assertNotNull(newReportInstance);
        Assert.assertTrue(newReportInstance instanceof BookingDetailReport);
        Assert.assertNotEquals(bookingDetailReport, newReportInstance);
        Assert.assertNotEquals(bookingDetailReport.hashCode(), newReportInstance.hashCode());
    }

    @Test
    public void createReport() {

        ReportRequest request = ReportRequest.builder().requestId(10001L).reportName("Booking Detail").reportShortName("BK_DETAIL").build();

    }
}