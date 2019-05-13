package com.inttra.atlantida.bbtests;

import com.inttra.atlantida.SimpleAWSEndpointConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestingPurposeConfig {
    private String clockTime;
    private String clockFilePath;
    private boolean useIntegerIdGenerator;

    private SimpleAWSEndpointConfig sqsAWSEndpoint;
    private SimpleAWSEndpointConfig s3AWSEndpoint;
    private SimpleAWSEndpointConfig dynamoAWSEndpoint;

    private String snsLogToFile;
}
