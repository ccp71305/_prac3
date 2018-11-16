package com.inttra.mercury.bouncebackemail;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistService;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Processor.class})
public class ProcessorTest {

  LambdaLogger logger = Mockito.mock(LambdaLogger.class);
  Context context = Mockito.mock(Context.class);
  Processor processor;
  ObjectMapper om;
  BlacklistService blacklistService = mock(BlacklistService.class);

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
      PowerMockito.whenNew(BlacklistService.class).withAnyArguments().thenReturn(blacklistService);
      doCallRealMethod().when(processor).handleRequest(any(SNSEvent.class), any(Context.class));
      when(processor.getBlacklistEmailRequests(any(),any())).thenCallRealMethod();
      String url = "s3://bucketName/" + UUID.randomUUID().toString() + ".json";
      when(processor.uploadToS3(any(), any())).thenReturn(url);
  }

    @Test
    public void handleRequest_PermanentBounce() throws Exception {
        String snsEventStr = TestSupport.getResourceAsString("bounceNotification_permanent.json");
        SNSEvent event = om.readValue(snsEventStr, SNSEvent.class);
        ArgumentCaptor<BlacklistEmail> valueCapture = ArgumentCaptor.forClass(BlacklistEmail.class);
        when(blacklistService.addToBlacklist(valueCapture.capture())).thenReturn(new BlacklistEmail());
        processor.handleRequest(event, context);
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
      SNSEvent event = om.readValue(snsEventStr, SNSEvent.class);
      ArgumentCaptor<BlacklistEmail> valueCapture = ArgumentCaptor.forClass(BlacklistEmail.class);
      when(blacklistService.addToBlacklist(valueCapture.capture())).thenReturn(new BlacklistEmail());
      processor.handleRequest(event, context);
      BlacklistEmail blResult = valueCapture.getValue();
      Assert.assertNotNull(blResult);
      Assert.assertEquals("Katherine.Fugelseth@inttra.com", blResult.getEmailAddress());
      Assert.assertEquals("Bounce", blResult.getType());
      Assert.assertEquals("Transient", blResult.getSubType());
      Assert.assertEquals(true, DateUtils.isSameDay(blResult.getExpiresOn(), Date.from(OffsetDateTime.now().plusDays(1).toInstant())));

  }
}