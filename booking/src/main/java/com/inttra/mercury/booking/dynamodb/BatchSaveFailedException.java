package com.inttra.mercury.booking.dynamodb;

import java.util.List;
import java.util.stream.Collectors;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;

public class BatchSaveFailedException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public BatchSaveFailedException(List<DynamoDBMapper.FailedBatch> failedBatches) {
        super(failedBatches.stream()
                .map(batch -> batch.getException().getMessage())
                .collect(Collectors.joining("\n")));
    }
}
