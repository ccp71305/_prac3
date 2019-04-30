package com.inttra.mercury.sefeed.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;

/**
 * The Class CStatusEventDataFeedExportJob2.
 *
 * @author sja002
 */
public class CStatusEventDataFeedExportJob2 extends CStatusEventDataFeedExportJob {
    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 2;

    @Inject
    public CStatusEventDataFeedExportJob2(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob2";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob2";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob2.JOB_ID;
    }
}