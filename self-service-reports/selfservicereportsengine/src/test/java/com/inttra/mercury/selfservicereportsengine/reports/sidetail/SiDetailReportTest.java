package com.inttra.mercury.selfservicereportsengine.reports.sidetail;


import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailReportDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailRSDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift.SIMapper;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import junit.framework.TestCase;
import org.junit.Assert;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;


public class SiDetailReportTest extends TestCase {
    private ReportRequestService reportRequestService;
    private SiDetailReport siDetailReport;
    private SIMapper mapper;
    private SiDetailReportDao siDetailReportDao;
    private ExcelWriter excelWriter;

    private EmailSender emailSender;

    private BlacklistEmailService blacklistEmailService;

    private TemplateEmailSender templateEmailSender;

    public void setUp() throws Exception {
         reportRequestService = mock(ReportRequestService.class);
         mapper = spy(SIMapper.class);
        siDetailReportDao = new SiDetailRSDao(mapper);
        this.excelWriter = mock(ExcelWriter.class);
        this.templateEmailSender = mock(TemplateEmailSender.class);
        this.emailSender = new EmailSender(templateEmailSender, mock(EmailSenderConfig.class));
        this.blacklistEmailService = mock(BlacklistEmailService.class);
        siDetailReport = new SiDetailReport(reportRequestService, siDetailReportDao,100,excelWriter,emailSender,blacklistEmailService);

    }

    public void tearDown() throws Exception {
    }

    public void testCreateReport() throws Exception {
        long requestId = 123456L;
        ReportRequest request = ReportRequest.builder().requestId(requestId).reportName("SI Management Report for Customers").reportShortName("SI_MGMT_WITH_CONTAINER").build();

        //begin processing
        doAnswer(instance ->{
            Assert.assertNotNull(instance.getArguments());
            Assert.assertTrue(instance.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) instance.getArgument(0));
            return null;
        }).when(reportRequestService).updateStatusToEndProcessing(eq(requestId));

        //parameter
        RequestParameters parameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/siparameters.json"), RequestParameters.class);
        doAnswer(instance ->{
            Assert.assertNotNull(instance.getArguments());
            Assert.assertTrue(instance.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) instance.getArgument(0));
            return parameters;
        }).when(reportRequestService).getRequestParameters(eq(requestId));


//        load the si details
        List<String> sidetailsIDs = Arrays.asList("254088426","254088423","254088422");
        when(mapper.getSiFilteredIdList(any(RequestParameters.class))).thenReturn(sidetailsIDs);

        List<SIDetail> testSiDetails = JsonSupport.fromJsonArrayString(ResourceHelper.getResourceAsString("samples/sidetails.json"), new TypeReference<List<SIDetail>>() {});
        doAnswer(instance ->{
            Assert.assertNotNull(instance.getArguments());
            Assert.assertTrue(instance.getArguments().length == 1);
            Assert.assertTrue(instance.getArgument(0) instanceof List);
            Assert.assertEquals(sidetailsIDs, ((List<SIDetail>)instance.getArguments()[0]));
            return testSiDetails;
        }).when(mapper).getSiDetails(anyList());
//      results
        doAnswer(instance -> {
            Assert.assertNotNull(instance.getArguments());
            Assert.assertTrue(instance.getArguments().length == 3);
            Assert.assertEquals(requestId, (long) instance.getArgument(0));
            Assert.assertEquals("XLSX", instance.getArgument(1).toString());
            Assert.assertTrue(instance.getArgument(2) instanceof byte[]);
            return null;
        }).when(reportRequestService).persistReportResults(eq(requestId), eq("XLSX"), any());


