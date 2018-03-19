package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.edifact.EdifactScheduleWrapper;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.FilterSchedules.filterCanonicalSchedules;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPredicates.buildPortValidator;

@RunWith(JMockit.class)
public class JsonMapperTest {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

    private EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;

    private CanonicalScheduleResolver canonicalScheduleResolver;
    private EdifactMapper edifactMapper;

    private Predicate<CanonicalSchedule> canonicalSchedulePredicate;
    private Predicate<Port> portPredicate;


    @Before
    public void setUp() {
        canonicalScheduleResolver = new CanonicalScheduleResolver(Mockito.mock(NetworkParticipantServiceImpl.class), Mockito.mock(GeographyService.class));
        edifactMapper = new EdifactMapper(new EdifactCanonicalScheduleResolver());
        canonicalSchedulePredicate = buildCanonicalScheduleValidator();
        portPredicate = buildPortValidator();
    }

    public List<CanonicalSchedule> setCanonicalScheduleId(List<CanonicalSchedule> canonicalScheduleList) {
        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
            canonicalSchedule.setCarrierId(1);
            canonicalSchedule.setNetworkParticipantId(1);
            List<Port> ports = canonicalSchedule.getPorts();
            for (Port port : ports) {
                port.setLocationId(1);
            }
        }
        return canonicalScheduleList;
    }

    @Test
    public void testGetCanonicalObjectSuccess() throws Exception {
        System.out.println("testGetCanonicalObjectSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";

        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        Assert.assertEquals("Expected Schedule Object to be returned", 1, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectInterchangeDateFailure() throws IOException {
        System.out.println("testGetCanonicalObjectInterchangeDateFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";

        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectActionTypeFailure() throws IOException {
        System.out.println("testGetCanonicalObjectActionTypeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectScacCodeFailure() throws IOException {
        System.out.println("testGetCanonicalObjectScacCodeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"1801040255\",\n" +
                "\"actionType\": \"18\",\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectConveyanceReferenceNummberFailure() throws IOException {
        System.out.println("testGetCanonicalObjectConveyanceReferenceNummberFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectVoyageNumberFailure() throws IOException {
        System.out.println("testGetCanonicalObjectVoyageNumberFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectServiceNameFailure() throws IOException {
        System.out.println("testGetCanonicalObjectServiceNameFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "\"serviceName\": [\"\"],\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectOriginDeparturePortFailure() throws IOException {
        System.out.println("testGetCanonicalObjectOriginDeparturePortFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "{\"portType\": \"9\",\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
    }

    @Test
    public void testGetPortObjectSuccess() throws IOException {
        System.out.println("testGetPortObjectSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
    }

    @Test
    public void testGetPortObjectPortTypeFailure() throws IOException {
        System.out.println("testGetPortObjectPortTypeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "},\n" +
                "{\"portType\": \"90\",\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
    }

    @Test
    public void testGetPortObjectUnLocCodeFailure() throws IOException {
        System.out.println("testGetPortObjectUnLocCodeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "},\n" +
                "{\"portType\": \"11\",\n" +
                "\"unLocCode\": \"\",\n" +
                "\"name\": \"LAUNCESTON\",\n" +
                "\"dates\": [{\n" +
                "\"dateFormatId\": \"203\",\n" +
                "\"dateType\": \"132\",\n" +
                "\"dateValue\": \"20180207000000\"\n" +
                "}]\n" +
                "}]\n" +
                "}]\n" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
    }

    @Test
    public void testGetPortObjectDateFailure() throws IOException {
        System.out.println("testGetPortObjectDateFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "},\n" +
                "{\"portType\": \"88\",\n" +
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
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalObject(responseString);
        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
        canonicalScheduleList = filterCanonicalSchedules(canonicalScheduleList, canonicalSchedulePredicate, portPredicate);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
    }

    @Test
    public void testCanonicalObjectMappingSuccess() throws IOException {
        System.out.println("testCanonicalObjectMappingSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedule();
        Assert.assertEquals("Expected Schedule Object to be returned", 1, edifactSchedules.size());
    }

    @Test
    public void testInterchangeTimestampMappingSuccess() throws IOException {
        System.out.println("testInterchangeTimestampMappingSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedule();
        Assert.assertEquals("Expected Interchange Timestamp to be empty","", edifactSchedules.get(0).getInterchangeTimestamp());
    }

    @Test
    public void testInterchangeTimestampValueSuccess() throws IOException {
        System.out.println("testInterchangeTimestampValueSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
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
                "}]\n" +
                "}]\n" +
                "}";
        EdifactScheduleWrapper edifactScheduleWrapper = OBJECT_MAPPER.readValue(responseString, EdifactScheduleWrapper.class);
        List<EdifactSchedule> edifactSchedules = edifactScheduleWrapper.getSchedule();
        List<CanonicalSchedule> canonicalSchedules = new ArrayList<>();
        for (EdifactSchedule edifactSchedule : edifactSchedules) {
            CanonicalSchedule canonicalSchedule = new CanonicalSchedule();
            canonicalSchedule.setInterchangeTimestamp(edifactSchedule.getInterchangeTimestamp());
            canonicalSchedules.add(canonicalSchedule);
        }
        Assert.assertEquals("Expected Interchange Timestamp to be 2018-01-04T02:55", "2018-01-04T02:55", canonicalSchedules.get(0).getInterchangeTimestamp().toString());
    }
}
