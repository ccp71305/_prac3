package com.inttra.mercury.oceanschedules.util.sns;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SNSClient implements MessageSender {
    private static final int RETRY_LIMIT = 4;
    private final AmazonSNS amazonSNS;

    @Inject
    public SNSClient(AmazonSNS amazonSNS) {
        this.amazonSNS = amazonSNS;
    }

    @Override
    public void sendMessage(String target, String content) {
        if (Strings.isNullOrEmpty(target)) {
            throw new IllegalArgumentException("SNS Target cannot be null or empty");
        }
        if (Strings.isNullOrEmpty(content)) {
            throw new IllegalArgumentException("SNS Message Content cannot be null or empty");
        }

        PublishRequest publishRequest = new PublishRequest();
        publishRequest.setTopicArn(target);
        publishRequest.setMessage(content);

        Exception lastException = null;
        int retryCount = 1;
        while (retryCount <= RETRY_LIMIT) {
            try {
                amazonSNS.publish(publishRequest);
                lastException = null;
                break;
            } catch (Exception e) {
                log.error("SNS Failure Attempt #{} due to: {}", retryCount, e.getMessage());
                lastException = e;
            }
            retryCount++;
        }
        if (lastException != null) {
            throw new RuntimeException(lastException);
        }
    }
}
