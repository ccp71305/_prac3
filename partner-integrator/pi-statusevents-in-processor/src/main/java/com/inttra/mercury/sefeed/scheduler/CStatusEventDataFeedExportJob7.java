package com.inttra.mercury.sefeed.scheduler;


import com.google.inject.Inject;
import com.inttra.mercury.sefeed.service.CSEFeedService;

/**
 * The Class CStatusEventDataFeedExportJob7.
 */
public class CStatusEventDataFeedExportJob7 extends CStatusEventDataFeedExportJob {

    /**
     * The Constant JOB_ID.
     */
    private static final int JOB_ID = 7;

    @Inject
    public CStatusEventDataFeedExportJob7(CSEFeedService seFeedService) {
        super(seFeedService);
    }

    /*
     * (non-Javadoc)
     *
     * @see com.inttra.common.scheduler.IJob#getJobName()
     */
    public String getJobName() {
        return "com.inttra.timer.separtner.CStatusEventDataFeedExportJob7";
    }

    /**
     * Method to get short name for the Job.
     *
     * @return String
     */
    protected String getShortJobName() {
        return "CStatusEventDataFeedExportJob7";
    }

    /* (non-Javadoc)
     * @see com.inttra.timer.sefeed.CStatusEventDataFeedExportJob#getJobId()
     */
    public int getJobId() {
        return CStatusEventDataFeedExportJob7.JOB_ID;
    }
}
