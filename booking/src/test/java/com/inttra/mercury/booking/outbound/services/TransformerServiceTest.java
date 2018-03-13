package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.util.AWSSupport;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.mockito.Mockito;
import org.testng.annotations.Test;

public class TransformerServiceTest {

  @Test
  public void testSendToTransformer() throws Exception {

      BookingRequestContract bookingRequestContract = new BookingRequestContract();
      bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
      bookingRequestContract.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_"));

      List<Subscription> subscriptionList = OutboundSupport.getStubbedSubscription();
      List<SubscriptionAction> tranformerActions =
          subscriptionList
              .stream()
              .map(Subscription::getActions)
              .flatMap(Collection::stream)
              .filter(action -> action.getTargetType().equalsIgnoreCase("IntegrationProfileFormat"))
              .collect(Collectors.toList());

      BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
      AppianWayConfig appianWayConfig = new AppianWayConfig();
      appianWayConfig.setS3WorkSpaceLocation(TestSupport.genRandomString("S3_BUCKET_"));
      appianWayConfig.setTransformerSQSUrl(TestSupport.genRandomString("SQS_URL_"));
      Mockito.when(bookingConfig.getAppianWayConfig()).thenReturn(appianWayConfig);

      SQSClient sqsClient = Mockito.mock(SQSClient.class);
      S3WorkspaceService s3Service = Mockito.mock(S3WorkspaceService.class);
      PutObjectResult putObjectResult = new PutObjectResult();
      SendMessageResult sendMessageResult = new SendMessageResult();

      Mockito.when(s3Service.putObject(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
          .thenReturn(putObjectResult);
      Mockito.doNothing().when(sqsClient).sendMessage(Mockito.anyString(), Mockito.anyString());

      TransformerService transformerService = new TransformerService(bookingConfig, sqsClient, s3Service);
      String contextCode = "requestBooking";
      transformerService.sendToTransformer(bookingRequestContract, tranformerActions,contextCode);

      Mockito.verify(sqsClient).sendMessage(Mockito.anyString(), Mockito.anyString());
      Mockito.verify(s3Service).putObject(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
      Mockito.verifyNoMoreInteractions(sqsClient);
      Mockito.verifyNoMoreInteractions(s3Service);
  }
}