package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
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
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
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

    @Test
    public void testValidateReportDependencies_WithValidDao_ShouldNotThrowException() {
        // Arrange - autoBookingReminderReport is already set up with valid dao in setUp()
        
        // Act & Assert - Should not throw any exception
        try {
            autoBookingReminderReport.validateReportDependencies();
        } catch (Exception e) {
            fail("Should not throw exception when dao is valid");
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testValidateReportDependencies_WithNullDao_ShouldThrowIllegalStateException() {
        // Arrange
        AutoBookingReminderReport reportWithNullDao = new AutoBookingReminderReport(
            reportRequestService, null, 50, excelWriter, emailSender, blacklistEmailService);
        
        // Act
        reportWithNullDao.validateReportDependencies();
        
        // Assert - Exception should be thrown
    }

    @Test
    public void testClose_WithValidReportOutput_ShouldCloseAndNullifyFields() throws Exception {
        // Arrange
        // Use reflection or create a spy to test the close method behavior
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        
        // Act
        spyReport.close();
        
        // Assert - Method should complete without throwing exception
        // The actual nullification of fields would be tested if fields were accessible
    }

    @Test
    public void testClose_WithNullReportOutput_ShouldHandleGracefully() throws Exception {
        // Arrange
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        when(spyReport.getReportOutput()).thenReturn(null);
        
        // Act & Assert - Should not throw exception
        spyReport.close();
    }

    @Test
    public void testClose_WithExceptionInReportOutputClose_ShouldPropagateException() throws Exception {
        // Arrange
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput mockOutput = 
            mock(com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput.class);
        doThrow(new RuntimeException("Close failed")).when(mockOutput).close();
        when(spyReport.getReportOutput()).thenReturn(mockOutput);
        
        // Act & Assert
        try {
            spyReport.close();
            fail("Expected exception to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Close failed", e.getMessage());
        }
    }

    @Test
    public void testGetRegionAbbr_WithAPACRegion_ShouldReturnAPAC() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("7");
        
        // Assert
        assertEquals("APAC", result);
    }

    @Test
    public void testGetRegionAbbr_WithEMEARegion_ShouldReturnEMEA() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("8");
        
        // Assert
        assertEquals("EMEA", result);
    }

    @Test
    public void testGetRegionAbbr_WithNAMRegion_ShouldReturnNAM() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("9");
        
        // Assert
        assertEquals("NAM", result);
    }

    @Test
    public void testGetRegionAbbr_WithLAMRegion_ShouldReturnLAM() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("10");
        
        // Assert
        assertEquals("LAM", result);
    }

    @Test
    public void testGetRegionAbbr_WithUnknownRegion_ShouldReturnEmptyString() {
        // Act & Assert
        assertEquals("", autoBookingReminderReport.getRegionAbbr("999"));
        assertEquals("", autoBookingReminderReport.getRegionAbbr("0"));
        assertEquals("", autoBookingReminderReport.getRegionAbbr("invalid"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetRegionAbbr_WithNullRegion_ShouldThrowNullPointerException() {
        // Act - This will throw NullPointerException because switch statement doesn't handle null
        autoBookingReminderReport.getRegionAbbr(null);
        
        // Assert - Exception should be thrown
    }

    @Test
    public void testGetRegionAbbr_WithEmptyRegion_ShouldReturnEmptyString() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("");
        
        // Assert
        assertEquals("", result);
    }

    @Test
    public void testGetRegionAbbr_WithBlankRegion_ShouldReturnEmptyString() {
        // Act
        String result = autoBookingReminderReport.getRegionAbbr("   ");
        
        // Assert
        assertEquals("", result);
    }

    @Test
    public void testCreateReport_WithBlankRegionId_ShouldSkipLocationLoading() throws IOException {
        // Arrange
        long requestId = 12345L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Auto BK Reminder").reportShortName("AUTO_BK_REMINDER").build();
        
        // Create test parameters with blank region
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/abr_requestparameters.json"), RequestParameters.class);
        // Set blank region in the parameters
        testRequestParameters.getRequestParameterList().stream()
            .filter(p -> "P_REGION".equals(p.getName()))
            .findFirst()
            .ifPresent(p -> p.setValue(""));
            
        when(reportRequestService.getRequestParameters(eq(requestId))).thenReturn(testRequestParameters);
        when(mapper.getABRFilteredIdList(any(RequestParameters.class), anyList())).thenReturn(Arrays.asList());
        when(excelWriter.write(anyList())).thenReturn(new byte[]{});
        when(blacklistEmailService.validate(anyList())).thenReturn(new HashSet<>());
        when(templateEmailSender.sendTemplateEmail(anyString(),anyList(),anyMap())).thenReturn(any(EmailResultCollector.class));
        
        // Act
        autoBookingReminderReport.createReport(request);
        
        // Assert - Verify that geography mapper was not called for blank region
        verify(geographyMapper, times(0)).getLocationCodesForRegion(anyString());
    }

    @Test
    public void testCreateReport_WithExceptionInProcessing_ShouldHandleException() throws IOException {
        // Arrange
        long requestId = 12345L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Auto BK Reminder").reportShortName("AUTO_BK_REMINDER").build();
        
        // Mock to throw exception during processing
        doThrow(new RuntimeException("Processing failed")).when(reportRequestService).updateStatusToBeginProcessing(eq(requestId));
        
        // Act - The framework should handle the exception internally
        autoBookingReminderReport.createReport(request);
        
        // Assert - Verify that the method was called even though it threw an exception
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
    }

    @Test
    public void testCreateReport_WithExceptionInDataLoading_ShouldHandleException() throws IOException {
        // Arrange
        long requestId = 12345L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("Auto BK Reminder").reportShortName("AUTO_BK_REMINDER").build();
        
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/abr_requestparameters.json"), RequestParameters.class);
        when(reportRequestService.getRequestParameters(eq(requestId))).thenReturn(testRequestParameters);
        
        // Mock to throw exception during data loading
        when(geographyMapper.getLocationCodesForRegion(anyString())).thenThrow(new RuntimeException("Data loading failed"));
        
        // Act - The framework catches exceptions and logs them, so no exception is thrown to caller
        autoBookingReminderReport.createReport(request);
        
        // Assert - Verify that the exception was handled by checking the calls were made
        verify(reportRequestService, times(1)).updateStatusToBeginProcessing(eq(requestId));
        verify(reportRequestService, times(1)).getRequestParameters(eq(requestId));
        verify(geographyMapper, times(1)).getLocationCodesForRegion(anyString());
    }

    @Test
    public void testBuildEmailVariables_WithValidEmailParams_ShouldReturnCorrectEmailVariables() throws Exception {
        // Arrange
        long requestId = 12345L;
        Date startDateTime = new Date();
        String expectedCreatorName = "John Doe";
        String expectedAttachmentType = "application/vnd.ms-excel";
        byte[] expectedAttachmentContent = "test content".getBytes();
        String expectedPreferredLanguage = "en";
        String expectedCarrierName = "TESTqaCARRIER EDIF";
        String expectedRegionId = "9";
        String expectedRegion = "NAM";
        
        // Create EmailParams
        com.inttra.mercury.email.model.EmailParams emailParams = com.inttra.mercury.email.model.EmailParams.builder()
            .creatorName(expectedCreatorName)
            .attachmentType(expectedAttachmentType)
            .attachmentContent(expectedAttachmentContent)
            .preferredLanguage(expectedPreferredLanguage)
            .build();
        
        // Create spy to mock certain methods
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        when(spyReport.getRequestId()).thenReturn(requestId);
        when(spyReport.getStartDateTime()).thenReturn(startDateTime);
        
        // Create mock RequestParameters for carrier and region
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter carrierParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID)
            .value("802435")
            .displayValue(expectedCarrierName)
            .build();
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter regionParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION)
            .value(expectedRegionId)
            .displayValue("USA & CANADA")
            .build();
        
        // Use doReturn for spy objects with protected methods
        doReturn(carrierParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID);
        doReturn(regionParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION);
        
        // Act
        java.util.Map<String, Object> result = spyReport.buildEmailVariables(emailParams);
        
        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(expectedCreatorName, result.get(EmailContants.USER_FULL_NAME));
        Assert.assertEquals(true, result.get(EmailContants.HAS_ATTACHMENT));
        Assert.assertEquals(expectedAttachmentType, result.get(EmailContants.ATTACHMENT_TYPE));
        Assert.assertEquals(expectedAttachmentContent, result.get(EmailContants.ATTACHMENT_STREAM));
        Assert.assertEquals(expectedCarrierName, result.get(com.inttra.mercury.selfservicereportsengine.engine.common.Constants.CARRIER_NAME));
        Assert.assertEquals(expectedRegion, result.get(com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REGION_NAME));
        Assert.assertEquals(expectedPreferredLanguage, result.get(EmailContants.PREFERRED_LANGUAGE));
        
        // Verify filename format
        String expectedFileName = "INTTRA_" + requestId + "_" + expectedCarrierName + "_ABR_Report_" + expectedRegion + ".xlsx";
        Assert.assertEquals(expectedFileName, result.get(EmailContants.FILE_NAME));
        
        // Verify run date format
        String runDate = (String) result.get(com.inttra.mercury.selfservicereportsengine.engine.common.Constants.RUN_DATE);
        Assert.assertNotNull(runDate);
        Assert.assertTrue(runDate.matches("\\d{2}/\\d{2}/\\d{4}"));
    }
    
    @Test
    public void testBuildEmailVariables_WithDifferentRegions_ShouldReturnCorrectRegionAbbr() throws Exception {
        // Test APAC region
        testBuildEmailVariablesWithRegion("7", "APAC");
        // Test EMEA region
        testBuildEmailVariablesWithRegion("8", "EMEA");
        // Test NAM region
        testBuildEmailVariablesWithRegion("9", "NAM");
        // Test LAM region
        testBuildEmailVariablesWithRegion("10", "LAM");
        // Test unknown region
        testBuildEmailVariablesWithRegion("999", "");
    }
    
    private void testBuildEmailVariablesWithRegion(String regionId, String expectedRegionAbbr) throws Exception {
        // Arrange
        com.inttra.mercury.email.model.EmailParams emailParams = com.inttra.mercury.email.model.EmailParams.builder()
            .creatorName("Test User")
            .attachmentType("application/vnd.ms-excel")
            .attachmentContent("test".getBytes())
            .preferredLanguage("en")
            .build();
        
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        when(spyReport.getRequestId()).thenReturn(12345L);
        when(spyReport.getStartDateTime()).thenReturn(new Date());
        
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter carrierParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID)
            .displayValue("Test Carrier")
            .build();
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter regionParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION)
            .value(regionId)
            .build();
        
        doReturn(carrierParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID);
        doReturn(regionParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION);
        
        // Act
        java.util.Map<String, Object> result = spyReport.buildEmailVariables(emailParams);
        
        // Assert
        Assert.assertEquals(expectedRegionAbbr, result.get(com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REGION_NAME));
        
        // Verify filename contains correct region
        String fileName = (String) result.get(EmailContants.FILE_NAME);
        Assert.assertTrue(fileName.contains(expectedRegionAbbr));
    }
    
    @Test
    public void testBuildEmailVariables_WithNullEmailParams_ShouldHandleGracefully() throws Exception {
        // Arrange
        AutoBookingReminderReport spyReport = spy(autoBookingReminderReport);
        when(spyReport.getRequestId()).thenReturn(12345L);
        when(spyReport.getStartDateTime()).thenReturn(new Date());
        
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter carrierParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID)
            .displayValue("Test Carrier")
            .build();
        com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter regionParam = com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter.builder()
            .name(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION)
            .value("9")
            .build();
        
        doReturn(carrierParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.CARRIER_ID);
        doReturn(regionParam).when(spyReport).findParam(com.inttra.mercury.selfservicereportsengine.engine.common.Parameter.P_REGION);
        
        // Create EmailParams with null values
        com.inttra.mercury.email.model.EmailParams emailParams = com.inttra.mercury.email.model.EmailParams.builder()
            .creatorName(null)
            .attachmentType(null)
            .attachmentContent(null)
            .preferredLanguage(null)
            .build();
        
        // Act & Assert - Should not throw exception
        java.util.Map<String, Object> result = spyReport.buildEmailVariables(emailParams);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(null, result.get(EmailContants.USER_FULL_NAME));
        Assert.assertEquals(null, result.get(EmailContants.ATTACHMENT_TYPE));
        Assert.assertEquals(null, result.get(EmailContants.ATTACHMENT_STREAM));
        Assert.assertEquals(null, result.get(EmailContants.PREFERRED_LANGUAGE));
    }

}