package com.inttra.mercury.cam.config;

public class CustomerStreamWorkerConfig {

    public static final String LOCK_TABLE_NAME = "worker_lock";
    public static final String WORKER_ID = "customerStreamWorker";

    public static final int MAX_RECORDS = 100;
    public static final int IDLE_TIME_BETWEEN_READS = 1000;

}
