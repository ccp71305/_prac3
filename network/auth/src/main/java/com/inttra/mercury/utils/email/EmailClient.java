package com.inttra.mercury.utils.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.amazonaws.services.simpleemail.model.*;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;

import javax.inject.Inject;
import java.io.IOException;

public class EmailClient {

    private final String fromAddress;

    @Inject
    public EmailClient(ApplicationConfiguration applicationConfiguration) {
        this.fromAddress = applicationConfiguration.getMailConfig().getSenderEmailAddress();
    }

    private void sendMessage(String to, Message message) {
        try {
            AmazonSimpleEmailService client = AmazonSimpleEmailServiceClientBuilder.defaultClient();
            SendEmailRequest request = new SendEmailRequest()
                    .withDestination(new Destination().withToAddresses(to))
                    .withSource(fromAddress)
                    .withMessage(message);
            client.sendEmail(request);
        } catch (Exception ex) {

        }
    }

    public static void main(String[] args) throws IOException {
        Message message = new Message().withBody(new Body().withHtml(new Content().withCharset("UTF-8").withData("<h1>Amazon SES test (AWS SDK for Java)</h1>"
                + "<p>This email was sent with <a href='https://aws.amazon.com/ses/'>"
                + "Amazon SES</a> using the <a href='https://aws.amazon.com/sdk-for-java/'>"
                + "AWS SDK for Java</a>")))
                .withSubject(new Content().withCharset("UTF-8").withData("Amazon SES test (AWS SDK for Java)"));

    }

}
