package com.inttra.mercury.sepoller.scheduler;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author sja002
 */
@Slf4j
public class SEFeedHelper {
    private static final String SE_PARTNER_SCHEDULER_JOB = "sefeedtimer.scheduler.job.";
    private static final String FETCH_SIZE = ".fetch.size";
    private static final String BATCHES = ".batches";
    private static final Integer DEFAULT_SIZE = 500;

    /**
     * Method to parse job numbers given in SE partner timer property file
     *
     * @param jobId
     * @return List<Integer>
     * @author sja002
     */
    public static List<Integer> getBatchNumbersForJob(final int jobId) {
        final List<Integer> batchNumbers = new ArrayList<Integer>();
        final String propertyName = SE_PARTNER_SCHEDULER_JOB + jobId + BATCHES;
        final String batchIds = System.getProperty(propertyName);

        if (null != batchIds && !batchIds.isEmpty()) {
            final String[] batchIdArray = batchIds.split(",");
            if (null != batchIdArray) {
                for (String id : batchIdArray) {
                    try {
                        final Integer batchNumber = Integer.parseInt(id.trim());
                        batchNumbers.add(batchNumber);
                    } catch (NumberFormatException e) {
                        log.info(e.getMessage());
                        log.error("Batch Number " + id
                                + " could not be resolved, So Status Events with this batch Id would be skipped bySE Timer");
                    }
                }
            }
        }
        return batchNumbers;
    }

    /**
     * Method to get the number of records to be picked up for processing by a
     * SE Feed timer Job
     *
     * @param jobId
     * @return Integer
     * @author sja002
     */
    public static Integer getFetchSize(final int jobId) {
        Integer fetchSize = 0;
        try {
            String property = SE_PARTNER_SCHEDULER_JOB + jobId + FETCH_SIZE;
            fetchSize = Integer.parseInt(System.getProperty(property));
        } catch (NumberFormatException e) {
            log.info("No: of records to be processed not specified for SE Feed Timer JOB" + jobId + ", so defauliting fetch size as "
                    + DEFAULT_SIZE);
            fetchSize = DEFAULT_SIZE;
        }

        return fetchSize;
    }
}