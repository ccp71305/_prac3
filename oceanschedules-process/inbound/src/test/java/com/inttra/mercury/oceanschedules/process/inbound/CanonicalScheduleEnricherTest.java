package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.SaveDeletedScheduleUtil;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.inbound.tasks.CanonicalScheduleEnricher.enrichCanonicalSchedule;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.FilterSchedules.filterCanonicalSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPredicates.buildPortValidator;

@RunWith(JMockit.class)
public class CanonicalScheduleEnricherTest {

    private EdifactMapper edifactMapper;

    private Predicate<CanonicalSchedule> canonicalSchedulePredicate;
    private Predicate<CanonicalPort> portPredicate;

    @Mocked
    private InformationLogger informationLogger;

    @Mocked
    private SaveDeletedScheduleUtil saveDeletedScheduleUtil;

    @Before
    public void setUp() {
        edifactMapper = new EdifactMapper(new EdifactCanonicalScheduleResolver(informationLogger), informationLogger, saveDeletedScheduleUtil);
        canonicalSchedulePredicate = buildCanonicalScheduleValidator(informationLogger);
        portPredicate = buildPortValidator(informationLogger);
    }

    public List<CanonicalSchedule> setCanonicalScheduleId(List<CanonicalSchedule> canonicalScheduleList) {
        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
            canonicalSchedule.setCarrierId(1);
            canonicalSchedule.setNetworkParticipantId(1);
            List<CanonicalPort> ports = canonicalSchedule.getPorts();
            for (CanonicalPort port : ports) {
                port.setLocationId(1);
            }
        }
        return canonicalScheduleList;
    }

    @Test
    public void testServiceNameEnricherSuccess() throws IOException{
        System.out.println("testServiceNameEnricherSuccess");
        String responseString = 		"{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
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
                "\"serviceName\": [\"MMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGX\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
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
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        canonicalScheduleList.forEach(enrichCanonicalSchedule());
        Assert.assertEquals("Expected Service Name length to be 60",60,canonicalScheduleList.get(0).getServiceName().length());
    }

    @Test
    public void testVesselNameEnricherSuccess() throws IOException{
        System.out.println("testVesselNameEnricherSuccess");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
                "\"documentDate\": {\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"137\",\n" +
                "\"dateValue\": \"201801040255\"\n" +
                "},\n" +
                "\"scacCode\": \"CMDU\",\n" +
                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
                "\"vesselOwner\": \"CMDU\",\n" +
                "\"lloydsNumber\": \"9235103\",\n" +
                "\"vesselName\": \"\",\n" +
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
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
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
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        canonicalScheduleList.forEach(enrichCanonicalSchedule());
        Assert.assertEquals("Expected Vessel Name to be TO BE DECIDED","TO BE DECIDED",canonicalScheduleList.get(0).getVesselName());
    }

    @Test
    public void testLloydsNumberEnricherSuccess() throws IOException{
        System.out.println("testLloydsNumberEnricherSuccess");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
                "\"documentDate\": {\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"137\",\n" +
                "\"dateValue\": \"201801040255\"\n" +
                "},\n" +
                "\"scacCode\": \"CMDU\",\n" +
                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
                "\"vesselOwner\": \"CMDU\",\n" +
                "\"lloydsNumber\": \"\",\n" +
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
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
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
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        canonicalScheduleList.forEach(enrichCanonicalSchedule());
        Assert.assertEquals("Expected Lloyds Number to be 9999999","9999999",canonicalScheduleList.get(0).getLloydsNumber());
    }
}
