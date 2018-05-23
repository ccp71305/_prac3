package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.Body;
import com.amazonaws.services.simpleemail.model.Content;
import com.amazonaws.services.simpleemail.model.Destination;
import com.amazonaws.services.simpleemail.model.Message;
import com.amazonaws.services.simpleemail.model.SendEmailRequest;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
public class OutBoundEmailSenderTest {

    private AmazonSimpleEmailService amazonSimpleEmailService;

    private EmailSenderConfig emailSenderConfig;

    private BookingConfig bookingConfig;

    private SimpleEmailSender simpleEmailSender;

    private EmailTemplatesLoader emailTemplatesLoader;

    private TemplateEmailSender templateEmailSender;

    private RequestEmailVariablesConverter requestEmailVariablesConverter;

    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;
    
    private MetadataVariableConverter metadataVariablesConverter;

    private SubjectLineGenerator subjectLineGenerator;

    private OutboundEmailSender outboundEmailSender;

    @Before
    public void setUp() throws Exception {
        amazonSimpleEmailService = mock(AmazonSimpleEmailService.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        emailTemplatesLoader = new EmailTemplatesLoader();
        templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader);
        bookingConfig = new BookingConfig();
        subjectLineGenerator = new SubjectLineGenerator();
        bookingConfig.setEmailSenderConfig(emailSenderConfig);
        requestEmailVariablesConverter = spy(new RequestEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        confirmPendingEmailVariablesConverter = spy(new ConfirmPendingEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        metadataVariablesConverter = spy(new MetadataVariableConverter());
        outboundEmailSender = new OutboundEmailSender(templateEmailSender, requestEmailVariablesConverter,
            confirmPendingEmailVariablesConverter,  subjectLineGenerator, metadataVariablesConverter, emailSenderConfig);

        when(amazonSimpleEmailService.sendEmail(any())).thenReturn(new SendEmailResult().withMessageId("messageId"));
        when(requestEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(confirmPendingEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(metadataVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@booking-alpha.inttra.com");
        when(emailSenderConfig.getInternalEmails()).thenReturn(Collections.singletonList("pritesh.motipara+spam@inttra.com"));

    }

    @Test
    public void testRequestEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email.txt");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Booking Request, IR=null, REV=1, CARR=888999, " +
                    "BPC=999999, PLR=ADSCO, PLD=ADSJL, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU, MT=DP, " +
                    "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, FFR=Number_12345_req"))
                .withBody(new Body().withText(new Content().withData(expectedEmailContent))));

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(requestContract, Collections.singletonList("xin.wang@inttra.com"),
            channel, null);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testConfirmEmail() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email.txt");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Your Booking Confirmed, " +
                    "IR=16282-161441519-358590514, REV=1, CARR=888999, BPC=999999, " +
                    "POL=CNSHA, POD=USSAV, VES=CLEVEL, BP=PARTYNAME_6ne1E18nD, MT=DP, " +
                    "BN=ExportLicenseNumber_12345_conf, BM=LadingNumber_12345_conf, SID=1, " +
                    "SR=2, FFR=3"))
                .withBody(new Body().withText(new Content().withData(expectedEmailContent))));

        // Send email
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, Collections.singletonList("xin.wang@inttra.com"),
            channel, emailReferences);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testInternalError() throws Exception {
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error.txt");

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        Map projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "EDIEDIEDIEDI");
        projections.put(MetaData.Projection.MFT_ID, "FTPFTPFTP");
        projections.put(MetaData.Projection.FORMAT_ID, "FORMATID");
        projections.put(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "ICN_2394234");

        MetaData metadata = MetaData.builder()
                .rootWorkflowId("rootWorkflowGuid")
                .fileName("edialltheway.edi")
                .projections(projections).build();

        InternalException exception;
        try {
            throw new RuntimeException("Random exception.");
        } catch (Exception e) {
            exception = new InternalException("Error occurred in processing message");
        }

        outboundEmailSender.sendInternalErrorEmail(confirmPendingMessage, exception,
                metadata, Format.builder().description("format").build(),
                IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService).sendEmail(actual.capture());

        SendEmailRequest actualEmail = actual.getValue();

        System.out.println(actualEmail.getMessage().getSubject().getData());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getMessage());
        //Assert.assertEquals(actualEmail.getMessage().getBody().getText().getData(), expectedEmailContent);
    }

    @Test
    public void testInternalError_NoContract() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error.txt");

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        Map projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "EDIEDIEDIEDI");
        projections.put(MetaData.Projection.MFT_ID, "FTPFTPFTP");
        projections.put(MetaData.Projection.FORMAT_ID, "FORMATID");
        projections.put(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "ICN_2394234");

        MetaData metadata = MetaData.builder()
                .rootWorkflowId("rootWorkflowGuid")
                .fileName("edialltheway.edi")
                .projections(projections).build();

        InternalException exception;
        try {
            throw new RuntimeException("Random exception.");
        } catch (Exception e) {
            exception = new InternalException("Error occurred in processing message");
        }

        outboundEmailSender.sendInternalErrorEmail(null, exception,
                metadata, Format.builder().description("format").build(),
                IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService).sendEmail(actual.capture());

        SendEmailRequest actualEmail = actual.getValue();
        System.out.println(actualEmail.getMessage().getSubject().getData());

        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getMessage());
    }

    @Test
    public void testInternalError_NoContractMetadata() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error.txt");

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        InternalException exception;
        try {
            throw new RuntimeException("Random exception.");
        } catch (Exception e) {
            exception = new InternalException("Error occurred in processing message");
        }

        outboundEmailSender.sendInternalErrorEmail(null, exception,
                null, Format.builder().description("format").build(),
                IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService).sendEmail(actual.capture());

        SendEmailRequest actualEmail = actual.getValue();

        System.out.println(actualEmail.getMessage());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getMessage());
    }

    @Test
    public void testValidationErrorEmail() throws Exception {
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

        String expectedEmailContent = loadExpectedEmailContent("expected_error_email.txt");

        MessageSupport messages = new MessageSupport("MessageSupportTest");
        messages.newELContext("input", confirmPendingMessage);

        List<ValidationError> errors = new ArrayList<>();

        ValidationError error = ValidationError.builder(messages, "testResolveMessage").build();
        ValidationError error1 = ValidationError.builder(messages, "testQuotedCharacter").build();
        errors.add(error);
        errors.add(error1);

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        ValidationContext context = new ValidationContext(actor, null, null, null, Channel.WEB);

        error.calcMessage(confirmPendingMessage, context);
        error1.calcMessage(confirmPendingMessage, context);

        Map projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "EDIEDIEDIEDI");
        projections.put(MetaData.Projection.MFT_ID, "FTPFTPFTP");
        projections.put(MetaData.Projection.FORMAT_ID, "FORMATID");
        projections.put(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "ICN_2394234");

        MetaData metadata = MetaData.builder()
            .rootWorkflowId("rootWorkflowGuid")
            .fileName("edialltheway.edi")
            .projections(projections).build();

        MultivaluedHashMap<String, String> errorsMap = new MultivaluedHashMap<String, String>();

        errorsMap.add(error.getCode(), error.getMessage());
        errorsMap.add(error1.getCode(), error1.getMessage());

        outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
        Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
        IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService, times(2)).sendEmail(actual.capture());

        List<SendEmailRequest> emails = actual.getAllValues();

        SendEmailRequest actualEmail = emails.get(0);

        log.debug("Actual Email: " + actualEmail.getMessage());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getMessage());

        System.out.println("index: " + StringUtils.difference(actualEmail.getMessage().getBody().getText().getData(), expectedEmailContent));
        
        Assert.assertEquals(actualEmail.getMessage().getBody().getText().getData(), expectedEmailContent);
    }

    private String loadExpectedEmailContent(String fileName) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            log.error("Unable to find template {}", e);
            throw e;
        }
    }
}
