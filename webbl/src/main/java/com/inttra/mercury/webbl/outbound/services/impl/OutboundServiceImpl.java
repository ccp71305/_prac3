package com.inttra.mercury.webbl.outbound.services.impl;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.notification.workflow.EventGenerator;
import com.inttra.mercury.cloudsdk.notification.workflow.EventLogger;
import com.inttra.mercury.cloudsdk.notification.workflow.Event;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.networkservices.subscription.model.Action;
import com.inttra.mercury.networkservices.subscription.model.ActionType;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.inbound.xml.WebBLArchiveTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.BillOfLading;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.networkservices.integrationprofileformat.CacheIntegrationProfileFormatService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.networkservices.subscription.CacheSubscriptionService;
import com.inttra.mercury.webbl.networkservices.subscription.SubscriptionHelper;
import com.inttra.mercury.webbl.outbound.email.OutboundEmailSender;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.FileUtils;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import static com.inttra.mercury.webbl.networkservices.subscription.SubscriptionHelper.SUBSCRIPTION_DIRECTION_OUTBOUND;

@Singleton
@Slf4j
public class OutboundServiceImpl implements OutboundService {

    public static final String WEBBL_OUTBOUND = "webbl-outbound";
    public static final String SUBSCRIPTION = "-subscription";
    public static final String FILE_SEPARATOR = "/";
    private final ExecutorService executorService;
    private final EventLogger eventLogger;
    private final CacheSubscriptionService cacheSubscriptionService;
    private final CacheIntegrationProfileFormatService ipfService;
    private final CacheNetworkParticipantService networkParticipantService;
    private final S3WorkspaceService s3WorkspaceService;
    private final SQSClient sqsClient;
    private final WebBLConfig webBLConfig;
    private final OutboundEmailSender emailSender;
    private final WebBLArchiveTask archiveTask;

    @Inject
    public OutboundServiceImpl(@Named("outbound") ExecutorService executor, EventLogger eventLogger,
                               CacheSubscriptionService cacheSubscriptionService, CacheIntegrationProfileFormatService cacheIPFService,
                               CacheNetworkParticipantService networkParticipantService, S3WorkspaceService s3WorkspaceService,
                               SQSClient sqsClient, WebBLConfig webBLConfig, OutboundEmailSender emailSender,
                               WebBLArchiveTask archiveTask) {
        this.executorService = executor;
        this.eventLogger = eventLogger;
        this.cacheSubscriptionService = cacheSubscriptionService;
        this.ipfService = cacheIPFService;
        this.networkParticipantService = networkParticipantService;
        this.s3WorkspaceService = s3WorkspaceService;
        this.sqsClient = sqsClient;
        this.webBLConfig = webBLConfig;
        this.emailSender = emailSender;
        this.archiveTask = archiveTask;
    }

    private static void deleteTempFiles(File pdfFile, File xmlFile, File zipFile) {
        boolean pdfFileDeleted = false, xmlFileDeleted = false, zipFileDeleted = false;
        if (pdfFile != null) {
            pdfFileDeleted = pdfFile.delete();
        }

        if (xmlFile != null) {
            xmlFileDeleted = xmlFile.delete();
        }

        if (zipFile != null) {
            zipFileDeleted = zipFile.delete();
        }

        if (pdfFileDeleted && xmlFileDeleted && zipFileDeleted) {
            log.info("Temp pdf, xml and zip file deleted");
        }
    }

