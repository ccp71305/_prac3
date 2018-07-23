package com.inttra.mercury.oceanschedules.process.inbound.tasks;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RunWith(JMockit.class)
public class DeleteScheduleTest {
    @Mocked
    private InformationLogger informationLogger;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;

    @Mocked
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    SaveDeletedScheduleUtil saveDeletedScheduleUtil;

    @Before
    public void setUp() {
        saveDeletedScheduleUtil = new SaveDeletedScheduleUtil(informationLogger, s3WorkspaceService, oceanSchedulesInboundProcessorConfiguration, networkParticipantServiceImpl);
    }

    @Test
    public void deleteEdifactScheduleValid(@Mocked NetworkParticipant networkParticipant) {
        List<EdifactSchedule> edifactSchedules = new ArrayList<>();
        edifactSchedules.add(createdEdifactSchedule("ABC", "123"));
        edifactSchedules.add(createdEdifactSchedule("DEF", "789"));
        new Expectations() {{
            networkParticipantServiceImpl.getByScacCode("ABC");
            result = Optional.of(networkParticipant);
            networkParticipantServiceImpl.getByScacCode("DEF");
            result = Optional.of(networkParticipant);
            s3WorkspaceService.putObject(anyString, anyString, anyString);
            times = 2;
        }};
        saveDeletedScheduleUtil.saveDeleteEdifactSchedule(edifactSchedules);
    }

    @Test
    public void deleteEdifactScheduleInvalidCarriers() {
        List<EdifactSchedule> edifactSchedules = new ArrayList<>();
        edifactSchedules.add(createdEdifactSchedule("ABC", "123"));
        edifactSchedules.add(createdEdifactSchedule("DEF", "789"));
        new Expectations() {{
            networkParticipantServiceImpl.getByScacCode("ABC");
            result = Optional.empty();
            networkParticipantServiceImpl.getByScacCode("DEF");
            result = Optional.empty();
            s3WorkspaceService.putObject(anyString, anyString, anyString);
            times = 0;
        }};
        saveDeletedScheduleUtil.saveDeleteEdifactSchedule(edifactSchedules);
    }

    @Test
    public void deleteEdifactScheduleNullCarriers(@Mocked NetworkParticipant networkParticipant) {
        List<EdifactSchedule> edifactSchedules = new ArrayList<>();
        edifactSchedules.add(createdEdifactSchedule(null, "123"));
        edifactSchedules.add(createdEdifactSchedule("DEF", "789"));
        new Expectations() {{
            networkParticipantServiceImpl.getByScacCode("DEF");
            result = Optional.of(networkParticipant);
            s3WorkspaceService.putObject(anyString, anyString, anyString);
            times = 1;
        }};
        saveDeletedScheduleUtil.saveDeleteEdifactSchedule(edifactSchedules);
    }

    @Test
    public void deleteEdifactScheduleNullConveyanceReferenceNumber(@Mocked NetworkParticipant networkParticipant) {
        List<EdifactSchedule> edifactSchedules = new ArrayList<>();
        edifactSchedules.add(createdEdifactSchedule("ABC", "ABC"));
        edifactSchedules.add(createdEdifactSchedule("DEF",null ));
        new Expectations() {{
            networkParticipantServiceImpl.getByScacCode("ABC");
            result = Optional.of(networkParticipant);
            s3WorkspaceService.putObject(anyString, anyString, anyString);
            times = 1;
        }};
        saveDeletedScheduleUtil.saveDeleteEdifactSchedule(edifactSchedules);
    }

    private EdifactSchedule createdEdifactSchedule(String scacCode, String conveyanceReferenceNumber) {
        EdifactSchedule edifactSchedule = new EdifactSchedule();
        edifactSchedule.setScacCode(scacCode);
        edifactSchedule.setConveyanceReferenceNumber(conveyanceReferenceNumber);
        edifactSchedule.setInterchangeTimestamp("1807231010");
        return edifactSchedule;
    }


}