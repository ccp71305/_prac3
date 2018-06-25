package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class CanonicalScheduleResolverTest {
    private String responseString = "{\n" +
            "\"schedules\": [{\n" +
            "\"interchangeTimestamp\": \"1801040255\",\n" +
            "\"actionType\": \"180\",\n" +
            "\"documentDate\": {\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"137\",\n" +
            "\"dateValue\": \"201801040255\"\n" +
            "},\n" +
            "\"scacCode\": \"CMDU\",\n" +
            "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
            "\"vesselOwner\": \"CMDU\",\n" +
            "\"lloydsNumber\": \"9235103\",\n" +
            "\"vesselName\": \"ANL WAHROONGA\",\n" +
            "\"voyageNumbers\": [{\n" +
            "\"voyageType\": \"VON\",\n" +
            "\"voyageValue\": \"129AJS\"\n" +
            "}],\n" +
            "\"serviceName\": [\"A3CANL\"],\n" +
            "\"ports\": [{\n" +
            "\"portType\": \"9\",\n" +
            "\"unLocCode\": \"CNNGB\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"102\",\n" +
            "\"dateType\": \"186\",\n" +
            "\"dateValue\": \"20185506\"\n" +
            "}]\n" +
            "},\n" +
            "{\"portType\": \"11\",\n" +
            "\"unLocCode\": \"AULST\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"132\",\n" +
            "\"dateValue\": \"20180207000000\"\n" +
            "}]\n" +
            "}]\n" +
            "}]\n" +
            "}";

    @Mocked
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mocked
    private GeographyService geographyService;


    @Mocked
    private InformationLogger informationLogger;

    private EdifactMapper edifactMapper;
    private CanonicalScheduleResolver canonicalScheduleResolver;

    @Before
    public void setUp() throws IOException {
        edifactMapper = new EdifactMapper(new EdifactCanonicalScheduleResolver(informationLogger), informationLogger);
        canonicalScheduleResolver = new CanonicalScheduleResolver(networkParticipantServiceImpl, geographyService);
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
    }

    @Test
    public void resolveCanonicalSchedule()  {

        canonicalScheduleList
    }
}