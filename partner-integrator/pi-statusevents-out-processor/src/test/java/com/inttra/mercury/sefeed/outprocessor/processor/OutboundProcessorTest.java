package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.BookingDao;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.handler.PISEFeedHandler;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.service.SubscriptionService;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.visibility.common.TestUtil;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class OutboundProcessorTest {
    @Captor
    ArgumentCaptor<String> xmlCaptor;
    private OutboundProcessor outboundProcessor;
    @Mock
    private SQSClient sqsClient;
    @Mock
    private ContainerEventDao dao;
    @Mock
    private CacheSubscriptionService cacheSubscriptionService;
    @Mock
    private SubscriptionService subscriptionService;
    @Mock
    private AppianwayIntegrator appianwayIntegrator;
    @Mock
    private BookingDao bookingDao;
    @Mock
    private EventLogger eventLogger;
    @Mock
    private SEFeedApplicationConfig configuration;

    private static Booking loadBooking() throws Exception {
        List<BookingDetail> bookingDetailList = TestUtil.loadBookingDetails("booking_request_details.json", new BookingRequestContract());
        bookingDetailList.addAll(TestUtil.loadBookingDetails("booking_confirm_details.json", new ConfirmPendingMessage()));
        return new Booking(bookingDetailList);
    }

    @BeforeEach
    public void setUp() throws Exception {
        Subscription subscription = Json.fromJsonString(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        lenient().when(subscriptionService.getSubscriptionsByHashKeys(any())).thenReturn(new HashSet<>(listSubscriptions));
        lenient().when(cacheSubscriptionService.getSubscriptions(any())).thenReturn(listSubscriptions);
        PISEFeedHandler feedHandler = new PISEFeedHandler(bookingDao);
        outboundProcessor = new OutboundProcessor(sqsClient, dao, cacheSubscriptionService, subscriptionService, appianwayIntegrator, feedHandler, eventLogger, configuration);
    }

    @Test
    public void testInsertEvent() throws Exception {
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda_insert.json"));
        outboundProcessor.process(message, "queuename");
        verify(dao,never()).load(any());
        verify(bookingDao,never()).findBookingByInttraReference(any());
        verify(appianwayIntegrator,never()).outbound(anyString(),anyList(),anyString(),any(MetaData.class),any(), any(), any(ContainerEvent.class));
    }

    @Test
    public void testExportPIXML() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        when(bookingDao.findBookingByInttraReference(anyString())).thenReturn(Optional.of(loadBooking()));
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        String xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).isNotBlank().contains("<Identifiers Type=\"INTTRAReference\">2008541028" +
                "</Identifiers>").contains("<EquipmentIdentifier>MULB1000011</EquipmentIdentifier>").contains("<Code " +
                "Type=\"ISO\">42GP</Code>");
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"BillOfLadingNumber\">")).isEqualTo(8);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"BookingNumber\">")).isEqualTo(1);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"ShipmentID\">")).isEqualTo(1);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"FreightForwarderRefNumber\">")).isZero();
        assertThat(StringUtils.countMatches(xmlPayload, "<ConveyanceNumber>Voyage</ConveyanceNumber>")).isEqualTo(1);
        assertThat(StringUtils.countMatches(xmlPayload, "<LloydsCode>IMO</LloydsCode>")).isEqualTo(1);
    }

    @Test
    public void testExportPIXMLWithIgnoreFields() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        List<TransportationLocation> updatedLocations = containerEvent.getContainerEventSubmission().getTransportationDetails()
                .getTransportationLocations().stream().peek(location -> {
                    if (location.getLocationType() == LocationType.PlaceOfReceipt) {
                        location.setIgnoreForOutbound(true);
                    } else if (location.getLocationType() == LocationType.PortOfDischarge) {
                        location.setTransportationDates(location.getTransportationDates().stream().peek(date -> {
                            date.setIgnoreForOutbound(true);
                        }).collect(Collectors.toSet()));
                    }
                }).collect(Collectors.toList());
        updatedLocations.add(TransportationLocation.builder().locationType(LocationType.TransshipmentLocation).identifierType(LocationIdentifierType.UNLOC).identifierValue("INCOK").build());
        updatedLocations.add(TransportationLocation.builder().locationType(LocationType.TransshipmentLocation).identifierType(LocationIdentifierType.UNLOC).identifierValue("INMUM").build());
        updatedLocations.add(TransportationLocation.builder().locationType(LocationType.TransshipmentLocation).identifierType(LocationIdentifierType.UNLOC).identifierValue("INCHN").ignoreForOutbound(true).build());

        containerEvent.getEnrichedProperties().getTransportationLocationGeography().put(LocationType.TransshipmentLocation+" : "+ LocationIdentifierType.UNLOC +" : INCOK", Geography.builder().locationName("Cochin").unLocode("INCOK").build());
        containerEvent.getEnrichedProperties().getTransportationLocationGeography().put(LocationType.TransshipmentLocation+" : "+ LocationIdentifierType.UNLOC +" : INMUM", Geography.builder().locationName("Mumbai").unLocode("INMUM").build());
        containerEvent.getContainerEventSubmission().getTransportationDetails().setTransportationLocations(updatedLocations);
        when(dao.load(anyString())).thenReturn(containerEvent);
        when(bookingDao.findBookingByInttraReference(anyString())).thenReturn(Optional.of(loadBooking()));
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        String xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).isNotBlank().doesNotContain("<LocationType>PlaceOfReceipt</LocationType>")
                .doesNotContain("<Date Format=\"CCYYMMDDHHMM\" Type=\"ActualArrivalDate\">202207011259</Date>")
                .contains("<LocationType>TransshipmentLocation</LocationType>")
                .contains("<LocationIdentifier Type=\"UNLOC\">INCOK</LocationIdentifier>")
                .contains("<LocationIdentifier Type=\"UNLOC\">INMUM</LocationIdentifier>")
                .doesNotContain("INCHN");
    }


    @Test
    public void testExportPIXMLWithoutTransportLocations() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event_without_transport_locations.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        when(bookingDao.findBookingByInttraReference(anyString())).thenReturn(Optional.of(loadBooking()));
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        String xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).isNotBlank().contains("<Carriage>").contains("</Vessel>").contains("ConveyanceNumber>");
    }

    @Test
    public void testExportForGPSEvents() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("gps_container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, never()).outbound(any(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
    }

    @Test
    public void testExportForLegacy() throws Exception {
        Message message = mock(Message.class);
        String data = TestUtil.loadResource("dynamo_lambda.json").replace("ce:2dcf86af-ab0e-47c6-a2c4-0ca187ffb18d", "2dcf86af-ab0e-47c6" +
                "-a2c4" +
                "-0ca187ffb18d");
        when(message.getBody()).thenReturn(data);
        outboundProcessor.process(message, "queuename");
        verify(dao, never()).load("2dcf86af-ab0e-47c6-a2c4-0ca187ffb18d");
    }

    @Test
    public void testNoMatchedBookings() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        containerEvent.getEnrichedProperties().getMatchedBookings().clear();
        when(dao.load(anyString())).thenReturn(containerEvent);
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, only()).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        String xmlPayload = xmlCaptor.getValue();
        assertThat(StringUtils.countMatches(xmlPayload, "<Type>Booking</Type>")).isZero();
        assertThat(StringUtils.countMatches(xmlPayload, "TransactionType=\"Booking\">")).isZero();
    }

    @Test
    public void testNonISOContainers() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("dynamo_lambda.json"));
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, only()).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        String xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).contains(" <Code Type=\"ISO\">42GP</Code>");

        containerEvent.getEnrichedProperties().setIsoContainerType(null);
        containerEvent.getContainerEventSubmission().getEquipmentDetails().setEquipmentSizeTypeCode("RORO");
        outboundProcessor.process(message, "queuename");
        xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).contains(" <Code Type=\"ISO\">RORO</Code>");
    }

    @Test
    public void testReprocessAll() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn("{\"containerEventIds\":[\"ce:3cffa946-e434-41dd-a34a-3669fe0db1cf\"]}");
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, only()).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        String xmlPayload = xmlCaptor.getValue();
        verify(subscriptionService,never() ).getSubscriptionsByHashKeys(any());
        verify(cacheSubscriptionService, times(1)).getSubscriptions(containerEvent);
        assertThat(StringUtils.countMatches(xmlPayload, "<Type>Booking</Type>")).isNotZero();
        assertThat(StringUtils.countMatches(xmlPayload, "TransactionType=\"Booking\">")).isZero();
    }

    @Test
    public void testReprocessSubscriptions() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn("{\"containerEventIds\":[\"ce:3cffa946-e434-41dd-a34a-3669fe0db1cf\"],\"subscriptionIds\":[\"ffee635c-e9e8-49b6-ad19-ba97449c262a\"]}");
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, only()).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        String xmlPayload = xmlCaptor.getValue();
        verify(subscriptionService,times(1) ).getSubscriptionsByHashKeys(any());
        verify(cacheSubscriptionService, never()).getSubscriptions(containerEvent);
        assertThat(StringUtils.countMatches(xmlPayload, "<Type>Booking</Type>")).isNotZero();
        assertThat(StringUtils.countMatches(xmlPayload, "TransactionType=\"Booking\">")).isZero();
    }

    @Test
    public void testPIBookingFromContainerEventMetaData() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        Set<MatchedBooking> matchedBookings = containerEvent.getEnrichedProperties().getMatchedBookings();
        MatchedBooking matchedBooking = matchedBookings.stream().findFirst().get();

        TransactionParty booker = TransactionParty.builder().partyName("Booker").partyRole("Booker").partyINTTRACompanyId("802441").build();
        TransactionParty shipper = TransactionParty.builder().partyName("Shipper").partyRole("Shipper").partyINTTRACompanyId("802442").build();
        TransactionParty carrier = TransactionParty.builder().partyName("Carrier").partyRole("Carrier").partyINTTRACompanyId("802435").build();
        matchedBooking.setBookingParties(Set.of(booker, shipper, carrier));

        matchedBooking.setShipmentId("ShipmentID");
        matchedBooking.setFreightForwarderReferenceNumber("FFNumber");
        matchedBookings.add(matchedBooking);
        containerEvent.getEnrichedProperties().setMatchedBookings(matchedBookings);

        when(dao.load(anyString())).thenReturn(containerEvent);
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn("{\"containerEventIds\":[\"ce:3cffa946-e434-41dd-a34a-3669fe0db1cf\"],\"subscriptionIds\":[\"ffee635c-e9e8-49b6-ad19-ba97449c262a\"]}");
        outboundProcessor.process(message, "queuename");
        verify(appianwayIntegrator, only()).outbound(xmlCaptor.capture(), anyList(), anyString(),
                any(MetaData.class), any(HashMap.class), any(), any(ContainerEvent.class));
        String xmlPayload = xmlCaptor.getValue();
        verify(subscriptionService,times(1) ).getSubscriptionsByHashKeys(any());
        verify(cacheSubscriptionService, never()).getSubscriptions(containerEvent);
        assertThat(StringUtils.countMatches(xmlPayload, "<Type>Booking</Type>")).isOne();
        assertThat(StringUtils.countMatches(xmlPayload, "Role=\"Shipper\" TransactionType=\"Booking\">802442<")).isOne();
        assertThat(StringUtils.countMatches(xmlPayload, "Role=\"Carrier\" TransactionType=\"Booking\">802435<")).isOne();
        assertThat(StringUtils.countMatches(xmlPayload, "Role=\"Booker\" TransactionType=\"Booking\">802441<")).isOne();
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"FreightForwarderRefNumber\">FFNumber</Reference>")).isOne();
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"ShipmentID\">ShipmentID</Reference>")).isOne();
    }
}