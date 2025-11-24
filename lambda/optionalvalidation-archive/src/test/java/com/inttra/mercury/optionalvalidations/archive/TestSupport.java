package com.inttra.mercury.optionalvalidations.archive;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class TestSupport {
    public static final String getResourceAsString(String resource, Charset charset) throws IOException {
        try (InputStream inputStream = TestSupport.class.getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream, charset.name()).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    public static final InputStream getResource(String resource) {
        return TestSupport.class.getClassLoader().getResourceAsStream(resource);
    }

    public static final String getResourceAsString(String resource) throws IOException {
        return getResourceAsString(resource, Charset.defaultCharset());
    }

    public static String wrapInSnsEnvelope(String rawJsonPayload) {
        Map<String, Object> snsEnvelope = new HashMap<>();
        snsEnvelope.put("Type", "Notification");
        snsEnvelope.put("MessageId", "123124");
        snsEnvelope.put("TopicArn", "arn:aws:sns:us-east-1:123456789012:MyTopic");
        snsEnvelope.put("Subject", "Test Event");
        snsEnvelope.put("Message", rawJsonPayload); // raw JSON string
        snsEnvelope.put("Timestamp", "2025-12-19T10:32:20.493Z");
        snsEnvelope.put("SignatureVersion", "1");
        snsEnvelope.put("Signature", "EXAMPLE_SIGNATURE");
        snsEnvelope.put("SigningCertURL", "https://sns.us-east-1.amazonaws.com/SimpleNotificationService.pem");
        snsEnvelope.put("UnsubscribeURL", "https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe");

        try {
            return HandlerSupport.getObjectMapper().writeValueAsString(snsEnvelope);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to wrap SNS envelope", e);
        }
    }

}