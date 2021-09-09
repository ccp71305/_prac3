package com.inttra.mercury.visibility.inbound.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.deser.std.UntypedObjectDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessageConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.model.external.ContainerTrackingEventMessage;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.visibility.inbound.dynamodb.ContainerEventTableDao;
import jersey.repackaged.com.google.common.collect.Lists;
import org.apache.commons.io.IOUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ExternalContainerTrackingServiceTest {
    public static class CustomDateDeserializer extends JsonDeserializer<OffsetDateTime> {

        @Override
        public OffsetDateTime deserialize(JsonParser jsonparser, DeserializationContext context)
                throws IOException, JsonProcessingException {
            String date = jsonparser.getText();
            try {
                return OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } catch (DateTimeParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper().registerModule(new SimpleModule() {{
        addDeserializer(OffsetDateTime.class, new CustomDateDeserializer());
    }});

    @Mock
    private ContainerTypeService containerTypeService;

    @Mock
    private GeographyService geographyService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ContainerEventTableDao containerEventTableDao;
    private ContainerTrackingEventMessageConverter containerTrackingEventMessageConverter;
    private ExternalContainerTrackingService containerTrackingService;

    @Before
    public void setup() {
        containerTrackingEventMessageConverter = new ContainerTrackingEventMessageConverter();
        containerTrackingService = new ExternalContainerTrackingService(containerTypeService, geographyService, networkParticipantService, containerEventTableDao);
    }

    @Test
    public void testDynamoXMLPayloadTransferToExpectedContainers() throws Exception {
        // prepare test data
        ContainerTrackingEvent containerTrackingEvent1 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage1.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                null,
                null);

        ContainerTrackingEvent containerTrackingEvent2 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage2.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                null,
                null);

        ContainerTrackingEvent containerTrackingEvent3 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/payloadMessage3.xml",
                "QWA020181203205753000",
                "MAEUEQ12",
                "914334",
                null,
                null);

        List<ContainerTrackingEvent> containerTrackingEvents = Lists.newArrayList(
                containerTrackingEvent3,
                containerTrackingEvent1,
                containerTrackingEvent2);
        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerTrackingEventList(containerTrackingEvents);

        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(new Geography(null, "New York", "US", "USNYC", null)));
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
        ContainerTrackingEvent message1 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage1.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                "2019-07-31T18:01:16.280Z",
                "VSL_ID_1");
        ContainerTrackingEvent message2 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage1.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                "2019-07-31T18:01:16.380Z",
                "VSL_ID_2");
        List<ContainerTrackingEvent> containerTrackingEvents = Lists.newArrayList(message1, message2);
        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerTrackingEventList(containerTrackingEvents);
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(new Geography(null, "New York", "US", "USNYC", null)));
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099");
        Assert.assertEquals(1, actualContainersBySearch.get(0).getEvents().size());
        Assert.assertEquals(actualContainersBySearch.get(0).getEvents().get(0).getVesselIMONumber(), message2.getMessage().getTransactions().getTransaction().getContent().getProperties().getTransport().getCarriage().getVessel().getLloydsCode());
    }

    @Test
    public void testContainerEventModel() throws Exception {
        // prepare test data
        ContainerEvent ce1 = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        ContainerEvent ce2 = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,2, ZoneOffset.UTC),
                "IMO_2");

        ContainerTrackingEvent message1 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage1.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                "2019-07-31T18:01:16.280Z",
                "VSL_ID_1");
        ContainerTrackingEvent message2 = loadContainerTrackingEvent(
                "testDynamoXMLPayloadTransferToExpectedContainers/duplicatePayloadMessage1.xml",
                "QWA020181203205753099",
                "MAEUEQ11",
                "914334",
                "2019-07-31T18:01:16.380Z",
                "VSL_ID_2");

        ContainerEventTableQueryResults containerEventTableQueryResults = new ContainerEventTableQueryResults();
        containerEventTableQueryResults.setContainerTrackingEventList(Lists.newArrayList(message1, message2));
        containerEventTableQueryResults.setContainerEventList(Lists.newArrayList(ce1, ce2));

        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(new Geography(null, "New York", "US", "USNYC", null)));
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099");
        Assert.assertEquals(2, actualContainersBySearch.get(0).getEvents().size());

        Assert.assertEquals("VSL_ID_2", actualContainersBySearch.get(0).getEvents().get(1).getVesselIMONumber());
        Assert.assertEquals("IMO_2", actualContainersBySearch.get(0).getEvents().get(0).getVesselIMONumber());
    }

    private String loadFileToString(String fileName) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }

    private ContainerTrackingEvent loadContainerTrackingEvent(String filename,
                                                              String bookingNumber,
                                                              String containerNumber,
                                                              String carrierId,
                                                              String transactionDatetime,
                                                              String lloydsCode) throws Exception {
        String xml1 = loadFileToString(filename);
        if (transactionDatetime != null) {
            xml1 = xml1.replaceAll("<DateTimeStamp>.*</DateTimeStamp>", "<DateTimeStamp>" + transactionDatetime + "</DateTimeStamp>");
        }
        if (lloydsCode != null) {
            xml1 = xml1.replaceAll("<LloydsCode>6.*</LloydsCode>", "<LloydsCode>" + lloydsCode + "</LloydsCode>");
        }
        ExportSEPartInt message1 = containerTrackingEventMessageConverter.unconvert(xml1);
        ContainerTrackingEvent containerTrackingEvent = new ContainerTrackingEvent();
        containerTrackingEvent.setBookingNumber(bookingNumber);
        containerTrackingEvent.setEquipmentIdentifier(containerNumber);
        containerTrackingEvent.setCarrierId(carrierId);
        containerTrackingEvent.setMessage(message1);
        return containerTrackingEvent;
    }

    private ContainerEvent loadContainerEvent(String filename,
                                              String bookingNumber,
                                              String containerNumber,
                                              OffsetDateTime createDateTime,
                                              String lloydsCode) throws Exception {
        String ceJson = loadFileToString(filename);
        ContainerEvent containerEvent = OBJECT_MAPPER.readValue(ceJson, ContainerEvent.class);
        containerEvent.setBookingNumber(bookingNumber);
        containerEvent.setEquipmentIdentifier(containerNumber);
        if (createDateTime != null) {
            containerEvent.setCreatedDate(createDateTime);
        }
        if (lloydsCode != null) {
            containerEvent.getContainerEventSubmission().getTransportationDetails().getVesselDetails().setImoNumber(lloydsCode);
        }
        return containerEvent;
    }

}
