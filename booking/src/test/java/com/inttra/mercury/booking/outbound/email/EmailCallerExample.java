package com.inttra.mercury.booking.outbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClient;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;

import java.util.Collections;

public class EmailCallerExample {

    AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClient.builder().build();
    SimpleEmailSender simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
    EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader();
    TemplateEmailSender templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader);
    EmailVariablesConverter emailVariablesConverter = new EmailVariablesConverter();
    OutboundEmailSender outboundEmailSender = new OutboundEmailSender(templateEmailSender, emailVariablesConverter);

    public EmailCallerExample() throws Exception {
    }

    public void send() throws Exception {
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        outboundEmailSender.sendSuccessEmail(request, Collections.singletonList("xin.wang@inttra.com"));
    }

    public static void main(String[] args) throws Exception {
        EmailCallerExample exampleCaller = new EmailCallerExample();
        exampleCaller.send();
    }
}
