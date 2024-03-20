package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.config.TxReportConfig;
import com.inttra.mercury.txtracking.model.Subscription;
import com.inttra.mercury.txtracking.report.EmailSender;
import com.inttra.mercury.txtracking.report.ReportService;
import com.inttra.mercury.txtracking.report.S3QueryService;
import com.inttra.mercury.txtracking.report.SubscriptionService;
import com.inttra.mercury.txtracking.report.TokenResolver;
import com.inttra.mercury.txtracking.report.TokensProcessor;
import com.inttra.mercury.txtracking.report.TxElasticSearchService;
import com.inttra.mercury.txtracking.report.PreviousDayEndDateTimeTokenResolver;
import com.inttra.mercury.txtracking.report.PreviousDayStartDateTimeTokenResolver;
import com.inttra.mercury.txtracking.support.Json;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class ReportServiceTest {
    @Mock
    private S3QueryService s3QueryService;
    @Mock
    private S3SignatureService s3SignatureService;
    @Mock
    private SubscriptionService subscriptionService;
    @Mock
    private EmailSender emailSender;
    @Mock
    private TxReportConfig config;
    @Mock
    private TokensProcessor tokenProcessor;
    @Mock
    private TxElasticSearchService txElasticSearchService;
    ReportService reportService;

    @Before
    public void setUp() {
        List<TokenResolver> tokenResolvers = Arrays.asList(new PreviousDayStartDateTimeTokenResolver(), new PreviousDayEndDateTimeTokenResolver());
        tokenProcessor = new TokensProcessor(tokenResolvers);
        reportService = new ReportService(s3SignatureService,
                subscriptionService,
                emailSender, config,
                tokenProcessor,
                s3QueryService,
                txElasticSearchService
                );
    }

    @Test
    public void shouldCreateReportAndSendEmailForSubscriptions() throws Exception {
        String content = getFileContents("Subscription.json");
        Subscription subscription = Json.fromJsonString(content, Subscription.class);
        List<Subscription> list = Collections.singletonList(subscription);
        when(subscriptionService.getReports()).thenReturn(list);
        when(s3QueryService.getQuery(any(),any())).thenReturn("query");
        when(s3QueryService.getHeadings(any(),any())).thenReturn("heading1,heading2");

        reportService.executeSubscriptionReports();

        ArgumentCaptor<String> indexCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> typeCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> queryCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> headingsCapture = ArgumentCaptor.forClass(List.class);

        verify(txElasticSearchService).execute(indexCapture.capture(), typeCapture.capture(), queryCapture.capture(), headingsCapture.capture());
        Assert.assertEquals(indexCapture.getValue(), "txtrack-agg-*");
        Assert.assertEquals(typeCapture.getValue(), "aggregate");
        Assert.assertEquals(queryCapture.getValue(), "query");
        Assert.assertEquals(headingsCapture.getValue(), Arrays.asList("heading1", "heading2"));

        ArgumentCaptor<String> senderCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> toCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> subjectCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> contentCapture = ArgumentCaptor.forClass(String.class);

        verify(emailSender).sendReport(senderCapture.capture(), toCapture.capture(), subjectCapture.capture(), contentCapture.capture());
        Assert.assertEquals(toCapture.getValue(), "to@e2open.com");
        Assert.assertTrue(subjectCapture.getValue().startsWith("error_report_by_edi_id ("));
    }

    @Test
    public void shouldCreateReportFromAPI() throws Exception {
        String content = getFileContents("Subscription.json");
        Subscription subscription = Json.fromJsonString(content, Subscription.class);
        List<Subscription> list = Collections.singletonList(subscription);
        when(s3QueryService.getQuery(any(),any())).thenReturn("query");
        when(s3QueryService.getHeadings(any(),any())).thenReturn("heading1,heading2");
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        String response = reportService.executeReport("reportName", "index", "type", params, false);
        verify(emailSender, times(0)).sendReport(any(), any(), any(), any());
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}
