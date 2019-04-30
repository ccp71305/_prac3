package com.inttra.mercury.sefeed.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;

/**
 * The Class CStatusEventDataFeedExportJob3.
 */
public class CStatusEventDataFeedExportJob3 extends CStatusEventDataFeedExportJob {

    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 3;

    @Inject
    public CStatusEventDataFeedExportJob3(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob3";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob3";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob3.JOB_ID;
    }
}
