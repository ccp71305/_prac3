package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailRSDao;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class BookingDetailReportRSTest {

    private BookingDetailDao bookingDetailDao;
    private ReportRequestService reportRequestService;
    private BookingDetailReport bookingDetailReport;

    @Before
    public void setUp() throws Exception {
        bookingDetailDao = mock(BookingDetailRSDao.class);
        reportRequestService = mock(ReportRequestService.class);
        bookingDetailReport = new BookingDetailReport(reportRequestService, bookingDetailDao, 50);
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
    public void createReport() throws IOException {
        long requestId = 10001L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Booking Detail").reportShortName("BK_DETAIL").build();

        // validate call to update 'Begin processing'
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            return null;
        }).when(reportRequestService).updateStatusToBeginProcessing(eq(requestId));

        // Get Parameters
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            return testRequestParameters;
        }).when(reportRequestService).getRequestParameters(eq(requestId));


        // pre-execute - Get Location codes
        List<LocationCode> locationCodeList = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/locationcodes.json"), new TypeReference<List<LocationCode>>() {});
        when(bookingDetailDao.getLocationCode(anyList())).thenReturn(locationCodeList);


        // Execute - load booking details
        List<BigInteger> testBookingRevisionIds = Arrays.asList(BigInteger.valueOf(20000012), BigInteger.valueOf(12220291), BigInteger.valueOf(29199918));


        List<BookingDetail> testBookingDetails = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/bookingdetails.json"), new TypeReference<List<BookingDetail>>() {});
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertTrue(invocation.getArgument(0) instanceof RequestParameters);
            Assert.assertTrue(invocation.getArgument(1) instanceof List);
            Assert.assertEquals(50, (int) invocation.getArgument(2));
            return testBookingDetails;
        }).when(bookingDetailDao).getBookingDetails(any(RequestParameters.class), anyList(), eq(50));

        // PostExecute -- Nothing to mock/test

        // persist results
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length == 3);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            Assert.assertEquals("XLSX", invocation.getArgument(1).toString());
            Assert.assertTrue(invocation.getArgument(2) instanceof byte[]);
            return null;
        }).when(reportRequestService).persistReportResults(eq(requestId), eq("XLSX"), any());

        // validate call to update 'End processing'
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            return null;
        }).when(reportRequestService).updateStatusToEndProcessing(eq(requestId));

        bookingDetailReport.createReport(request);
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
        verify(reportRequestService, times(1)).getRequestParameters(eq(requestId));
        verify(bookingDetailDao, times(1)).getLocationCode(anyList());
        verify(bookingDetailDao, times(1)).getBookingDetails(any(RequestParameters.class), anyList(), eq(50));
        verify(reportRequestService, times(1)).persistReportResults(eq(requestId), eq("XLSX"), any());
        verify(reportRequestService, times(1)).updateStatusToEndProcessing(eq(requestId));
        verify(reportRequestService, times(1)).sendReportGeneratedNotification(eq(requestId));
        verifyNoMoreInteractions(reportRequestService, bookingDetailDao);
    }

    @Test
    public void createReportEx() {
        long requestId = 10001L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Booking Detail").reportShortName("BK_DETAIL").build();

        // validate call to update 'Begin processing'
        String errorMessage = "Sample exception message";
        doAnswer(invocation -> {
            throw new RuntimeException(errorMessage);
        }).when(reportRequestService).updateStatusToBeginProcessing(eq(requestId));
        bookingDetailReport.createReport(request);
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
        verify(reportRequestService, times(1)).updateStatusToErrored(eq(requestId));
        verify(reportRequestService, times(1)).logDBError(eq(requestId), eq(errorMessage));
        verifyNoMoreInteractions(reportRequestService, bookingDetailDao);
    }
}