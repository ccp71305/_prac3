package com.inttra.mercury.visibility.inbound.email;

import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.config.EmailSenderConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import jakarta.mail.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.ses.SesClient;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailSenderTest {

    @Mock
    SesClient sesClient;

    @Mock
    Session session;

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
        try(MockedStatic<Session> sessionMockedStatic = mockStatic(Session.class)){
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "false");
            sessionMockedStatic.when(()-> Session.getDefaultInstance(any())).thenReturn(session);
            doReturn(properties).when(session).getProperties();
            emailSender.sendReport("sent_to@e2open.com", "test report", "test email body", List.of("report 1", "report 2"));
            verify(session).getProperties();

            doThrow(new UncheckedIOException("test", new IOException())).when(session).getProperties();
            assertThrows(ProcessingException.class, ()-> emailSender.sendReport("sent_to@e2open.com", "test report", "test email body", List.of("report 1", "report 2")));
        }
    }
}