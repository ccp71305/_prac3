package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.SaveDeletedScheduleUtil;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class PortPairValidationTest {

    private PortPairGenerator portPairGenerator;
    private String responseString;
    private Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode;
    private EdifactMapper edifactMapper;

    @Mocked
    private InformationLogger informationLogger;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;

    @Mocked
    private SaveDeletedScheduleUtil saveDeletedScheduleUtil;

    @Mocked
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mocked
    private GeographyService geographyService;

    @Before
    public void setUp() {
        edifactMapper = new EdifactMapper(networkParticipantServiceImpl, geographyService);
        portPairGenerator = new PortPairGenerator(informationLogger, s3WorkspaceService, oceanSchedulesInboundProcessorConfiguration);
    }

    public List<CanonicalSchedule> setCanonicalScheduleId(List<CanonicalSchedule> canonicalScheduleList) {
        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
            canonicalSchedule.setCarrierId(1);
            canonicalSchedule.setNetworkParticipantId(1);
            List<CanonicalPort> ports = canonicalSchedule.getPorts();
            int count = 0;
            for (CanonicalPort port : ports) {
                port.setLocationId(count++);
            }
        }
        return canonicalScheduleList;
    }

    @Test
    public void testGetPortPairsValidationSucess() throws Exception {
        System.out.println("testGetPortPairsValidationSucess");
        responseString = "{\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, result.size());
    }

    @Test
    public void testGetPortPairsValidationLocationIdFailure() throws Exception {
        System.out.println("testGetPortPairsValidationLocationIdFailure");
        responseString = "{\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList.get(0).getPorts().get(0).setLocationId(1);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
    }

    @Test
    public void testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure() throws Exception {
        System.out.println("testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure");
        responseString = "{\n" +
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
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20170106200000\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
    }

    @Test
    public void testGetPortPairsValidationOriginDateAfterDestinationDateFailure() throws Exception {
        System.out.println("testGetPortPairsValidationOriginDateAfterDestinationDateFailure");
        responseString = "{\n" +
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
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180208200000\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
    }

    @Test
    public void testGetPortPairsValidationOriginDateDestinationDateHoursFailure() throws Exception {
        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursFailure");
        responseString = "{\n" +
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
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207050000\"\n" +
                "}]\n" +
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
    }

    @Test
    public void testGetPortPairsValidationOriginDateDestinationDateHoursSuccess() throws Exception {
        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursSuccess");
        responseString = "{\n" +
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
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207060100\"\n" +
                "}]\n" +
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> result = Deencapsulation.invoke(
                portPairGenerator,
                "getPortPairs",
                new Class<?>[] { CanonicalSchedule.class },
                canonicalScheduleList.get(0));
        Assert.assertEquals("Expect Port Pair Schedules List to be 1", 1, result.size());
    }
}
