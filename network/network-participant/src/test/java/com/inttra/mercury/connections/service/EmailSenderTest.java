package com.inttra.mercury.connections.service;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.RawEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static com.inttra.mercury.connections.utils.ConnectionsEmailConstants.CARRIER_CONNECTIONS_EMAIL_TEMPLATE_LIST;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EmailSenderTest {

    private TemplateEmailSender templateEmailSender;
    private ApplicationConfiguration applicationConfiguration;
    private RawEmailSender rawEmailSender;
    private EmailSender emailSender;

    @Before
    public void setUp() throws Exception {
        rawEmailSender = mock(RawEmailSender.class);
        applicationConfiguration = new ApplicationConfiguration();
        applicationConfiguration.setMailConfig(MailConfig.builder()
                .senderEmailAddress("sender@email.com")
                .replyToEmailAddress("reply@email.com")
                .build());
        templateEmailSender = new HandlebarsTemplateEmailSender(mock(SimpleEmailSender.class),
                rawEmailSender, new EmailTemplatesLoader(CARRIER_CONNECTIONS_EMAIL_TEMPLATE_LIST));
        emailSender = new EmailSender(templateEmailSender, applicationConfiguration);
    }

    @Test
    public void sendConnectionRequestCarrierEmail() {

        when(rawEmailSender.sendEmail(any(EmailContent.class), anyMap())).thenAnswer(new Answer<EmailSendResult>() {
            @Override
            public EmailSendResult answer(InvocationOnMock invocation) throws Throwable {
                Assert.assertEquals(2, invocation.getArguments().length);
                EmailContent content = invocation.getArgument(0);
                Map<String, Object> vars = invocation.getArgument(1);
                Assert.assertNotNull(content);
                Assert.assertEquals("sender@email.com", content.getSource());
                Assert.assertEquals("reply@email.com", content.getReplyToAddress());
                Assert.assertTrue(Arrays.stream(content.getToEmail()).anyMatch(email -> email.equalsIgnoreCase("recipient@email.com")));
                Assert.assertTrue(content.getSubject().contains("802330"));
                return EmailSendResult.builder().build();
            }
        });

        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequestemail.json", CarrierConnectionRequest.class);
        emailSender.sendConnectionRequestCarrierEmail(carrierConnectionRequest, Collections.singletonList("recipient@email.com"));
    }
}