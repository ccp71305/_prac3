package com.inttra.mercury.utils.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.amazonaws.services.simpleemail.model.*;
import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;


public class EmailClient {

    private final String fromAddress;

    @Inject
    public EmailClient(ApplicationConfiguration applicationConfiguration) {
        this.fromAddress = applicationConfiguration.getMailConfig().getSenderEmailAddress();
    }

    public void sendClientSetupMail(String to, String message) {
        try {
            AmazonSimpleEmailService client = AmazonSimpleEmailServiceClientBuilder.defaultClient();
            SendEmailRequest request = new SendEmailRequest()
                    .withDestination(new Destination().withToAddresses(to))
                    .withSource(fromAddress)
                    .withMessage(new Message().withBody(new Body().withHtml(new Content().withCharset("UTF-8").withData(message)))
                            .withSubject(new Content().withCharset("UTF-8").withData("INTTRA API Setup")));
            client.sendEmail(request);
        } catch (Exception ex) {

        }
    }

}
