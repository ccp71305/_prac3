package com.inttra.mercury.oceanschedules.portpair.generator.config;


import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import lombok.Data;

import java.util.List;

@Data
public class PortPairGeneratorConfig {
    private SQSConfig inboundPortPairSqs;
    private ThreadPoolConfig inboundPortPairThreadPoolConfig;
    private String outboundBucket;
    private String outboundPath;
    private String stagingPath;
    private List<CarrierConfig> carrierConfigs;
    private ESConfiguration esConfiguration;
    private DynamoConfig dynamoConfig;

}
