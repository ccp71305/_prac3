package com.inttra.mercury.sefeed.scheduler;


import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;

/**
 * The Class CStatusEventDataFeedExportJob6.
 */
public class CStatusEventDataFeedExportJob6 extends CStatusEventDataFeedExportJob {


    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 6;

    @Inject
    public CStatusEventDataFeedExportJob6(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob6";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob6";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob6.JOB_ID;
    }
}
