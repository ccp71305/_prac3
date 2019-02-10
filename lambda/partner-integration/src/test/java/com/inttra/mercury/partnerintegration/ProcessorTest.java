package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.authhelper.model.Token;
import com.inttra.mercury.partnerintegration.booking.OutboundService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Processor.class, Utils.class})
public class ProcessorTest {

    private Processor processor;

    private LambdaLogger lambdaLogger;
    private Context context;
    private static final String CLIENTID = "test_ClientId";
    private static final String CLIENT_SECRET = "test_Client_Secret";
    private static final String SERVICE_URI = "http://localhost";

    private Authorizer authorizer;
    private Token token;
    private OutboundService outboundService;

    @Before
    public void testProcessorSetUp() throws  Exception{
        lambdaLogger = Mockito.mock(LambdaLogger.class);
        context = Mockito.mock(Context.class);
        authorizer = Mockito.mock(Authorizer.class);
        token = new Token();
        token.setAccessToken(UUID.randomUUID().toString());
        token.setTokenType("client_credentials");


        Mockito.doAnswer((Answer) invocation ->{
            Object objOne = invocation.getArgument(0);
            System.out.println(objOne);
            return null;
        }).when(lambdaLogger).log(Mockito.anyString());

        Mockito.when(context.getLogger()).thenReturn(lambdaLogger);
        PowerMockito.mockStatic(Utils.class);
        Mockito.when(authorizer.getToken()).thenReturn(token);
        PowerMockito.when(Utils.getEnv(Mockito.eq("partnerintegrationcompanyid"))).thenReturn("-100");
        PowerMockito.when(Utils.newObjectMapper()).thenCallRealMethod();
        PowerMockito.when(Utils.toJson(any(), any())).thenCallRealMethod();
        PowerMockito.when(Utils.fromJson(any(), Mockito.anyString(), any())).thenCallRealMethod();
        PowerMockito.when(Utils.getClientId()).thenReturn(CLIENTID);
        PowerMockito.when(Utils.getClientSecret()).thenReturn(CLIENT_SECRET);
        PowerMockito.when(Utils.getAuthServiceUri()).thenReturn(SERVICE_URI);

        outboundService = Mockito.mock(OutboundService.class);
        PowerMockito.whenNew(OutboundService.class).withArguments(authorizer, lambdaLogger).thenReturn(outboundService);
        processor = new Processor(authorizer);

    }

    @Test
    public void handleRequest() throws Exception {
        SQSEvent sqsEvent = getSqsEvent();
        ObjectMapper objectMapper = new ObjectMapper();
        System.out.println(objectMapper.writeValueAsString(sqsEvent));
        Mockito.when(outboundService.postPartnerIntegrationSubscriptionRequest(any(), any(), any())).thenReturn(true);
        processor.handleRequest(sqsEvent, context);
        Mockito.verify(outboundService).postPartnerIntegrationSubscriptionRequest(any(), any(), any());

    }

    private SQSEvent getSqsEvent() throws IOException {
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage(TestSupport.getResourceAsString("partnerintegration_request.json"));
        SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
        sqsMessage.setBody(Utils.toJson(Utils.newObjectMapper(), sns));
        SQSEvent sqsEvent = new SQSEvent();
        sqsEvent.setRecords(Collections.singletonList(sqsMessage));
        return sqsEvent;
    }

}