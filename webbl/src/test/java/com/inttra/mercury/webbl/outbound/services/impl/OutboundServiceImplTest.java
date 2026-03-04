package com.inttra.mercury.webbl.outbound.services.impl;

import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.webbl.outbound.email.OutboundEmailSender;
import com.inttra.mercury.cloudsdk.notification.workflow.EventLogger;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.networkservices.subscription.model.Action;
import com.inttra.mercury.networkservices.subscription.model.ActionType;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.AppianWayConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.inbound.xml.WebBLArchiveTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.networkservices.integrationprofileformat.CacheIntegrationProfileFormatService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.networkservices.subscription.CacheSubscriptionService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class OutboundServiceImplTest {

    private ExecutorService executorService;
    private EventLogger eventLogger;
    private CacheSubscriptionService cacheSubscriptionService;
    private CacheIntegrationProfileFormatService ipfService;
    private CacheNetworkParticipantService networkParticipantService;
    private S3WorkspaceService s3WorkspaceService;
    private SQSClient sqsClient;
    private WebBLConfig webBLConfig;
    private OutboundEmailSender emailSender;
    private WebBLArchiveTask archiveTask;
    private OutboundServiceImpl service;

    @BeforeEach
    void setUp() {
        executorService = mock(ExecutorService.class);
        eventLogger = mock(EventLogger.class);
        cacheSubscriptionService = mock(CacheSubscriptionService.class);
        ipfService = mock(CacheIntegrationProfileFormatService.class);
        networkParticipantService = mock(CacheNetworkParticipantService.class);
        s3WorkspaceService = mock(S3WorkspaceService.class);
        sqsClient = mock(SQSClient.class);
        webBLConfig = mock(WebBLConfig.class);
        emailSender = mock(OutboundEmailSender.class);
        archiveTask = mock(WebBLArchiveTask.class);

        service = new OutboundServiceImpl(
                executorService, eventLogger, cacheSubscriptionService, ipfService,
                networkParticipantService, s3WorkspaceService, sqsClient, webBLConfig, emailSender, archiveTask
        );
    }

    @Test
    void getCodedParties_shouldReturnEmpty_whenVersionIsNull() {
        assertThat(service.getCodedParties(null)).isEmpty();
    }

    @Test
    void getCodedParties_shouldReturnEmpty_whenMessageIsNull() {
        BLVersion version = new BLVersion();
        version.setMessage(null);
        assertThat(service.getCodedParties(version)).isEmpty();
    }

    @Test
    void getCodedParties_shouldReturnEmpty_whenPartiesIsNullOrEmpty() {
        BLContract contract = new BLContract();
        contract.setParties(null);
        BLVersion version = new BLVersion();
        version.setMessage(Json.toJsonString(contract));
        assertThat(service.getCodedParties(version)).isEmpty();

        contract.setParties(Collections.emptyList());
        version.setMessage(Json.toJsonString(contract));
        assertThat(service.getCodedParties(version)).isEmpty();
    }

    @Test
    void getCodedParties_shouldIgnoreNullOrEmptyCompanyIds() {
        BLContract contract = new BLContract();
        TransactionParty party1 = new TransactionParty();
        party1.setPartyINTTRACompanyId(null);
        TransactionParty party2 = new TransactionParty();
        party2.setPartyINTTRACompanyId("");
        contract.setParties(List.of(party1, party2));
        BLVersion version = new BLVersion();
        version.setMessage(Json.toJsonString(contract));
        assertThat(service.getCodedParties(version)).isEmpty();
    }

    @Test
    void processOutbound_shouldCatchExceptionInRunnable() {
        doThrow(new RuntimeException("fail")).when(executorService).submit(any(Runnable.class));
        BLVersion blVersion = mock(BLVersion.class);
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();
        assertThatException().isThrownBy(() -> service.processOutbound(blVersion, metaData, errors));
    }

    @Test
    void processError_shouldCatchExceptionInRunnable() {
        doThrow(new RuntimeException("fail")).when(executorService).submit(any(Runnable.class));
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();
        assertThatException().isThrownBy(() -> service.processError(metaData, errors));
    }

    @Test
    void sendForOutbound_shouldReturnEmptyMap_whenNoEdiActions() {
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        Map<String, String> result = service.sendForOutbound(metaData, Collections.emptyList());
        assertThat(result).isEmpty();
    }

    @Test
    void sendToSqs_shouldSendToSqsUrl_whenNotSqsActionType() {
        MetaData metaData = mock(MetaData.class);
        Action action = new Action();
        action.setActionType(ActionType.EDI);
        action.setRefId("ref");
        doNothing().when(sqsClient).sendMessage(anyString(), anyString());
        AppianWayConfig appianWayConfig = mock(AppianWayConfig.class);
        doReturn(appianWayConfig).when(webBLConfig).getAppianWayConfig();
        when(appianWayConfig.getDistributorQueueUrl()).thenReturn("queueUrl");
        when(ipfService.getIntegrationProfileFormat(anyString())).thenReturn(mock(IntegrationProfileFormat.class));
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        service.sendForOutbound(metaData, List.of(action));
        verify(sqsClient).sendMessage(anyString(), anyString());
    }

    @Test
    void sendToSqs_shouldSendToActionRefId_whenSqsActionType() {
        MetaData metaData = mock(MetaData.class);
        Action action = new Action();
        action.setActionType(ActionType.SQS);
        action.setRefId("ref");
        var appianWayConfig = mock(AppianWayConfig.class);
        when(webBLConfig.getAppianWayConfig()).thenReturn(appianWayConfig);
        when(appianWayConfig.getDistributorQueueUrl()).thenReturn("queueUrl");
        when(ipfService.getIntegrationProfileFormat(anyString())).thenReturn(mock(IntegrationProfileFormat.class));
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        service.sendForOutbound(metaData, List.of(action));
        verify(sqsClient).sendMessage(eq("ref"), anyString());
    }

    @Test
    void sendToSqs_shouldThrowAndLog_whenException() {
        MetaData metaData = mock(MetaData.class);
        Action action = new Action();
        action.setActionType(ActionType.EDI);
        action.setRefId("ref");
        var appianWayConfig = mock(AppianWayConfig.class);
        when(webBLConfig.getAppianWayConfig()).thenReturn(appianWayConfig);
        when(appianWayConfig.getDistributorQueueUrl()).thenReturn("queueUrl");
        when(ipfService.getIntegrationProfileFormat(anyString())).thenReturn(mock(IntegrationProfileFormat.class));
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        doThrow(new RuntimeException("fail")).when(sqsClient).sendMessage(anyString(), anyString());
        assertThatThrownBy(() -> service.sendForOutbound(metaData, List.of(action))).isInstanceOf(RuntimeException.class);
    }

    @Test
    void process_shouldHandleNoParties() {
        BLVersion blVersion = mock(BLVersion.class);
        when(blVersion.getMessage()).thenReturn(Json.toJsonString(new BLContract()));
        when(blVersion.getBlNumber()).thenReturn("BL1");
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        service.process(blVersion, metaData, List.of());
        // No exception, nothing to verify
    }

    @Test
    void process_shouldHandleNoSubscriptions() {
        BLContract contract = new BLContract();
        TransactionParty party = new TransactionParty();
        party.setPartyINTTRACompanyId("C1");
        contract.setParties(List.of(party));
        BLVersion blVersion = mock(BLVersion.class);
        when(blVersion.getMessage()).thenReturn(Json.toJsonString(contract));
        when(blVersion.getBlNumber()).thenReturn("BL1");
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        when(cacheSubscriptionService.getSubscriptions(anyString())).thenReturn(Collections.emptyList());
        service.process(blVersion, metaData, List.of());
    }

    @Test
    void process_shouldHandleExceptionInTryBlock() {
        BLContract contract = new BLContract();
        TransactionParty party = new TransactionParty();
        party.setPartyINTTRACompanyId("C1");
        contract.setParties(List.of(party));
        BLVersion blVersion = mock(BLVersion.class);
        when(blVersion.getMessage()).thenReturn(Json.toJsonString(contract));
        when(blVersion.getBlNumber()).thenReturn("BL1");
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        Subscription sub = mock(Subscription.class);
        when(sub.getActions()).thenThrow(new RuntimeException("fail"));
        when(cacheSubscriptionService.getSubscriptions(anyString())).thenReturn(List.of(sub));
        assertThatNoException().isThrownBy(() -> service.process(blVersion, metaData, List.of()));
    }

    @Test
    void processSubscription_shouldHandleEmptyActionsAndException() throws Exception {
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        Subscription sub = mock(Subscription.class);
        when(sub.getActions()).thenReturn(Collections.emptyList());
        when(sub.getHashKey()).thenReturn("hash");
        when(sub.getEdiId()).thenReturn("edi");
        BLVersion blVersion = mock(BLVersion.class);
        var method = OutboundServiceImpl.class.getDeclaredMethod("processSubscription", MetaData.class, Subscription.class, Map.class, String.class, BLVersion.class);
        method.setAccessible(true);
        method.invoke(service, metaData, sub, new HashMap<>(), "file", blVersion);

        // Now test with exception in actions
        Subscription sub2 = mock(Subscription.class);
        when(sub2.getActions()).thenThrow(new RuntimeException("fail"));
        when(sub2.getHashKey()).thenReturn("hash");
        when(sub2.getEdiId()).thenReturn("edi");
        assertThatNoException().isThrownBy(() ->
                method.invoke(service, metaData, sub2, new HashMap<>(), "file", blVersion));
    }

    @Test
    void processEDI_shouldHandleEmptyActions() throws Exception {
        MetaData metaData = mock(MetaData.class);
        Map<String, String> tokens = new HashMap<>();
        var method = OutboundServiceImpl.class.getDeclaredMethod("processEDI", List.class, Map.class, MetaData.class);
        method.setAccessible(true);
        method.invoke(service, Collections.emptyList(), tokens, metaData);
        assertThat(tokens).isEmpty();
    }

    @Test
    void processEmail_shouldHandleEmptyActionsAndFailedEmails() throws Exception {
        BLVersion blVersion = mock(BLVersion.class);
        MetaData metaData = mock(MetaData.class);
        Map<String, String> tokens = new HashMap<>();
        var method = OutboundServiceImpl.class.getDeclaredMethod("processEmail", BLVersion.class, List.class, Map.class, MetaData.class);
        method.setAccessible(true);
        // Empty actions
        method.invoke(service, blVersion, Collections.emptyList(), tokens, metaData);

        // With failed emails
        Action action = new Action();
        action.setActionType(ActionType.EMAIL);
        action.setRefId("email1");
        EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
        EmailSendResult failed = EmailSendResult.builder().emailAddress("fail@example.com").build();
        when(collector.getSucceededEmailList()).thenReturn(List.of());
        when(collector.getFailedEmailList()).thenReturn(List.of(failed));
        when(emailSender.sendSuccessEmail(anyList(), eq(blVersion), eq(true), eq(metaData))).thenReturn(collector);
        method.invoke(service, blVersion, List.of(action), tokens, metaData);
    }

    @Test
    void archiveWebBL_shouldCallArchiveTask() throws Exception {
        doNothing().when(archiveTask).mapToBillOfLading(any(), anyList(), anyList(), any());
        doNothing().when(archiveTask).writeWebBLsToS3(anyList(), eq(true), any(Optional.class));
        BLVersion blVersion = mock(BLVersion.class);
        when(blVersion.getBlInttraReferenceNumber()).thenReturn("123");
        var method = OutboundServiceImpl.class.getDeclaredMethod("archiveWebBL", BLVersion.class, com.inttra.mercury.webbl.model.schema.BlCrossReferenceType.class, String.class);
        method.setAccessible(true);
        BlCrossReferenceType crossReferenceType = new BlCrossReferenceType();
        method.invoke(service, blVersion, crossReferenceType, "123");
        verify(archiveTask).mapToBillOfLading(any(), anyList(), anyList(), any());
        verify(archiveTask).writeWebBLsToS3(anyList(), eq(true), any(Optional.class));
    }

    @Test
    void processErrorNotifications_shouldHandleNullAndEmptySubscriptions() {
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        when(cacheSubscriptionService.getFTPIdSubscriptions(any())).thenReturn(null);
        service.processErrorNotifications(metaData, List.of());

        when(cacheSubscriptionService.getFTPIdSubscriptions(any())).thenReturn(Collections.emptyList());
        service.processErrorNotifications(metaData, List.of());
    }

    @Test
    void processErrorNotifications_shouldHandleErrorEmailActionsAndFailedEmails() {
        MetaData metaData = mock(MetaData.class);
        when(metaData.getProjections()).thenReturn(new HashMap<>());
        Action errorAction = new Action();
        errorAction.setActionType(ActionType.ERROR_EMAIL);
        errorAction.setRefId("err@example.com");
        Subscription sub = new Subscription();
        sub.setActions(List.of(errorAction));
        when(cacheSubscriptionService.getFTPIdSubscriptions(anyString())).thenReturn(List.of(sub));
        EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
        EmailSendResult failed = EmailSendResult.builder().emailAddress("fail@example.com").build();
        when(collector.getSucceededEmailList()).thenReturn(List.of());
        when(collector.getFailedEmailList()).thenReturn(List.of(failed));
        when(emailSender.sendErrorEmails(anyList(), anyList(), eq(metaData), eq(false))).thenReturn(collector);
        service.processErrorNotifications(metaData, List.of());
    }

    @Test
    void deleteTempFiles_shouldDeleteFiles() throws Exception {
        File pdf = mock(File.class);
        File xml = mock(File.class);
        File zip = mock(File.class);
        when(pdf.delete()).thenReturn(true);
        when(xml.delete()).thenReturn(true);
        when(zip.delete()).thenReturn(true);
        var method = OutboundServiceImpl.class.getDeclaredMethod("deleteTempFiles", File.class, File.class, File.class);
        method.setAccessible(true);
        method.invoke(null, pdf, xml, zip);
    }

    @Test
    void testReprocess() throws Exception {
        MetaData metaData = mock(MetaData.class);
        assertThat(service.reprocessOutbound(new BLVersion(), metaData, Collections.emptyList())).isNotNull().isEmpty();
        assertThat(service.reprocessEmail("123", "456", 123, "test@gmail.com")).isNull();
    }

    @Test
    void processOutbound_shouldSubmitRunnableToExecutor() {
        BLVersion blVersion = mock(BLVersion.class);
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();

        doReturn(CompletableFuture.completedFuture("Dummy")).when(executorService).submit(any(Runnable.class));
        service.processOutbound(blVersion, metaData, errors);
        verify(executorService).submit(any(Runnable.class));
    }

    @Test
    void processError_shouldSubmitRunnableToExecutor() {
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();

        doReturn(CompletableFuture.completedFuture("Dummy")).when(executorService).submit(any(Runnable.class));
        service.processError(metaData, errors);
        verify(executorService).submit(any(Runnable.class));
    }

    @Test
    void processError_shouldInvokeProcessErrorNotifications() {
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

        service.processError(metaData, errors);

        verify(executorService).submit(runnableCaptor.capture());
        Runnable capturedRunnable = runnableCaptor.getValue();
        assertNotNull(capturedRunnable);

        capturedRunnable.run();
    }

    @Test
    void processOutbound_shouldInvokeProcessErrorNotifications() {
        MetaData metaData = mock(MetaData.class);
        List<ValidationError> errors = List.of();
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

        service.processOutbound(new BLVersion(), metaData, new ArrayList<>());

        verify(executorService).submit(runnableCaptor.capture());
        Runnable capturedRunnable = runnableCaptor.getValue();
        assertNotNull(capturedRunnable);

        capturedRunnable.run();
    }
}