    @Override
    public void processOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors) {
        executorService.submit(() -> {
            try {
                log.debug("Outbound executor: {}", executorService);
                process(blVersion, metaData, errors);
            } catch (Exception ex) {
                log.error("Unknown error while processing Outbound", ex);
            }
        });
    }

    @Override
    public void processError(MetaData metaData, List<ValidationError> errors) {
        executorService.submit(() -> {
            try {
                log.debug("Outbound executor for error: {}", executorService);
                processErrorNotifications(metaData, errors);
            } catch (Exception ex) {
                log.error("Unknown error while processing Outbound error notifications", ex);
            }
        });
    }

    public void process(BLVersion blVersion, MetaData metaData, List<ValidationError> errors) {
        boolean prcessingStatus = true;
        Map<String, String> tokens = new HashMap<>();
        tokens.put("blNumber", blVersion.getBlNumber());
        tokens.put("bookingNumber", blVersion.getBookingNumber());
        eventLogger.logCloseRunEvent(metaData, Event.SubType.START_WORKFLOW, null, null, WEBBL_OUTBOUND,
                LocalDateTime.now(), true, tokens);
        Set<String> blPartiesWithAccess = getCodedParties(blVersion);
        if (!blPartiesWithAccess.isEmpty()) {
            List<Subscription> subscriptions = blPartiesWithAccess.stream()
                    .map(cacheSubscriptionService::getSubscriptions).flatMap(List::stream).collect(Collectors.toList());
            log.info("Found {} subscriptions for BL Number {}", subscriptions.size(), blVersion.getBlNumber());
            subscriptions = SubscriptionHelper.filterSubscriptions(blVersion, SUBSCRIPTION_DIRECTION_OUTBOUND,
                    subscriptions);
            log.info("Found {} subscriptions after filtering for BL Number {}", subscriptions.size(),
                    blVersion.getBlNumber());
            if (!subscriptions.isEmpty()) {
                File pdfFile = null;
                File xmlFile = null;
                File zipFile = null;
                try {
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    pdfFile = FileUtils.createFileFromBytes(s3WorkspaceService.getContentAsBytes(bucketName, fileName),
                            metaData.getProjections().get("originalFileName"));
                    BlCrossReferenceType blCrossReferenceType = FileUtils.getBlCrossReferenceType(blVersion, metaData,
                            networkParticipantService);
                    xmlFile = FileUtils.getXMLFile(metaData, blCrossReferenceType);
                    zipFile = FileUtils.createZipFile(xmlFile, pdfFile);
                    final String zipFileName = fileName + FILE_SEPARATOR + zipFile.getName();
                    s3WorkspaceService.putObject(bucketName, zipFileName, zipFile);
                    metaData.getProjections().put("fileNameToken.inputFileName",
                            FileUtils.trimFileExtension(metaData.getProjections().get("originalFileName")));
                    subscriptions.forEach(subscription -> processSubscription(metaData, subscription, tokens,
                            zipFileName, blVersion));
                    archiveWebBL(blVersion, blCrossReferenceType, metaData.getWorkflowId());
                } catch (Exception e) {
                    log.error("Unexpected error while processing subscription for Bl with bl number :{}",
                            blVersion.getBlNumber(), e);
                    prcessingStatus = false;
                } finally {
                    deleteTempFiles(pdfFile, xmlFile, zipFile);
                    eventLogger.logCloseRunEvent(metaData, Event.SubType.CLOSE_WORKFLOW, null, null, WEBBL_OUTBOUND,
                            LocalDateTime.now(), prcessingStatus, tokens);
                }
            }
        }
    }

    private void archiveWebBL(BLVersion blVersion, BlCrossReferenceType blCrossReferenceType, String workflowId) {
        List<BillOfLading> archivedBillsOfLadings = Lists.newArrayList();
        List<BillOfLading> erroredBillsOfLadings = Lists.newArrayList();
        WebBLProcessRequest webBLProcessRequest = WebBLProcessRequest.builder()
                .blId(Integer.valueOf(blVersion.getBlInttraReferenceNumber())).webBLFeedId(new Random().nextInt())
                .build();
        archiveTask.mapToBillOfLading(webBLProcessRequest, archivedBillsOfLadings, erroredBillsOfLadings,
                Optional.of(blCrossReferenceType));
        archiveTask.writeWebBLsToS3(archivedBillsOfLadings, true, Optional.ofNullable(workflowId));
    }

    public void processErrorNotifications(MetaData metaData, List<ValidationError> errors) {
        List<Subscription> errorSubscriptions = cacheSubscriptionService
                .getFTPIdSubscriptions(metaData.getProjections().get("mftId"));
        if (errorSubscriptions != null) {
            errorSubscriptions = errorSubscriptions.stream().filter(subscription -> subscription.getActions().stream()
                    .anyMatch(action -> ActionType.ERROR_EMAIL == action.getActionType())).toList();
            if (!errorSubscriptions.isEmpty()) {
                List<String> receipients = errorSubscriptions.stream()
                        .map(subscription -> subscription.getActions().stream()
                                .filter(action -> ActionType.ERROR_EMAIL == action.getActionType())
                                .map(Action::getRefId).collect(Collectors.toList()))
                        .flatMap(List::stream).collect(Collectors.toList());
                EmailResultCollector<EmailSendResult> emailResultCollector = emailSender.sendErrorEmails(receipients,
                        errors, metaData, false);
                log.info("Successfully sent error emails :{}", emailResultCollector.getSucceededEmailList().stream()
                        .map(item -> item.getEmailAddress() + ", ").collect(Collectors.joining()));
                if (emailResultCollector.getFailedEmailList() != null
                        && !emailResultCollector.getFailedEmailList().isEmpty()) {
                    log.info("Failed error emails :{}", emailResultCollector.getFailedEmailList().stream()
                            .map(item -> item.getEmailAddress() + ", ").collect(Collectors.joining()));
                }
            }
        }
    }

    private void processSubscription(MetaData metaData, Subscription subscription, Map<String, String> tokens,
                                     String zipFileName, BLVersion blVersion) {
        boolean subscriptionProcessingStatus = true;
        Map<String, String> subscriptionTokens = new HashMap<>(tokens);
        tokens.put("subscription", subscription.getHashKey());
        tokens.put("targetId", subscription.getEdiId());
        MetaData subscriptionMetaData = getMetaData(metaData, UUID.randomUUID().toString(), zipFileName);

        try {
            List<Action> ediActions = subscription.getActions().stream()
                    .filter(item -> item.getActionType() != null && item.getActionType() == ActionType.EDI)
                    .collect(Collectors.toList());
            List<Action> emailActions = subscription.getActions().stream()
                    .filter(item -> item.getActionType() != null && item.getActionType() == ActionType.EMAIL)
                    .collect(Collectors.toList());
            processEDI(ediActions, subscriptionTokens, subscriptionMetaData);
            processEmail(blVersion, emailActions, subscriptionTokens, metaData);
        } catch (Exception e) {
            log.error("Subscription processing failed {}", subscription.getHashKey(), e);
            subscriptionProcessingStatus = false;
        } finally {
            eventLogger.logCloseRunEvent(subscriptionMetaData, Event.SubType.CLOSE_WORKFLOW, null, null,
                    WEBBL_OUTBOUND + SUBSCRIPTION, LocalDateTime.now(), subscriptionProcessingStatus,
                    subscriptionTokens);
        }
    }

    private void processEDI(List<Action> ediActions, Map<String, String> subscriptionTokens,
                            MetaData subscriptionMetaData) {
        if (!ediActions.isEmpty()) {
            subscriptionTokens.putAll(sendForOutbound(subscriptionMetaData, ediActions));
            subscriptionTokens.put("EDI_actions", ediActions.stream().map(Action::getRefId).toList().toString());
        }
    }

    private void processEmail(BLVersion blVersion, List<Action> emailActions, Map<String, String> subscriptionTokens,
                              MetaData metaData) {
        if (!emailActions.isEmpty()) {
            List<String> emails = emailActions.stream().map(Action::getRefId).distinct().collect(Collectors.toList());
            subscriptionTokens.put("Email_actions", emailActions.stream().map(Action::getRefId).toList().toString());
            EmailResultCollector<EmailSendResult> emailResultCollector = emailSender.sendSuccessEmail(emails, blVersion,
                    true, metaData);
            log.info("Email notifications sent to :{}", emailResultCollector.getSucceededEmailList().stream()
                    .map(item -> item.getEmailAddress() + ", ").collect(Collectors.joining()));
            if (emailResultCollector.getFailedEmailList() != null
                    && !emailResultCollector.getFailedEmailList().isEmpty()) {
                log.info("Email notifications failed for emails :{}", emailResultCollector.getFailedEmailList().stream()
                        .map(item -> item.getEmailAddress() + ", ").collect(Collectors.joining()));
            }
        }
    }

    @Override
    public List<Action> reprocessOutbound(BLVersion blVersion, MetaData metaData, List<ValidationError> errors) {
        return Collections.emptyList();
    }

    @Override
    public List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId,
                                       String email) {
        return null;
    }

    public Set<String> getCodedParties(BLVersion version) {
        Set<String> codedParties = new HashSet<>();
        if (version != null && version.getMessage() != null) {
            BLContract contract = Json.fromJsonString(version.getMessage(), BLContract.class);
            if (contract.getParties() != null && !contract.getParties().isEmpty()) {
                codedParties.addAll(contract.getParties().stream()
                        .map(TransactionParty::getPartyINTTRACompanyId)
                        .filter(StringUtils::isNotEmpty).collect(Collectors.toSet()));
            }
        }
        return codedParties;
    }

    private MetaData getMetaData(MetaData metaData, String workFlowId, String fileName) {
        return new MetaData.Builder(workFlowId, metaData.getWorkflowId(), metaData.getRootWorkflowId(),
                metaData.getBucket(), fileName, "webbl-outbound-subscription",
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setMessageId(workFlowId)
                .setProjections(metaData.getProjections()).build();
    }

    public Map<String, String> sendForOutbound(MetaData metaData, List<Action> ediActions) {
        Map<String, String> tokenAccumulator = new HashMap<>();
        if (!ediActions.isEmpty()) {
            final String sqsUrl = webBLConfig.getAppianWayConfig().getDistributorQueueUrl();
            metaData.getProjections().put(MetaData.Projection.CONTEXT_CODE, "webbl");
            metaData.getProjections().put(MetaData.Projection.TARGET_TYPE, "IntegrationProfileFormat");
            ediActions.forEach(action -> {
                IntegrationProfileFormat ipf = ipfService.getIntegrationProfileFormat(action.getRefId());
                metaData.getProjections().put(MetaData.Projection.TARGET_ID, String.valueOf(action.getRefId()));
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID,
                        action.getRefId());
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_FORMAT_ID,
                        String.valueOf(ipf.getFormatId()));
                metaData.getProjections().put(MetaData.Projection.OUTBOUND_INTEGRATION_PROFILE_ID,
                        String.valueOf(ipf.getIntegrationProfileId()));
                sendToSqs(metaData, sqsUrl, action);
                log.info("Sent message to distributor {}", action.getRefId());
                tokenAccumulator.put(EventGenerator.DROP_OFF_QUEUE, sqsUrl);
                tokenAccumulator.put("integrationProfileFormatId", String.valueOf(action.getRefId()));
                tokenAccumulator.put("outboundFileName", metaData.getFileName());
            });
        }
        return tokenAccumulator;
    }

    private void sendToSqs(MetaData metaData,
                           String sqsUrl,
                           Action subscriptionAction) {
        try {
            String metadataStr = Json.toJsonString(metaData);
            log.debug("Send metadata to SQS.");
            log.debug("metadata:{}", metadataStr);
            if (subscriptionAction.getActionType() == ActionType.SQS) {
                sqsClient.sendMessage(subscriptionAction.getRefId(), metadataStr);
            } else {
                sqsClient.sendMessage(sqsUrl, metadataStr);
            }

        } catch (Exception ex) {
            log.error("Sending message to queue failed queue : {} message: {}", sqsUrl, Json.toJsonString(metaData),
                    ex);
            throw ex;
        }
    }
}
