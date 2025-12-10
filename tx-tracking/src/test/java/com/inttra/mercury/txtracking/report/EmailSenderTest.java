package com.inttra.mercury.txtracking.report;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.api.MailContent;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EmailSenderTest {

    @Mock
    private EmailService emailService;

    private EmailSender emailSender;

    @Before
    public void setUp() {
        emailSender = new EmailSender(emailService);
    }

    @Test
    public void testSendReport_Success() {
        // When
        boolean result = emailSender.sendReport("from@test.com", "to@test.com", "Test Subject", "Test Content");

        // Then
        assertTrue(result);
        ArgumentCaptor<MailContent> captor = ArgumentCaptor.forClass(MailContent.class);
        verify(emailService, times(1)).sendEmail(eq("from@test.com"), anyList(), captor.capture());

        MailContent mailContent = captor.getValue();
        assertThat(mailContent.getSubject()).isEqualTo("Test Subject");
        assertThat(mailContent.getHtmlBody()).isEqualTo("Test Content");
    }

    @Test
    public void testSendReport_ExceptionThrown() {
        // Given
        doThrow(new RuntimeException("Email service failed"))
                .when(emailService).sendEmail(anyString(), anyList(), any(MailContent.class));

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                emailSender.sendReport("from@test.com", "to@test.com", "Test Subject", "Test Content")
        );

        assertThat(exception.getMessage()).isEqualTo("Could not send email");
        assertThat(exception.getCause()).isNotNull();
        assertThat(exception.getCause().getMessage()).isEqualTo("Email service failed");
        verify(emailService, times(1)).sendEmail(anyString(), anyList(), any(MailContent.class));
    }

    @Test
    public void testSendReportWithCsv_Success() {
        // Given
        byte[] csvBytes = "header1,header2\nvalue1,value2".getBytes();

        // When
        boolean result = emailSender.sendReportWithCsv("from@test.com", "to@test.com",
                "Test Subject", "Test Content", csvBytes);

        // Then
        assertTrue(result);
        ArgumentCaptor<MailContent> captor = ArgumentCaptor.forClass(MailContent.class);
        verify(emailService, times(1)).sendEmail(eq("from@test.com"), anyList(), captor.capture());

        MailContent mailContent = captor.getValue();
        assertThat(mailContent.getSubject()).isEqualTo("Test Subject");
        assertThat(mailContent.getHtmlBody()).isEqualTo("Test Content");
        assertThat(mailContent.getAttachments()).isNotNull();
        assertThat(mailContent.getAttachments()).hasSize(1);
        assertThat(mailContent.getAttachments().get(0).getFilename()).isEqualTo("report.csv");
        assertThat(mailContent.getAttachments().get(0).getContentType()).isEqualTo("text/csv");
        assertThat(mailContent.getAttachments().get(0).getContent()).isEqualTo(csvBytes);
    }

    @Test
    public void testSendReportWithCsv_ExceptionThrown() {
        // Given
        byte[] csvBytes = "header1,header2\nvalue1,value2".getBytes();
        doThrow(new RuntimeException("Email service failed"))
                .when(emailService).sendEmail(anyString(), anyList(), any(MailContent.class));

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                emailSender.sendReportWithCsv("from@test.com", "to@test.com",
                        "Test Subject", "Test Content", csvBytes)
        );

        assertThat(exception.getMessage()).isEqualTo("Could not send email with CSV attachment");
        assertThat(exception.getCause()).isNotNull();
        assertThat(exception.getCause().getMessage()).isEqualTo("Email service failed");
        verify(emailService, times(1)).sendEmail(anyString(), anyList(), any(MailContent.class));
    }
}

