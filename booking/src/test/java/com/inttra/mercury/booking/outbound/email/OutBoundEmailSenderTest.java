package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceAsync;
import com.amazonaws.services.simpleemail.model.Body;
import com.amazonaws.services.simpleemail.model.Content;
import com.amazonaws.services.simpleemail.model.Destination;
import com.amazonaws.services.simpleemail.model.Message;
import com.amazonaws.services.simpleemail.model.SendEmailRequest;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
//@RunWith(MockitoJUnitRunner.Silent.class)
public class OutBoundEmailSenderTest {

    private AmazonSimpleEmailService amazonSimpleEmailService;

    private EmailSenderConfig emailSenderConfig;

    private BookingConfig bookingConfig;

    private SimpleEmailSender simpleEmailSender;

    private EmailTemplatesLoader emailTemplatesLoader;

    private TemplateEmailSender templateEmailSender;

    private EmailVariablesConverter emailVariablesConverter;

    private OutboundEmailSender outboundEmailSender;

    @BeforeMethod
    public void setUp() throws Exception {
        amazonSimpleEmailService = mock(AmazonSimpleEmailService.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        emailTemplatesLoader = new EmailTemplatesLoader();
        templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader);
        bookingConfig = new BookingConfig();
        bookingConfig.setEmailSenderConfig(emailSenderConfig);
        emailVariablesConverter = spy(new EmailVariablesConverter(bookingConfig));
        outboundEmailSender = new OutboundEmailSender(templateEmailSender, emailVariablesConverter);

        when(amazonSimpleEmailService.sendEmail(any())).thenReturn(new SendEmailResult().withMessageId("messageId"));
        when(emailVariablesConverter.generateProcessedTime()).thenReturn("Friday, Apr 20, 2018 at 20:03 GMT");
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@alpha.inttra.com");
    }

    @Test
    public void testRequestEmail() throws Exception {
        // expected
        String expectedEmailContent = loadExpectedEmailContent("expected_request_email.txt");
        SendEmailRequest request = new SendEmailRequest()
                .withSource("no-reply@booking-alpha.inttra.com")
                .withDestination(new Destination()
                        .withToAddresses(new String[]{"xin.wang@inttra.com"}))
                .withMessage(new Message()
                        .withSubject(new Content().withData("IR=null, REV=1, CARR=PARTYALIAS_U01kp2, BM=BillOfLadingNumber_12345_req, " +
                                "BPC=PARTYALIAS_sHoGxh6, PLR=ADSCO, MT=DP, SN=ShipperReferenceNumber_12345_req, SH=PARTYNAME_eXVJEU, BP=PARTYNAME_eXVJEU"))
                        .withBody(new Body().withText(new Content().withData(expectedEmailContent))));

        // Send email
        BookingRequestContract requestContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(requestContract, Collections.singletonList("xin.wang@inttra.com"));

        // verify
        verify(amazonSimpleEmailService).sendEmail(request);
    }

    @Test
    public void testValidationErrorEmail() throws Exception {
        String expectedEmailContent = loadExpectedEmailContent("expected_error_email.txt");

        SendEmailRequest request = new SendEmailRequest()
                .withSource("no-reply@booking-alpha.inttra.com")
                .withDestination(new Destination()
                        .withToAddresses(new String[]{"test@test.com"}))
                .withMessage(new Message()
                        .withSubject(new Content().withData("To be implemented"))
                        .withBody(new Body().withText(new Content().withData(expectedEmailContent))));

        BookingRequestContract requestContract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);


        MessageSupport messages = new MessageSupport("MessageSupportTest");

        List<ValidationError> errors = new ArrayList<>();

        ValidationError error = ValidationError.builder(messages, "testResolveMessage").build();
        errors.add(error);

        MetaData metadata = mock(MetaData.class);


        outboundEmailSender.sendValidationErrorEmail(requestContract, errors,
                Collections.singletonList("test@test.com"), metadata);

        verify(amazonSimpleEmailService).sendEmail(request);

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
