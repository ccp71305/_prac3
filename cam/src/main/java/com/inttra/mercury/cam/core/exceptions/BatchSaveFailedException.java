package com.inttra.mercury.cam.core.exceptions;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;

import java.util.List;
import java.util.stream.Collectors;

public class BatchSaveFailedException extends RuntimeException {
    private final List<DynamoDBMapper.FailedBatch> failedBatches;

    public BatchSaveFailedException(List<DynamoDBMapper.FailedBatch> failedBatches) {
        super(failedBatches.stream()
                .map(batch -> batch.getException().getMessage())
                .collect(Collectors.joining("\n")));
        this.failedBatches = failedBatches;
    }

    public List<DynamoDBMapper.FailedBatch> getFailedBatches() {
        return failedBatches;
    }
}
