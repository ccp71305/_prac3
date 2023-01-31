package com.inttra.mercury.oceanschedules.collector.config;


import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import lombok.Data;

import java.util.List;

@Data
public class ScheduleCollectorConfig {
    private SQSConfig outboundScheduleSqs;
    private ThreadPoolConfig threadPoolConfig;
}
