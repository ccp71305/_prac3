package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBSaveExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.amazonaws.services.dynamodbv2.model.ExpectedAttributeValue;
import lombok.Getter;

import java.time.LocalDateTime;

public class DynamoDummyWriter<T> implements Runnable {
    private static final String NON_EXISTING_ATTRIBUTE_NAME = "423439093895859";
    private static final String DUMMY_ATTRIBUTE_VALUE = "723439099895852";
    private static final DynamoDBSaveExpression FAILING_SAVE_EXPRESSION = failingSaveExpression();

    private final DynamoDBMapper dynamoDBMapper;
    private final T dummy;

    @Getter
    private LocalDateTime lastSuccessfulWriteTime = LocalDateTime.MIN;

    DynamoDummyWriter(DynamoDBMapper dynamoDBMapper, T dummy) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.dummy = dummy;
    }

    @Override
    public void run() {
        try {
            dynamoDBMapper.save(dummy, FAILING_SAVE_EXPRESSION);

            throw new RuntimeException(dummy.getClass().getSimpleName() + " dummy did not fail to write to DynamoDB.");
        } catch (ConditionalCheckFailedException ex) {
            audit();
        }
    }

    private void audit() {
        lastSuccessfulWriteTime = LocalDateTime.now();
    }

    private static DynamoDBSaveExpression failingSaveExpression() {
        return new DynamoDBSaveExpression()
                .withExpectedEntry(
                        NON_EXISTING_ATTRIBUTE_NAME,
                        new ExpectedAttributeValue(
                                new AttributeValue(DUMMY_ATTRIBUTE_VALUE)
                        )
                );
    }
}
