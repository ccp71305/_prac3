package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;

//import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPairPredicates.buildPortPairScheduleValidator;

public class PortPairValidationTest {
    private static final String processDate = "2018-11-11";
    private BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator;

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
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mocked
    private GeographyService geographyService;

    private Optional<NetworkParticipant> networkParticipantOptional;
    private NetworkParticipant networkParticipant;

    private Optional<Geography> geographyOptional;
    private Geography geography;

    private String CARRIER_ID = "carrierId";
    private Integer validCarrierId = 100;
    private Integer validGeographyId = 113;

    @Before
    public void setUp() {
        edifactMapper = new EdifactMapper(networkParticipantServiceImpl, geographyService);
        portPairGenerator = new PortPairGenerator(informationLogger, s3WorkspaceService, oceanSchedulesInboundProcessorConfiguration);
        portPairScheduleValidator = buildPortPairScheduleValidator(processDate, informationLogger);
    }

    private void addLookups() {
        networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        List<Identifier> identifiers = new ArrayList<>();
        Identifier carrierId = new Identifier();
        carrierId.setType(CARRIER_ID);
        carrierId.setValue(validCarrierId.toString());
        identifiers.add(carrierId);
        networkParticipant.setIdentifier(identifiers);
        networkParticipantOptional = Optional.of(networkParticipant);

        geography = new Geography();
        geography.setLocationId(validGeographyId);
        geographyOptional = Optional.of(geography);

        new Expectations() {{
            networkParticipantServiceImpl.getByScacCode(anyString);
            result = networkParticipantOptional;

            geographyService.getByLocationCode(anyString);
            result = geographyOptional;
        }};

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

//    @Test
//    public void testGetPortPairsValidationSucess() throws Exception {
//        System.out.println("testGetPortPairsValidationSucess");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, result.size());
//    }

//    @Test
//    public void testGetPortPairsValidationLocationIdFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationLocationIdFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        canonicalScheduleList.get(0).getPorts().get(0).setLocationId(1);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//
//        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
//    }

//    @Test
//    public void testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n"+
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20170106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
//    }

//    @Test
//    public void testGetPortPairsValidationOriginDateAfterDestinationDateFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateAfterDestinationDateFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180208200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
//    }

//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207050000\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//
//        Assert.assertEquals("Expect Port Pair Schedules List to be Empty", 0, result.size());
//    }

//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursSuccess() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursSuccess");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"locResponsibleAgencyCode\": \"6\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207060100\"\n" +
//                "}]\n" +
//                "}],\n" +
//                "\"nadCodeQualifier\": \"CA\",\n" +
//                "\"nadIdentificationCode\": \"160\",\n" +
//                "\"nadResponsibleAgencyCode\": \"87\",\n" +
//                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
//                "}]\n" +
//                "}";
//        addLookups();
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        List<PortPairSchedule> result = Deencapsulation.invoke(
//                portPairGenerator,
//                "createPortPairList",
//                new Class<?>[] { CanonicalSchedule.class, String.class, BiPredicate.class},
//                canonicalScheduleList.get(0), processDate, portPairScheduleValidator);
//
//        Assert.assertEquals("Expect Port Pair Schedules List to be 1", 1, result.size());
//    }
}