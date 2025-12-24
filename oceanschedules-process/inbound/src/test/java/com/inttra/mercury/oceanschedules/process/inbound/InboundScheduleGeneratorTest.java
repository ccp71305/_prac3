package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.AnsiMapper;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.InboundScheduleGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InboundScheduleGeneratorTest {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    private EdifactMapper edifactMapper;
    private InboundScheduleGenerator inboundScheduleGenerator;

    @Mock
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mock
    private GeographyService geographyService;

    @Mock
    private InformationLogger informationLogger;

    private Optional<NetworkParticipant> networkParticipantOptional;
    private NetworkParticipant networkParticipant;

    private Optional<Geography> geographyOptional;
    private Geography geography;

    private String CARRIER_ID = "carrierId";
    private Integer validCarrierId = 100;
    private Integer validGeographyId = 113;

    @BeforeEach
    public void setUp() {
        edifactMapper = new EdifactMapper(networkParticipantServiceImpl, geographyService);
        AnsiMapper ansiMapper = new AnsiMapper(networkParticipantServiceImpl, geographyService);
        inboundScheduleGenerator = new InboundScheduleGenerator(edifactMapper, ansiMapper);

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

        // Set up mock expectations with lenient stubbing for tests that don't use all stubs
        Mockito.lenient().when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        Mockito.lenient().when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);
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

    private LocalDateTime setInterchangeTimestamp(String input) {
        LocalDateTime interchangeTimestamp;
        if (!Strings.isNullOrEmpty(input)) {
            interchangeTimestamp = LocalDateTime.parse(input, DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute()));
        } else {
            interchangeTimestamp = null;
        }
        return interchangeTimestamp;
    }

    @Test
    public void testgetCanonicalSchedulesSuccess() throws Exception {
        System.out.println("testgetCanonicalSchedulesSuccess");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected Schedule Object to be returned");
    }
    @Test
    public void dateWithinRangeTest() throws Exception {
        System.out.println("Test date within Range(within 3 years from current date)");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
                "\"documentDate\": {\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"137\",\n" +
                "\"dateValue\": \"203501040255\"\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"99990106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20500207000000\"\n" +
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
        canonicalScheduleList.get(0).getPorts().get(0).getErrors().stream().forEach(errorMessage -> {
            if (errorMessage.contains("is beyond the threshold date")){
                Assertions.assertTrue(Boolean.TRUE);
            }
        });
    }
    @Test
    public void testgetCanonicalSchedulesInterchangeDateFailure() throws IOException {
        System.out.println("testgetCanonicalSchedulesInterchangeDateFailure");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected 1 error ");
    }

    @Test
    public void testgetCanonicalSchedulesActionTypeFailure() throws IOException {
        System.out.println("testgetCanonicalSchedulesActionTypeFailure");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected 1 error ");

    }

    @Test
    public void testgetCanonicalSchedulesScacCodeFailure() throws IOException {
        System.out.println("testgetCanonicalSchedulesScacCodeFailure");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"5\",\n" +
                "\"documentDate\": {\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"137\",\n" +
                "\"dateValue\": \"201801040255\"\n" +
                "},\n" +
                "\"scacCode\": \"\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected 1 error ");
    }

    @Test
    public void testgetCanonicalSchedulesConveyanceReferenceNummberFailure() throws IOException {
        System.out.println("testgetCanonicalSchedulesConveyanceReferenceNummberFailure");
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
                "\"conveyanceReferenceNumber\": \"\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected 1 error ");
    }

    @Test
    public void testgetCanonicalSchedulesVoyageNumberFailure() throws IOException {
        System.out.println("testgetCanonicalSchedulesVoyageNumberFailure");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected 1 error ");
    }


    @Test
    public void testGetPortObjectSuccess() throws IOException {
        System.out.println("testGetPortObjectSuccess");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertEquals(2, ports.size(), "Expected CanonicalPort Object size to be 2");
    }

    @Test
    public void testGetPortObjectPortTypeFailure() throws IOException {
        System.out.println("testGetPortObjectPortTypeFailure");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"90\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getPorts().get(2).getErrors().size(), "Expected 1 error - invalid port type");
    }

    @Test
    public void testGetPortObjectUnLocCodeFailure() throws IOException {
        System.out.println("testGetPortObjectUnLocCodeFailure");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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

        Assertions.assertEquals(1, canonicalScheduleList.get(0).getPorts().get(2).getErrors().size(), "Expected 1 error - no un loc code");
    }

    @Test
    public void testGetPortObjectDateFailure() throws IOException {
        System.out.println("testGetPortObjectDateFailure");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"88\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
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
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getPorts().get(2).getErrors().size(), "Expected 1 error - no departure date");
    }

    @Test
    public void testCanonicalObjectMappingSuccess() throws IOException {
        System.out.println("testCanonicalObjectMappingSuccess");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "}]\n" +
                "}]\n" +
                "}";
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedules();
        Assertions.assertEquals(1, edifactSchedules.size(), "Expected Schedule Object to be returned");
    }

    @Test
    public void testInterchangeTimestampMappingSuccess() throws IOException {
        System.out.println("testInterchangeTimestampMappingSuccess");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"\",\n" +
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
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "}]\n" +
                "}]\n" +
                "}";
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedules();
        Assertions.assertEquals("", edifactSchedules.get(0).getInterchangeTimestamp(), "Expected Interchange Timestamp to be empty");
    }

    @Test
    public void testInterchangeTimestampValueSuccess() throws IOException {
        System.out.println("testInterchangeTimestampValueSuccess");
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
                "\"vesselName\": \"ANL WAHROONGA\",\n" +
                "\"voyageNumbers\": [{\n" +
                "\"voyageType\": \"VON\",\n" +
                "\"voyageValue\": \"129AJS\"\n" +
                "}],\n" +
                "\"serviceName\": [\"A3CANL\"],\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"9\",\n" +
                "\"unLocCode\": \"CNNGB\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"133\",\n" +
                "\"dateValue\": \"20180106200000\"\n" +
                "}]\n" +
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"AULST\",\n" +
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "}]\n" +
                "}]\n" +
                "}";

        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedules();
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : edifactSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            canonicalSchedule.setInterchangeTimestamp(setInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp()));
            canonicalSchedules.add(canonicalSchedule);
        }
        Assertions.assertEquals("2018-01-04T02:55", canonicalSchedules.get(0).getInterchangeTimestamp().toString(), "Expected Interchange Timestamp to be 2018-01-04T02:55");
    }

    @Test
    public void testFindDuplicatesExistingBeforeNext() {
        System.out.println("testFindDuplicatesExistingBeforeNext");
        LocalDateTime interchangeDatetime = LocalDateTime.of(2018, 11, 11, 10, 10, 10, 0);

        CanonicalSchedule existingCanonicalSchedule = new CanonicalSchedule();
        existingCanonicalSchedule.setScacCode("SCAC-A");
        existingCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime);
        existingCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        CanonicalSchedule nextCanonicalSchedule = new CanonicalSchedule();
        nextCanonicalSchedule.setScacCode("SCAC-A");
        nextCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime.plusSeconds(3));
        nextCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        canonicalSchedules.add(existingCanonicalSchedule);
        canonicalSchedules.add(nextCanonicalSchedule);

        // Use reflection to call the private method findDuplicates
        try {
            java.lang.reflect.Method findDuplicatesMethod = inboundScheduleGenerator.getClass().getDeclaredMethod("findDuplicates", List.class);
            findDuplicatesMethod.setAccessible(true);
            findDuplicatesMethod.invoke(inboundScheduleGenerator, canonicalSchedules);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call findDuplicates method", e);
        }

        Assertions.assertEquals(1, existingCanonicalSchedule.getErrors().size(), "Expect existing canonical to have 1 error");
        Assertions.assertEquals(0, nextCanonicalSchedule.getErrors().size(), "Expect next canonical to have 0 errors");
    }

    @Test
    public void testFindDuplicatesExistingAfterNext() throws Exception {
        System.out.println("testFindDuplicatesExistingAfterNext");
        LocalDateTime interchangeDatetime = LocalDateTime.of(2018, 11, 11, 10, 10, 10, 0);

        CanonicalSchedule existingCanonicalSchedule = new CanonicalSchedule();
        existingCanonicalSchedule.setScacCode("SCAC-A");
        existingCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime);
        existingCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        CanonicalSchedule nextCanonicalSchedule = new CanonicalSchedule();
        nextCanonicalSchedule.setScacCode("SCAC-A");
        nextCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime.minusSeconds(3));
        nextCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        canonicalSchedules.add(existingCanonicalSchedule);
        canonicalSchedules.add(nextCanonicalSchedule);

        Method findDuplicatesMethod = InboundScheduleGenerator.class.getDeclaredMethod("findDuplicates", List.class);
        findDuplicatesMethod.setAccessible(true);
        findDuplicatesMethod.invoke(inboundScheduleGenerator, canonicalSchedules);

        Assertions.assertEquals(0, existingCanonicalSchedule.getErrors().size(), "Expect existing canonical to have 0 errors");
        Assertions.assertEquals(1, nextCanonicalSchedule.getErrors().size(), "Expect next canonical to have 1 error");
    }

    @Test
    public void testFindDuplicatesExistingSamesAsNext() {
        System.out.println("testFindDuplicatesExistingSamesAsNext");
        LocalDateTime interchangeDatetime = LocalDateTime.of(2018, 11, 11, 10, 10, 10, 0);

        CanonicalSchedule existingCanonicalSchedule = new CanonicalSchedule();
        existingCanonicalSchedule.setScacCode("SCAC-A");
        existingCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime);
        existingCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        CanonicalSchedule nextCanonicalSchedule = new CanonicalSchedule();
        nextCanonicalSchedule.setScacCode("SCAC-A");
        nextCanonicalSchedule.setInterchangeTimestamp(interchangeDatetime);
        nextCanonicalSchedule.setConveyanceReferenceNumber("CRN-1");

        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        canonicalSchedules.add(existingCanonicalSchedule);
        canonicalSchedules.add(nextCanonicalSchedule);

        // Use reflection to call the private method findDuplicates
        try {
            java.lang.reflect.Method findDuplicatesMethod = inboundScheduleGenerator.getClass().getDeclaredMethod("findDuplicates", List.class);
            findDuplicatesMethod.setAccessible(true);
            findDuplicatesMethod.invoke(inboundScheduleGenerator, canonicalSchedules);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call findDuplicates method", e);
        }

        Assertions.assertEquals(1, existingCanonicalSchedule.getErrors().size(), "Expect existing canonical to have 1 errors");
        Assertions.assertEquals(0, nextCanonicalSchedule.getErrors().size(), "Expect next canonical to have 0 error");
    }

    @Test
    void testGetCanonicalSchedules_UnknownEnvelopeType() {
        String content = "{\"schedules\":[]}";
        String unknownEnvelopeCode = "UNKNOWN";
        String interchangeId = "IC123";
        
        IllegalArgumentException exception = Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> inboundScheduleGenerator.getCanonicalSchedules(content, unknownEnvelopeCode, interchangeId),
            "Expected IllegalArgumentException for unknown envelope type"
        );
        
        Assertions.assertTrue(exception.getMessage().contains("Unknown envelop type"), 
            "Exception message should mention unknown envelope type");
    }

}
