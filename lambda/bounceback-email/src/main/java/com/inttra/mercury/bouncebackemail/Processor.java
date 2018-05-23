package com.inttra.mercury.bouncebackemail;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.bouncebackemail.model.BounceNotification;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Processor {

    private static ObjectMapper om = new ObjectMapper();
    public void handleSNSEventFromSESBounce(SNSEvent snsEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        List<String> emailAddressList = getEmailAddressList(snsEvent);
        System.out.println(emailAddressList);
    }

    private List<String> getEmailAddressList(SNSEvent snsEvent) {
        List<String> emailAddressList = new ArrayList<String>();
        if(snsEvent != null && snsEvent.getRecords() != null) {
            snsEvent.getRecords().stream().filter(Objects::nonNull)
                .map(SNSEvent.SNSRecord::getSNS).forEach(sns -> {
                emailAddressList.addAll(getEmailAddressList(sns.getMessage()));
            });
        }
        return emailAddressList;
    }

    private List<String> getEmailAddressList(String snsMessage) {
        List<String> emailAddressList = new ArrayList<>();
        if(!Strings.isNullOrEmpty(snsMessage)){
            try {
                BounceNotification bounceNotification = om.readValue(snsMessage, BounceNotification.class);
                if(bounceNotification != null && bounceNotification.getBounce() != null && bounceNotification.getBounce().getBouncedRecipients() != null) {
                    bounceNotification.getBounce().getBouncedRecipients().stream().filter(Objects::nonNull).forEach(recipient -> {
                        if(!Strings.isNullOrEmpty(recipient.getEmailAddress())) {
                            emailAddressList.add(recipient.getEmailAddress());
                        }
                    });
                }
                else if(bounceNotification != null && bounceNotification.getComplaint() != null && bounceNotification.getComplaint().getComplainedRecipients() != null) {
                    bounceNotification.getComplaint().getComplainedRecipients().stream().filter(Objects::nonNull).forEach(recipient -> {
                        if(!Strings.isNullOrEmpty(recipient.getEmailAddress())) {
                            emailAddressList.add(recipient.getEmailAddress());
                        }
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return emailAddressList;
    }
}
