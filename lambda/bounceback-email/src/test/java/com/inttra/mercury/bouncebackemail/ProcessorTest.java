package com.inttra.mercury.bouncebackemail;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistService;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import java.util.Date;
import java.util.UUID;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

public class ProcessorTest {

  LambdaLogger logger = Mockito.mock(LambdaLogger.class);
  Context context = Mockito.mock(Context.class);
  Processor processor;
  ObjectMapper om;

  @Before
  public void setUp() throws Exception {
      processor = mock(Processor.class);
      om = new ObjectMapper();
      when(context.getLogger()).thenReturn(logger);
      doAnswer((Answer) invocation ->{
          Object arg0 = invocation.getArgument(0);
          System.out.println(arg0);
          return null;
      }).when(logger).log(Mockito.anyString());
      doCallRealMethod().when(processor).handleRequest(any(SNSEvent.class), any(Context.class));
      when(processor.getBlacklistEmailRequests(any(),any())).thenCallRealMethod();
      String url = "s3://bucketName/" + UUID.randomUUID().toString() + ".json";
      when(processor.uploadToS3(any(), any())).thenReturn(url);
  }

    @Test
    public void handleRequest_PermanentBounce() throws Exception {
        String snsEventStr = TestSupport.getResourceAsString("bounceNotification_permanent.json");
        ArgumentCaptor<BlacklistEmail> valueCapture = getBlacklistEmailArgumentCaptor(snsEventStr);
        BlacklistEmail blResult = valueCapture.getValue();
        Assert.assertNotNull(blResult);
        Assert.assertEquals("Katherine.Fugelseth@inttra.com", blResult.getEmailAddress());
        Assert.assertEquals("Bounce", blResult.getType());
        Assert.assertEquals("Permanent", blResult.getSubType());
        Assert.assertEquals(true, DateUtils.isSameDay(blResult.getExpiresOn(), new Date(Long.MAX_VALUE)));

    }
  @Test
  public void handleRequest_transientBounce() throws Exception {
      String snsEventStr = TestSupport.getResourceAsString("bounceNotification_transient.json");
      ArgumentCaptor<BlacklistEmail> valueCapture = getBlacklistEmailArgumentCaptor(snsEventStr);
      Assert.assertTrue(valueCapture.getAllValues().isEmpty());
  }

  @Test
  public void handleRequest_undeterminedBounce() throws Exception {
      String snsEventStr = TestSupport.getResourceAsString("bounceNotification_undetermined.json");
      ArgumentCaptor<BlacklistEmail> valueCapture = getBlacklistEmailArgumentCaptor(snsEventStr);
      Assert.assertTrue(valueCapture.getAllValues().isEmpty());
  }

  private ArgumentCaptor<BlacklistEmail> getBlacklistEmailArgumentCaptor(String snsEventStr) throws Exception {
      ArgumentCaptor<BlacklistEmail> valueCapture = ArgumentCaptor.forClass(BlacklistEmail.class);
      SNSEvent event = om.readValue(snsEventStr, SNSEvent.class);
      try(MockedConstruction<BlacklistService> mocked =
                  mockConstruction(BlacklistService.class, (mock, context)-> {
                      when(mock.addToBlacklist(valueCapture.capture())).thenReturn(new BlacklistEmail());
                  })){
          processor.handleRequest(event, context);
          return valueCapture;
      }
    }
}