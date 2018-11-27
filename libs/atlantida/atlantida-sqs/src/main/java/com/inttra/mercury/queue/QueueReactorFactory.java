package com.inttra.mercury.queue;

import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueConfig;
import com.inttra.atlantida.queue.QueueMessagesHandler;

@Singleton
public class QueueReactorFactory {
    private final AmazonSQS amazonSQS;

    @Inject
    QueueReactorFactory(AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
    }

    public QueueReactor create(QueueConfig queueConfig, QueueMessagesHandler queueMessagesHandler) {
        PickUpQueue pickUpQueue = new SQSPickUpQueue(amazonSQS, queueConfig);
        return new QueueReactor(pickUpQueue, queueMessagesHandler);
    }
}
