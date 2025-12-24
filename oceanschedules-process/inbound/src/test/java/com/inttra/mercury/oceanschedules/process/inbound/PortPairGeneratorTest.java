package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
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
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.atLeastOnce;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

import static com.inttra.mercury.oceanschedules.process.inbound.predicates.PortPairPredicates.buildPortPairScheduleValidator;

@ExtendWith(MockitoExtension.class)
public class PortPairGeneratorTest {
    private static final String processDate = "2018-11-11";
    private PortPairGenerator portPairGenerator;
    private String responseString;
    private EdifactMapper edifactMapper;

    @Mock
    private InformationLogger informationLogger;

    @Mock
    private S3WorkspaceService s3WorkspaceService;

    @Mock
    private OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;

    @Mock
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mock
    private GeographyService geographyService;

    BiPredicate<CanonicalSchedule, PortPairSchedule> portPairScheduleValidator;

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

        when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);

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
    public void testGetPortPairsSucess() throws Exception {
        System.out.println("testGetPortPairsSucess");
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        portPairGenerator.createAndSavePortPairs("2018-11-11", canonicalScheduleList);
    }

    @Test
    public void testGetPortPairsMultiplePermutations() throws Exception {
        System.out.println("testGetPortPairsMultiplePermutations");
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
                "\"unLocCode\": \"AULSTA\",\n" +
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
        addLookups();
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> portPairSchedules = new ArrayList<>();
        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
            // Use reflection to call the private method createPortPairList
            try {
                java.lang.reflect.Method method = portPairGenerator.getClass().getDeclaredMethod("createPortPairList", CanonicalSchedule.class, String.class, BiPredicate.class);
                method.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<PortPairSchedule> result = (List<PortPairSchedule>) method.invoke(portPairGenerator, canonicalSchedule, processDate, portPairScheduleValidator);
                portPairSchedules.addAll(result);
            } catch (Exception e) {
                throw new RuntimeException("Failed to call createPortPairList method", e);
            }
        }
        Assertions.assertEquals(2, portPairSchedules.size(), "Expect Port Pair Schedules size to be 2");
    }

    @Test
    public void testGetMultipleSchedulesPortPairs() throws Exception {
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
                "\"unLocCode\": \"AULSTA\",\n" +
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
                "},\n" +
                "{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
                "\"documentDate\": {\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"137\",\n" +
                "\"dateValue\": \"201801040255\"\n" +
                "},\n" +
                "\"scacCode\": \"CMDU\",\n" +
                "\"conveyanceReferenceNumber\": \"NGBLST129AJSA\",\n" +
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
                "\"unLocCode\": \"AULSTB\",\n" +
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
        addLookups();
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        List<PortPairSchedule> portPairSchedules = new ArrayList<>();
        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
            // Use reflection to call the private method createPortPairList
            try {
                java.lang.reflect.Method method = portPairGenerator.getClass().getDeclaredMethod("createPortPairList", CanonicalSchedule.class, String.class, BiPredicate.class);
                method.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<PortPairSchedule> result = (List<PortPairSchedule>) method.invoke(portPairGenerator, canonicalSchedule, processDate, portPairScheduleValidator);
                portPairSchedules.addAll(result);
            } catch (Exception e) {
                throw new RuntimeException("Failed to call createPortPairList method", e);
            }
        }
        Assertions.assertEquals(4, portPairSchedules.size(), "Expect Port Pair Schedules size to be 4");
    }

    @Test
    public void testScheduleIdSuccess() throws Exception {
        System.out.println("testScheduleIdSuccess");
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
                "\"unLocCode\": \"AULSTA\",\n" +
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
        addLookups();
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        Method createPortPairListMethod = PortPairGenerator.class.getDeclaredMethod("createPortPairList", CanonicalSchedule.class, String.class, BiPredicate.class);
        createPortPairListMethod.setAccessible(true);
        List<PortPairSchedule> portPairSchedules = (List<PortPairSchedule>) createPortPairListMethod.invoke(portPairGenerator, canonicalScheduleList.get(0), processDate, portPairScheduleValidator);

        Set<String> hashSet = new HashSet<>();
        for (PortPairSchedule portPairSchedule : portPairSchedules) {
            hashSet.add(portPairSchedule.getHashString());
        }
        Assertions.assertEquals(2, hashSet.size(), "Expect Hashset size to be 2");

    }

    @Test
    public void testWriteToS3Pass() throws Exception {
        System.out.println("testWriteToS3Pass");
        List<PortPairSchedule> portPairSchedules = new ArrayList<>();
        portPairSchedules.add(new PortPairSchedule());
        String scacCode = "scac";
        String bucketName = "bucketName";
        String destinationPrefix = "destinationPrefix";
        String processDate = ZonedDateTime.now(ZoneId.of("UTC")).format(ObjectMapperUtil.UTC_DATE_FORMATTER);

        // Use reflection to call the private method writeToS3
        try {
            java.lang.reflect.Method method = portPairGenerator.getClass().getDeclaredMethod("writeToS3", List.class, String.class, String.class, String.class, String.class);
            method.setAccessible(true);
            method.invoke(portPairGenerator, portPairSchedules, scacCode, processDate, bucketName, destinationPrefix);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call writeToS3 method", e);
        }

        // Verify S3 service interaction - ObjectMapper is static final and cannot be mocked
        verify(s3WorkspaceService).putObject(eq(bucketName), anyString(), anyString());
    }


    @Test
    public void testBuildPortPairSchedules() throws Exception {
        System.out.println("testBuildPortPairSchedules");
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
                "\"unLocCode\": \"CNNGB\",\n"+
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
                "\"unLocCode\": \"AULSTA\",\n" +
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
                "},\n" +
                "{\n" +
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
                "\"unLocCode\": \"AULSTB\",\n"+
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
        addLookups();
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        CanonicalSchedule schedule = canonicalScheduleList.get(0);
        List<CanonicalPort> loadPorts = new ArrayList<>();
        List<CanonicalPort> destinationPorts  = new ArrayList<>();
        schedule.getPorts().forEach( port -> {
            String portType = port.getPortType();
            if (CanonicalPortType.PLACE_OF_RECEIPT.getAttribute().equalsIgnoreCase(portType) ||
                    CanonicalPortType.PORT_OF_LOAD.getAttribute().equalsIgnoreCase(portType)) {
                loadPorts.add(port);
            } else if (CanonicalPortType.PLACE_OF_DELIVERY.getAttribute().equalsIgnoreCase(portType) ||
                    CanonicalPortType.PORT_OF_DISCHARGE.getAttribute().equalsIgnoreCase(portType)) {
                destinationPorts.add(port);
            }
        });
        Method buildPortPairSchedulesMethod = PortPairGenerator.class.getDeclaredMethod("buildPortPairSchedules", CanonicalSchedule.class, List.class, List.class, String.class, BiPredicate.class);
        buildPortPairSchedulesMethod.setAccessible(true);
        Set<PortPairSchedule> result = (Set<PortPairSchedule>) buildPortPairSchedulesMethod.invoke(portPairGenerator, schedule, loadPorts, destinationPorts, "2018-11-01", portPairScheduleValidator);
        Assertions.assertEquals(2, result.size());
    }

    @Test
    public void testGetCanonicalPortsByType() throws Exception {
        System.out.println("testGetCanonicalPortsByType");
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
                "\"unLocCode\": \"AULSTA\",\n" +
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
                "},\n" +
                "{\n" +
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
                "\"unLocCode\": \"AULSTB\",\n" +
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
        addLookups();
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "id");
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        CanonicalSchedule schedule = canonicalScheduleList.get(0);
        List<CanonicalPort> loadPorts = new ArrayList<>();
        List<CanonicalPort> destinationPorts  = new ArrayList<>();
        // Use reflection to call the private method getCanonicalPortsByType
        try {
            java.lang.reflect.Method method = portPairGenerator.getClass().getDeclaredMethod("getCanonicalPortsByType", CanonicalSchedule.class, List.class, List.class);
            method.setAccessible(true);
            method.invoke(portPairGenerator, schedule, loadPorts, destinationPorts);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call getCanonicalPortsByType method", e);
        }

        Assertions.assertEquals(1, loadPorts.size());
        Assertions.assertEquals(2, destinationPorts.size());
    }

}