//        ending the process
        doAnswer(instance -> {
            Assert.assertNotNull(instance.getArguments());
            Assert.assertTrue(instance.getArguments().length > 0);
            Assert.assertEquals(requestId, (long) instance.getArgument(0));
            return null;
        }).when(reportRequestService).updateStatusToEndProcessing(eq(requestId));

        when(excelWriter.write(anyList())).thenReturn(new byte[]{});

        when(blacklistEmailService.validate(anyList())).thenReturn(new HashSet<>(Arrays.asList("abc.@abc.com")));

        when(templateEmailSender.sendTemplateEmail(anyString(),anyList(),anyMap())).thenReturn(any(EmailResultCollector.class));


        siDetailReport.createReport(request);
        verify(reportRequestService, times(1)).updateStatusToEndProcessing(eq(requestId));
        verify(reportRequestService, times(1)).getRequestParameters(eq(requestId));
        verify(mapper, times(1)).getSiFilteredIdList(any(RequestParameters.class));
        verify(mapper, times(1)).getSiDetails(anyList());
        verify(reportRequestService,times(1)).persistReportResults(eq(requestId),eq("XLSX"),any());
        verify(reportRequestService,times(1)).updateStatusToEndProcessing(eq(requestId));
    }


    public void testGetNewInstance() {
        Report newreportRequest = siDetailReport.getNewInstance();
        Assert.assertNotNull(newreportRequest);
        Assert.assertTrue(newreportRequest instanceof SiDetailReport);
        Assert.assertNotEquals(siDetailReport, newreportRequest);
        Assert.assertNotEquals(siDetailReport.hashCode(), newreportRequest.hashCode());

    }

    // ============= addAllPartToSIDashBoardCarrier Tests =============

    public void testAddAllPartToSIDashBoardCarrier_WithValidData() throws Exception {
        // Create test data with all fields populated
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", "100", "90", "80", "5", "5", "80.00%", "10.5", "15.2", "25.7"
        ));
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier2", "200", "180", "160", "10", "10", "88.89%", "12.3", "18.5", "30.8"
        ));

        int originalSize = dashboardList.size();

        // Use reflection to call private method
        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        // Verify the "All" summary row was added
        Assert.assertEquals("Size should increase by 1", originalSize + 1, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        Assert.assertEquals("Requester name should be 'All'", "All", allRow.getRequesterCompanyName());
        Assert.assertEquals("Total received should be 300", "300", allRow.getOriginalSiId());
        Assert.assertEquals("Total sent should be 270", "270", allRow.getSentByInttraToCarrierCount());
        Assert.assertEquals("Total accepted should be 240", "240", allRow.getAcceptedAskStatus());
        Assert.assertEquals("Total not ack should be 15", "15", allRow.getPendingAckStatus());
        Assert.assertEquals("Total rejected should be 15", "15", allRow.getRejectedAckStatus());
        Assert.assertTrue("Completed cycle should end with %", allRow.getCompletedCycle().endsWith("%"));
    }

    public void testAddAllPartToSIDashBoardCarrier_WithEmptyList() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        // Verify the "All" summary row was added with zero values
        Assert.assertEquals("Size should be 1", 1, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = dashboardList.get(0);
        
        Assert.assertEquals("Requester name should be 'All'", "All", allRow.getRequesterCompanyName());
        Assert.assertEquals("Total received should be 0", "0", allRow.getOriginalSiId());
        Assert.assertEquals("Total sent should be 0", "0", allRow.getSentByInttraToCarrierCount());
        Assert.assertEquals("Total accepted should be 0", "0", allRow.getAcceptedAskStatus());
        Assert.assertEquals("Completed cycle should be 0.00%", "0.00%", allRow.getCompletedCycle());
    }

    public void testAddAllPartToSIDashBoardCarrier_WithNullFields() throws Exception {
        // Create test data with some null fields
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", null, "50", null, "5", null, "50.00%", null, "10.5", null
        ));
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier2", "100", null, "80", null, "10", "80.00%", "15.5", null, "25.5"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        // Verify the method handles null values gracefully
        Assert.assertEquals("Size should increase by 1", 3, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        Assert.assertEquals("Requester name should be 'All'", "All", allRow.getRequesterCompanyName());
        Assert.assertNotNull("Total received should not be null", allRow.getOriginalSiId());
        Assert.assertNotNull("Total sent should not be null", allRow.getSentByInttraToCarrierCount());
    }

    public void testAddAllPartToSIDashBoardCarrier_WithSingleEntry() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "SingleCarrier", "150", "140", "130", "7", "3", "86.67%", "8.5", "12.3", "20.8"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        Assert.assertEquals("Size should increase by 1", 2, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        Assert.assertEquals("Total received should equal single entry", "150", allRow.getOriginalSiId());
        Assert.assertEquals("Total sent should equal single entry", "140", allRow.getSentByInttraToCarrierCount());
        Assert.assertEquals("Total accepted should equal single entry", "130", allRow.getAcceptedAskStatus());
    }

    public void testAddAllPartToSIDashBoardCarrier_CalculatesAveragesCorrectly() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", "100", "100", "100", "0", "0", "100.00%", "10.0", "20.0", "30.0"
        ));
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier2", "100", "100", "100", "0", "0", "100.00%", "20.0", "40.0", "60.0"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        // Average of 10.0 and 20.0 = 15.0
        Assert.assertEquals("Average INTTRA to Carrier should be 15.0", "15.0", allRow.getInttraToCarrier());
        // Average of 20.0 and 40.0 = 30.0
        Assert.assertEquals("Average Carrier to Accepted should be 30.0", "30.0", allRow.getCarrierToAccepted());
        // Average of 30.0 and 60.0 = 45.0
        Assert.assertEquals("Average INTTRA to Accepted should be 45.0", "45.0", allRow.getInttraToAccepted());
    }

    public void testAddAllPartToSIDashBoardCarrier_CalculatesCompletedCycleCorrectly() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", "100", "80", "60", "10", "10", "75.00%", "10.0", "15.0", "25.0"
        ));
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier2", "200", "200", "140", "30", "30", "70.00%", "12.0", "18.0", "30.0"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        // Completed cycle = (200 accepted / 300 received) * 100 = 66.67%
        Assert.assertTrue("Completed cycle should contain percentage", 
                allRow.getCompletedCycle().contains("66."));
        Assert.assertTrue("Completed cycle should end with %", 
                allRow.getCompletedCycle().endsWith("%"));
    }

    public void testAddAllPartToSIDashBoardCarrier_WithZeroSentToCarrier() throws Exception {
        // Test edge case where totalSentByInttraToCarrier is 0
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", "100", "0", "0", "0", "0", "0.00%", "0.0", "0.0", "0.0"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        // When totalSentByInttraToCarrier is 0, completed cycle should be 0.00%
        Assert.assertEquals("Completed cycle should be 0.00% when sent is zero", 
                "0.00%", allRow.getCompletedCycle());
    }

    public void testAddAllPartToSIDashBoardCarrier_WithMultipleCarriers() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        
        // Add 5 carriers with different values
        for (int i = 1; i <= 5; i++) {
            dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                    "Carrier" + i, 
                    String.valueOf(i * 50), 
                    String.valueOf(i * 45), 
                    String.valueOf(i * 40), 
                    String.valueOf(i * 3), 
                    String.valueOf(i * 2), 
                    "88.89%", 
                    String.valueOf(i * 10.0), 
                    String.valueOf(i * 15.0), 
                    String.valueOf(i * 25.0)
            ));
        }

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        Assert.assertEquals("Size should be 6 (5 carriers + 1 All row)", 6, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        // Sum: 50+100+150+200+250 = 750
        Assert.assertEquals("Total received should be 750", "750", allRow.getOriginalSiId());
        // Sum: 45+90+135+180+225 = 675
        Assert.assertEquals("Total sent should be 675", "675", allRow.getSentByInttraToCarrierCount());
        // Sum: 40+80+120+160+200 = 600
        Assert.assertEquals("Total accepted should be 600", "600", allRow.getAcceptedAskStatus());
    }

    public void testAddAllPartToSIDashBoardCarrier_FormatsPercentageCorrectly() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard(
                "Carrier1", "100", "99", "98", "1", "0", "98.99%", "10.5", "15.2", "25.7"
        ));

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartToSIDashBoardCarrier", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard allRow = 
                dashboardList.get(dashboardList.size() - 1);
        
        String completedCycle = allRow.getCompletedCycle();
        
        // Verify format is X.XX%
        Assert.assertTrue("Completed cycle should end with %", completedCycle.endsWith("%"));
        String numberPart = completedCycle.substring(0, completedCycle.length() - 1);
        Assert.assertTrue("Completed cycle should have decimal point", numberPart.contains("."));
    }

    // ============= addAllPartAndUcaLabelToSIDashBoard Tests =============

    public void testAddAllPartAndUcaLabelToSIDashBoard_WithValidData() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard(
                "Company1", "100", "90", "80", "5", "5", "80.00%", "10.5", "15.2", "25.7"
        ));
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard(
                "Company2", "200", "180", "160", "10", "10", "88.89%", "12.3", "18.5", "30.8"
        ));

        int originalSize = dashboardList.size();

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartAndUcaLabelToSIDashBoard", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        // Verify the "All" summary row + 2 empty rows + 1 label row = 4 rows added
        Assert.assertEquals("Size should increase by 4", originalSize + 4, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard allRow = 
                dashboardList.get(originalSize);
        
        Assert.assertEquals("Carrier name should be 'All'", "All", allRow.getCarrierCompanyName());
        Assert.assertEquals("Total received should be 300", "300", allRow.getOriginalSiId());
        Assert.assertEquals("Total sent should be 270", "270", allRow.getSentByInttraToCarrierCount());
        Assert.assertEquals("Total accepted should be 240", "240", allRow.getAcceptedAskStatus());
        
        // Verify label row
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard labelRow = 
                dashboardList.get(dashboardList.size() - 1);
        Assert.assertTrue("Last row should contain UCA label", 
                labelRow.getCarrierCompanyName().contains("UCA"));
    }

    public void testAddAllPartAndUcaLabelToSIDashBoard_WithEmptyList() throws Exception {
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard> dashboardList = new java.util.ArrayList<>();

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod(
                "addAllPartAndUcaLabelToSIDashBoard", java.util.List.class);
        method.setAccessible(true);
        method.invoke(siDetailReport, dashboardList);

        Assert.assertEquals("Size should be 4 (All + 2 empty + label)", 4, dashboardList.size());
        
        com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard allRow = dashboardList.get(0);
        Assert.assertEquals("Total received should be 0", "0", allRow.getOriginalSiId());
        Assert.assertEquals("Completed cycle should be 0.00%", "0.00%", allRow.getCompletedCycle());
    }

    // ============= validateReportDependencies Tests =============

    public void testValidateReportDependencies_Success() throws Exception {
        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("validateReportDependencies");
        method.setAccessible(true);
        
        // Should not throw exception
        method.invoke(siDetailReport);
    }

    public void testValidateReportDependencies_WithNullDao() throws Exception {
        SiDetailReport reportWithNullDao = new SiDetailReport(
                reportRequestService, null, 100, excelWriter, emailSender, blacklistEmailService);

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("validateReportDependencies");
        method.setAccessible(true);

        try {
            method.invoke(reportWithNullDao);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Assert.assertTrue("Should be IllegalArgumentException", 
                    e.getCause() instanceof IllegalArgumentException);
            Assert.assertTrue("Should contain DAO class name", 
                    e.getCause().getMessage().contains("SiDetailReportDao"));
        }
    }

    // ============= getEmailType Tests =============

    public void testGetEmailType_CustomerType() throws Exception {
        // Set up emailTypeFromParametesList with customer type
        java.lang.reflect.Field field = SiDetailReport.class.getDeclaredField("emailTypeFromParametesList");
        field.setAccessible(true);
        List<String> emailTypes = new java.util.ArrayList<>();
        emailTypes.add("SID_CUS");
        field.set(siDetailReport, emailTypes);

        com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType result = siDetailReport.getEmailType();
        
        Assert.assertEquals("Should return SID_CUS email type", 
                com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType.SID_CUS, result);
    }

    public void testGetEmailType_CarrierType() throws Exception {
        java.lang.reflect.Field field = SiDetailReport.class.getDeclaredField("emailTypeFromParametesList");
        field.setAccessible(true);
        List<String> emailTypes = new java.util.ArrayList<>();
        emailTypes.add("SID_CAR");
        field.set(siDetailReport, emailTypes);

        com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType result = siDetailReport.getEmailType();
        
        Assert.assertEquals("Should return SID_CAR email type", 
                com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType.SID_CAR, result);
    }

    // ============= buildEmailVariables Tests =============

    public void testBuildEmailVariables() throws Exception {
        // Set up test data
        long requestId = 12345L;
        java.lang.reflect.Field requestIdField = com.inttra.mercury.selfservicereportsengine.engine.services.Report.class.getDeclaredField("requestId");
        requestIdField.setAccessible(true);
        requestIdField.set(siDetailReport, requestId);

        ReportRequest mockRequest = ReportRequest.builder()
                .requestId(requestId)
                .reportName("SI Detail Report Test")
                .build();
        java.lang.reflect.Field reportRequestField = com.inttra.mercury.selfservicereportsengine.engine.services.Report.class.getDeclaredField("reportRequest");
        reportRequestField.setAccessible(true);
        reportRequestField.set(siDetailReport, mockRequest);

        java.util.Date startDate = new java.util.Date();
        java.lang.reflect.Field startDateField = com.inttra.mercury.selfservicereportsengine.engine.services.Report.class.getDeclaredField("startDateTime");
        startDateField.setAccessible(true);
        startDateField.set(siDetailReport, startDate);

        com.inttra.mercury.email.model.EmailParams emailParams = com.inttra.mercury.email.model.EmailParams.builder()
                .preferredLanguage("en")
                .build();

        Map<String, Object> result = siDetailReport.buildEmailVariables(emailParams);

        Assert.assertNotNull("Email variables should not be null", result);
        Assert.assertEquals("Report ID should match", requestId, result.get(Constants.REPORT_ID));
        Assert.assertEquals("Report name should match", "SI Detail Report Test", result.get(Constants.REPORT_NAME));
        Assert.assertNotNull("Run date should be set", result.get(Constants.RUN_DATE));
        Assert.assertEquals("Language should be en", "en", result.get(com.inttra.mercury.email.constants.EmailContants.PREFERRED_LANGUAGE));
    }

    // ============= calAvg Tests =============

    public void testCalAvg_WithValidValues() {
        double result = siDetailReport.calAvg(5, 50.0);
        Assert.assertEquals("Average should be 10.0", 10.0, result, 0.01);
    }

    public void testCalAvg_WithZeroFilteredSize() {
        double result = siDetailReport.calAvg(0, 100.0);
        Assert.assertEquals("Should return 0.0 when filteredSize is 0", 0.0, result, 0.01);
    }

    public void testCalAvg_WithDecimalValues() {
        double result = siDetailReport.calAvg(3, 10.567);
        Assert.assertEquals("Should round to 2 decimal places", 3.52, result, 0.01);
    }

    public void testCalAvg_WithLargeNumbers() {
        double result = siDetailReport.calAvg(1000, 125000.0);
        Assert.assertEquals("Should handle large numbers", 125.0, result, 0.01);
    }

    // ============= close Tests =============

    public void testClose() throws Exception {
        // Set up lists with data
        java.lang.reflect.Field siDetailField = SiDetailReport.class.getDeclaredField("siDetailList");
        siDetailField.setAccessible(true);
        siDetailField.set(siDetailReport, Arrays.asList(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail()));

        java.lang.reflect.Field siSummaryField = SiDetailReport.class.getDeclaredField("siSummaryList");
        siSummaryField.setAccessible(true);
        siSummaryField.set(siDetailReport, Arrays.asList(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary()));

        java.lang.reflect.Field siDashboardField = SiDetailReport.class.getDeclaredField("siDashboardList");
        siDashboardField.setAccessible(true);
        siDashboardField.set(siDetailReport, Arrays.asList(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard()));

        java.lang.reflect.Field siDashboardCarrierField = SiDetailReport.class.getDeclaredField("siDashboardCarrierList");
        siDashboardCarrierField.setAccessible(true);
        siDashboardCarrierField.set(siDetailReport, Arrays.asList(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard()));

        com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput mockReportOutput = mock(com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput.class);
        java.lang.reflect.Field reportOutputField = com.inttra.mercury.selfservicereportsengine.engine.services.Report.class.getDeclaredField("reportOutput");
        reportOutputField.setAccessible(true);
        reportOutputField.set(siDetailReport, mockReportOutput);

        siDetailReport.close();

        Assert.assertNull("siDetailList should be null", siDetailField.get(siDetailReport));
        Assert.assertNull("siSummaryList should be null", siSummaryField.get(siDetailReport));
        Assert.assertNull("siDashboardList should be null", siDashboardField.get(siDetailReport));
        Assert.assertNull("siDashboardCarrierList should be null", siDashboardCarrierField.get(siDetailReport));
        verify(mockReportOutput).close();
    }

    public void testClose_WithNullReportOutput() throws Exception {
        java.lang.reflect.Field reportOutputField = com.inttra.mercury.selfservicereportsengine.engine.services.Report.class.getDeclaredField("reportOutput");
        reportOutputField.setAccessible(true);
        reportOutputField.set(siDetailReport, null);

        // Should not throw exception
        siDetailReport.close();
    }

    // ============= Sheet Builder Tests =============

    public void testGetSummarySheet() throws Exception {
        // Set up summary list
        java.lang.reflect.Field siSummaryField = SiDetailReport.class.getDeclaredField("siSummaryList");
        siSummaryField.setAccessible(true);
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary> summaryList = new java.util.ArrayList<>();
        summaryList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary());
        summaryList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary());
        siSummaryField.set(siDetailReport, summaryList);

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("getSummarySheet");
        method.setAccessible(true);
        com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet result = 
                (com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet) method.invoke(siDetailReport);

        Assert.assertNotNull("ResultSheet should not be null", result);
        Assert.assertEquals("Sheet name should be Summary", "Summary", result.getName());
        Assert.assertEquals("Rows offset should be 1", 1, result.getRowsOffSet());
        Assert.assertEquals("Should have 2 results", 2, result.getResults().size());
        Assert.assertEquals("Header class should be SISummary", 
                com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary.class, 
                result.getHeaderClass());
    }

    public void testGetDetailedSheet() throws Exception {
        java.lang.reflect.Field siDetailField = SiDetailReport.class.getDeclaredField("siDetailList");
        siDetailField.setAccessible(true);
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail> detailList = new java.util.ArrayList<>();
        detailList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail());
        detailList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail());
        detailList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail());
        siDetailField.set(siDetailReport, detailList);

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("getDetailedSheet");
        method.setAccessible(true);
        com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet result = 
                (com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet) method.invoke(siDetailReport);

        Assert.assertNotNull("ResultSheet should not be null", result);
        Assert.assertEquals("Sheet name should be Details", "Details", result.getName());
        Assert.assertEquals("Rows offset should be 1", 1, result.getRowsOffSet());
        Assert.assertEquals("Should have 3 results", 3, result.getResults().size());
        Assert.assertEquals("Header class should be SIDetail", 
                com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail.class, 
                result.getHeaderClass());
    }

    public void testGetDashboardSheet_CustomerType() throws Exception {
        java.lang.reflect.Field siDashboardField = SiDetailReport.class.getDeclaredField("siDashboardList");
        siDashboardField.setAccessible(true);
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard());
        siDashboardField.set(siDetailReport, dashboardList);

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("getDashboardSheet", boolean.class);
        method.setAccessible(true);
        com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet result = 
                (com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet) method.invoke(siDetailReport, false);

        Assert.assertNotNull("ResultSheet should not be null", result);
        Assert.assertEquals("Sheet name should be Dashboard", "Dashboard", result.getName());
        Assert.assertEquals("Rows offset should be 2", 2, result.getRowsOffSet());
        Assert.assertEquals("Should have 1 result", 1, result.getResults().size());
        Assert.assertEquals("Header class should be SIDashBoard", 
                com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard.class, 
                result.getHeaderClass());
    }

    public void testGetDashboardSheet_CarrierType() throws Exception {
        java.lang.reflect.Field siDashboardCarrierField = SiDetailReport.class.getDeclaredField("siDashboardCarrierList");
        siDashboardCarrierField.setAccessible(true);
        List<com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard> dashboardList = new java.util.ArrayList<>();
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard());
        dashboardList.add(new com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard());
        siDashboardCarrierField.set(siDetailReport, dashboardList);

        java.lang.reflect.Method method = SiDetailReport.class.getDeclaredMethod("getDashboardSheet", boolean.class);
        method.setAccessible(true);
        com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet result = 
                (com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet) method.invoke(siDetailReport, true);

        Assert.assertNotNull("ResultSheet should not be null", result);
        Assert.assertEquals("Sheet name should be Dashboard", "Dashboard", result.getName());
        Assert.assertEquals("Rows offset should be 2", 2, result.getRowsOffSet());
        Assert.assertEquals("Should have 2 results", 2, result.getResults().size());
        Assert.assertEquals("Header class should be CarrierSIDashBoard", 
                com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard.class, 
                result.getHeaderClass());
    }

    // ============= buildFiltredSqlQuery Tests =============

    public void testBuildFiltredSqlQuery_WithNullParameters() {
        try {
            siDetailReport.buildFiltredSqlQuery(null);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters' message", 
                    e.getMessage().contains("Request Parameters"));
        }
    }

    public void testBuildFiltredSqlQuery_WithEmptyParameterList() {
        RequestParameters emptyParams = new RequestParameters();
        emptyParams.setRequestParameterList(new java.util.ArrayList<>());

        try {
            siDetailReport.buildFiltredSqlQuery(emptyParams);
            Assert.fail("Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            Assert.assertTrue("Should contain 'Request Parameters' message", 
                    e.getMessage().contains("Request Parameters"));
        }
    }

    public void testBuildFiltredSqlQuery_WithValidParameters() throws Exception {
        // Load actual RequestParameters from JSON
        RequestParameters params = JsonSupport.fromJson(
                ResourceHelper.getResourceAsString("samples/siparameters.json"), 
                RequestParameters.class);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should start with opening paren", result.trim().startsWith("("));
        Assert.assertTrue("Should end with closing paren", result.trim().endsWith(")"));
        Assert.assertTrue("Should contain date clause", result.contains("BETWEEN"));
        Assert.assertTrue("Should contain CARRIER_COMPANY_ID", result.contains("CARRIER_COMPANY_ID"));
    }

    public void testBuildFiltredSqlQuery_CarrierReport_WithCarrierFlag() throws Exception {
        // Create RequestParameters for CAR_SI_MGMT_WITH_CONTAINER with CARRIER flag
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");

        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add date range parameters (using correct parameter names from JSON)
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);

        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);

        // Add SI_DATE_TYPE parameter (correct parameter name is P_DATETIME_TYPE)
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);

        // Add P_REQUESTOR_ACTIVITIES with CARRIER value
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CARRIER");
        paramList.add(requestorActivities);

        // Add requestor IDs (will be used as carrier IDs)
        RequestParameter requestorId1 = new RequestParameter();
        requestorId1.setName("P_REQUESTOR_ID");
        requestorId1.setValue("800388");
        paramList.add(requestorId1);

        RequestParameter requestorId2 = new RequestParameter();
        requestorId2.setName("P_REQUESTOR_ID");
        requestorId2.setValue("821973");
        paramList.add(requestorId2);

        params.setRequestParameterList(paramList);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain date clause", result.contains("BETWEEN"));
        Assert.assertTrue("Should use si.CARRIER_COMPANY_ID for carrier report", 
                result.contains("si.CARRIER_COMPANY_ID"));
        Assert.assertFalse("Should NOT use si.REQUESTOR_COMPANY_ID when carrier flag is set", 
                result.contains("si.REQUESTOR_COMPANY_ID"));
    }

    public void testBuildFiltredSqlQuery_CarrierReport_WithoutCarrierFlag() throws Exception {
        // Create RequestParameters for CAR_SI_MGMT_WITH_CONTAINER without CARRIER flag
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");

        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add date range parameters (using correct parameter names from JSON)
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);

        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);

        // Add SI_DATE_TYPE parameter (correct parameter name is P_DATETIME_TYPE)
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);

        // Add P_REQUESTOR_ACTIVITIES with non-CARRIER value
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CUSTOMER");
        paramList.add(requestorActivities);

        // Add requestor IDs (will be used as requestor IDs)
        RequestParameter requestorId1 = new RequestParameter();
        requestorId1.setName("P_REQUESTOR_ID");
        requestorId1.setValue("802442");
        paramList.add(requestorId1);

        RequestParameter requestorId2 = new RequestParameter();
        requestorId2.setName("P_REQUESTOR_ID");
        requestorId2.setValue("802443");
        paramList.add(requestorId2);

        params.setRequestParameterList(paramList);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain date clause", result.contains("BETWEEN"));
        Assert.assertTrue("Should use si.REQUESTOR_COMPANY_ID for non-carrier report", 
                result.contains("si.REQUESTOR_COMPANY_ID"));
        Assert.assertFalse("Should NOT use si.CARRIER_COMPANY_ID when carrier flag is not set", 
                result.contains("si.CARRIER_COMPANY_ID"));
    }

    public void testBuildFiltredSqlQuery_WithVesselFilter() throws Exception {
        // Create RequestParameters with vessel filter
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");

        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add date range parameters
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);

        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);

        // Add date type parameter
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);

        // Add vessel name (not <ANY>)
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("MAERSK SEATTLE");
        paramList.add(vessel);

        // Add voyage as <ANY> (should not be included in SQL)
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("<ANY>");
        paramList.add(voyage);

        params.setRequestParameterList(paramList);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain vessel filter", result.contains("si.MAIN_TRANSPORT_NAME"));
        Assert.assertTrue("Should contain vessel name", result.contains("MAERSK SEATTLE"));
        Assert.assertFalse("Should NOT contain voyage filter when value is <ANY>", 
                result.contains("si.MAIN_CONVEYANCE_NUMBER"));
    }

    public void testBuildFiltredSqlQuery_WithVoyageFilter() throws Exception {
        // Create RequestParameters with voyage filter
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");

        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add date range parameters
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);

        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);

        // Add date type parameter
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("REQUESTED_DATE");
        paramList.add(dateType);

        // Add vessel as <ANY> (should not be included in SQL)
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("<ANY>");
        paramList.add(vessel);

        // Add voyage name (not <ANY>)
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("V123");
        paramList.add(voyage);

        params.setRequestParameterList(paramList);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain voyage filter", result.contains("si.MAIN_CONVEYANCE_NUMBER"));
        Assert.assertTrue("Should contain voyage name", result.contains("V123"));
        Assert.assertFalse("Should NOT contain vessel filter when value is <ANY>", 
                result.contains("si.MAIN_TRANSPORT_NAME"));
    }

    public void testBuildFiltredSqlQuery_WithBothVesselAndVoyageFilter() throws Exception {
        // Create RequestParameters with both vessel and voyage filters
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");

        List<RequestParameter> paramList = new ArrayList<>();
        
        // Add date range parameters
        RequestParameter dateFrom = new RequestParameter();
        dateFrom.setName("P_DATETIME_FROM");
        dateFrom.setValue("01-Mar-2025 00:00");
        paramList.add(dateFrom);

        RequestParameter dateTo = new RequestParameter();
        dateTo.setName("P_DATETIME_TO");
        dateTo.setValue("31-Mar-2025 23:59");
        paramList.add(dateTo);

        // Add date type parameter
        RequestParameter dateType = new RequestParameter();
        dateType.setName("P_DATETIME_TYPE");
        dateType.setValue("ACK_DATE");
        paramList.add(dateType);

        // Add P_REQUESTOR_ACTIVITIES
        RequestParameter requestorActivities = new RequestParameter();
        requestorActivities.setName("P_REQUESTOR_ACTIVITIES");
        requestorActivities.setValue("CUSTOMER");
        paramList.add(requestorActivities);

        // Add requestor ID
        RequestParameter requestorId = new RequestParameter();
        requestorId.setName("P_REQUESTOR_ID");
        requestorId.setValue("800000");
        paramList.add(requestorId);

        // Add vessel name (not <ANY>)
        RequestParameter vessel = new RequestParameter();
        vessel.setName("P_VESSEL");
        vessel.setValue("CMA CGM ANTOINE DE SAINT EXUPERY");
        paramList.add(vessel);

        // Add voyage name (not <ANY>)
        RequestParameter voyage = new RequestParameter();
        voyage.setName("P_VOYAGE");
        voyage.setValue("0MFGCE1MA");
        paramList.add(voyage);

        params.setRequestParameterList(paramList);

        String result = siDetailReport.buildFiltredSqlQuery(params);

        Assert.assertNotNull("Result should not be null", result);
        Assert.assertTrue("Should contain ACK_DATE clause", result.contains("si.ACKNOWLEDGEMENT_DATE"));
        Assert.assertTrue("Should contain vessel filter", result.contains("si.MAIN_TRANSPORT_NAME"));
        Assert.assertTrue("Should contain vessel name", result.contains("CMA CGM ANTOINE DE SAINT EXUPERY"));
        Assert.assertTrue("Should contain voyage filter", result.contains("si.MAIN_CONVEYANCE_NUMBER"));
        Assert.assertTrue("Should contain voyage name", result.contains("0MFGCE1MA"));
    }
}