package com.inttra.mercury.sefeed.scheduler;

import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;

/**
 * The Class CStatusEventDataFeedExportJob5.
 */
public class CStatusEventDataFeedExportJob5 extends CStatusEventDataFeedExportJob {

    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 5;

    @Inject
    public CStatusEventDataFeedExportJob5(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob5";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob5";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob5.JOB_ID;
    }
}
