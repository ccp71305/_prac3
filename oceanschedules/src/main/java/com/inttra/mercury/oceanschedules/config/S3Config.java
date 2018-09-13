package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

import java.util.List;

/**
 * Model for S3 configurations
 */
@Data
public class S3Config {
    private String oceanSchedulesBucket;
    private List<String> oceanSchedulesPaths;

}
