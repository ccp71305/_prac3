package com.inttra.mercury.visibility.inbound.email;

import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.config.EmailSenderConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.SendRawEmailRequest;
import software.amazon.awssdk.services.ses.model.SendRawEmailResponse;
import software.amazon.awssdk.services.ses.model.SesException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailSenderTest {

    @Mock
    SesClient sesClient;

    VisibilityInboundApplicationConfig inboundApplicationConfig;
    EmailSender emailSender;

    @BeforeEach
    public void setUp() {
        inboundApplicationConfig = new VisibilityInboundApplicationConfig();
        EmailSenderConfig emailSenderConfig = new EmailSenderConfig();
        emailSenderConfig.setSourceEmail("no-reply@e2open.com");
        emailSenderConfig.setInternalEmails(List.of("test@e2open.com"));
        inboundApplicationConfig.setEmailSenderConfig(emailSenderConfig);

        emailSender = new EmailSender(sesClient, inboundApplicationConfig);
    }

    @Test
    void sendReport() {
        // Mock successful SES response
        SendRawEmailResponse response = SendRawEmailResponse.builder()
                .messageId("test-message-id")
                .build();
        when(sesClient.sendRawEmail(any(SendRawEmailRequest.class))).thenReturn(response);

        // Test successful email sending
        boolean result = emailSender.sendReport("sent_to@e2open.com", "test report", "test email body", List.of("report 1", "report 2"));
        assertTrue(result);

        // Test failure case - SES throws exception
        when(sesClient.sendRawEmail(any(SendRawEmailRequest.class)))
                .thenThrow(SesException.builder().message("SES error").build());
        assertThrows(ProcessingException.class,
                () -> emailSender.sendReport("sent_to@e2open.com", "test report", "test email body", List.of("report 1", "report 2")));
    }
}