package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class ProcessorTest {

    private Processor processor;

    private LambdaLogger lambdaLogger;
    private Context context;

    @Before
    public void testProcessorSetUp() {
        processor = new Processor();
        lambdaLogger = Mockito.mock(LambdaLogger.class);
        context = Mockito.mock(Context.class);

        Mockito.doAnswer((Answer) invocation ->{
            Object objOne = invocation.getArgument(0);
            System.out.println(objOne);
            return null;
        }).when(lambdaLogger).log(Mockito.anyString());

        Mockito.when(context.getLogger()).thenReturn(lambdaLogger);

    }

    @Test
    public void handleRequest() throws Exception {
        processor.handleRequest(null, context);
    }
}