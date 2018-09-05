package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
public class LogConfig implements Serializable {
    private String s3BucketPathLog;
}
