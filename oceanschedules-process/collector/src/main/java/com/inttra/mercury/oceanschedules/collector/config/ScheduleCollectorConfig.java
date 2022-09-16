package com.inttra.mercury.oceanschedules.collector.config;


import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import lombok.Data;

@Data
public class ScheduleCollectorConfig {
    private SQSConfig inboundPortPairSqs;
    private ThreadPoolConfig inboundPortPairThreadPoolConfig;
    private SQSConfig outboundScheduleSqs;
}
