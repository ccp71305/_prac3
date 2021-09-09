package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessageConverter;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.visibility.inbound.dynamodb.ContainerEventTableDao;
import org.apache.commons.io.IOUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ContainerTrackingServiceTest {

    @Mock
    private ContainerTypeService containerTypeService;

    @Mock
    private GeographyService geographyService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ContainerEventTableDao containerEventTableDao;

    private ExternalContainerTrackingService containerTrackingService;

    @Before
    public void setup() {
        containerTrackingService = new ExternalContainerTrackingService(containerTypeService, geographyService, networkParticipantService, containerEventTableDao);
    }

    @Test
    public void testDynamoXMLPayloadTransferToExpectedContainers() throws Exception {

        // prepare test data
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(new Geography(null, "New York", "US", "USNYC", null)));
        ContainerTrackingEventMessageConverter containerTrackingEventMessageConverter = new ContainerTrackingEventMessageConverter();

        String xml1 = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage1.xml");
        ExportSEPartInt message1 = containerTrackingEventMessageConverter.unconvert(xml1);
        ContainerTrackingEvent containerTrackingEvent1 = new ContainerTrackingEvent();
        containerTrackingEvent1.setBookingNumber("QWA020181203205753099");
        containerTrackingEvent1.setEquipmentIdentifier("MAEUEQ11");
        containerTrackingEvent1.setCarrierId("914334");
        containerTrackingEvent1.setMessage(message1);

        String xml2 = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage2.xml");
        ExportSEPartInt message2 = containerTrackingEventMessageConverter.unconvert(xml2);
        ContainerTrackingEvent containerTrackingEvent2 = new ContainerTrackingEvent();
        containerTrackingEvent2.setBookingNumber("QWA020181203205753099");
        containerTrackingEvent2.setCarrierId("914334");
        containerTrackingEvent2.setEquipmentIdentifier("MAEUEQ11");
        containerTrackingEvent2.setMessage(message2);

        String xml3 = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage3.xml");
        ExportSEPartInt message3 = containerTrackingEventMessageConverter.unconvert(xml3);
        ContainerTrackingEvent containerTrackingEvent3 = new ContainerTrackingEvent();
        containerTrackingEvent3.setBookingNumber("QWA020181203205753000");
        containerTrackingEvent3.setCarrierId("914334");
        containerTrackingEvent3.setEquipmentIdentifier("MAEUEQ12");
        containerTrackingEvent3.setMessage(message3);

        List<ContainerTrackingEvent> containerTrackingEvents = new ArrayList<>();
        containerTrackingEvents.add(containerTrackingEvent3);
        containerTrackingEvents.add(containerTrackingEvent1);
        containerTrackingEvents.add(containerTrackingEvent2);

        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerTrackingEventList(containerTrackingEvents);
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099");
        String actualContainersString = JsonSupport.toJson(actualContainersBySearch);
        Container[] actualContainers = JsonSupport.fromJson(actualContainersString, Container[].class);

        // test result
        String expectedJson = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/expectedResult.json");
        Container[] expectedContainers = JsonSupport.fromJson(expectedJson, Container[].class);
        Assert.assertEquals(Arrays.asList(expectedContainers), Arrays.asList(actualContainers));

    }

    @Test
    public void testPAN5711_DisplayLatestFromRepeatedEvents() throws Exception {

        // prepare test data
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(new Geography(null, "New York", "US", "USNYC", null)));
        ContainerTrackingEventMessageConverter containerTrackingEventMessageConverter = new ContainerTrackingEventMessageConverter();

        String xml1 = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage1.xml");
        ExportSEPartInt message1 = containerTrackingEventMessageConverter.unconvert(xml1);
        ContainerTrackingEvent containerTrackingEvent1 = new ContainerTrackingEvent();
        containerTrackingEvent1.setBookingNumber("QWA020181203205753099");
        containerTrackingEvent1.setEquipmentIdentifier("MAEUEQ11");
        containerTrackingEvent1.setCarrierId("914334");
        containerTrackingEvent1.setMessage(message1);

        String xml2 = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage2.xml");
        ExportSEPartInt message2 = containerTrackingEventMessageConverter.unconvert(xml2);
        ContainerTrackingEvent containerTrackingEvent2 = new ContainerTrackingEvent();
        containerTrackingEvent2.setBookingNumber("QWA020181203205753099");
        containerTrackingEvent2.setEquipmentIdentifier("MAEUEQ11");
        containerTrackingEvent2.setCarrierId("914334");
        containerTrackingEvent2.setMessage(message2);

        List<ContainerTrackingEvent> containerTrackingEvents = new ArrayList<>();
        containerTrackingEvents.add(containerTrackingEvent1);
        containerTrackingEvents.add(containerTrackingEvent2);

        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerTrackingEventList(containerTrackingEvents);
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099");
        Assert.assertEquals(1, actualContainersBySearch.size());
        Assert.assertEquals(actualContainersBySearch.get(0).getEvents().get(0).getVesselIMONumber(), message2.getTransactions().getTransaction().getContent().getProperties().getTransport().getCarriage().getVessel().getLloydsCode());
    }

    private String loadFileToString(String fileName) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }
}
