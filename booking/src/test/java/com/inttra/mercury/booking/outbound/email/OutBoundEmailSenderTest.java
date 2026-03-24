package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.email.converter.CancelEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.ConfirmPendingEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.DeclineReplaceEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.MetadataVariableConverter;
import com.inttra.mercury.booking.outbound.email.converter.RequestAmendEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.subject.ErrorEmailSubjectGenerator;
import com.inttra.mercury.booking.outbound.email.subject.SuccessSubjectGenerator;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.outbound.services.SupplementationUtil;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.RawEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.email.service.RawEmailSender.REMOVE_NESTED_EMAIL_TAG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

    private RawEmailSender rawEmailSender;

    private EmailTemplatesLoader emailTemplatesLoader;

    private TemplateEmailSender templateEmailSender;

    private RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter;

    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;

    private DeclineReplaceEmailVariablesConverter declineReplaceEmailVariablesConverter;
    
    private CancelEmailVariablesConverter cancelEmailVariablesConverter;

    private MetadataVariableConverter metadataVariablesConverter;

    private SuccessSubjectGenerator successSubjectGenerator;

    private ErrorEmailSubjectGenerator errorEmailSubjectGenerator;

    private OutboundEmailSender outboundEmailSender;
    @BeforeEach
    public void setUp() throws Exception {
        amazonSimpleEmailService = mock(AmazonSimpleEmailService.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        rawEmailSender = mock(RawEmailSender.class);
        emailTemplatesLoader = new EmailTemplatesLoader();
        templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, rawEmailSender, emailTemplatesLoader);
        bookingConfig = new BookingConfig();
        successSubjectGenerator = new SuccessSubjectGenerator();
        errorEmailSubjectGenerator = new ErrorEmailSubjectGenerator();
        bookingConfig.setEmailSenderConfig(emailSenderConfig);
        Clock clock = Clock.fixed(OffsetDateTime.parse("2019-04-20T20:03:00Z").toInstant(), ZoneOffset.UTC.normalized());
        requestAmendEmailVariablesConverter = spy(new RequestAmendEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        confirmPendingEmailVariablesConverter = spy(new ConfirmPendingEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        declineReplaceEmailVariablesConverter = spy(new DeclineReplaceEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        cancelEmailVariablesConverter = spy(new CancelEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        metadataVariablesConverter = spy(new MetadataVariableConverter(clock, mock(S3WorkspaceService.class)));
        outboundEmailSender = spy(new OutboundEmailSender(templateEmailSender,
            requestAmendEmailVariablesConverter,
            confirmPendingEmailVariablesConverter,
            declineReplaceEmailVariablesConverter,
            cancelEmailVariablesConverter,
            successSubjectGenerator,
            errorEmailSubjectGenerator,
            metadataVariablesConverter,
            emailSenderConfig));

        when(amazonSimpleEmailService.sendEmail(any())).thenReturn(new SendEmailResult().withMessageId("messageId"));
        when(amazonSimpleEmailService.sendRawEmail(any())).thenReturn(new SendRawEmailResult().withMessageId("messageId"));
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@booking-alpha.inttra.com");
        when(emailSenderConfig.getInternalEmails()).thenReturn(Collections.singletonList("pritesh.motipara+spam@inttra.com"));
        when(outboundEmailSender.getStackTrace(any())).thenReturn("Stacktrace Example");
    }
    
    @Test
    public void test_RawEmailSender_send_email_has_some_failure()  {
        when(amazonSimpleEmailService.sendRawEmail(any())).thenThrow(new RuntimeException("something went wrong"));
        RawEmailSender emailSender = new RawEmailSender(amazonSimpleEmailService);
        
        EmailSendResult result = emailSender.sendEmail(
                getTestEmailContent(),
                getTestVarsForSendEmail());
        
        assertThat(result).isNotNull();
        assertThat(result.getException()).isNotNull();
        assertThat(result.getException()).hasSameClassAs(new RuntimeException());
    }
    
    @Test
    public void test_RawEmailSender_sendEmail_success() {
        RawEmailSender emailSender = new RawEmailSender(amazonSimpleEmailService);
        // amazonSimpleEmailService is mocked to return SendEmailResult().withMessageId("messageId")
        EmailSendResult result = emailSender.sendEmail(
                getTestEmailContent(),
                getTestVarsForSendEmail());
        assertThat(result).isNotNull();
        assertThat(result.getException()).isNull(); // no errors
        assertThat(result.getMessageId()).isEqualTo("messageId");
    }
    
    private EmailContent getTestEmailContent(){
        String expectedEmailHtmlContent = "some-html-content";
        String expectedEmailContent = "some-content";
        return new EmailContent(
                new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com",
                "Booking Request",
                expectedEmailHtmlContent,
                expectedEmailContent);
    }
    
    private Map<String, Object> getTestVarsForSendEmail(){
        Map<String,Object> vars = new HashMap<String,Object>();
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference","1234");
        vars.put("Subject", "test-rawemailsender-sendemail");
        return vars;
    }
    
    @Test
    public void testHandleBarsTemplateEmailSender_sendFails() {
        Channel channel = Channel.WEB;
        Map<String,Object> vars = new HashMap<String,Object>();
        BookingRequestContract requestAmend = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        vars = requestAmendEmailVariablesConverter.convert(requestAmend,channel,3,Collections.emptyList(),true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestAmend.getInttraReference());
    
        rawEmailSender = new RawEmailSender(amazonSimpleEmailService);
        templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, rawEmailSender, emailTemplatesLoader);
    
        when(amazonSimpleEmailService.sendRawEmail(any())).thenThrow(new RuntimeException("something went wrong"));
    
        List<String> recipients = Arrays.asList("arijit.kundu@e2open.com","xin.wang@inttra.com");
        EmailResultCollector<EmailSendResult> collector = templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
        
        List<EmailSendResult> result = collector.getFailedEmailList();
        assertThat(result).isNotNull();
        EmailSendResult obj = result.get(0);
	
	    // some exception happened and email was not sent
        assertThat(obj.getException()).isNotNull();
	
	    // Email address list returned is captured and propagated
        assertThat(obj.getEmailAddress()).isEqualTo(StringUtils.join(recipients, ","));
    }

    @Test
    public void testRequestEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email.html");
        Map<String,Object> vars = new HashMap<String,Object>();

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG,false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
               "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
               "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
               "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testRequestSuccessEmailWithWarnings() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_with_warnings.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_with_warnings.html");
        Map<String,Object> vars = new HashMap<String,Object>();

        // Send email
        
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        MessageSupport messages = new MessageSupport("MessageSupportTest");
        messages.newELContext("input", requestContract);

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        ValidationContext validationContext = new ValidationContext(actor, null, null, null, null, Channel.WEB, null, null, null);
        List<ValidationError> errors = new ArrayList<>();
        ValidationError error = ValidationError.builder(messages, "testResolveMessage").validationType("warning").build();
        ValidationError error1 = ValidationError.builder(messages, "testQuotedCharacter").validationType("warning").build();
        error.calcMessage(requestContract, validationContext);
        error1.calcMessage(requestContract, validationContext);
        errors.add(error);
        errors.add(error1);
        validationContext.addAllValidationError(errors);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(validationContext.getValidationErrors())
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        MultivaluedHashMap<String, String> warningMap = new MultivaluedHashMap<>();//extractErrorsOrWarnings(errorMap, ValidationTypeForEmail.warningOnly);
        warningMap.add(error.getKey(), error.getMessage());
        warningMap.add(error1.getKey(), error1.getMessage());
        vars.put("ValidationWarnings", warningMap);
        vars.put("warningsExist", "warning");
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
                "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testRequestReeferEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_reefer_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_reefer_email.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_reefer.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Hazmat Booking Request, IR=null, REV=3, CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_e...", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testPushNotificationRequestEmail() throws Exception {
        String expectedSubject = "Booking Request, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);

        testPushNotificationEmail("expected_push_email.txt"
            , "expected_push_email.html",  expectedSubject
            , requestContract, null, 3);
    }

    @Test
    public void testAmendEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_amend_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_amend_email.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(amendContract, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(amendContract, channel, 2, Collections.emptyList(),true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",amendContract.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
            "no-reply@booking-alpha.inttra.com", "Booking Amended, IR=null, REV=2, " +
            "CARR=888999, SR=NUMBER_234, BPC=999999, PLR=AEDAS, PLD=ADCAN, MT=DP, SH=QATest-Booking-Shipper, " +
            "BP=QATest-Booking-Booker1", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testPushNotificationAmendEmail() throws Exception {
        String expectedSubject = "Booking Amended, Shippers Reference Number=NUMBER_234";
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);

        testPushNotificationEmail("expected_amend_email.txt"
            , "expected_amend_email.html",  expectedSubject
            , amendContract, null, 2);
    }

    @Test
    public void testConfirmEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_confirm_email.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars;

        vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2,true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",confirm.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);

        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Your Booking Confirmed, IR=16282-161441519-358590514, REV=2, " +
            "CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, BM=LadingNumber_12345_conf, SID=ShipmentId1, SR=ShipperReferenceNumber_12345_conf, " +
            "FFR=Number_12345_conf, BPC=999999, POL=CNSHA, POD=USSAV, VE...",
            expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testConfirmEmailWithHouseBillOfLadingNumber() throws Exception {
        // expected
        ArgumentCaptor<EmailContent> emailContent = ArgumentCaptor.forClass(EmailContent.class);

        Channel channel = Channel.EDI;
        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm_house_bill.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        // verify
        verify(rawEmailSender, times(1)).sendEmail(emailContent.capture(),any());
        String actualHtml = emailContent.getValue().getContentHtml();
        Assert.assertTrue(actualHtml.contains("HOUSE BILL OF LADING NUMBER(S)"));
        Assert.assertTrue(actualHtml.contains("housebillnumber123"));

        String actualText = emailContent.getValue().getContentHtml();
        Assert.assertTrue(actualText.contains("HOUSE BILL OF LADING NUMBER(S)"));
        Assert.assertTrue(actualText.contains("housebillnumber123"));

        confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        EmailContext emailcontext1 = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"),emailcontext1);
        verify(rawEmailSender, times(2)).sendEmail(emailContent.capture(),any());
        actualHtml = emailContent.getValue().getContentHtml();
        Assert.assertFalse(actualHtml.contains("HOUSE BILL OF LADING NUMBER(S)"));
        Assert.assertFalse(actualHtml.contains("housebillnumber123"));

        actualText = emailContent.getValue().getContentHtml();
        Assert.assertFalse(actualText.contains("HOUSE BILL OF LADING NUMBER(S)"));
        Assert.assertFalse(actualText.contains("housebillnumber123"));
    }

    @Test
    public void testEmailForRequestedNumberOfSeaWayBill() {
        ArgumentCaptor<EmailContent> emailContent = ArgumentCaptor.forClass(EmailContent.class);
        Channel channel = Channel.EDI;
        BookingRequestContract request = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        request.setNumberOfSeaWayBills("9223372036854775807");
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(request, null, null, Collections.singletonList("testuser@e2open.com"),
            emailcontext);
        verify(rawEmailSender, times(1)).sendEmail(emailContent.capture(), any());
        
        String actualHtml = emailContent.getValue().getContentHtml();
        assertThat(actualHtml.contains("REQUESTED COUNT OF B/L NUMBERS")).isTrue();
        assertThat(actualHtml.contains(String.valueOf(Long.MAX_VALUE))).isTrue();
        
        String actualText = emailContent.getValue().getContentText();
        assertThat(actualText.contains("Requested Count of B/L Numbers: "+Long.MAX_VALUE)).isTrue();
        
        // reset the numberOfSeaWayBill attribute in request message
        request.setNumberOfSeaWayBills(null);
        EmailContext emailcontext1 = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(request, null, null, Collections.singletonList("testuser@e2open.com"),
            emailcontext1);
        verify(rawEmailSender, times(2)).sendEmail(emailContent.capture(), any());
    
        actualHtml = emailContent.getValue().getContentHtml();
        assertThat(actualHtml.contains("REQUESTED COUNT OF B/L NUMBERS")).isTrue(); // only label no value 
        assertThat(actualHtml.contains(String.valueOf(Long.MAX_VALUE))).isFalse();
    
        actualText = emailContent.getValue().getContentText();
        assertThat(actualText.contains("Requested Count of B/L Numbers: "+Long.MAX_VALUE)).isFalse();
    }
    
    @Test
    @Disabled
    public void testSplitConfirmEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_split_confirm_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_split_confirm_email.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("split.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars = new HashMap<String,Object>();
        vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2,true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));

        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",confirm.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        		"no-reply@booking-alpha.inttra.com", "Your Split Booking Confirmed, " +
            "IR=133478191894533, REV=2, CARR=888999, BN=BN-Split0822, SR=Reference numberReferencenumberAN35, " +
            "FFR=Freight forwarders reference numbe, BPC=999999, POL=BSBIM, POD=AUCUY, " +
            "VES=VE20-1, VOY=VO20-1, MT=DD, SH=Ship, BP=Migration...",
            expectedEmailHtmlContent, expectedEmailContent),vars);

    }

    @Test
    public void testPushNotificationConfirmEmail() throws Exception {
        String expectedSubject = "Your Booking Confirmed, Carrier Booking Number=CARRIERREFERENCENUMBER_QGQjpmJMj, Shippers Reference Number=ShipperReferenceNumber_12345_conf, Forwarders Reference Number=Number_12345_conf, Inttra Reference Number=16282-161441519-358590514";
        ConfirmPendingMessage confirmContract = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        testPushNotificationEmail("expected_confirm_email.txt"
            , "expected_confirm_email.html",  expectedSubject
            , confirmContract, null, 2);
    }

    @Test
    public void testPendingEmail() throws Exception {
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_pending_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_pending_email.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        ConfirmPendingMessage pending = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(pending, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars = new HashMap<String,Object>();
        vars = confirmPendingEmailVariablesConverter.convert(pending, channel, null, 2,true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));

        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",pending.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);

        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Your Booking in Pending Status, " +
            "IR=INTTRAREFERENCE_G5tHXHX, REV=2, CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, " +
            "BPC=999999, POL=ADORD, POD=ADORD, VES=LNAME, VOY=Byd9hX, MT=DP, BP=PARTYNAME_6ne1E18nD",
            expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testPushNotificationPendingEmail() throws Exception {

        String expectedSubject = "Your Booking in Pending Status, Carrier Booking Number=CARRIERREFERENCENUMBER_QGQjpmJMj, Inttra Reference Number=INTTRAREFERENCE_G5tHXHX";
        ConfirmPendingMessage pendingContract = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);;
        testPushNotificationEmail("expected_pending_email.txt"
            , "expected_pending_email.html",  expectedSubject
            , pendingContract, null, 2);
    }

    @Test
    public void testDeclineEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_decline_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_decline_email.html");

        // Send email
        String inttraRef = "inttraRef";
        BookingRequestContract request = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        DeclineReplaceMessage decline = TestSupport.getJsonResource("decline.json", DeclineReplaceMessage.class);
        request.setInttraReference(inttraRef);
        decline.setInttraReference(inttraRef);
        Booking booking = new Booking();
        BookingDetail detail0 = new BookingDetail("bookingId1", inttraRef, request, new Date());
        detail0.setState(request.getBookingState());
        TransactionParty booker = request.getParty(PartyRole.Booker);
        detail0.setEnrichedAttributes(EnrichedAttributes.builder().transactionPartyList(Collections.singletonList(booker)).build());
        BookingDetail detail1 = new BookingDetail("bookingId2", inttraRef, request, new Date());
        detail1.setState(decline.getBookingState());
        booking.addDetail(detail0);
        booking.addDetail(detail1);
        SupplementationUtil.supplementOutboundContract(decline, booking);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(decline, request, null,
				Collections.singletonList("xin.wang@inttra.com"),emailcontext);

        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Your Booking Declined, IR=inttraRef, REV=2, " +
            "CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
            "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
            "SH=PARTYNAME_eXVJEU, BP=PARTYNA...",
            expectedEmailHtmlContent, expectedEmailContent)),any(Map.class));

    }

    @Test
    public void testPushNotificationDeclineEmail() throws Exception {
        // Expected
        String expectedSubject = "Your Booking Declined, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req, Inttra Reference Number=inttraRef";
        String expectedEmailContent = loadExpectedEmailContent("expected_decline_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_decline_email.html");

        // Send email
        String inttraRef = "inttraRef";
        BookingRequestContract request = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        DeclineReplaceMessage decline = TestSupport.getJsonResource("decline.json", DeclineReplaceMessage.class);
        request.setInttraReference(inttraRef);
        decline.setInttraReference(inttraRef);
        Booking booking = new Booking();
        BookingDetail detail0 = new BookingDetail("bookingId1", inttraRef, request, new Date());
        detail0.setState(request.getBookingState());
        TransactionParty booker = request.getParty(PartyRole.Booker);
        detail0.setEnrichedAttributes(EnrichedAttributes.builder().transactionPartyList(Collections.singletonList(booker)).build());
        BookingDetail detail1 = new BookingDetail("bookingId2", inttraRef, request, new Date());
        detail1.setState(decline.getBookingState());
        booking.addDetail(detail0);
        booking.addDetail(detail1);
        SupplementationUtil.supplementOutboundContract(decline, booking);
        EmailContext emailContext = EmailContext.builder()
                .channel(Channel.WEB)
                .originalInttraReferenceNumber(null)
                .bookingVersionNumber(2)
                .errors(null)
                .build();
        outboundEmailSender.sendPushNotificationEmail(decline, request,
                null,
                Collections.singletonList("xin.wang@inttra.com"),
               emailContext);
        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"}, "no-reply@booking-alpha.inttra.com", expectedSubject, expectedEmailHtmlContent, expectedEmailContent)),any(Map.class));
    }

    @Test
    public void testCancelEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_cancel_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_cancel_email.html");

        // Send email
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        CancelMessage decline = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(decline, latestCustomerContract, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);



        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Booking Cancelled, IR=null, REV=2, CARR=888999, " +
              "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
              "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
              "SH=PARTYNAME_eXVJEU, BP=QATest-Booking-S...", expectedEmailHtmlContent, expectedEmailContent)), any(Map.class));
    }

    @Test
    public void testPushNotificationCancelEmail() throws Exception {
        String expectedSubject = "Booking Cancelled, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        CancelMessage cancelContract = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        testPushNotificationEmail("expected_cancel_email.txt"
            , "expected_cancel_email.html",  expectedSubject, cancelContract, latestCustomerContract, 2);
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
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        ArgumentCaptor<Map> mapArgumentCaptor = ArgumentCaptor.forClass(Map.class);
        verify(rawEmailSender).sendEmail(actual.capture(),mapArgumentCaptor.capture());
        
        log.debug(mapArgumentCaptor.getValue().toString());
        
        Map<String,Object> varsMap = mapArgumentCaptor.getValue();
        Assert.assertNotNull(varsMap);
        Assert.assertEquals(varsMap.get("submitter"), (Object) confirmPendingMessage.getCarrier());

        EmailContent actualEmail = actual.getValue();

        log.debug(actualEmail.getSubject());
        
        Assert.assertNotNull(actualEmail);
        Assert.assertEquals(actualEmail.getContentText(), expectedEmailContent);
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
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(),any(Map.class));

        EmailContent actualEmail = actual.getValue();
        
        log.debug(actualEmail.getSubject());

        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getContentText());
    }

    @Test
    public void testInternalError_NoContractMetadata() throws Exception {

        InternalException exception = new InternalException("Error occurred in processing message");

        outboundEmailSender.sendInternalErrorEmail(null, exception,
            null, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(),any(Map.class));

        EmailContent actualEmail = actual.getValue();

        log.debug(actualEmail.getContentText());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getContentText());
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

        ValidationContext context = new ValidationContext(actor, null, null, null, null, Channel.WEB, null, null, null);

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

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder().messageCode(error.getCode()).message(error.getMessage()).messageType(ValidationType.ERROR.getValidationType()).build();
        ValidationMessage validationMessage1 = ValidationMessage.builder().messageCode(error1.getCode()).message(error1.getMessage()).messageType(ValidationType.ERROR.getValidationType()).build();

        errorsMap.add(error.getCode(), validationMessage);
        errorsMap.add(error1.getCode(), validationMessage1);

        outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
            Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender, times(1)).sendEmail(actual.capture(),any(Map.class));

        List<EmailContent> emails = actual.getAllValues();

        EmailContent actualEmail = emails.get(0);

        log.debug("Actual Email: " + actualEmail.getContentText());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getContentText());

        log.debug("index: " + StringUtils.difference(actualEmail.getContentText(), expectedEmailContent));
        Assert.assertEquals(actualEmail.getContentText(), expectedEmailContent);
    }

    @Test
    public void testValidationErrorAndWarningsEmail() throws Exception {
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm_ca2000.json", ConfirmPendingMessage.class);

        String expectedEmailContent = loadExpectedEmailContent("expected_error_and_warning.txt");

        MessageSupport messages = new MessageSupport("MessageSupportTest");
        messages.newELContext("input", confirmPendingMessage);

        List<ValidationError> errors = new ArrayList<>();

        ValidationError error = ValidationError.builder(messages, "testResolveMessage").build();
        ValidationError error1 = ValidationError.builder(messages, "testQuotedCharacter").build();
        errors.add(error);
        errors.add(error1);

        InttraPrincipal actor = User.builder().networkParticipantId(102).userId(10).companyId(400).build();

        ValidationContext context = new ValidationContext(actor, null, null, null, null, Channel.WEB, null, null, null);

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

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder().messageCode(error.getCode()).message(error.getMessage()).messageType(ValidationType.ERROR.getValidationType()).build();
        ValidationMessage validationMessage1 = ValidationMessage.builder().messageCode(error1.getCode()).message(error1.getMessage()).messageType(ValidationType.ERROR.getValidationType()).build();
        ValidationMessage validationMessage2 = ValidationMessage.builder().messageCode(error.getCode()).message(error.getMessage()).messageType(ValidationType.WARNING.getValidationType()).build();
        ValidationMessage validationMessage3 = ValidationMessage.builder().messageCode(error1.getCode()).message(error1.getMessage()).messageType(ValidationType.WARNING.getValidationType()).build();

        errorsMap.add(error.getCode(), validationMessage);
        errorsMap.add(error1.getCode(), validationMessage1);
        errorsMap.add(error.getCode(), validationMessage2);
        errorsMap.add(error1.getCode(), validationMessage3);

        outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
                Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
                IntegrationProfile.builder().name("CU2000").build());

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender, times(1)).sendEmail(actual.capture(),any(Map.class));

        List<EmailContent> emails = actual.getAllValues();

        EmailContent actualEmail = emails.get(0);

        log.debug("Actual Email: " + actualEmail.getContentText());
        Assert.assertNotNull(actualEmail);
        Assert.assertNotNull(actualEmail.getContentText());

        log.debug("index: " + StringUtils.difference(actualEmail.getContentText(), expectedEmailContent));
        Assert.assertEquals(actualEmail.getContentText(), expectedEmailContent);
    }
    
    @Test
    public void test_filterInvalidAddress_with_valid_email_list(){        
        List<String> inputEmails = Arrays.asList("person1@e2open.com", "person2@e2open.com", "person3@e2open.com");
        List<String> filteredEmails = ((HandlebarsTemplateEmailSender)templateEmailSender).filterInvalidAddress(inputEmails);
        assertThat(filteredEmails.size()).isEqualTo(3);
    }
    
    @Test
    public void test_filterInvalidAddress_with_invalid_email_list(){
        // comma separated list of emails will get ignored in <code>filterInvalidAddress</code> 
        // as it will fail email address validation and throw <code>javax.mail.AddressException</code> 
        List<String> inputEmails = Arrays.asList("person1@e2open.com, person2@e2open.com, person3@e2open.com");
        List<String> filteredEmails = ((HandlebarsTemplateEmailSender)templateEmailSender).filterInvalidAddress(inputEmails);
        assertThat(filteredEmails).isEmpty();
    }
    
    @Test
    public void test_sendTemplateEmail_with_valid_email_list(){
        List<String> inputEmails = Arrays.asList("person1@e2open.com", "person2@e2open.com", "person3@e2open.com");
        
        EmailSendResult emailSendResult = EmailSendResult.builder().messageId("success").build();
        
        when(rawEmailSender.sendEmail(any(EmailContent.class), eq(null)))
            .thenReturn(emailSendResult);
    
        EmailResultCollector<EmailSendResult> results = templateEmailSender.sendTemplateEmail("RequestAmendTemplate", inputEmails, null);
        
        verify(rawEmailSender, times(1)).sendEmail(any(EmailContent.class),eq(null));
        assertThat(results).isNotNull();
        assertThat(results.size()).isEqualTo(1);
        assertThat(results.getFailCount()).isEqualTo(0);
    
    }
    
    @Test
    public void test_sendTemplateEmail_with_invalid_email_list(){
        // input emails are wrongly entered as one single string.
        List<String> inputEmails = Arrays.asList("person1@e2open.com, person2@e2open.com, person3@e2open.com");
        
        EmailSendResult emailSendResult = EmailSendResult.builder().messageId("success").build();
        
        when(rawEmailSender.sendEmail(any(EmailContent.class), eq(null)))
            .thenReturn(emailSendResult);
        
        EmailResultCollector<EmailSendResult> results = templateEmailSender.sendTemplateEmail("RequestAmendTemplate", inputEmails, null);
        
        verify(rawEmailSender, times(1)).sendEmail(any(EmailContent.class),eq(null));
        assertThat(results).isNotNull();
        assertThat(results.size()).isEqualTo(1);
        assertThat(results.getFailCount()).isEqualTo(0);
    }
    
    @Test
    public void test_sendTemplateEmail_with_both_valid_invalid_email_list(){   
        // contains multiple comma separated email list as well as valid individual emails
        List<String> inputEmails = Arrays.asList("person1@e2open.com, person2@e2open.com, person3@e2open.com",
            "person4@e2open.com", 
            "person5@e2open.com", 
            "person6@e2open.com , person7@e2open.com");
        
        Map<String, Object> vars = new HashMap<>();
        vars.put("source", "support@inttra.com");
        
        EmailSendResult emailSendResult = EmailSendResult.builder().messageId("success").build();
        
        ArgumentCaptor<EmailContent> emailContent = ArgumentCaptor.forClass(EmailContent.class);
        
        when(rawEmailSender.sendEmail(any(EmailContent.class), any(Map.class)))
            .thenReturn(emailSendResult);
        
        EmailResultCollector<EmailSendResult> results = templateEmailSender.sendTemplateEmail("RequestAmendTemplate", inputEmails, vars);
        
        verify(rawEmailSender).sendEmail(emailContent.capture(), ArgumentCaptor.forClass(Map.class).capture());
    
        EmailContent actualEmailContent = emailContent.getValue();
        assertThat(actualEmailContent).isNotNull();
        
        // after splitting the emails from input, we have 7 individual valid email addresses
        assertThat(actualEmailContent.getToEmail().length).isEqualTo(7);
        
        verify(rawEmailSender, times(1)).sendEmail(any(EmailContent.class),any(Map.class));
        assertThat(results).isNotNull();
        assertThat(results.size()).isEqualTo(1);
        assertThat(results.getFailCount()).isEqualTo(0);
    }
    
    private String loadExpectedEmailContent(String fileName) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            log.error("Unable to find template {}", e);
            throw e;
        }
    }

    private void testPushNotificationEmail(String expectedEmailFileName, String expectedEmailHTMLFileName,
                                           String expectedSubject, Contract inputContract,
                                           BookingRequestContract latestCustomerContract,
                                           int versionNumber) throws Exception {
        String expectedEmailContent = loadExpectedEmailContent(expectedEmailFileName);
        String expectedEmailHtmlContent = Strings.isNullOrEmpty(expectedEmailHTMLFileName) ? "" : loadExpectedEmailContent(expectedEmailHTMLFileName);
        EmailContext emailContext = EmailContext.builder()
                .channel(Channel.WEB)
                .originalInttraReferenceNumber(null)
                .bookingVersionNumber(versionNumber)
                .errors(null)
                .build();
        outboundEmailSender.sendPushNotificationEmail(inputContract, latestCustomerContract, null,
                Collections.singletonList("xin.wang@inttra.com"), emailContext);

        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"},
            "no-reply@booking-alpha.inttra.com", expectedSubject, expectedEmailHtmlContent, expectedEmailContent)),any(Map.class));
    }

    @Test
    public void testRequestEmailWithNetWeightAndMarksAndNumbers() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_wth_nt_wt_marks.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_nt_wt_marks.html");
        Map<String,Object> vars = new HashMap<String,Object>();

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_nt_wt_marks.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG,false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
                "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }


    @Test
    public void testRequestInner() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_inner.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_inner.html");

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_inner.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Hazmat Booking Request, IR=null, REV=3, CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_e...", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testRequestInnerInner() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_inner_inner.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_inner_inner.html");

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_inner_inner.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Hazmat Booking Request, IR=null, REV=3, CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_e...", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testRequestsSingleLine() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_req_singleline_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_req_singleline_email.html");

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_packageType_singleline.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"),emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Hazmat Booking Request, IR=null, REV=3, CARR=888999, BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_e...", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testAssignCargoItemNumber() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_inner_inner.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_inner_inner.html");

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_inner_inner.json", BookingRequestContract.class);
        Map<String,Object> vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);

        List<PackageDetails> packageDetails = requestContract.getPackageDetails();
        assertThat(packageDetails.get(0).getCargoItemNumber()).isEqualTo(1);
        assertThat(packageDetails.get(0).getPackageType()).isEqualTo(PackageType.OUTER);
        assertThat(packageDetails.get(1).getCargoItemNumber()).isEqualTo(2);
        assertThat(packageDetails.get(1).getPackageType()).isEqualTo(PackageType.OUTER);
        assertThat(packageDetails.get(2).getCargoItemNumber()).isEqualTo(2);
        assertThat(packageDetails.get(2).getPackageType()).isEqualTo(PackageType.INNER);
        assertThat(packageDetails.get(3).getCargoItemNumber()).isEqualTo(2);
        assertThat(packageDetails.get(3).getPackageType()).isEqualTo(PackageType.INNERINNER);
        assertThat(packageDetails.get(4).getCargoItemNumber()).isEqualTo(2);
        assertThat(packageDetails.get(4).getPackageType()).isEqualTo(PackageType.INNERINNER);
        assertThat(packageDetails.get(5).getCargoItemNumber()).isEqualTo(3);
        assertThat(packageDetails.get(5).getPackageType()).isEqualTo(PackageType.OUTER);
        assertThat(packageDetails.get(6).getCargoItemNumber()).isEqualTo(3);
        assertThat(packageDetails.get(6).getPackageType()).isEqualTo(PackageType.INNER);

    }

    @Test
    public void testRequestNoPackageEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_no_package_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_no_package_email.html");
        Map<String,Object> vars = new HashMap<String,Object>();

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_no_package.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG,false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
                "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }
    
    @Test
    public void testConfirmWithNullTransportLegsThrowsNoNPE() throws Exception{
        
        Channel channel = Channel.API;
        
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        Map<String,Object> vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2,true);

        assertThat(vars).isNotNull();
        assertThat(vars.get("FirstMainCarriage")).isNotNull();
        assertThat(vars.get("LastMainCarriage")).isNotNull();
        
        // set the transport legs to null and retest 
        confirm.setTransportLegs(null);
        vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2,true);
        assertThat(vars).isNotNull();
        assertThat(vars.get("FirstMainCarriage")).isNull();
        assertThat(vars.get("LastMainCarriage")).isNull();

    }
    
    @Test
    public void testRequestWithNullTransportLegsThrowsNoNPE() {
        Channel channel = Channel.API;
        BookingRequestContract requestAmend = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        Map<String,Object> vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel,1,Collections.emptyList(),true);
        
        assertThat(vars).isNotNull();
        assertThat(vars.get("FirstMainCarriage")).isNotNull();
        assertThat(vars.get("LastMainCarriage")).isNotNull();

        // set the transport legs to null and retest 
        requestAmend.setTransportLegs(null);
        vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, 1, Collections.emptyList(),true);
        assertThat(vars).isNotNull();
        assertThat(vars.get("FirstMainCarriage")).isNull();
        assertThat(vars.get("LastMainCarriage")).isNull();
        
    }

    @Test
    public void testValidationErrorEmail_Amend() throws Exception {
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_error_email_amend.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ERR001").message("Amend error message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ERR001", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendValidationErrorEmail(amendContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testValidationErrorEmail_Decline() throws Exception {
        DeclineReplaceMessage declineContract = TestSupport.getJsonResource("decline.json", DeclineReplaceMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_error_email_decline.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ERR002").message("Decline error message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ERR002", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendValidationErrorEmail(declineContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testValidationErrorEmail_Cancel() throws Exception {
        CancelMessage cancelContract = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_error_email_cancel.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ERR003").message("Cancel error message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ERR003", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendValidationErrorEmail(cancelContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testInternalErrorEmail_Amend() throws Exception {
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
       String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_amend.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Amend internal error");

        outboundEmailSender.sendInternalErrorEmail(amendContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testInternalErrorEmail_Decline() throws Exception {
        DeclineReplaceMessage declineContract = TestSupport.getJsonResource("decline.json", DeclineReplaceMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_decline.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Decline internal error");

        outboundEmailSender.sendInternalErrorEmail(declineContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testInternalErrorEmail_Cancel() throws Exception {
        CancelMessage cancelContract = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_cancel.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Cancel internal error");

        outboundEmailSender.sendInternalErrorEmail(cancelContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testAlertEmail_Amend() throws Exception {
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_alert_email_amend.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ALERT001").message("Amend alert message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ALERT001", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testAlertEmail_Decline() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_alert_email_decline.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ALERT002").message("Decline alert message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ALERT002", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testAlertEmail_Replace() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_alert_email_replace.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ALERT003").message("Replace alert message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ALERT003", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testAlertEmail_Cancel() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_alert_email_cancel.txt");

        MultivaluedHashMap<String, ValidationMessage> errorsMap = new MultivaluedHashMap<>();
        ValidationMessage validationMessage = ValidationMessage.builder()
                .messageCode("ALERT004").message("Cancel alert message").messageType(ValidationType.ERROR.getValidationType()).build();
        errorsMap.add("ALERT004", validationMessage);

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);

        outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        ArgumentCaptor<EmailContent> actual = ArgumentCaptor.forClass(EmailContent.class);
        verify(rawEmailSender).sendEmail(actual.capture(), any(Map.class));
        EmailContent actualEmail = actual.getValue();
        assertThat(actualEmail.getContentText()).isEqualTo(expectedEmailContent);
    }

    @Test
    public void testRequestEmailWithoutFreightInvoicePayments() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_pymnt_pdf_removed.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_pymnt_pdf_removed.html");
        Map<String,Object> vars = new HashMap<String,Object>();

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        vars = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList(),true);
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG,false);
        vars.put("sendLegalTerms",false);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
        "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
               "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
               "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
               "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testConfirmEmailWithControlTotals() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email_with_control_totals.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_confirm_email_with_control_totals.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setCargoRoRoIndicator(true);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars;

        vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2,true);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",confirm.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",false);

        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Your Booking Confirmed, IR=16282-161441519-358590514, REV=2, " +
                "CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, BM=LadingNumber_12345_conf, SID=ShipmentId1, SR=ShipperReferenceNumber_12345_conf, " +
                "FFR=Number_12345_conf, BPC=999999, POL=CNSHA, POD=USSAV, VE...",
                expectedEmailHtmlContent, expectedEmailContent),vars);
    }

}
