package com.inttra.mercury.webbl.outbound.email;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.TestUtil;
import com.inttra.mercury.webbl.validation.ValidationError;
import com.inttra.mercury.webbl.util.MessageSupport;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link OutboundEmailSender}.
 * Migrated from legacy email-sender library (AWS SDK 1.x) to cloud-sdk SES (AWS SDK 2.x).
 */
@Slf4j
public class OutboundEmailSenderTest {

    private static final String SOURCE_EMAIL = "no-reply@webbl-alpha.inttra.com";

    private EmailService emailService;
    private OutboundEmailSender emailSender;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setUp() {
        emailService = mock(EmailService.class);
        EmailResultCollector<EmailSendResult> mockCollector = mock(EmailResultCollector.class);
        when(mockCollector.getSucceededEmailList()).thenReturn(List.of());
        when(mockCollector.getFailedEmailList()).thenReturn(List.of());
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(mockCollector);
        emailSender = new OutboundEmailSender(emailService, SOURCE_EMAIL);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSendSuccessEmail() throws Exception {
        List<String> recipients = List.of("abcd@e2open.com");
        BLVersion blVersion = loadBLVersion();
        Boolean isIncludeHTMLAttachment = false;
        MetaData metaData = loadMetadata();

        emailSender.sendSuccessEmail(recipients, blVersion, isIncludeHTMLAttachment, metaData);

        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<String>> recipientCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map<String, Object>> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService).sendTemplateEmail(templateCaptor.capture(), recipientCaptor.capture(), varsCaptor.capture());

        assertThat(templateCaptor.getValue()).isEqualTo("SuccessTemplate");
        assertThat(recipientCaptor.getValue()).containsExactly("abcd@e2open.com");

        Map<String, Object> vars = varsCaptor.getValue();
        assertThat(vars.get("blNumber")).isEqualTo("1234");
        assertThat(vars.get("sourceEmail")).isEqualTo(SOURCE_EMAIL);
        assertThat(vars.get("IsIncludeHTMLAttachment")).isEqualTo(false);
        assertThat(vars.get("documentReceivedDate")).isEqualTo("Thu, Mar 21, 2024 at 18:00 GMT");
        assertThat((String) vars.get("Subject")).contains("Bill #1234").contains("New Document Available");
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSendSuccessEmailWithIncorrectDateFormat() throws Exception {
        List<String> recipients = List.of("abcd@e2open.com");
        BLVersion blVersion = loadBLVersion();
        Boolean isIncludeHTMLAttachment = false;
        MetaData metaData = loadMetadata();
        metaData.getProjections().put("inftpfilepickuptime", "2024-03-21");

        emailSender.sendSuccessEmail(recipients, blVersion, isIncludeHTMLAttachment, metaData);

        ArgumentCaptor<Map<String, Object>> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService).sendTemplateEmail(eq("SuccessTemplate"), eq(recipients), varsCaptor.capture());

        Map<String, Object> vars = varsCaptor.getValue();
        // When date format is invalid, the raw string is returned
        assertThat(vars.get("documentReceivedDate")).isEqualTo("2024-03-21");
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSendErrorEmail() throws Exception {
        List<String> recipients = List.of("abcd@e2open.com");
        Boolean isIncludeHTMLAttachment = false;
        MetaData metaData = loadMetadata();
        final MessageSupport messages = new MessageSupport("ValidationError");
        List<ValidationError> errors = new ArrayList<>();
        errors.add(ValidationError.builder().key("2002").code("2002")
                .message("Unable to find carrier by scac code EGLV").messages(messages).build());

        emailSender.sendErrorEmails(recipients, errors, metaData, isIncludeHTMLAttachment);

        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List<String>> recipientCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map<String, Object>> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService).sendTemplateEmail(templateCaptor.capture(), recipientCaptor.capture(), varsCaptor.capture());

        assertThat(templateCaptor.getValue()).isEqualTo("ErrorTemplate");
        assertThat(recipientCaptor.getValue()).containsExactly("abcd@e2open.com");

        Map<String, Object> vars = varsCaptor.getValue();
        assertThat(vars.get("fileName")).isEqualTo("EGLV_blNum123.pdf");
        assertThat(vars.get("sourceEmail")).isEqualTo(SOURCE_EMAIL);
        assertThat(vars.get("IsIncludeHTMLAttachment")).isEqualTo(false);
        assertThat(vars.get("scacCode")).isEqualTo("EGLV");
        assertThat(vars.get("validationErrors")).isEqualTo(errors);
        assertThat((String) vars.get("Subject")).contains("Error Detected").contains("EGLV_blNum123.pdf");
    }

    @Test
    public void testSendSuccessEmail_NullRecipients_ReturnsNull() {
        assertThat(emailSender.sendSuccessEmail(null, new BLVersion(), false, mock(MetaData.class))).isNull();
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendSuccessEmail_EmptyRecipients_ReturnsNull() {
        assertThat(emailSender.sendSuccessEmail(List.of(), new BLVersion(), false, mock(MetaData.class))).isNull();
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendErrorEmails_NullRecipients_ReturnsNull() {
        assertThat(emailSender.sendErrorEmails(null, List.of(), mock(MetaData.class), false)).isNull();
        verifyNoInteractions(emailService);
    }

    @Test
    public void testSendErrorEmails_EmptyRecipients_ReturnsNull() {
        assertThat(emailSender.sendErrorEmails(List.of(), List.of(), mock(MetaData.class), false)).isNull();
        verifyNoInteractions(emailService);
    }

    private BLVersion loadBLVersion() throws Exception {
        String jsonString = TestUtil.loadResource("bl_link.json");
        return Json.fromJsonString(jsonString, BLVersion.class);
    }

    private MetaData loadMetadata() throws Exception {
        String jsonString = TestUtil.loadResource("meta_data.json");
        return Json.fromJsonString(jsonString, MetaData.class);
    }
}
