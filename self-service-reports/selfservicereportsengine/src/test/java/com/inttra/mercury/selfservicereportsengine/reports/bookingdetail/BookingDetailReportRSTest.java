package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailRSDao;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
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
    private ExcelWriter excelWriter;

    private EmailSender emailSender;

    private BlacklistEmailService blacklistEmailService;

    private TemplateEmailSender templateEmailSender;

    @Before
    public void setUp() throws Exception {
        bookingDetailDao = mock(BookingDetailRSDao.class);
        reportRequestService = mock(ReportRequestService.class);
        this.excelWriter = mock(ExcelWriter.class);
        this.templateEmailSender = mock(TemplateEmailSender.class);
        this.emailSender = new EmailSender(templateEmailSender, mock(EmailSenderConfig.class));
        this.blacklistEmailService = mock(BlacklistEmailService.class);
        bookingDetailReport = new BookingDetailReport(reportRequestService, bookingDetailDao, 50, excelWriter,emailSender,this.blacklistEmailService);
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
        List<String> testBookingRevisionIds = Arrays.asList("20000012",  "12220291", "29199918");
        when(bookingDetailDao.getBookingFilteredIdList(any(RequestParameters.class), anyList())).thenReturn(testBookingRevisionIds);


        List<BookingDetail> testBookingDetails = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/bookingdetails.json"), new TypeReference<List<BookingDetail>>() {});
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length == 1);
            Assert.assertTrue(invocation.getArgument(0) instanceof List);
            Assert.assertEquals(testBookingRevisionIds, ((List<String>) invocation.getArgument(0)));
            return testBookingDetails;
        }).when(bookingDetailDao).getBookingDetails(anyList());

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

        when(excelWriter.write(anyList())).thenReturn(new byte[]{});

        when(blacklistEmailService.validate(anyList())).thenReturn(new HashSet<>(Arrays.asList("xyz.@abc.com")));

        when(templateEmailSender.sendTemplateEmail(anyString(),anyList(),anyMap())).thenReturn(any(EmailResultCollector.class));

        bookingDetailReport.createReport(request);
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
        verify(reportRequestService, times(1)).getRequestParameters(eq(requestId));
        verify(bookingDetailDao, times(1)).getLocationCode(anyList());
        verify(bookingDetailDao, times(1)).getBookingFilteredIdList(any(RequestParameters.class), anyList());
        verify(bookingDetailDao, times(1)).getBookingDetails(anyList());
        verify(reportRequestService, times(1)).persistReportResults(eq(requestId), eq("XLSX"), any());
        verify(reportRequestService, times(1)).updateStatusToEndProcessing(eq(requestId));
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