package com.inttra.mercury.booking.bridge.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.common.AWSUtil;
import com.inttra.mercury.booking.bridge.externalwrapper.exception.UnrecoverableAWSException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SNSClient {

    private final AmazonSNS amazonSNS;

    @Inject
    public SNSClient(AmazonSNS amazonSNS) {
        this.amazonSNS = amazonSNS;
    }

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
