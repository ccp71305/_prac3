package com.inttra.mercury.oceanschedules.process.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;
import static com.amazonaws.retry.RetryUtils.isThrottlingException;

@Slf4j
@Singleton
public class SNSClient implements MessageSender {

    private final AmazonSNS amazonSNS;

    @Inject
    public SNSClient(AmazonSNS amazonSNS) {
        this.amazonSNS = amazonSNS;
    }

    @Override
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public void sendMessage(String target, String content) {

        PublishRequest publishRequest = new PublishRequest();
        publishRequest.setTopicArn(target);
        publishRequest.setMessage(content);

        try {
            amazonSNS.publish(publishRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Sending failed to %s: %s", target, e.getMessage()), e);
            }

            throw e;
        }
    }
}
