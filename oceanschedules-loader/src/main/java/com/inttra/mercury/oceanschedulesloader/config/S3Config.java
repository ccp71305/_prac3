package com.inttra.mercury.oceanschedulesloader.config;

import lombok.Data;

/**
 *
 */
@Data
public class S3Config {

    private String s3BucketPath;
    private String s3ObjectName;
    private String fileStashLocation;

}
