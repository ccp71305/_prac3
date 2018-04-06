package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;

/**
 * This class will manage the processing of staged port pairs
 * - Using SPARK, consume port pairs from staging folder (S3)
 * - Apply business validation to produce business valid port pairs
 * - Dave port pairs to S3
 */
@Slf4j
public class StagedPortPairProcessor {

    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public StagedPortPairProcessor(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                          S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    /**
     * Starts the process
     */
    public void start() throws Exception {

    }
}
