package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.TransformerRouterConfig;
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

public class TransformerRouterServiceTest {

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
      TransformerRouterConfig transformerRouterConfig = new TransformerRouterConfig();
      transformerRouterConfig.setS3BucketName(TestSupport.genRandomString("S3_BUCKET_"));
      transformerRouterConfig.setSqsUrl(TestSupport.genRandomString("SQS_URL_"));
      Mockito.when(bookingConfig.getTransformerRouterConfig()).thenReturn(transformerRouterConfig);

      AWSSupport awsSupport = Mockito.mock(AWSSupport.class);
      PutObjectResult putObjectResult = new PutObjectResult();
      SendMessageResult sendMessageResult = new SendMessageResult();

      Mockito.when(
          awsSupport.putObjectToS3(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
          .thenReturn(putObjectResult);
      Mockito.when(awsSupport.sendMessageToSQS(Mockito.anyString(), Mockito.anyString()))
          .thenReturn(sendMessageResult);

      TransformerRouterService transformerRouterService =
          new TransformerRouterService(bookingConfig, awsSupport);
      transformerRouterService.sendToTransformer(bookingRequestContract, tranformerActions);

      Mockito.verify(awsSupport).sendMessageToSQS(Mockito.anyString(), Mockito.anyString());
      Mockito.verify(awsSupport)
          .putObjectToS3(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
      Mockito.verifyNoMoreInteractions(awsSupport);
  }
}