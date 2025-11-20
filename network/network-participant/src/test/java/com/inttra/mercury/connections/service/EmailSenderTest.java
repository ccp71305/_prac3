package com.inttra.mercury.connections.service;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.util.ResourceHelper;
import com.inttra.mercury.connections.utils.ConnectionsEmailConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Collections;


import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EmailSenderTest {

    private EmailService emailService;
    private ApplicationConfiguration applicationConfiguration;
    private EmailSender emailSender;

    @Before
    public void setUp() throws Exception {
        applicationConfiguration = new ApplicationConfiguration();
        applicationConfiguration.setMailConfig(MailConfig.builder()
                .senderEmailAddress("sender@email.com")
                .replyToEmailAddress("reply@email.com")
                .build());
        emailService = mock(EmailService.class);
        emailSender = new EmailSender(emailService, applicationConfiguration);
    }

    @Test
    public void sendConnectionRequestCarrierEmail() {

        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenAnswer(new Answer<EmailResultCollector<EmailSendResult>>() {
            @Override
            public EmailResultCollector<EmailSendResult> answer(InvocationOnMock invocation) throws Throwable {
                Assert.assertEquals(3, invocation.getArguments().length);
                String template = invocation.getArgument(0);
                @SuppressWarnings("unchecked")
                java.util.List<String> to = (java.util.List<String>) invocation.getArgument(1);
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> vars = (java.util.Map<String, Object>) invocation.getArgument(2);
                Assert.assertEquals(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL, template);
                Assert.assertTrue(to.stream().anyMatch(email -> email.equalsIgnoreCase("recipient@email.com")));
                Assert.assertEquals("sender@email.com", vars.get(com.inttra.mercury.connections.utils.ConnectionsEmailConstants.FROM_EMAIL_ADDRESS));
                Assert.assertEquals("reply@email.com", vars.get("replyToAddress"));
                return null;
            }
        });

        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequestemail.json", CarrierConnectionRequest.class);
        emailSender.sendConnectionRequestCarrierEmail(carrierConnectionRequest, Collections.singletonList("recipient@email.com"));
    }
}