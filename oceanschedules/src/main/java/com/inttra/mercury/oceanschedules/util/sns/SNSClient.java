package com.inttra.mercury.oceanschedules.util.sns;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.ProcessException;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SNSClient implements MessageSender {
    private static final int RETRY_LIMIT = 3;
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

        int retryCount = 0;
        while (retryCount++ < RETRY_LIMIT) {
            try {
                amazonSNS.publish(publishRequest);
                return;
            } catch (SdkClientException e) {
                if (!AWSUtil.isRetryable(e)) {
                    throw new ProcessException(String.format("Unable to send message %s to SNS topic %s", content, target), e);
                } else {
                    log.error("Unable to send message {} to SNS topic {}, attempt #{}", content, target, retryCount, e);
                }
            }
        }
        throw new ProcessException("S3 Listing objects - Reached maximum number of retires");
    }
}
