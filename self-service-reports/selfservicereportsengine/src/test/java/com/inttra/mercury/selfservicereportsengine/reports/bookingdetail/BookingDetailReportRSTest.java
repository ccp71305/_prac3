package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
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
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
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

    @Test
    public void testBuildEmailVariables() throws Exception {
        // Setup - create a report request and set up the report with reflection
        long requestId = 12345L;
        ReportRequest request = ReportRequest.builder()
                .requestId(requestId)
                .reportName("Test Booking Detail Report")
                .reportShortName("BK_DETAIL")
                .build();
        
        // Set private fields using reflection
        Field reportRequestField = Report.class.getDeclaredField("reportRequest");
        reportRequestField.setAccessible(true);
        reportRequestField.set(bookingDetailReport, request);
        
        Field requestIdField = Report.class.getDeclaredField("requestId");
        requestIdField.setAccessible(true);
        requestIdField.set(bookingDetailReport, requestId);
        
        Field startDateTimeField = Report.class.getDeclaredField("startDateTime");
        startDateTimeField.setAccessible(true);
        startDateTimeField.set(bookingDetailReport, new Date());
        
        // Create EmailParams mock
        EmailParams emailParams = mock(EmailParams.class);
        when(emailParams.getPreferredLanguage()).thenReturn("EN");
        
        // Execute
        Map<String, Object> emailVariables = bookingDetailReport.buildEmailVariables(emailParams);

        // Verify
        assertNotNull("Email variables should not be null", emailVariables);
        assertEquals("Report ID should match", Long.valueOf(requestId), (Long) emailVariables.get(Constants.REPORT_ID));
        assertEquals("Report name should match", "Test Booking Detail Report", 
                (String) emailVariables.get(Constants.REPORT_NAME));
        assertNotNull("Run date should be present", emailVariables.get(Constants.RUN_DATE));
        assertEquals("Preferred language should match", "EN", 
                (String) emailVariables.get(EmailContants.PREFERRED_LANGUAGE));

        // Verify date format (dd-MMM-yyyy HH:mm:ss)
        String runDate = (String) emailVariables.get(Constants.RUN_DATE);
        assertTrue("Run date should contain formatted date", runDate.length() > 0);
        assertTrue("Run date should match expected format", 
                runDate.matches("\\d{2}-[A-Z][a-z]{2}-\\d{4} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    public void testClose() throws Exception {
        // Setup - use reflection to set private fields
        Field locationCodesField = BookingDetailReport.class.getDeclaredField("locationCodes");
        locationCodesField.setAccessible(true);
        List<LocationCode> testLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build()
        );
        locationCodesField.set(bookingDetailReport, testLocationCodes);

        Field bookingDetailListField = BookingDetailReport.class.getDeclaredField("bookingDetailList");
        bookingDetailListField.setAccessible(true);
        List<BookingDetail> testBookingDetails = new java.util.ArrayList<>();
        testBookingDetails.add(new BookingDetail());
        bookingDetailListField.set(bookingDetailReport, testBookingDetails);

        Field bookingSummaryListField = BookingDetailReport.class.getDeclaredField("bookingSummaryList");
        bookingSummaryListField.setAccessible(true);
        bookingSummaryListField.set(bookingDetailReport, new java.util.ArrayList<>());

        // Execute
        bookingDetailReport.close();

        // Verify - check that fields are set to null
        Assert.assertNull("locationCodes should be cleared", locationCodesField.get(bookingDetailReport));
        Assert.assertNull("bookingDetailList should be cleared", bookingDetailListField.get(bookingDetailReport));
        Assert.assertNull("bookingSummaryList should be cleared", bookingSummaryListField.get(bookingDetailReport));
    }

    @Test
    public void testCloseWithReportOutput() throws Exception {
        // Setup - create a mock ReportOutput
        com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput mockReportOutput = 
                mock(com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput.class);
        
        // Set reportOutput using reflection
        Field reportOutputField = Report.class.getDeclaredField("reportOutput");
        reportOutputField.setAccessible(true);
        reportOutputField.set(bookingDetailReport, mockReportOutput);

        // Execute
        bookingDetailReport.close();

        // Verify - reportOutput.close() should be called
        verify(mockReportOutput, times(1)).close();
    }

    @Test
    public void testValidateReportDependencies() throws Exception {
        // Test with valid bookingDetailDao (already set in setUp)
        // Should not throw exception
        bookingDetailReport.validateReportDependencies();
        
        // Verify no exception was thrown
        Assert.assertTrue("validateReportDependencies should complete without exception", true);
    }

    @Test(expected = IllegalStateException.class)
    public void testValidateReportDependenciesWithNullDao() throws Exception {
        // Setup - set bookingDetailDao to null using reflection
        Field bookingDetailDaoField = BookingDetailReport.class.getDeclaredField("bookingDetailDao");
        bookingDetailDaoField.setAccessible(true);
        bookingDetailDaoField.set(bookingDetailReport, null);

        // Execute - should throw IllegalStateException
        bookingDetailReport.validateReportDependencies();
    }
}