package com.inttra.mercury.oceanschedules.collector.service;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.ScheduleCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairDao;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Set;

public class ScheduleCollectorProcessorTest {
    @Mocked
    private OceanSchedulesMapper oceanSchedulesMapper;

    @Mocked
    private SQSClient sqsClient;

    private ScheduleCollectorProcessor scheduleCollectorProcessor;
    private OceanSchedulesCollectorConfig configuration;
    private PortPairDao portPairDao;
    @Before
    public void setup() {
        Set<OceanSchedulesMapper> mappers = Set.of(oceanSchedulesMapper);
        SQSConfig outboundScheduleSqs = new SQSConfig();
        outboundScheduleSqs.setUrl("sqs");
        outboundScheduleSqs.setDlqUrl("dlq");

        ScheduleCollectorConfig scheduleCollectorConfig = new ScheduleCollectorConfig();
        scheduleCollectorConfig.setOutboundScheduleSqs(outboundScheduleSqs);

        configuration = new OceanSchedulesCollectorConfig();
        configuration.setScheduleCollectorConfig(scheduleCollectorConfig);

        new Expectations() {{
        //    oceanSchedulesMapper.getScacCodes();
            result = List.of("scac");
        }};

     //   scheduleCollectorProcessor = new ScheduleCollectorProcessor(mappers, sqsClient,portPairDao, configuration);
    }

    @Test
    public void mapSchedules() {
        Set<InttraSchedule> schedules = createSchedules();
        Message message = createSQSMessage("scac");
        new Expectations() {{
//            oceanSchedulesMapper.invokeExternalApi((PortPair)any);
            result = schedules;
        }};
    //    scheduleCollectorProcessor.process(message);
        new Verifications() {{
//            sqsClient.sendMessage(anyString, anyString); times = 1;
        }};
    }

    @Test
    public void invalidScac() {
        Set<InttraSchedule> schedules = createSchedules();
        Message message = createSQSMessage("dddd");
      //  scheduleCollectorProcessor.process(message);
        new Verifications() {{
          //  sqsClient.sendMessage(anyString, anyString); times = 0;
        }};
    }

    private Message createSQSMessage(String scacCode) {
        Message message = new Message();
        message.setMessageId("id");
        message.setReceiptHandle("handle");
        PortPair portPair = new PortPair();
        portPair.setScac(scacCode);
        portPair.setLoadPortUnCode("ABCD");
        portPair.setDestinationPortUnCode("WXYZ");
        String body = ObjectMapperUtil.toJsonString(portPair);
        message.setBody(body);
        return message;
    }

    private Set<InttraSchedule> createSchedules() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setDestinationUnloc("WXYZ");
        inttraSchedule.setOriginUnloc("ABCD");
        inttraSchedule.setScac("scac");
        return Set.of(inttraSchedule);
    }
}