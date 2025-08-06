package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

/**
 * Model for SNS configurations
 */
@Data
public class SNSConfig {
    private String oceanSchedulesLoaderArn;
    private String oceanSchedulesOutboundArn;
    private String oceanSchedulesStagingArn;
    private String oceanSchedulesAggregatorArn;

}
