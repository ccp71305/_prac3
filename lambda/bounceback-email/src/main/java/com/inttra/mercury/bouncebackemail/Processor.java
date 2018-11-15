package com.inttra.mercury.bouncebackemail;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bouncebackemail.model.BounceNotification;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.BlacklistService;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Processor {

    private static ObjectMapper om = new ObjectMapper();

    public void handleRequest(SNSEvent snsEvent, Context context) throws Exception {
        if(snsEvent != null && snsEvent.getRecords() != null) {
            List<SNS> snsMessageList = snsEvent.getRecords().stream().filter(Objects::nonNull)
                .map(SNSEvent.SNSRecord::getSNS).collect(Collectors.toList());
            LambdaLogger lambdaLogger = context.getLogger();
            for (SNS snsMessage : snsMessageList ) {
                processSESMessage(snsMessage, lambdaLogger);
            }
        }
    }

    private void processSESMessage(SNS snsMessage, LambdaLogger logger) throws Exception {

        if (!StringUtils.isNullOrEmpty(snsMessage.getMessage()) && !StringUtils.isNullOrEmpty(snsMessage.getMessageId())) {
            logger.log("SNS message received : " + snsMessage.getMessageId() + System.lineSeparator());

            try {
                // get email addresses from the message.
                logger.log("get email address from the message." + System.lineSeparator());
                List<String> emailAddressList = getEmailAddressList(snsMessage, logger);

                // upload the message to S3.
                logger.log("upload message to S3 & get url." + System.lineSeparator());
                String url = uploadToS3(snsMessage, logger);

                if (!StringUtils.isNullOrEmpty(url) && emailAddressList != null) {
                    BlacklistService blacklistService = new BlacklistService();

                    for (String emailAddress : emailAddressList) {
                        BlacklistEmail request = new BlacklistEmail(emailAddress, Arrays.asList(url));
                        blacklistService.addToBlacklist(request);
                    }

                    // upload the message to S3.
                    logger.log("persisted email Address to Blacklist email store." + System.lineSeparator());
                }
            } catch (Exception ex) {
                throw ex;
            }
        }
    }

    private List<String> getEmailAddressList(SNS snsMessage, LambdaLogger logger) throws IOException {
        List<String> emailAddressList = new ArrayList<>();
        if(!StringUtils.isNullOrEmpty(snsMessage.getMessage())){
            try {
                BounceNotification bounceNotification = om.readValue(snsMessage.getMessage(), BounceNotification.class);
                if(bounceNotification != null && bounceNotification.getBounce() != null && bounceNotification.getBounce().getBouncedRecipients() != null) {
                    bounceNotification.getBounce().getBouncedRecipients().stream().filter(Objects::nonNull).forEach(recipient -> {
                        if(!StringUtils.isNullOrEmpty(recipient.getEmailAddress())) {
                            emailAddressList.add(recipient.getEmailAddress());
                        }
                    });
                }
                else if(bounceNotification != null && bounceNotification.getComplaint() != null && bounceNotification.getComplaint().getComplainedRecipients() != null) {
                    bounceNotification.getComplaint().getComplainedRecipients().stream().filter(Objects::nonNull).forEach(recipient -> {
                        if(!StringUtils.isNullOrEmpty(recipient.getEmailAddress())) {
                            emailAddressList.add(recipient.getEmailAddress());
                        }
                    });
                }
            } catch (IOException e) {
                throw e;
            }
        }
        return emailAddressList;
    }

    private String uploadToS3(SNS snsMessage, LambdaLogger logger) throws Exception{
        try {
            AmazonS3 s3Client = AmazonS3ClientBuilder.standard().build();
            String fileName = snsMessage.getMessageId() + ".json";
            String fileKey = System.getenv("S3_LOCATION_KEY");
            String s3BucketName = System.getenv("S3_BUCKET_NAME");
            if(StringUtils.isNullOrEmpty(s3BucketName)) {
                throw  new Exception("S3 bucket name cannot be empty.");
            }
            fileKey = fileKey + "/" + fileName;
            s3Client.putObject(s3BucketName, fileKey , snsMessage.getMessage());
            String url = "s3://" + s3BucketName + "/" + fileKey ;
            logger.log("File uploaded to S3: "+  url + System.lineSeparator());
            return url;
        }
        catch(Exception e) {
            // The call was transmitted successfully, but Amazon S3 couldn't process
            // it, so it returned an error response.
            throw e;
        }
    }
}
