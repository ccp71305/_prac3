package com.inttra.mercury.webbl.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.SendEmailResult;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.RawEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.TestUtil;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
public class OutboundEmailSenderTest {
    private OutboundEmailSender emailSender;
    private RawEmailSender rawEmailSender;

    @BeforeClass
    public void setUp(){

        AmazonSimpleEmailService amazonSimpleEmailService = mock(AmazonSimpleEmailService.class);
        EmailSenderConfig emailSenderConfig = mock(EmailSenderConfig.class);
        SimpleEmailSender simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        rawEmailSender = mock(RawEmailSender.class);
        EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader(Arrays.asList("SuccessTemplate.json", "ErrorTemplate.json"));
        TemplateEmailSender templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, rawEmailSender, emailTemplatesLoader);
        emailSender = spy(new OutboundEmailSender(templateEmailSender, emailSenderConfig));

        when(amazonSimpleEmailService.sendEmail(any())).thenReturn(new SendEmailResult().withMessageId("messageId"));
        when(amazonSimpleEmailService.sendRawEmail(any())).thenReturn(new SendRawEmailResult().withMessageId("messageId"));
        when(emailSenderConfig.getSourceEmail()).thenReturn("no-reply@webbl-alpha.inttra.com");
        when(emailSenderConfig.getInternalEmails()).thenReturn(Collections.singletonList("appianway@inttra.com"));

    }

    @Test
    public void testSendSuccessEmail() throws Exception {

        List<String> recipients = List.of("abcd@e2open.com");
        BLVersion blVersion = loadBLVersion();
        Boolean isIncludeHTMLAttachment = false;
        MetaData metaData = loadMetadata();
        Map<String,Object> vars = new HashMap<>();
        vars.put("Subject", "TESTqaCARRIER EDIF Bill #1234 (vessel: MSC VENEZIA, voyage: 003R) New Document Available");
        vars.put("blNumber", "1234");
        vars.put("carrierName", "TESTqaCARRIER EDIF");
        vars.put("sourceEmail", "no-reply@webbl-alpha.inttra.com");
        vars.put("documentReceivedDate", "Thu, Mar 21, 2024 at 18:00 GMT");
        vars.put("IsIncludeHTMLAttachment",false);

        emailSender.sendSuccessEmail(recipients,blVersion,isIncludeHTMLAttachment, metaData);
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"abcd@e2open.com"},
                "no-reply@webbl-alpha.inttra.com", "TESTqaCARRIER EDIF Bill #1234 (vessel: MSC VENEZIA, voyage: 003R) New Document Available",
                null, TestUtil.loadResource("Expected_success_email.txt")),vars);

    }
    @Test
    public void testSendSuccessEmailWithIncorrectDateFormat() throws Exception {
        List<String> recipients = List.of("abcd@e2open.com");
        BLVersion blVersion = loadBLVersion();
        Boolean isIncludeHTMLAttachment = false;
        MetaData metaData = loadMetadata();
        Map<String,Object> vars = new HashMap<>();
        metaData.getProjections().put("inftpfilepickuptime", "2024-03-21");
        vars.put("Subject", "TESTqaCARRIER EDIF Bill #1234 (vessel: MSC VENEZIA, voyage: 003R) New Document Available");
        vars.put("blNumber", "1234");
        vars.put("carrierName", "TESTqaCARRIER EDIF");
        vars.put("sourceEmail", "no-reply@webbl-alpha.inttra.com");
        vars.put("documentReceivedDate", "2024-03-21");
        vars.put("IsIncludeHTMLAttachment",false);

        emailSender.sendSuccessEmail(recipients,blVersion,isIncludeHTMLAttachment, metaData);
        verify(rawEmailSender).sendEmail(new EmailContent(new String[]{"abcd@e2open.com"},
                "no-reply@webbl-alpha.inttra.com", "TESTqaCARRIER EDIF Bill #1234 (vessel: MSC VENEZIA, voyage: 003R) New Document Available",
                null, TestUtil.loadResource("Expected_Success_email_For_InvalidDate_Format.txt")),vars);

    }
    private BLVersion loadBLVersion() throws Exception {
            String jsonString =  TestUtil.loadResource("bl_link.json");
        return Json.fromJsonString(jsonString, BLVersion.class);

    }
    private MetaData loadMetadata() throws Exception {
        String jsonString =  TestUtil.loadResource("meta_data.json");
        return Json.fromJsonString(jsonString, MetaData.class);
    }
}