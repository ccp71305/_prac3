package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.BookingService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.sefeed.outprocessor.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.outprocessor.handler.PISEFeedHandler;
import com.inttra.mercury.sefeed.outprocessor.service.CacheSubscriptionService;
import com.inttra.mercury.sefeed.outprocessor.service.SubscriptionHelper;
import com.inttra.mercury.visibility.common.TestUtil;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class OutboundProcessorTest {
    @Captor
    ArgumentCaptor<String> xmlCaptor;
    private OutboundProcessor outboundProcessor;
    @Mock
    private SQSClient sqsClient;
    @Mock
    private ContainerEventDao dao;
    @Mock
    private CacheSubscriptionService subscriptionService;
    @Mock
    private AppianwayIntegrator appianwayIntegrator;
    @Mock
    private SubscriptionHelper subscriptionHelper;
    @Mock
    private BookingService bookingService;

    private static String loadResource() {
        String value;
        try (InputStream inputStream = OutboundProcessorTest.class.getClassLoader().getResourceAsStream("dynamo_lambda.json")) {
            value = (inputStream == null) ? null : IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return value;
    }

    private static Booking loadBooking() throws Exception {
        List<BookingDetail> bookingDetailList = TestUtil.loadBookingDetails("booking_request_details.json", new BookingRequestContract());
        bookingDetailList.addAll(TestUtil.loadBookingDetails("booking_confirm_details.json", new ConfirmPendingMessage()));
        return new Booking(bookingDetailList);
    }

    @Before
    public void setUp() {
        PISEFeedHandler feedHandler = new PISEFeedHandler(bookingService);
        outboundProcessor = new OutboundProcessor(sqsClient, dao, subscriptionService, appianwayIntegrator, subscriptionHelper, feedHandler);
    }

    @Test
    public void testExportPIXML() throws Exception {
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        when(dao.load(anyString())).thenReturn(containerEvent);
        when(bookingService.getBookingByInttraReference(anyString())).thenReturn(Optional.of(loadBooking()));
        doNothing().when(appianwayIntegrator).outbound(xmlCaptor.capture(), anyList(), anyString());
        Message message = mock(Message.class);
        when(message.getBody()).thenReturn(loadResource());
        outboundProcessor.process(message, "queuename");
        String xmlPayload = xmlCaptor.getValue();
        assertThat(xmlPayload).isNotBlank().contains("<Identifiers Type=\"INTTRAReference\">2008541028" +
                "</Identifiers>").contains("<EquipmentIdentifier>MULB1000011</EquipmentIdentifier>").contains("<Code " +
                "Type=\"ISO\">42GP</Code>");
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"BillOfLadingNumber\">")).isEqualTo(8);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"BookingNumber\">")).isEqualTo(1);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"ShipmentID\">")).isEqualTo(1);
        assertThat(StringUtils.countMatches(xmlPayload, "<Reference Type=\"FreightForwarderRefNumber\">")).isEqualTo(1);
    }

    @Test
    public void testExportForLegacy() throws Exception {
        Message message = mock(Message.class);
        String data = loadResource().replace("ce:2dcf86af-ab0e-47c6-a2c4-0ca187ffb18d", "2dcf86af-ab0e-47c6-a2c4-0ca187ffb18d");
        when(message.getBody()).thenReturn(data);
        outboundProcessor.process(message, "queuename");
        verify(dao, never()).load("2dcf86af-ab0e-47c6-a2c4-0ca187ffb18d");
    }
}