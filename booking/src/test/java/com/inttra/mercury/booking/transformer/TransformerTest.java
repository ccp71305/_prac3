package com.inttra.mercury.booking.transformer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.shared.event.EventLogger;
import com.inttra.mercury.shared.event.RandomGenerator;
import com.inttra.mercury.shared.messaging.SQSClient;
import com.inttra.mercury.shared.task.MetaData;
import com.inttra.mercury.shared.workspace.WorkspaceService;
import com.inttra.mercury.structuralvalidator.common.structuralvalidation.StructuralValidator;
import com.inttra.mercury.transformer.config.ContextConfig;
import com.inttra.mercury.transformer.config.TransformerConfiguration;
import com.inttra.mercury.transformer.task.StructuralValidationFAProcessor;
import com.inttra.mercury.transformer.task.TransformationParams;
import com.inttra.mercury.transformer.task.TransformationParamsProvider;
import com.inttra.mercury.transformer.task.TransformerErrorHandler;
import com.inttra.mercury.transformer.task.TransformerTask;
import com.inttra.mercury.transformer.transformer.TransformationProcessor;
import com.inttra.mercury.util.JsonSupport;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.time.Clock;

import org.joda.time.DateTime;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransformerTest {

    private static final String TRANSFORMER_QUEUE = "transformerPickupQueueUrl";
    private static final String ENRICHMENT_QUEUE = "enrichmentQueueUrl";
    private static final String ERROR_QUEUE = "errorQueueUrl";
    private static final String COMPONENT_NAME = "transformer";

    private SQSClient sqsClientMock;
    private EventLogger eventLoggerMock;
    private TransformerErrorHandler transformerErrorHandlerMock;
    private StructuralValidationFAProcessor structuralValidationFAProcessor;
    private RandomGenerator randomGeneratorMock;
    private TransformationParamsProvider paramsResolver;
    private StructuralValidator structuralValidatorHelperMock;
    private TransformationProcessor transformationProcessor;
    private WorkspaceService workspaceServiceMock;
    private TransformerConfiguration configurationMock;
    private Message messageMock;
    private ContextConfig contextConfig;

    private TransformerTask transformerTask;

    @BeforeMethod
    public void testMap() {

        sqsClientMock = Mockito.mock(SQSClient.class);
        eventLoggerMock = Mockito.mock(EventLogger.class);
        transformerErrorHandlerMock = Mockito.mock(TransformerErrorHandler.class);
        structuralValidationFAProcessor = Mockito.mock(StructuralValidationFAProcessor.class);
        randomGeneratorMock = Mockito.mock(RandomGenerator.class);
        paramsResolver = Mockito.mock(TransformationParamsProvider.class);
        structuralValidatorHelperMock = Mockito.mock(StructuralValidator.class);
        workspaceServiceMock = Mockito.mock(WorkspaceService.class);
        configurationMock = Mockito.mock(TransformerConfiguration.class);
        messageMock = Mockito.mock(Message.class);

        contextConfig = new ContextConfig();
        contextConfig.setSuccessQueue(ENRICHMENT_QUEUE);
        contextConfig.setErrorQueue(ERROR_QUEUE);

        transformationProcessor = new TransformationProcessor(null);

        given(configurationMock.getComponentName()).willReturn(COMPONENT_NAME);
        transformerTask = new TransformerTask(transformationProcessor, workspaceServiceMock,
            configurationMock, sqsClientMock, eventLoggerMock, transformerErrorHandlerMock,
            paramsResolver, structuralValidationFAProcessor, randomGeneratorMock, Clock.systemUTC());
    }

    @Test(enabled=false)
    public void testCanonicalToIFTMBF() throws Exception {
        String tranformName = "JSON_to_IFTMBF";
        String sqsRequestMessage = TestSupport.getResourceAsString("transformer/IFTMBF_OUT_Sqs_message.json");
        String inputJson = TestSupport.getResourceAsString("request.json");
        String supplimentJson = TestSupport.getResourceAsString("transformer/IFTMBF_OUT_Suppliment.json");;
        String outputEDI = TestSupport.getResourceAsString("transformer/IFTMBF_OUT_EDI.txt");

        ArgumentCaptor<byte[]> transformResultCaptor = ArgumentCaptor.forClass(byte[].class);
        String[] inputMessages = {supplimentJson, inputJson};
        TransformationParams transformationParams = getTransformationParam(tranformName, inputMessages);

        when(messageMock.getBody()).thenReturn(sqsRequestMessage);
        when(paramsResolver.get(any(MetaData.class))).thenReturn(transformationParams);
        when(workspaceServiceMock.putObject(anyString(), anyString(), transformResultCaptor.capture())).thenReturn(null);

        // replace Datetime
        outputEDI = String.format(outputEDI, DateTime.now().toString("yyMMdd"), DateTime.now().toString("HHmm"));
        byte[] outputEDIByteArr = outputEDI.getBytes(Charset.forName("ISO-8859-1"));
        transformerTask.process(messageMock, TRANSFORMER_QUEUE);
        System.out.println(transformResultCaptor.getValue());
        
        Assert.assertEquals(transformResultCaptor.getValue(), outputEDIByteArr);
        

    }

    private String convertToString(byte[] data, Charset charset) throws Exception {
        return charset.decode(ByteBuffer.wrap(data)).toString();
    }

    private TransformationParams getTransformationParam(String transformMapName, String[] inputMessages) throws Exception {
        return TransformationParams.builder()
            .bucket(TestSupport.genRandomString("BUCKET_"))
            .inFileName(TestSupport.genRandomString("IN_FILE"))
            .outFileName(TestSupport.genRandomString("OUT_FILE"))
            .transformName(transformMapName)
            .structuralMapName(transformMapName + "_STRUCT")
            .structuralValidationEnabled(false)
            .contextConfig(contextConfig)
            .supplementFileName("SUPP_FILE_")
            .transformContent(inputMessages)
            .build();
    }

    @Test
    public void testSimpleParse() throws Exception {
    	String resource = "transformer/IFTMBF_D99B_IN_V1/request.txt";
        String transformerName = "IFTMBF_D99B_IN_V1";
        String inputEdi = TestSupport.getResourceAsString(resource, Charset.forName("ISO-8859-1"));
    	String outputJson = transformationProcessor.transform(transformerName, new String[] { inputEdi } );
    	Assert.assertNotNull(outputJson);
    	Assert.assertNotNull(outputJson.length() > 0);
    	BookingRequestContract request = JsonSupport.OBJECT_MAPPER.readValue(outputJson, BookingRequestContract.class);
    	Assert.assertNotNull(request);
    	
    	BookingRequestContract contract = TestSupport.getEdiContractResource(resource, BookingRequestContract.class);
    	Assert.assertNotNull(contract);
    	Assert.assertEquals(contract, request);
    }
}
