package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EdifactCanonicalScheduleResolverTest {
    private static final String RESPONSE_STRING = "{\n" +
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

    private EdifactMapper edifactMapper;

    @Mock
    private InformationLogger informationLogger;

    @Mock
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mock
    private GeographyService geographyService;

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

    }

    @Test
    public void testVoyageNumberResolverSuccess() throws IOException {
        System.out.println("testVoyageNumberResolverSuccess");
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals("129AJS", canonicalScheduleList.get(0).getVoyageNumber(), "Expected Voyage Number to be 129AJS");
    }

    @Test
    public void testDocumentDateResolverSuccess() throws IOException {
        System.out.println("testDocumentDateResolverSuccess");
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
                "\"unLocCode\": \"AULST\",\n"+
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals("2018-01-04T02:55", canonicalScheduleList.get(0).getDocumentTimestamp().toString(), "Expected Document Timestamp to be 2018-01-04T02:55");
    }

    @Test
    public void testPortObjectResolverSuccess() throws IOException {
        System.out.println("testPortObjectResolverSuccess");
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertEquals("2018-02-07T00:00", ports.get(1).getArrivalDate().toString(), "Expected Arrival Date to be 2018-02-07T00:00");
    }

    @Test
    public void testEstimatedArrivalFlagResolverSuccess() throws IOException {
        System.out.println("testEstimatedArrivalFlagResolverSuccess");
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
                "\"unLocCode\": \"AULST\",\n"+
                "\"locResponsibleAgencyCode\": \"6\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"178\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertTrue(ports.get(1).getActualArrivalIndicator(), "Expected Actual Arrival Indicator to be true");
    }

    @Test
    public void testActualArrivalDateResolverSuccess() throws IOException {
        System.out.println("testActualArrivalDateResolverSuccess");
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertEquals("2018-02-07T00:00", ports.get(1).getArrivalDate().toString(), "Expected Arrival Date to be 2018-02-07T00:00");
    }

    @Test
    public void testDateFormatResolverSuccess() throws IOException {
        System.out.println("testDateFormatResolverSuccess");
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
                "\"dateFormatId\": \"100\",\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertNull(ports.get(0).getDepartureDate(), "Expected Departure Date to be null");
    }

    @Test
    public void testAlternateVoyageNumberResolverSuccess() throws IOException {
        String expectedValue = "ALT_VOY_NUM";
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
                "},{\n" +
                "\"voyageType\": \"ZZZ\",\n" +
                "\"voyageValue\": \"" + expectedValue + "\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(expectedValue, canonicalScheduleList.get(0).getAlternateVoyageNumber(), "Expected Alternate Voyage Number to be " + expectedValue);
    }

    @Test
    public void testUnknownVoyageTypeResolverSuccess() throws IOException {
        String expectedValue = "ALT_VOY_NUM";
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
                "},{\n" +
                "\"voyageType\": \"XXX\",\n" +
                "\"voyageValue\": \"" + expectedValue + "\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertNull(canonicalScheduleList.get(0).getAlternateVoyageNumber(), "Expected Alternate Voyage Number to be null");
    }

    @Test
    public void testActaulDepartueDateSuccess() throws IOException {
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
                "\"dateFormatId\": \"102\",\n" +
                "\"dateType\": \"186\",\n" +
                "\"dateValue\": \"20180106\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        LocalDateTime expecteDate = LocalDateTime.parse("2018-01-06T00:00:00");
        Assertions.assertTrue(ports.get(0).getActualDepartureIndicator(), "Expected Actual Departure Date");
        Assertions.assertEquals(expecteDate, ports.get(0).getDepartureDate(), "Expected Actual Departure Date to be 20180106");
    }

    @Test
    public void testInvalidDepartueDateSuccess() throws IOException {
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
                "\"dateFormatId\": \"102\",\n" +
                "\"dateType\": \"186\",\n" +
                "\"dateValue\": \"20185506\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        List<CanonicalPort> ports = canonicalScheduleList.get(0).getPorts();
        Assertions.assertTrue(ports.get(0).getActualDepartureIndicator(), "Expected Actual Departure Date");
        Assertions.assertNull(ports.get(0).getDepartureDate(), "Expected Actual Departure Date to be null");
    }

    @Test
    public void testInvalidActionTypeSuccess() throws IOException {
        String responseString = "{\n" +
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
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertNull(canonicalScheduleList.get(0).getActionType(), "Expected Action Type to be null");
    }

    @Test
    public void testNadQualifierSuccess() throws IOException {
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"5\",\n" +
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
                "\"nadCodeQualifier\": \"CA\",\n" +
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
                "}],\n" +
                "\"nadCodeQualifier\": \"CA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected Schedule size to be 1");
    }

    @Test
    public void testNadQualifierFailure() throws IOException {
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"5\",\n" +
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
                "\"nadCodeQualifier\": \"AD\",\n" +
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
                "\"dateFormatId\": \"102\",\n" +
                "\"dateType\": \"186\",\n" +
                "\"dateValue\": \"20180506\"\n" +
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
                "\"nadCodeQualifier\": \"BA\",\n" +
                "\"nadIdentificationCode\": \"160\",\n" +
                "\"nadResponsibleAgencyCode\": \"87\",\n" +
                "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
                "}]\n" +
                "}";
        when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);

        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected Schedule size to be 1");
        Assertions.assertEquals(1, canonicalScheduleList.get(0).getErrors().size(), "Expected Error count to be 1");
    }

    @Test
    public void testLocQualifierSuccess() throws IOException {
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"5\",\n" +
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
                "\"nadCodeQualifier\": \"CA\",\n" +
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
                "\"dateFormatId\": \"102\",\n" +
                "\"dateType\": \"186\",\n" +
                "\"dateValue\": \"20185506\"\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(2, canonicalScheduleList.get(0).getPorts().size(), "Expected Ports size to be 2");
    }

    @Test
    public void testDeletedScheduleSuccess() throws IOException {
        System.out.println("testDeletedScheduleSuccess");
        String responseString = "{\n" +
                "\"schedules\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"1\",\n" +
                "\"scacCode\": \"CMDU\",\n" +
                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\"\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected 1 schedules");
        Assertions.assertEquals(CanonicalActionType.CANCELLATION.getAttribute(), canonicalScheduleList.get(0).getActionType(), "Expected Cancel Status");
    }

    @Test
    public void testNoLloydsCode() throws IOException {
        String responseString = RESPONSE_STRING.replace("\"lloydsNumber\": \"9235103\",\n", "\"lloydsNumber\": \"\",\n")
                .replace("\"lloydsResponsibleAgencyCode\": \"11\"\n", "\"lloydsResponsibleAgencyCode\": \"\"\n" );

        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected 1 schedules");
        Assertions.assertEquals("9999999", canonicalScheduleList.get(0).getLloydsNumber(), "Expected default value 9999999 for lloyds number");
    }

    @Test
    public void testInvalidLloydsResponsibleAgencyCode() throws IOException {
        String responseString = RESPONSE_STRING.replace("\"lloydsResponsibleAgencyCode\": \"11\"\n", "\"lloydsResponsibleAgencyCode\": \"12\"\n" );

        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "interchangeId");
        Assertions.assertEquals(1, canonicalScheduleList.size(), "Expected 1 schedules");
        Assertions.assertTrue(canonicalScheduleList.get(0).getErrors().contains("Invalid Lloyds responsible agency code, skipping schedule"), "Expected Invalid Lloyds Responsible Agency Code error");
    }
}
