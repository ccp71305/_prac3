package com.inttra.mercury.selfservicereportsengine.reports.sidetail;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.SIMapper;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import jdk.dynalink.linker.LinkerServices;
import junit.framework.TestCase;
import org.junit.Assert;

import javax.annotation.Resource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.mockito.Mockito.*;


public class SiDetailReportTest extends TestCase {
    private ReportRequestService reportRequestService;
    private SiDetailReport siDetailReport;
    private SIMapper mapper;
    private SiDetailDao siDetailDao;
    private ExcelWriter excelWriter;

    private EmailSender emailSender;

    private BlacklistEmailService blacklistEmailService;

    private TemplateEmailSender templateEmailSender;

    public void setUp() throws Exception {
         reportRequestService = mock(ReportRequestService.class);
         mapper = spy(SIMapper.class);
         siDetailDao = new SiDetailDao(mapper);
        this.excelWriter = mock(ExcelWriter.class);
        this.templateEmailSender = mock(TemplateEmailSender.class);
        this.emailSender = new EmailSender(templateEmailSender, mock(EmailSenderConfig.class));
        this.blacklistEmailService = mock(BlacklistEmailService.class);
        siDetailReport = new SiDetailReport(reportRequestService, siDetailDao,100,excelWriter,emailSender,blacklistEmailService);

    }

    public void tearDown() throws Exception {
    }
    @JsonIgnoreProperties(ignoreUnknown = true)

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
        List<String> sidetailsIDs = Arrays.asList("254088426","254088425","254088424","254088423");
        when(mapper.getSiFilteredIdList(any(RequestParameters.class), anyList())).thenReturn(sidetailsIDs);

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
        verify(mapper, times(1)).getSiFilteredIdList(any(RequestParameters.class),anyList());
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


}