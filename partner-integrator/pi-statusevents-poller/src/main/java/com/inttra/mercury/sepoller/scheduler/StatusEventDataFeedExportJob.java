package com.inttra.mercury.sepoller.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.sepoller.config.SEPollerApplicationConfig;
import com.inttra.mercury.sepoller.service.SEFeedService;
import com.inttra.mercury.sepoller.util.IntegratorUtil;
import com.inttra.mercury.sepoller.util.NFeedStatusType;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class StatusEventDataFeedExportJob {
    private static final String EMPTY = "";
    private static final String SE_FEED_TYPE = "SE";
    private static boolean initInvoked = false;
    private final SEFeedService seFeedService;
    private final Map<String, String> config;
    private final SQSClient sqsClient;
    private SEPollerApplicationConfig pollerConfig;

    @Inject
    public StatusEventDataFeedExportJob(Map<String, String> config, SEFeedService seFeedService, SQSClient sqsClient, SEPollerApplicationConfig pollerConfig) {
        this.seFeedService = seFeedService;
        this.config = config;
        this.sqsClient = sqsClient;
        this.pollerConfig = pollerConfig;
    }

    public void execute() {
        final Long startTime = new Date().getTime();
        try {
            log.debug("Executing Job : " + config.get("batch_id"));
            //final List<Integer> batchNumbers = SEFeedHelper.getBatchNumbersForJob(Integer.parseInt(config.get("batch_id"))); //TODO
            final List batchNumbers = Arrays.asList(new Integer(config.get("batch_id")));

            if (!batchNumbers.isEmpty()) {
                final List<BigDecimal> sentFeeds = new ArrayList<>();
                final List<BigDecimal> failedFeeds = new ArrayList<>();
                final HashMap<String, String> props = new HashMap<>();
                final Integer fetchSize = Integer.parseInt(config.get("fetch_size"));
                final List<String> seFeedIds = seFeedService.getStatusEventByBatchNumbers(batchNumbers, fetchSize);
                final IntegratorUtil integrationUtil = IntegratorUtil.getInstance();
                BigDecimal feedId=null;
                for (String seFeedId : seFeedIds) {
                    try {
                        final String id[] = seFeedId.split(",");
                        final String txHeaderId = id[0];
                        feedId = new BigDecimal(id[1]);
                        if(pollerConfig.isEnableSEProcessing()) {
                            final String integratorMessage = integrationUtil.buildIntegratorXML(SE_FEED_TYPE, txHeaderId, props, EMPTY);
                            sqsClient.sendMessage(pollerConfig.getSqsDestinationConfig().getQueueUrl(),
                                    integratorMessage);
                            log.debug("integratorMessage->" + integratorMessage);
                        }
                        sentFeeds.add(feedId);
                    } catch (Throwable e) {
                        failedFeeds.add(feedId);
                        log.error(e.getMessage(), e);
                    }
                }

                updateFeedStatus(sentFeeds, failedFeeds, seFeedService);
                if (sentFeeds.size() > 0 || failedFeeds.size() > 0) {
                    log.info(getShortJobName() + " Status  - Sent Messages :" + sentFeeds.size() + " - Failed Messages :"
                            + failedFeeds.size());
                }

            } else {
                log.error("No batch numbers configured for " + getJobName());
            }
        } catch (Throwable e) {
            log.error("Status Event Data Feed timer failed ", e);
        } finally {
            final Long endTime = new Date().getTime();
            log.debug(getShortJobName() + " execution completed in " + (endTime - startTime) + " milli seconds");
        }

    }

    private void updateFeedStatus(final List<BigDecimal> sentFeeds, final List<BigDecimal> failedFeeds, final SEFeedService service) {
        if (!sentFeeds.isEmpty()) {
            service.updateSEFeedStatus(sentFeeds, NFeedStatusType.COMPLETED.getStatusId());
        }

        if (!failedFeeds.isEmpty()) {
            service.updateSEFeedStatus(failedFeeds, NFeedStatusType.ERROR.getStatusId());
        }
    }

    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob";
    }

    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob";
    }

    public void init() {
        log.info("Calling init for Resetting SE Feeds in Proceesing status during startup" + getJobName());
        try {
            seFeedService.resetSEFeedStatus();
        } catch (Throwable e) {
            log.error("Resetting SE Feeds in Proceesing status failed, but timer will continue with new records", e);
        } finally {
            setInitInvoked(true);
        }
    }

    private boolean isInitInvoked() {
        return StatusEventDataFeedExportJob.initInvoked;
    }

    private void setInitInvoked(boolean initInvoked) {
        StatusEventDataFeedExportJob.initInvoked = initInvoked;
    }
}