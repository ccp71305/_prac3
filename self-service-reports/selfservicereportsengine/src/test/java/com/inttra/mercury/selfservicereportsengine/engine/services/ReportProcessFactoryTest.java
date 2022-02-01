package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.BookingDetailReport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ReportProcessFactoryTest {

    private ReportProcessFactory reportProcessFactory;
    private Report bookingDetailReport;

    @Before
    public void setUp() throws Exception {
        Map<String, Report> reportMap = new HashMap<>();
        bookingDetailReport = mock(BookingDetailReport.class);
        reportMap.put("BK_DETAIL", bookingDetailReport);
        reportProcessFactory = new ReportProcessFactory(reportMap);
    }

    @Test
    public void get() {
        when(bookingDetailReport.getNewInstance()).thenCallRealMethod();
        Report newReport = reportProcessFactory.get("BK_DETAIL");
        Assert.assertNotNull(newReport);
        Assert.assertTrue(newReport instanceof BookingDetailReport);
        Assert.assertNotEquals(bookingDetailReport.hashCode(), newReport.hashCode()); // To prove this is a new instance.
    }

    @Test(expected = IllegalArgumentException.class)
    public void getEx() {
        when(bookingDetailReport.getNewInstance()).thenCallRealMethod();
        Report newReport = reportProcessFactory.get("NOT Implemented report");
    }
}