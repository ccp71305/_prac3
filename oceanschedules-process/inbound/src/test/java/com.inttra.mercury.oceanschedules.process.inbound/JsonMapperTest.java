package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;

@RunWith(JMockit.class)
public class JsonMapperTest {

    @Test
    public void testGetCanonicalObjectSuccess() throws IOException{
        System.out.println("testGetCanonicalObjectSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be returned",1, canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectInterchangeDateFailure() throws IOException{
        System.out.println("testGetCanonicalObjectInterchangeDateFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectActionTypeFailure() throws IOException{
        System.out.println("testGetCanonicalObjectActionTypeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectScacCodeFailure() throws IOException{
        System.out.println("testGetCanonicalObjectScacCodeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectConveyanceReferenceNummberFailure() throws IOException{
        System.out.println("testGetCanonicalObjectConveyanceReferenceNummberFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectVoyageNumberFailure() throws IOException{
        System.out.println("testGetCanonicalObjectVoyageNumberFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectServiceNameFailure() throws IOException{
        System.out.println("testGetCanonicalObjectServiceNameFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetCanonicalObjectOriginDeparturePortFailure() throws IOException{
        System.out.println("testGetCanonicalObjectOriginDeparturePortFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        Assert.assertEquals("Expected Schedule Object to be Empty",0,canonicalScheduleList.size());
    }

    @Test
    public void testGetPortObjectSuccess() throws IOException{
        System.out.println("testGetPortObjectSuccess");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2",2,ports.size());
    }

    @Test
    public void testGetPortObjectPortTypeFailure() throws IOException{
        System.out.println("testGetPortObjectPortTypeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2",2,ports.size());
    }

    @Test
    public void testGetPortObjectUnLocCodeFailure() throws IOException{
        System.out.println("testGetPortObjectUnLocCodeFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2",2,ports.size());
    }

    @Test
    public void testGetPortObjectDateFailure() throws IOException{
        System.out.println("testGetPortObjectDateFailure");
        String responseString = "{\n" +
                "\"schedule\": [{\n" +
                "\"interchangeTimestamp\": \"180104\",\n" +
                "\"actionType\": \"Replace\",\n" +
                "\"scacCode\": \"SUDU\",\n" +
                "\"conveyanceReferenceNumber\": \"PALAK820S-DEBRV\",\n" +
                "\"vesselOwner\": \"SUDU\",\n" +
                "\"lloydsNumber\": \"9735206\",\n" +
                "\"vesselName\": \"MSC PALAK\",\n" +
                "\"voyageNumber\": \"820S\",\n" +
                "\"serviceName\": \"SAEC\",\n" +
                "\"ports\": [{\n" +
                "\"portType\": \"Place of Delivery\",\n" +
                "\"unLocCode\": \"BLAH\",\n" +
                "\"name\": \"FELIXSTOWE GB\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805240700\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805222200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"201805241400\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "},\n" +
                "{\"portType\": \"Port of Loading\",\n" +
                "\"unLocCode\": \"DEWVN\",\n" +
                "\"name\": \"WILHELMSHAVEN DE\",\n" +
                "\"estimatedDepartureTimestamp\": \"\",\n" +
                "\"actualDepartureTimestamp\": \"\",\n" +
                "\"estimatedArrivalTimestamp\": \"201805232200\",\n" +
                "\"actualArrivalTimestamp\": \"\"\n" +
                "}]" +
                "}]" +
                "}";
        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
        List<Port> ports = canonicalScheduleList.get(0).getPorts();
        Assert.assertEquals("Expected Port Object size to be 2",2,ports.size());
    }

}