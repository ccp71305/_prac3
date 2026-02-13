package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.email.converter.CancelEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.ConfirmPendingEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.DeclineReplaceEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.MetadataVariableConverter;
import com.inttra.mercury.booking.outbound.email.converter.RequestAmendEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.subject.ErrorEmailSubjectGenerator;
import com.inttra.mercury.booking.outbound.email.subject.SuccessSubjectGenerator;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.SupplementationUtil;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.RawEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.email.service.RawEmailSender.REMOVE_NESTED_EMAIL_TAG;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
public class LegalTermsEmailTest {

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

    private String loadExpectedEmailContent(String fileName) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            log.error("Unable to find template {}", e);
            throw e;
        }
    }


    @Test
    public void testRequestEmailWithLegalTerms() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_with_legal_terms.html");
        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);

        EmailContext emailContext = EmailContext.builder()
                .sendLegalTerms(true)
                .channel(channel)
                .bookingVersionNumber(3)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .removeNestedEmailFlag(false)
                .build();
        outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailContext);
        Map<String,Object> vars  = requestAmendEmailVariablesConverter.convert(requestContract,channel,3,Collections.emptyList());
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",requestContract.getInttraReference());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put(REMOVE_NESTED_EMAIL_TAG,false);
        vars.put("sendLegalTerms",true);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Request, IR=null, REV=3, CARR=888999, " +
                "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                "SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testAmendEmailWithLegalTerms() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_amend_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_amend_email_with_legal_terms.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .sendLegalTerms(true)
                .removeNestedEmailFlag(false)
                .build();
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(amendContract, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        Map<String,Object> vars = new HashMap<String,Object>();
        vars = requestAmendEmailVariablesConverter.convert(amendContract, channel, 2, Collections.emptyList());
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",amendContract.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",true);
        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Amended, IR=null, REV=2, " +
                "CARR=888999, SR=NUMBER_234, BPC=999999, PLR=AEDAS, PLD=ADCAN, MT=DP, SH=QATest-Booking-Shipper, " +
                "BP=QATest-Booking-Booker1", expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testCancelEmailWithLegalTerms() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_cancel_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_cancel_email_with_legal_terms.html");

        // Send email
        BookingRequestContract latestCustomerContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);
        CancelMessage cancel = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .includeHTMLAttachment(false)
                .removeNestedEmailFlag(false)
                .sendLegalTerms(true)
                .build();
        outboundEmailSender.sendSuccessEmail(cancel, latestCustomerContract, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Booking Cancelled, IR=null, REV=2, CARR=888999, " +
                "BM=BillOfLadingNumber_12345_req, SR=ShipperReferenceNumber_12345_req, " +
                "FFR=Number_12345_req, BPC=999999, PLR=ADSCO, PLD=ADSJL, BO=ADSCO, VES=EL CAMINO ROYALE, MT=DP, " +
                "SH=PARTYNAME_eXVJEU, BP=QATest-Booking-S...", expectedEmailHtmlContent, expectedEmailContent)), anyMap());
    }

    @Test
    public void testConfirmEmailWithLegalTerms() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_confirm_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_confirm_email_with_legal_terms.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .sendLegalTerms(true)
                .build();
        ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars;

        vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, null, 2);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",confirm.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",true);

        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Your Booking Confirmed, IR=16282-161441519-358590514, REV=2, " +
                "CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, BM=LadingNumber_12345_conf, SID=ShipmentId1, SR=ShipperReferenceNumber_12345_conf, " +
                "FFR=Number_12345_conf, BPC=999999, POL=CNSHA, POD=USSAV, VE...",
                expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testPendingEmailWithLegalTerms() throws Exception {
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_pending_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_pending_email_with_legal_terms.html");

        // Send email
        EmailContext emailcontext = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .sendLegalTerms(true)
                .build();
        ConfirmPendingMessage pending = TestSupport.getJsonResource("pending.json", ConfirmPendingMessage.class);
        outboundEmailSender.sendSuccessEmail(pending, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        Map<String,Object> vars = new HashMap<String,Object>();
        vars = confirmPendingEmailVariablesConverter.convert(pending, channel, null, 2);
        vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));

        vars.put("IsIncludeHTMLAttachment",false);
        vars.put("InttraReference",pending.getInttraReference());
        vars.put(REMOVE_NESTED_EMAIL_TAG, false);
        vars.put("sendLegalTerms",true);

        // verify
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", "Your Booking in Pending Status, " +
                "IR=INTTRAREFERENCE_G5tHXHX, REV=2, CARR=888999, BN=CARRIERREFERENCENUMBER_QGQjpmJMj, " +
                "BPC=999999, POL=ADORD, POD=ADORD, VES=LNAME, VOY=Byd9hX, MT=DP, BP=PARTYNAME_6ne1E18nD",
                expectedEmailHtmlContent, expectedEmailContent),vars);
    }

    @Test
    public void testDeclineEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_decline_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_decline_email_with_legal_terms.html");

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
                .sendLegalTerms(true)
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
    public void testPushNotificationRequestEmail() throws Exception {
        String expectedSubject = "Booking Request, Shippers Reference Number=ShipperReferenceNumber_12345_req, Forwarders Reference Number=Number_12345_req";
        BookingRequestContract requestContract = TestSupport.getJsonResource("request_all.json", BookingRequestContract.class);

        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_with_legal_terms.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_with_legal_terms.html");
        EmailContext emailContext = EmailContext.builder()
                .sendLegalTerms(true)
                .channel(Channel.WEB)
                .bookingVersionNumber(3)
                .build();
        outboundEmailSender.sendPushNotificationEmail(requestContract, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailContext);

        // verify
        verify(rawEmailSender).sendEmail(eq(new EmailContent(new String[]{"xin.wang@inttra.com"},
                "no-reply@booking-alpha.inttra.com", expectedSubject, expectedEmailHtmlContent, expectedEmailContent)),any(Map.class));
    }

}
