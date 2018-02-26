package com.inttra.mercury.booking.util;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.google.inject.Inject;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import java.io.IOException;
import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;
import static com.amazonaws.retry.RetryUtils.isThrottlingException;

public class AWSSupport {

    private static final String STRING_DATA_TYPE = "String";
    private final AmazonSQS amazonSQS;
    private final AmazonS3 s3Client;

    @Inject
    public AWSSupport(AmazonS3 s3Client,AmazonSQS amazonSQS)
    {
        this.s3Client = s3Client;
        this.amazonSQS = amazonSQS;
    }


    /**
     * Create a file in a bucket
     *
     * @param bucket
     * @param fileName
     * @param content
     */
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public PutObjectResult putObjectToS3(String bucket, String fileName, String content) {
        PutObjectResult putObjectResult;
        try {
            putObjectResult = s3Client.putObject(bucket, fileName, content);
        } catch (SdkClientException e) {
            throw e;
        }

        return putObjectResult;
    }


    /**
     * send message to SQS
     *
     * @param target
     * @param content
     */
    @ExternalCall(maxAttempts = 3, retryableException = {SdkClientException.class})
    public SendMessageResult sendMessageToSQS(String target, String content) {

        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl(target);
        messageRequest.setMessageBody(content);

        SendMessageResult result;

        try {
            result = amazonSQS.sendMessage(messageRequest);
        } catch (SdkClientException e) {
            throw e;
        }

        return  result;

    }

}
