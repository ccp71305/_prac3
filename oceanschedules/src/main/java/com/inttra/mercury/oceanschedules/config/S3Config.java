package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

/**
 * Model for S3 configurations
 */
@Data
public class S3Config {
    private String oceanSchedulesBucket;
    private String oceanSchedulesStagingPath;
    private String oceanSchedulesCurrentPath;

}
