package com.inttra.mercury.sefeed.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class CStatusEventDataFeedExportJob4.
 */
@Slf4j
public class CStatusEventDataFeedExportJob4 extends CStatusEventDataFeedExportJob {

    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 4;

    @Inject
    public CStatusEventDataFeedExportJob4(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob4";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob4";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob4.JOB_ID;
    }
}
