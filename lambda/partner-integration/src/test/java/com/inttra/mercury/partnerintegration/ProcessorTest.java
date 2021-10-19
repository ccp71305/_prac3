package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.partnerintegration.booking.OutboundService;

import org.junit.*;

import org.junit.runner.RunWith;

import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProcessorTest {

    private Processor processor;

    private LambdaLogger lambdaLogger;
    private Context context;
    private static final String CLIENTID = "test_ClientId";
    private static final String CLIENT_SECRET = "test_Client_Secret";
    private static final String SERVICE_URI = "http://localhost";

    private Authorizer authorizer;

    @Before
    public void testProcessorSetUp() throws  Exception{

        lambdaLogger = Mockito.mock(LambdaLogger.class);
        Mockito.doAnswer((Answer<Void>) invocation ->{
            Object arg1 = invocation.getArgument(0);
            System.out.println(arg1);
            return null;
        }).when(lambdaLogger).log(Mockito.anyString());

        context = Mockito.mock(Context.class);
        when(context.getLogger()).thenReturn(lambdaLogger);

        authorizer = Mockito.mock(Authorizer.class);
    }

    @Test
    public void handleRequest() throws Exception {

        // Mockito 3.5 above support mocking static, constructor with auto close outside scope
        // Mockito.whenNew(OutboundService.class).withArguments(authorizer, lambdaLogger).thenReturn(outboundService);
        try(MockedConstruction<OutboundService> outBoundConstruct= Mockito.mockConstruction(OutboundService.class,
                (mock, context) -> {// all new OutboundService() mocked
            when(mock.postPartnerIntegrationSubscriptionRequest(any(), any(), any())).thenReturn(true);})) {


            MockedStatic<Utils> utilsMock= Mockito.mockStatic(Utils.class);
            // mock static method with argument
            utilsMock.when(() -> Utils.getEnv(Mockito.eq("partnerintegrationcompanyid"))).thenReturn("-100");
            utilsMock.when(() -> Utils.newObjectMapper()).thenCallRealMethod();
            utilsMock.when(() -> Utils.toJson(any(), any())).thenCallRealMethod();
            utilsMock.when(() -> Utils.fromJson(any(), Mockito.anyString(), any())).thenCallRealMethod();
            utilsMock.when(() -> Utils.getClientId()).thenReturn(CLIENTID);
            utilsMock.when(() -> Utils.getClientSecret()).thenReturn(CLIENT_SECRET);
            utilsMock.when(() -> Utils.getAuthServiceUri()).thenReturn(SERVICE_URI);

            Assert.assertEquals(Utils.getClientId(), CLIENTID);
            processor = new Processor(authorizer);
            SQSEvent sqsEvent = getSqsEvent();
            System.out.println(new ObjectMapper().writeValueAsString(sqsEvent));

            processor.handleRequest(sqsEvent, context);
        }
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