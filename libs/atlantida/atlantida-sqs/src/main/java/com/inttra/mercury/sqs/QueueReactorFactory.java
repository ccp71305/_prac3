package com.inttra.mercury.sqs;

import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.sqs.PickUpQueue;
import com.inttra.atlantida.sqs.QueueConfig;
import com.inttra.atlantida.sqs.QueueMessagesHandler;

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
