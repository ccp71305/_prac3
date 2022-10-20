package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder;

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
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.AutoBookingReminderDao;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper.AutoBookingReminderDetailsMapper;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AutoBookingReminderTest {


    private AutoBookingReminderDao autoBookingReminderDao;
    private ReportRequestService reportRequestService;
    private AutoBookingReminderReport autoBookingReminderReport;
    private AutoBookingReminderDetailsMapper mapper;

    private GeographyMapper geographyMapper;
    private ExcelWriter excelWriter;

    private EmailSender emailSender;

    private BlacklistEmailService blacklistEmailService;

    private TemplateEmailSender templateEmailSender;

    @Before
    public void setUp() throws Exception {
        reportRequestService = mock(ReportRequestService.class);
        mapper = spy(AutoBookingReminderDetailsMapper.class);
        geographyMapper = spy(GeographyMapper.class);
        autoBookingReminderDao = new AutoBookingReminderDao(mapper,geographyMapper);
        this.excelWriter = mock(ExcelWriter.class);
        this.templateEmailSender = mock(TemplateEmailSender.class);
        this.emailSender = new EmailSender(templateEmailSender, mock(EmailSenderConfig.class));
        this.blacklistEmailService = mock(BlacklistEmailService.class);
        autoBookingReminderReport = new AutoBookingReminderReport(reportRequestService, autoBookingReminderDao, 50, excelWriter,emailSender,blacklistEmailService);
    }

    @Test
    public void getNewInstance() {
        Report newReportInstance = autoBookingReminderReport.getNewInstance();
        Assert.assertNotNull(newReportInstance);
        Assert.assertTrue(newReportInstance instanceof AutoBookingReminderReport);
        Assert.assertNotEquals(autoBookingReminderReport, newReportInstance);
        Assert.assertNotEquals(autoBookingReminderReport.hashCode(), newReportInstance.hashCode());
    }

    @Test
    public void createReport() throws IOException {
        long requestId = 12345L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Auto BK Reminder").reportShortName("AUTO_BK_REMINDER").build();

        // validate call to update 'Begin processing'
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            return null;
        }).when(reportRequestService).updateStatusToBeginProcessing(eq(requestId));

        // Get Parameters
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/abr_requestparameters.json"), RequestParameters.class);
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) invocation.getArgument(0));
            return testRequestParameters;
        }).when(reportRequestService).getRequestParameters(eq(requestId));


        // pre-execute - Get Location codes
        List<LocationCode> locationCodeList = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/abr_locationcodes.json"), new TypeReference<List<LocationCode>>() {});
        when(geographyMapper.getLocationCodesForRegion(anyString())).thenReturn(locationCodeList);



        // Execute - load booking details
        List<String> testBookingRevisionIds = Arrays.asList("123451114",  "234567732", "998877654");
        when(mapper.getABRFilteredIdList(any(RequestParameters.class), anyList())).thenReturn(testBookingRevisionIds);


        List<AutoBookingReminderDetail> testABRDetails = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/abr_details.json"), new TypeReference<List<AutoBookingReminderDetail>>() {});
        doAnswer(invocation -> {
            Assert.assertNotNull(invocation.getArguments());
            Assert.assertTrue(invocation.getArguments().length == 1);
            Assert.assertTrue(invocation.getArgument(0) instanceof List);
            Assert.assertEquals(testBookingRevisionIds, ((List<String>) invocation.getArgument(0)));
            return testABRDetails;
        }).when(mapper).getABRDetails(anyList());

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

        autoBookingReminderReport.createReport(request);
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
        verify(reportRequestService, times(1)).getRequestParameters(eq(requestId));
        verify(geographyMapper, times(1)).getLocationCodesForRegion(anyString());
        verify(mapper, times(1)).getABRFilteredIdList(any(RequestParameters.class), anyList());
        verify(mapper, times(1)).getABRDetails(anyList());
        verify(reportRequestService, times(1)).persistReportResults(eq(requestId), eq("XLSX"), any());
        verify(reportRequestService, times(1)).updateStatusToEndProcessing(eq(requestId));

    }

}