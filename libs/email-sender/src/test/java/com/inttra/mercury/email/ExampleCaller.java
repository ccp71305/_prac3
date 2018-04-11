package com.inttra.mercury.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClient;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Example of how to call template email API
 */
public class ExampleCaller {

    AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClient.builder()
        .build();
    SimpleEmailSender simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
    EmailTemplatesLoader emailTemplatesLoader;

    {
        try {
            emailTemplatesLoader = new EmailTemplatesLoader();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    TemplateEmailSender templateEmailSender = new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader);

    public ExampleCaller() throws IOException {
    }

    public void send() {
        Map<String, Object> vars = new HashMap<>();
        // default
        vars.put("firstName", "xin");
        vars.put("lastName", "wang");

        Map<String, Object> jacky = new HashMap<>();
        jacky.put("firstName", "Jacky");
        jacky.put("lastName", "Chen");
        Map<String, Object> jet = new HashMap<>();
        jet.put("firstName", "Jet");
        jet.put("lastName", "Li");
        Map<String, Object> bruce = new HashMap<>();
        bruce.put("firstName", "Bruce");
        bruce.put("lastName", "Lee");

        vars.put("friends", Arrays.asList(jacky, jet, bruce));

        templateEmailSender.sendTemplateEmail("ExampleTemplate", "xin.wang@inttra.com", "xin", vars);
    }

//    public static void main(String[] args) throws IOException {
//        ExampleCaller exampleCaller = new ExampleCaller();
//        exampleCaller.send();
//    }

}
