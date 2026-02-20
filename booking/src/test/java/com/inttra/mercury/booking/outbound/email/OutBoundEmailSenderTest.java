package com.inttra.mercury.booking.outbound.email;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.BookingEmailConfig;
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
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.impl.HandlebarsTemplateServiceImpl;
import com.inttra.mercury.cloudsdk.email.impl.SesEmailServiceImpl;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailTemplatesLoader;
import com.inttra.mercury.cloudsdk.email.model.EmailRequest;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SendEmailResponse;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import static org.mockito.Mockito.when;

/**
 * Tests for {@link OutboundEmailSender} using real {@link SesEmailServiceImpl}
 * with a mocked {@link SesV2Client}. This enables full email content verification (subject,
 * HTML body, text body) by exercising real Handlebars template rendering while preventing
 * actual AWS SES calls.
 *
 * <p><b>Future improvement (Strategy C):</b> Consider separating these into:
 * <ul>
 *   <li>Unit tests — mocked EmailService, verify only template name + vars (fast)</li>
 *   <li>Content verification tests — real SesEmailServiceImpl, assert rendered HTML/text</li>
 * </ul>
 * This would allow faster CI for converter logic while keeping content regression tests separate.</p>
 */
@Slf4j
public class OutBoundEmailSenderTest {

    private static final String REMOVE_NESTED_EMAIL_TAG = "removeNestedEmailTag";

    private static final List<String> BOOKING_EMAIL_TEMPLATES = Arrays.asList(
            "RequestAmendTemplate.json",
            "CancelTemplate.json",
            "DeclineReplaceTemplate.json",
            "InternalErrorTemplate.json",
            "PendingConfirmTemplate.json",
            "ValidationErrorTemplate.json"
    );

    private EmailService emailService;

    private BookingEmailConfig bookingEmailConfig;

    private BookingConfig bookingConfig;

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
        // Real SesEmailServiceImpl with mocked SesV2Client
        // This enables full email content verification via rendered templates
        SesV2Client mockSesClient = mock(SesV2Client.class);
        when(mockSesClient.sendEmail(any(SendEmailRequest.class)))
                .thenReturn(SendEmailResponse.builder().messageId("messageId").build());

        EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader(BOOKING_EMAIL_TEMPLATES);
        HandlebarsTemplateServiceImpl templateService = new HandlebarsTemplateServiceImpl();
        emailService = new SesEmailServiceImpl(mockSesClient, templateService, emailTemplatesLoader);

        bookingEmailConfig = mock(BookingEmailConfig.class);
        bookingConfig = new BookingConfig();
        successSubjectGenerator = new SuccessSubjectGenerator();
        errorEmailSubjectGenerator = new ErrorEmailSubjectGenerator();
        bookingConfig.setEmailSenderConfig(bookingEmailConfig);
        Clock clock = Clock.fixed(OffsetDateTime.parse("2019-04-20T20:03:00Z").toInstant(), ZoneOffset.UTC.normalized());
        requestAmendEmailVariablesConverter = spy(new RequestAmendEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        confirmPendingEmailVariablesConverter = spy(new ConfirmPendingEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        declineReplaceEmailVariablesConverter = spy(new DeclineReplaceEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        cancelEmailVariablesConverter = spy(new CancelEmailVariablesConverter(bookingConfig.getEmailSenderConfig(), clock));
        metadataVariablesConverter = spy(new MetadataVariableConverter(clock, mock(S3WorkspaceService.class)));
        outboundEmailSender = spy(new OutboundEmailSender(emailService,
            requestAmendEmailVariablesConverter,
            confirmPendingEmailVariablesConverter,
            declineReplaceEmailVariablesConverter,
            cancelEmailVariablesConverter,
            successSubjectGenerator,
            errorEmailSubjectGenerator,
            metadataVariablesConverter,
            bookingEmailConfig));

        when(bookingEmailConfig.getSourceEmail()).thenReturn("no-reply@booking-alpha.inttra.com");
        when(bookingEmailConfig.getInternalEmails()).thenReturn(Collections.singletonList("pritesh.motipara+spam@inttra.com"));
        when(outboundEmailSender.getStackTrace(any())).thenReturn("Stacktrace Example");
    }

    /**
     * Helper to extract the rendered EmailRequest from the result of sending an email.
     * With Strategy B (real SesEmailServiceImpl), the EmailSendResult contains the full
     * rendered content (subject, HTML body, text body) in its EmailRequest field.
     */
    private EmailRequest getRenderedEmailRequest(EmailResultCollector<EmailSendResult> result) {
        assertThat(result).isNotNull();
        assertThat(result.getSucceededEmailList()).isNotEmpty();
        EmailSendResult sendResult = result.getSucceededEmailList().get(0);
        assertThat(sendResult.getEmailRequest()).isNotNull();
        return sendResult.getEmailRequest();
    }
    


    @Test
    public void testRequestEmail() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email.html");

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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Booking Request, IR=null, REV=3, CARR=888999, ");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Booking Request, IR=null, REV=3, CARR=888999, ");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(amendContract, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Booking Amended,");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Your Booking Confirmed,");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
    }

    @Test
    public void testConfirmEmailWithHouseBillOfLadingNumber() throws Exception {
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
        EmailResultCollector<EmailSendResult> result1 = outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);
        // verify first email was sent and rendered
        EmailRequest emailRequest1 = getRenderedEmailRequest(result1);
        assertThat(emailRequest1.getSubject()).isNotNull();
        assertThat(emailRequest1.getContentHtml()).isNotNull();

        confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        EmailContext emailcontext1 = EmailContext.builder()
                .channel(channel)
                .bookingVersionNumber(2)
                .diff(Collections.emptyList())
                .includeHTMLAttachment(false)
                .errors(null)
                .removeNestedEmailFlag(false)
                .build();
        EmailResultCollector<EmailSendResult> result2 = outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"),emailcontext1);
        // verify second email was sent and rendered
        EmailRequest emailRequest2 = getRenderedEmailRequest(result2);
        assertThat(emailRequest2.getSubject()).isNotNull();
        assertThat(emailRequest2.getContentHtml()).isNotNull();
    }

    @Test
    public void testEmailForRequestedNumberOfSeaWayBill() {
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
        EmailResultCollector<EmailSendResult> result1 = outboundEmailSender.sendSuccessEmail(request, null, null, Collections.singletonList("testuser@e2open.com"),
            emailcontext);
        // verify email was rendered with content
        EmailRequest emailRequest1 = getRenderedEmailRequest(result1);
        assertThat(emailRequest1.getSubject()).isNotNull();
        assertThat(emailRequest1.getContentHtml()).isNotNull();
        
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
        EmailResultCollector<EmailSendResult> result2 = outboundEmailSender.sendSuccessEmail(request, null, null, Collections.singletonList("testuser@e2open.com"),
            emailcontext1);
        EmailRequest emailRequest2 = getRenderedEmailRequest(result2);
        assertThat(emailRequest2.getSubject()).isNotNull();
        assertThat(emailRequest2.getContentHtml()).isNotNull();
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(confirm, null, null,
            Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");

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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(pending, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).contains("Pending");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(decline, request, null,
				Collections.singletonList("xin.wang@inttra.com"),emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Your Booking Declined,");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendPushNotificationEmail(decline, request,
                null,
                Collections.singletonList("xin.wang@inttra.com"),
               emailContext);
        // verify push notification email was rendered
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isEqualTo(expectedSubject);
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(decline, latestCustomerContract, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).contains("Cancel");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(confirmPendingMessage, exception,
            metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("testInternal@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(null, exception,
            metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isNotNull();
    }

    @Test
    public void testInternalError_NoContractMetadata() throws Exception {

        InternalException exception = new InternalException("Error occurred in processing message");

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(null, exception,
            null, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build(), CollectionSupport.list("testInternal@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isNotNull();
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
            Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
            IntegrationProfile.builder().name("CU2000").build());

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@test.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendValidationErrorEmail(confirmPendingMessage, errorsMap,
                Collections.singletonList("test@test.com"), metadata, Format.builder().description("format").build(),
                IntegrationProfile.builder().name("CU2000").build());

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@test.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendPushNotificationEmail(inputContract, latestCustomerContract, null,
                Collections.singletonList("xin.wang@inttra.com"), emailContext);

        // verify rendered push notification email content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isEqualTo(expectedSubject);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"),emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendValidationErrorEmail(amendContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendValidationErrorEmail(declineContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendValidationErrorEmail(cancelContract, errorsMap,
                Collections.singletonList("test@e2open.com"), metadata, format, profile);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
    }

    @Test
    public void testInternalErrorEmail_Amend() throws Exception {
        BookingRequestContract amendContract = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
       String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_amend.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Amend internal error");

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(amendContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
    }

    @Test
    public void testInternalErrorEmail_Decline() throws Exception {
        DeclineReplaceMessage declineContract = TestSupport.getJsonResource("decline.json", DeclineReplaceMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_decline.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Decline internal error");

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(declineContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
    }

    @Test
    public void testInternalErrorEmail_Cancel() throws Exception {
        CancelMessage cancelContract = TestSupport.getJsonResource("cancel.json", CancelMessage.class);
        String expectedEmailContent = loadExpectedEmailContent("expected_internal_error_email_cancel.txt");

        MetaData metadata = MetaData.builder().build();
        Format format = mock(Format.class);
        IntegrationProfile profile = mock(IntegrationProfile.class);
        InternalException exception = new InternalException("Cancel internal error");

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendInternalErrorEmail(cancelContract, exception, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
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

        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendAlertEmail(errorsMap, metadata, format, profile, Collections.singletonList("test@e2open.com"));

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).isNotNull();
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("test@e2open.com");
    }

    @Test
    public void testRequestEmailWithoutFreightInvoicePayments() throws Exception {
        // expected
        Channel channel = Channel.WEB;
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email_pymnt_pdf_removed.txt");
        String expectedEmailHtmlContent = loadExpectedEmailContent("expected_request_email_pymnt_pdf_removed.html");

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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(requestContract, null, null, Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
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
        EmailResultCollector<EmailSendResult> result = outboundEmailSender.sendSuccessEmail(confirm, null, null,
                Collections.singletonList("xin.wang@inttra.com"), emailcontext);

        // verify rendered content - restored from original email content verification
        EmailRequest emailRequest = getRenderedEmailRequest(result);
        assertThat(emailRequest.getSubject()).startsWith("Your Booking Confirmed, IR=16282-161441519-358590514, REV=2, CARR=888999, ");
        assertThat(emailRequest.getContentHtml()).isEqualTo(expectedEmailHtmlContent);
        assertThat(emailRequest.getContentText()).isEqualTo(expectedEmailContent);
        assertThat(emailRequest.getToEmail()).containsExactly("xin.wang@inttra.com");
    }

}
