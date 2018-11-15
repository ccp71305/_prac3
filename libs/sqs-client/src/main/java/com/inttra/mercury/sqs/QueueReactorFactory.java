package com.inttra.mercury.sqs;

import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import static com.google.common.base.Preconditions.checkNotNull;

@Singleton
public class QueueReactorFactory {
    private final AmazonSQS amazonSQS;

    @Inject
    QueueReactorFactory(AmazonSQS amazonSQS) {
        this.amazonSQS = checkNotNull(amazonSQS);
    }

    public QueueReactor create(QueueConfig queueConfig, MessagesHandler messagesHandler) {
        PickUpQueue pickUpQueue = new RateLimitingQueue(
                new SQSPickUpQueue(amazonSQS, queueConfig),
                queueConfig);
        return new QueueReactor(pickUpQueue, messagesHandler);
    }
}
