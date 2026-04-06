package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.common.event.DummyEventPublisher;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class TransformerServiceTest {

    @Test
    public void testSendToTransformer() throws Exception {

        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        bookingRequestContract.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_"));

        List<Subscription> subscriptionList = OutboundSupport.getStubbedSubscription();
        List<Action> tranformerActions =
                subscriptionList
                        .stream()
                        .map(Subscription::getActions)
                        .flatMap(Collection::stream)
                        .filter(action -> action.getActionType().equals(ActionType.EDI))
                        .collect(Collectors.toList());

        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setS3WorkSpaceLocation(TestSupport.genRandomString("S3_BUCKET_"));
        appianWayConfig.setTransformerSQSUrl(TestSupport.genRandomString("SQS_URL_"));

        SQSClient sqsClient = Mockito.mock(SQSClient.class);
        S3WorkspaceService s3Service = Mockito.mock(S3WorkspaceService.class);
        IntegrationProfileFormatService ipfService = Mockito.mock(IntegrationProfileFormatService.class);
        PutObjectResult putObjectResult = new PutObjectResult();
        SendMessageResult sendMessageResult = new SendMessageResult();

        Mockito.when(s3Service.putObject(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(putObjectResult);
        Mockito.doNothing().when(sqsClient).sendMessage(Mockito.anyString(), Mockito.anyString());

        EventGenerator eventGenerator = new EventGenerator();
        EventLogger eventLogger = new EventLogger(new DummyEventPublisher(), eventGenerator, appianWayConfig );
        MetaData metaData = eventLogger.buildInitialMetaData();

        Event event = eventGenerator.getStartRunEvent(metaData, "runid", Json.toJsonString(metaData.getProjections()), "booking", "booking-inbound" );

        WatermillConfig watermillConfig = new WatermillConfig();
        TransformerService transformerService = new TransformerService(appianWayConfig, sqsClient, s3Service, ipfService,watermillConfig);
        String contextCode = "requestBooking";
        transformerService.sendToTransformer(bookingRequestContract, tranformerActions, metaData, event, new HashMap<>(), bookingRequestContract.getBookingStateValue(), false, "subscriptionId");

        Mockito.verify(sqsClient).sendMessage(Mockito.anyString(), Mockito.anyString());
        Mockito.verify(s3Service).putObject(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
        Mockito.verifyNoMoreInteractions(sqsClient);
        Mockito.verifyNoMoreInteractions(s3Service);
    }
}