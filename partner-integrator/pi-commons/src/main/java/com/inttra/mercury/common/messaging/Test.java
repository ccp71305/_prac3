package com.inttra.mercury.common.messaging;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.amazonaws.services.sqs.model.SendMessageRequest;

public class Test {
    public static void  main(String[] args){

        AmazonSQS  sqsClient = AmazonSQSClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(
                new BasicAWSCredentials("Config.AWS_ACCESSKEY", "Config.AWS_SECRETKEY"))).
                withRegion("Config.AWS_REGION").build();

        System.out.println("HI");
        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setQueueUrl("target");
        messageRequest.setMessageBody("content");
        sqsClient.sendMessage(messageRequest);
    }
}
