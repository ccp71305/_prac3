package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.Body;
import com.amazonaws.services.simpleemail.model.Content;
import com.amazonaws.services.simpleemail.model.Destination;
import com.amazonaws.services.simpleemail.model.Message;
import com.amazonaws.services.simpleemail.model.SendEmailRequest;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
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
import java.util.List;
import java.util.Map;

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

    private RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter;

    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;

    private DeclineEmailVariablesConverter declineEmailVariablesConverter;
    
    private CancelEmailVariablesConverter cancelEmailVariablesConverter;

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
        requestAmendEmailVariablesConverter = spy(new RequestAmendEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        confirmPendingEmailVariablesConverter = spy(new ConfirmPendingEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        declineEmailVariablesConverter = spy(new DeclineEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        cancelEmailVariablesConverter = spy(new CancelEmailVariablesConverter(bookingConfig.getEmailSenderConfig()));
        metadataVariablesConverter = spy(new MetadataVariableConverter());
        outboundEmailSender = spy(new OutboundEmailSender(templateEmailSender,
            requestAmendEmailVariablesConverter,
            confirmPendingEmailVariablesConverter,
            declineEmailVariablesConverter,
            cancelEmailVariablesConverter,
            subjectLineGenerator,
            metadataVariablesConverter,
            emailSenderConfig));

        when(amazonSimpleEmailService.sendEmail(any())).thenReturn(new SendEmailResult().withMessageId("messageId"));
        when(requestAmendEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(confirmPendingEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(declineEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(cancelEmailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(metadataVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@booking-alpha.inttra.com");
        when(emailSenderConfig.getInternalEmails()).thenReturn(Collections.singletonList("pritesh.motipara+spam@inttra.com"));
        when(outboundEmailSender.getStackTrace(any())).thenReturn("Stacktrace Example");
    }

    @Test
    public void testRequestEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Booking Request, IR=null, REV=3, CARR=888999, " +
                    "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                    "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                    "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))
                ));

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(requestContract, null,
            null, Collections.singletonList("xin.wang@inttra.com"), channel,
            null, null, 3);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testPushNotificationRequestEmail() throws Exception {
        String expectedSubject = "Booking Request, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract requestContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        testPushNotificationEmail("expected_request_email.txt"
            , "expected_request_email.html",  expectedSubject
            , requestContract, null, null, 3);
    }

    @Test
    public void testAmendEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_amend_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_amend_email.html");
        SendEmailRequest amend = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Booking Amended, IR=null, REV=2, CARR=888999, " +
                    "SR=NUMBER_234, BPC=999999, PLR=AEDAS, PLD=ADCAN, MT=DP, SH=QATest-Booking-Shipper, " +
                    "BP=QATest-Booking-Booker1"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent)))
            );

        // Send email
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(amendContract, null, null, Collections.singletonList("xin.wang@inttra.com"),
            channel, null, null, 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(amend);
    }

    @Test
    public void testPushNotificationAmendEmail() throws Exception {
        String expectedSubject = "Booking Amended, Shippers Reference Number=NUMBER_234";
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);

        testPushNotificationEmail("expected_amend_email.txt"
            , "expected_amend_email.html",  expectedSubject
            , amendContract, null, EmailReferences.builder().build(), 2);
    }

    @Test
    public void testConfirmEmail() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1", "2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_confirm_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Your Booking Confirmed, IR=16282-161441519-358590514, " +
                    "REV=2, CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, BM=LadingNumber_12345_conf, " +
                    "SID=1, SR=2, FFR=3, BPC=999999, POL=CNSHA, POD=USSAV, VES=CLEVEL, MT=DP, BP=PARTYNAME_6ne1E18nD"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))));

        // Send email
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, null, 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testConfirm1Email() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1", "2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_confirm_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Your Booking Confirmed, IR=16282-161441519-358590514, " +
                    "REV=2, CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, BM=LadingNumber_12345_conf, " +
                    "SID=1, SR=2, FFR=3, BPC=999999, POL=CNSHA, POD=USSAV, VES=CLEVEL, MT=DP, BP=PARTYNAME_6ne1E18nD"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))));

        // Send email
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setSplit(true);
        Split split = new Split();
        split.setComments("c");
        split.setDescription("d");
        List<SplitReason> reasons = new ArrayList<>();
        reasons.add(SplitReason.ContainersRolled);
        split.setSplitReason(reasons);
        confirm.setSplitDetails(split);
        confirm.setOriginalCarrierReferenceNumber("2");
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, "1", 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testPushNotificationConfirmEmail() throws Exception {
        String expectedSubject = "Your Booking Confirmed, Carrier Booking Number=CARRIERREFERENCENUMBER_QGQjpmJMj, Shippers Reference Number=ShipperReferenceNumber_12345_conf, Forwarders Reference Number=Number_12345_conf, INTTRA Reference Number=16282-161441519-358590514";
        ConfirmPendingMessage confirmContract = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        testPushNotificationEmail("expected_confirm_email.txt"
            , "expected_confirm_email.html",  expectedSubject
            , confirmContract, null, emailReferences, 2);
    }

    @Test
    public void testPendingEmail() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_pending_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_pending_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Your Booking in Pending Status, " +
                    "IR=INTTRAREFERENCE_G5tHXHX, REV=2, CARR=888999, " +
                    "BN=CARRIERREFERENCENUMBER_QGQjpmJMj, SID=1, SR=2, FFR=3, " +
                    "BPC=999999, POL=ADORD, POD=ADORD, VES=LNAME, VOY=Byd9hX, MT=DP, BP=PARTYNAME_6ne1E18nD"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))));

        // Send email
        ConfirmPendingMessage pending = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(pending, null, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, null, 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testPushNotificationPendingEmail() throws Exception {
        String expectedSubject = "Your Booking in Pending Status, Carrier Booking Number=CARRIERREFERENCENUMBER_QGQjpmJMj, Shippers Reference Number=2, Forwarders Reference Number=3, INTTRA Reference Number=INTTRAREFERENCE_G5tHXHX";
        ConfirmPendingMessage pendingContract = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);;
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        testPushNotificationEmail("expected_pending_email.txt"
            , "expected_pending_email.html",  expectedSubject
            , pendingContract, null, emailReferences, 2);
    }

    @Test
    public void testDeclineEmail() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1","2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_decline_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_decline_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData(StringUtils.abbreviate("Your Booking Declined, IR=null, REV=2, " +
                    "CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                    "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                    "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", SubjectLineGenerator.MAX_SUBJECT_LENGTH)))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))));

        // Send email
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        DeclineMessage decline = TestSupport.getJsonResource("decline.json", DeclineMessage.class);
        outboundEmailSender.sendSuccessEmail(decline,latestCustomerContract, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, null, 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testPushNotificationDeclineEmail() throws Exception {
        String expectedSubject = "Your Booking Declined, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        DeclineMessage declineContract = TestSupport.getJsonResource("decline.json", DeclineMessage.class);
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        testPushNotificationEmail("expected_decline_email.txt"
            , "expected_decline_email.html",  expectedSubject
            , declineContract, latestCustomerContract, emailReferences, 2);
    }

    @Test
    public void testCancelEmail() throws Exception {
        // expected
        EmailReferences emailReferences = new EmailReferences("1","2", "3");
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_cancel_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_cancel_email.html");
        SendEmailRequest request = new SendEmailRequest()
            .withSource("no-reply@booking-alpha.inttra.com")
            .withDestination(new Destination()
                .withToAddresses(new String[]{"xin.wang@inttra.com"}))
            .withMessage(new Message()
                .withSubject(new Content().withData("Booking Cancelled, IR=null, REV=2, CARR=888999, " +
                    "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                    "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                    "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU"))
                .withBody(new Body()
                    .withHtml(new Content().withData(expectedEmailHtmlContent))
                    .withText(new Content().withData(expectedEmailContent))));

        // Send email
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        CancelMessage decline = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        outboundEmailSender.sendSuccessEmail(decline, latestCustomerContract, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, null, 2);

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testPushNotificationCancelEmail() throws Exception {
        String expectedSubject = "Booking Cancelled, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        CancelMessage cancelContract = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        EmailReferences emailReferences = new EmailReferences("1",
            "2", "3");
        testPushNotificationEmail("expected_cancel_email.txt"
            , "expected_cancel_email.html",  expectedSubject, cancelContract, latestCustomerContract, emailReferences, 2);
    }

    @Test
    public void testInternalError() throws Exception {
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error.txt");

        Map projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "EDIEDIEDIEDI");
        projections.put(MetaData.Projection.MFT_ID, "FTPFTPFTP");
        projections.put(MetaData.Projection.FORMAT_ID, "FORMATID");
        projections.put(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "ICN_2394234");
        projections.put(MetaData.Projection.PICKUP_FILENAME, "edialltheway.edi");

        MetaData metadata = MetaData.builder()
            .rootWorkflowId("rootWorkflowGuid")
                .workflowId("workflowId")
            .fileName("edialltheway.edi")
            .projections(projections).build();

        InternalException exception = new InternalException("Error occurred in processing message");

        outboundEmailSender.sendInternalErrorEmail(confirmPendingMessage, exception,
            metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService).sendEmail(actual.capture());

        SendEmailRequest actualEmail = actual.getValue();

        System.out.println(actualEmail.getMessage().getSubject().getData());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getMessage());
        Assert.assertEquals(actualEmail.getMessage().getBody().getText().getData(), expectedEmailContent);
    }

    @Test
    public void testInternalError_NoContract() throws Exception {

        Map projections = new HashMap();
        projections.put(MetaData.Projection.EDIID, "EDIEDIEDIEDI");
        projections.put(MetaData.Projection.MFT_ID, "FTPFTPFTP");
        projections.put(MetaData.Projection.FORMAT_ID, "FORMATID");
        projections.put(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "ICN_2394234");
        projections.put(MetaData.Projection.PICKUP_FILENAME, "edialltheway.edi");

        MetaData metadata = MetaData.builder()
            .rootWorkflowId("rootWorkflowGuid")
                .workflowId("workflowId")
            .fileName("edialltheway.edi")
            .projections(projections).build();

        InternalException exception = new InternalException("Error occurred in processing message");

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

        InternalException exception = new InternalException("Error occurred in processing message");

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
        projections.put(MetaData.Projection.PICKUP_FILENAME, "edialltheway.edi");

        MetaData metadata = MetaData.builder()
            .rootWorkflowId("rootWorkflowGuid")
                .workflowId("workflowId")
            .fileName("edialltheway.edi")
            .projections(projections).build();

        MultivaluedHashMap<String, String> errorsMap = new MultivaluedHashMap<String, String>();

        errorsMap.add(error.getCode(), error.getMessage());
        errorsMap.add(error1.getCode(), error1.getMessage());

        outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
            Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<SendEmailRequest> actual = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(amazonSimpleEmailService, times(1)).sendEmail(actual.capture());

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

    private void testPushNotificationEmail(String expectedEmailFileName, String expectedEmailHTMLFileName, String expectedSubject, Contract inputContract,
                                           BookingRequestContract latestCustomerContract, EmailReferences emailReferences,
                                           int versionNumber) throws Exception {
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent(expectedEmailFileName);
        String expectedEmailHtmlContent = Strings.isNullOrEmpty(expectedEmailHTMLFileName) ? "" : loadExpectedEmailContent(expectedEmailHTMLFileName);
        SendEmailRequest request = null;
        if(!Strings.isNullOrEmpty(expectedEmailHtmlContent)) {
            request = new SendEmailRequest()
                .withSource("no-reply@booking-alpha.inttra.com")
                .withDestination(new Destination()
                    .withToAddresses(new String[]{"xin.wang@inttra.com"}))
                .withMessage(new Message()
                    .withSubject(new Content().withData(expectedSubject))
                    .withBody(new Body()
                        .withHtml(new Content().withData(expectedEmailHtmlContent))
                        .withText(new Content().withData(expectedEmailContent))
                    ));
        }
        else
        {
            request = new SendEmailRequest()
                .withSource("no-reply@booking-alpha.inttra.com")
                .withDestination(new Destination()
                    .withToAddresses(new String[]{"xin.wang@inttra.com"}))
                .withMessage(new Message()
                    .withSubject(new Content().withData(expectedSubject))
                    .withBody(new Body()
                        .withText(new Content().withData(expectedEmailContent))
                    ));
        }

        outboundEmailSender.sendPushNotificationEmail(inputContract, latestCustomerContract, null,
            Collections.singletonList("xin.wang@inttra.com"), channel, emailReferences, null, versionNumber);
        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }
}
