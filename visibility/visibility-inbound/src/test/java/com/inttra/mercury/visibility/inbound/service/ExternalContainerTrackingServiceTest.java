package com.inttra.mercury.visibility.inbound.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.collect.Lists;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEventMessageConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.external.Container;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.inbound.persistence.dynamodb.ContainerEventTableDao;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExternalContainerTrackingServiceTest {
    public static class CustomDateDeserializer extends JsonDeserializer<OffsetDateTime> {

        @Override
        public OffsetDateTime deserialize(JsonParser jsonparser, DeserializationContext context)
                throws IOException {
            String date = jsonparser.getText();
            try {
                return OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } catch (DateTimeParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().registerModule(new SimpleModule() {{
        addDeserializer(OffsetDateTime.class, new CustomDateDeserializer());
    }});

    @Mock
    private ContainerTypeService containerTypeService;

    @Mock
    private GeographyResolutionService geographyResolutionService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ParticipantService participantService;

    @Mock
    private ContainerEventTableDao containerEventTableDao;
    private ContainerTrackingEventMessageConverter containerTrackingEventMessageConverter;
    private ExternalContainerTrackingService containerTrackingService;

    @BeforeEach
    public void setup() {
        containerTrackingEventMessageConverter = new ContainerTrackingEventMessageConverter();
        containerTrackingService = new ExternalContainerTrackingService(containerTypeService, geographyResolutionService, networkParticipantService, containerEventTableDao, participantService);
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

        when(geographyResolutionService.getGeographyByUnlocCode("USNYC")).thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").subdivisionName("Subdivision").countryName("US").build()));
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099", 1000);
        String actualContainersString = JsonSupport.toJson(actualContainersBySearch);
        Container[] actualContainers = JsonSupport.fromJson(actualContainersString, Container[].class);

        // test result
        String expectedJson = loadFileToString("testDynamoXMLPayloadTransferToExpectedContainers/expectedResult.json");
        Container[] expectedContainers = JsonSupport.fromJson(expectedJson, Container[].class);
        assertEquals(Arrays.asList(expectedContainers), Arrays.asList(actualContainers));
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
        when(geographyResolutionService.getGeographyByUnlocCode("USNYC")).thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").subdivisionName("Subdivision").countryCode("US").build()));
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099", 1000);
        assertEquals(1, actualContainersBySearch.get(0).getEvents().size());
        assertEquals(actualContainersBySearch.get(0).getEvents().get(0).getVesselIMONumber(), message2.getMessage().getTransactions().getTransaction().getContent().getProperties().getTransport().getCarriage().getVessel().getLloydsCode());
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

        when(geographyResolutionService.getGeographyByUnlocCode("USNYC")).thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").subdivisionName("Subdivision").countryCode("US").build()));
        when(containerEventTableDao.findByBookingNumber("QWA020181203205753099")).thenReturn(containerEventTableQueryResults);
        when(containerEventTableDao.saveContainerEvent(ce1)).thenReturn(ce1);
        when(containerEventTableDao.saveContainerEvent(ce2)).thenReturn(ce2);

        // test call
        List<Container> actualContainersBySearch = containerTrackingService.searchContainerEventsByBookingNumber("QWA020181203205753099", 1000);
        assertEquals(2, actualContainersBySearch.get(0).getEvents().size());

        assertEquals("VSL_ID_2", actualContainersBySearch.get(0).getEvents().get(1).getVesselIMONumber());
        assertEquals("IMO_2", actualContainersBySearch.get(0).getEvents().get(0).getVesselIMONumber());
    }

    @Test
    public void testLoadPremiumContainerEventModel() throws Exception {
        ContainerEvent normalEvent = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        ContainerEvent premiumEvent = loadContainerEvent(
                "awsContainerEventModel/premiumContainerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,2, ZoneOffset.UTC),
                "IMO_2");
        List<ContainerEvent> containerEventList = Arrays.asList(normalEvent, premiumEvent);
        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.setContainerEventList(containerEventList);
        when(containerEventTableDao.findByInttraReference("ref")).thenReturn(results);
        doAnswer(invocation -> invocation.getArgument(0)).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));

        // SHIPPEO premium + normal (no provider) both visible when hasPremiumVisibility=true
        when(participantService.hasPremiumVisibility(802441)).thenReturn(true);
        List<Container> containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref",802441);
        assertThat(containers.get(0).getEvents()).hasSize(2).extracting("eventTypeCode").isEqualTo(Arrays.asList("VA","A"));

        // Only normal visible when hasPremiumVisibility=false (SHIPPEO premium filtered out)
        when(participantService.hasPremiumVisibility(802441)).thenReturn(false);
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref",802441);
        assertThat(containers.get(0).getEvents()).hasSize(1).extracting("eventTypeCode").isEqualTo(List.of("A"));

        // INTTRA company sees all
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref",1000);
        assertThat(containers.get(0).getEvents()).hasSize(2).extracting("eventTypeCode").isEqualTo(Arrays.asList("VA","A"));
    }

    @Test
    public void testSearchContainerEventsByEquipmentId() throws Exception {
        ContainerEvent event = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        doReturn(event).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));
        doReturn(false).when(participantService).hasPremiumVisibility(anyInt());
        ContainerEventTableQueryResults results = populateResults();
        doReturn(results).when(containerEventTableDao).findByEquipmentId(anyString());
        assertThat(containerTrackingService.searchContainerEventsByEquipmentId("123", 802435)).isNotEmpty();
    }

    @Test
    public void testSearchContainerEventsByBillOfLading() throws Exception {
        ContainerEvent event = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        doReturn(event).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));
        doReturn(false).when(participantService).hasPremiumVisibility(anyInt());
        ContainerEventTableQueryResults results = populateResults();
        doReturn(results).when(containerEventTableDao).findByBillOfLadingNumber(anyString());
        assertThat(containerTrackingService.searchContainerEventsByBillOfLading("123", 802435)).isNotEmpty();
    }

    @Test
    public void testSearchContainerEventsThroughAllKeys() throws Exception {
        ContainerEvent event = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        doReturn(event).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));
        doReturn(false).when(participantService).hasPremiumVisibility(anyInt());
        ContainerEventTableQueryResults results = populateResults();
        doReturn(results).when(containerEventTableDao).findByInttraReference(anyString());
        assertThat(containerTrackingService.searchContainerEventsThroughAllKeys("123", 802435)).isNotEmpty();

        ContainerEventTableQueryResults emptyResult = new ContainerEventTableQueryResults();
        doReturn(emptyResult).when(containerEventTableDao).findByInttraReference(anyString());
        doReturn(results).when(containerEventTableDao).findByBookingNumber(anyString());
        assertThat(containerTrackingService.searchContainerEventsThroughAllKeys("123", 802435)).isNotEmpty();

        doReturn(emptyResult).when(containerEventTableDao).findByInttraReference(anyString());
        doReturn(emptyResult).when(containerEventTableDao).findByBookingNumber(anyString());
        doReturn(results).when(containerEventTableDao).findByBillOfLadingNumber(anyString());
        assertThat(containerTrackingService.searchContainerEventsThroughAllKeys("123", 802435)).isNotEmpty();

        doReturn(emptyResult).when(containerEventTableDao).findByInttraReference(anyString());
        doReturn(emptyResult).when(containerEventTableDao).findByBookingNumber(anyString());
        doReturn(emptyResult).when(containerEventTableDao).findByBillOfLadingNumber(anyString());
        doReturn(results).when(containerEventTableDao).findByEquipmentId(anyString());
        assertThat(containerTrackingService.searchContainerEventsThroughAllKeys("123", 802435)).isNotEmpty();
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

    private ContainerEventTableQueryResults populateResults() throws Exception {
        ContainerEvent normalEvent = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC),
                "IMO_1");
        ContainerEvent premiumEvent = loadContainerEvent(
                "awsContainerEventModel/premiumContainerEvent.json",
                "QWA020181203205753099",
                "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,2, ZoneOffset.UTC),
                "IMO_2");
        List<ContainerEvent> containerEventList = Arrays.asList(normalEvent, premiumEvent);
        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.setContainerEventList(containerEventList);
        return results;
    }

    private ContainerEvent createEventWithProvider(String provider, Boolean premiumEvent,
                                                   OffsetDateTime createDateTime,
                                                   String imoNumber) throws Exception {
        ContainerEvent event = loadContainerEvent(
                "awsContainerEventModel/premiumContainerEvent.json",
                "QWA020181203205753099", "MAEUEQ11", createDateTime, imoNumber);
        event.getContainerEventSubmission().setProvider(provider);
        event.getContainerEventSubmission().setPremiumEvent(premiumEvent);
        return event;
    }

    @Test
    public void testNormalCarrierEventsAlwaysVisibleRegardlessOfVisibilityFlags() throws Exception {
        // Normal carrier event (no provider, no premiumEvent) — should always be visible
        ContainerEvent normalEvent = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099", "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC), "IMO_1");

        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.setContainerEventList(List.of(normalEvent));

        when(containerEventTableDao.findByInttraReference("ref")).thenReturn(results);
        doReturn(normalEvent).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));

        // No premium or cargo visibility — normal carrier event is still visible
        List<Container> containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 802441);
        assertThat(containers).isNotEmpty();
        assertThat(containers.get(0).getEvents()).hasSize(1)
                .extracting("eventTypeCode").isEqualTo(List.of("A"));
    }

    @Test
    public void testShippeoPremiumEventsFilteredByPremiumVisibility() throws Exception {
        // SHIPPEO premium event (provider=SHIPPEO, premiumEvent=true)
        ContainerEvent shippeoEvent = createEventWithProvider(
                "SHIPPEO", true,
                OffsetDateTime.of(2021,1,1,1,1,1,2, ZoneOffset.UTC), "IMO_2");

        // Normal carrier event (no provider, no premiumEvent)
        ContainerEvent normalEvent = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099", "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC), "IMO_1");

        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.setContainerEventList(Arrays.asList(normalEvent, shippeoEvent));

        when(containerEventTableDao.findByInttraReference("ref")).thenReturn(results);
        doAnswer(invocation -> invocation.getArgument(0)).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));

        // Premium visibility enabled → SHIPPEO premium event + normal both visible
        when(participantService.hasPremiumVisibility(802441)).thenReturn(true);
        List<Container> containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 802441);
        assertThat(containers.get(0).getEvents()).hasSize(2)
                .extracting("eventTypeCode").isEqualTo(Arrays.asList("VA", "A"));

        // Premium visibility disabled → SHIPPEO premium event filtered out, normal remains
        when(participantService.hasPremiumVisibility(802441)).thenReturn(false);
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 802441);
        assertThat(containers.get(0).getEvents()).hasSize(1)
                .extracting("eventTypeCode").isEqualTo(List.of("A"));

        // INTTRA company (1000) → all events visible regardless
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 1000);
        assertThat(containers.get(0).getEvents()).hasSize(2)
                .extracting("eventTypeCode").isEqualTo(Arrays.asList("VA", "A"));
    }

    @Test
    public void testCargoWisePremiumEventsFilteredByCargoVisibility() throws Exception {
        // CargoWise premium event (provider=CargoWise, premiumEvent=true)
        ContainerEvent cargoWiseEvent = createEventWithProvider(
                "CargoWise", true,
                OffsetDateTime.of(2021,1,1,1,1,1,2, ZoneOffset.UTC), "IMO_3");

        // Normal carrier event (no provider, no premiumEvent)
        ContainerEvent normalEvent = loadContainerEvent(
                "awsContainerEventModel/containerEvent.json",
                "QWA020181203205753099", "MAEUEQ11",
                OffsetDateTime.of(2021,1,1,1,1,1,1, ZoneOffset.UTC), "IMO_1");

        ContainerEventTableQueryResults results = new ContainerEventTableQueryResults();
        results.setContainerEventList(Arrays.asList(normalEvent, cargoWiseEvent));

        when(containerEventTableDao.findByInttraReference("ref")).thenReturn(results);
        doAnswer(invocation -> invocation.getArgument(0)).when(containerEventTableDao).saveContainerEvent(any(ContainerEvent.class));

        // Cargo visibility enabled → CargoWise premium event + normal both visible
        when(participantService.hasCargoVisibility(802441)).thenReturn(true);
        List<Container> containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 802441);
        assertThat(containers.get(0).getEvents()).hasSize(2)
                .extracting("eventTypeCode").isEqualTo(Arrays.asList("VA", "A"));

        // Cargo visibility disabled → CargoWise premium event filtered out, normal remains
        when(participantService.hasCargoVisibility(802441)).thenReturn(false);
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 802441);
        assertThat(containers.get(0).getEvents()).hasSize(1)
                .extracting("eventTypeCode").isEqualTo(List.of("A"));

        // INTTRA company (1000) → all events visible regardless
        containers = containerTrackingService.searchContainerEventsByBkInttraReference("ref", 1000);
        assertThat(containers.get(0).getEvents()).hasSize(2)
                .extracting("eventTypeCode").isEqualTo(Arrays.asList("VA", "A"));
    }
}
