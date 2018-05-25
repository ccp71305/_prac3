package com.inttra.mercury.bouncebackemail;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.bouncebackemail.model.BounceNotification;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistEmail;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistService;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Processor implements RequestHandler<SNSEvent, String> {
    private static ObjectMapper om = new ObjectMapper();

    public String handleRequest(SNSEvent snsEvent, Context context) {
        if(snsEvent != null && snsEvent.getRecords() != null) {
            snsEvent.getRecords().stream().filter(Objects::nonNull)
                .map(SNSEvent.SNSRecord::getSNS).forEach(sns -> {
                    processSESMessage(sns, context.getLogger());
            });
        }
        return "done";
    }

    private void processSESMessage(SNS snsMessage, LambdaLogger logger) {
        if(!Strings.isNullOrEmpty(snsMessage.getMessage()) && !Strings.isNullOrEmpty(snsMessage.getMessageId())) {
            logger.log("SNS message received : "+ snsMessage.getMessageId() + System.lineSeparator());

            // get email addresses from the message.
            logger.log("get email address from the message." + System.lineSeparator());
            List<String> emailAddressList = getEmailAddressList(snsMessage, logger);

            // upload the message to S3.
            logger.log("upload message to S3 & get url." + System.lineSeparator());
            String url = uploadToS3(snsMessage, logger);

            if(!Strings.isNullOrEmpty(url) && emailAddressList != null) {
                BlacklistService blacklistService = new BlacklistService();

                try {

                emailAddressList.forEach(emailAddress -> {
                    BlacklistEmail request = BlacklistEmail.builder().emailAddress(emailAddress).emailMessageStorageLink(Arrays.asList(url)).build();
                    BlacklistEmail response = blacklistService.addToBlacklist(request);
                    System.out.println(request);
                    System.out.println(response);
                });

                }
                catch (Exception ex){
                    ex.printStackTrace();
                }
            }
        }
    }

    private List<String> getEmailAddressList(SNS snsMessage, LambdaLogger logger) {
        List<String> emailAddressList = new ArrayList<>();
        if(!Strings.isNullOrEmpty(snsMessage.getMessage())){
            try {
                BounceNotification bounceNotification = om.readValue(snsMessage.getMessage(), BounceNotification.class);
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

    private String uploadToS3(SNS snsMessage, LambdaLogger logger){
        try {
            AmazonS3 s3Client = AmazonS3ClientBuilder.standard().build();
            String fileName = snsMessage.getMessageId() + ".json";
            String s3BucketName = System.getenv("WORKSPACE_BUCKET_NAME");
            String fileKey = System.getenv("LOCATION_KEY");
            fileKey = Strings.isNullOrEmpty(fileKey) ?  fileName : fileKey + "/" + fileName;
            s3Client.putObject(s3BucketName, fileName, snsMessage.getMessage());
            URL url = s3Client.getUrl(s3BucketName,fileKey);
            logger.log("File uploaded to S3: "+  String.valueOf(url) + System.lineSeparator());
            return String.valueOf(url);
        }
        catch(AmazonServiceException e) {
            // The call was transmitted successfully, but Amazon S3 couldn't process
            // it, so it returned an error response.
            e.printStackTrace();
        }
        catch(SdkClientException e) {
            // Amazon S3 couldn't be contacted for a response, or the client
            // couldn't parse the response from Amazon S3.
            e.printStackTrace();
        }
        return null;
    }
}
