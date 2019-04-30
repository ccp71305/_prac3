package com.inttra.mercury.sefeed.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.sefeed.handler.impl.CSEFeedHandler;
import com.inttra.mercury.sefeed.service.CSEFeedService;
import com.inttra.mercury.sefeed.util.CIntegratorUtil;
import com.inttra.mercury.sefeed.util.NFeedStatusType;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * The Class CStatusEventDataFeedExportJob. This Job polls STATUS_EVENT_FEED
 * table for configured batch and creates Integrator Message for Kewill MDB
 *
 * @author sja002
 */
@Slf4j
public class CStatusEventDataFeedExportJob {

    /**
     * The Constant EMPTY.
     */
    private static final String EMPTY = "";
    /**
     * The Constant SE_FEED_TYPE.
     */
    private static final String SE_FEED_TYPE = "SE";
    /**
     * The Constant SE_FEED_QUEUE.
     */
    private static final String SE_FEED_QUEUE = "separtnerqueue";
    /**
     * The Constant SE_FEED_ERROR_QUEUE.
     */
    private static final String SE_FEED_ERROR_QUEUE = "separtnererrorqueue";
    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 1;
    /**
     * The Constant STACK_TRACE_INDEX.
     */
    private static final int STACK_TRACE_INDEX = 5;
    /**
     * The init invoked.
     */
    public static boolean initInvoked = false;
    private final CSEFeedService seFeedService;
    private final CSEFeedHandler seFeedHandler;

    @Inject
    public CStatusEventDataFeedExportJob(CSEFeedService seFeedService, CSEFeedHandler seFeedHandler) {
        this.seFeedService = seFeedService;
        this.seFeedHandler = seFeedHandler;

    }

    @Inject
    public CStatusEventDataFeedExportJob(CSEFeedService seFeedService) {
        this.seFeedService = seFeedService;
        this.seFeedHandler = null;

    }

    /* (non-Javadoc)
     * @see com.inttra.common.scheduler.CSimpleCallbackTimer#execute()
     */
    public void execute() {
        final Long startTime = new Date().getTime();
        try {
            log.info("Executing Job : " + getJobId());
            final List<Integer> batchNumbers = SEFeedHelper.getBatchNumbersForJob(getJobId());

            if (!batchNumbers.isEmpty()) {
                final List<BigDecimal> sentFeeds = new ArrayList<BigDecimal>();
                final List<BigDecimal> failedFeeds = new ArrayList<BigDecimal>();
                final HashMap<String, String> props = new HashMap<String, String>();
                final Integer fetchSize = SEFeedHelper.getFetchSize(JOB_ID);
                final List<String> seFeedIds = seFeedService.getStatusEventByBatchNumbers(batchNumbers, fetchSize);

                final CIntegratorUtil integrationUtil = CIntegratorUtil.getInstance();

                String[] errorMessage = new String[]{"feedType", "Status Event", "handler", getJobName(), "stackTrace", ""};
                for (String seFeedId : seFeedIds) {
                    //final CILogContext icx = CILogContext.newInstance();
                    //final String iLogid = icx.getLog().getILogId().toString();
                    //icx.getLog().setDataFeedTypeId(NDataFeedSubType.SE.getCode());

                    try {
                        final String id[] = seFeedId.split(",");
                        final String txHeaderId = id[0];
                        final BigDecimal feedId = new BigDecimal(id[1]);
                        //	icx.getLog().setRecordId(new BigDecimal(txHeaderId));
                        //	icx.flush();
                        //	icx.startEvent(NIEventType.EXTRACT_GENERATED);
                        // Sent Message to SE Feed queue
                        final String integratorMessage = integrationUtil.buildIntegratorXML(SE_FEED_TYPE, txHeaderId, props, EMPTY);

                        CMessageContext messageContext = CMessageContext.getMessageContext(integratorMessage);

                        seFeedHandler.processMessage(messageContext);
                        try {
                            //integrationUtil.sendToQueue(SE_FEED_QUEUE, integratorMessage);
                            sentFeeds.add(feedId);
                            //		icx.endEvent();
                        } catch (Throwable e) {
                            try {
                                //	integrationUtil.sendToQueue(SE_FEED_ERROR_QUEUE, integratorMessage);
                                sentFeeds.add(feedId);

                                errorMessage[STACK_TRACE_INDEX] = CIntegratorUtil.getStackTrace(e);
                                //			icx.endEventWithError(CILogErrorCodes.INTEGRATOR_MESSAGE_SENT_TO_ERROR_QUEUE, errorMessage);
                            } catch (Throwable ee) {
                                failedFeeds.add(feedId);
                                log.error("Integrator mesasge sending failed for SE Feed ID" + feedId, ee);
                                errorMessage[STACK_TRACE_INDEX] = CIntegratorUtil.getStackTrace(ee);
                                //			icx.endEventWithError(CILogErrorCodes.INTEGRATOR_MESSAGE_NOT_SENT, errorMessage);
                            } finally {
                                //			icx.flush();
                            }
                        }
                    } catch (Throwable e) {
                        log.error(e.getMessage(), e);
                        final String[] handler = {"handler", getJobName(), "stackTrace", CIntegratorUtil.getStackTrace(e)};
                        //	icx.endEventWithError(CILogErrorCodes.UNEXPECTED_EXCEPTION_IN_CLIENT, handler);
                    } finally {
                        //	icx.flush();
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

    /**
     * Update feed status.
     *
     * @param sentFeeds   the sent feeds
     * @param failedFeeds the failed feeds
     * @param service     the service
     */
    private void updateFeedStatus(final List<BigDecimal> sentFeeds, final List<BigDecimal> failedFeeds, final CSEFeedService service) {
        if (!sentFeeds.isEmpty()) {
            service.updateSEFeedStatus(sentFeeds, NFeedStatusType.COMPLETED.getStatusId());
        }

        if (!failedFeeds.isEmpty()) {
            service.updateSEFeedStatus(failedFeeds, NFeedStatusType.ERROR.getStatusId());
        }
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob";
    }

    /**
     * Gets the job id.
     *
     * @return the job id
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob.JOB_ID;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.scheduler.CSimpleCallbackTimer#init()
     */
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

    /* (non-Javadoc)
     * @see com.inttra.common.scheduler.CSimpleCallbackTimer#isInitInvoked()
     */
    public boolean isInitInvoked() {
        return CStatusEventDataFeedExportJob.initInvoked;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.scheduler.CSimpleCallbackTimer#setInitInvoked(boolean)
     */
    public void setInitInvoked(boolean initInvoked) {
        CStatusEventDataFeedExportJob.initInvoked = initInvoked;
    }
}