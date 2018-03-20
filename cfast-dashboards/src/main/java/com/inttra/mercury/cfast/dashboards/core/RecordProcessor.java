package com.inttra.mercury.cfast.dashboards.core;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.dynamodbv2.model.StreamRecord;
import com.amazonaws.services.dynamodbv2.streamsadapter.model.RecordAdapter;
import com.amazonaws.services.kinesis.clientlibrary.exceptions.InvalidStateException;
import com.amazonaws.services.kinesis.clientlibrary.exceptions.ShutdownException;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessor;
import com.amazonaws.services.kinesis.clientlibrary.interfaces.IRecordProcessorCheckpointer;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.ShutdownReason;
import com.amazonaws.services.kinesis.model.Record;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.inttra.mercury.cfast.dashboards.framework.Subscriber;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class RecordProcessor implements IRecordProcessor {

    private final Subscriber<Map<String, AttributeValue>> subscriber;

    private final Retryer<Void> retryer = RetryerBuilder.<Void>newBuilder()
            .withWaitStrategy(WaitStrategies.exponentialWait(100, 30, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.neverStop())
            .build();

    public RecordProcessor(Subscriber<Map<String, AttributeValue>> subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void initialize(String shardId) {
        log.debug("Received initialize with shardId: {}", shardId);
        //do nothing
    }

    @Override
    public void processRecords(List<Record> records, IRecordProcessorCheckpointer checkpointer) {
        log.debug("Received {} records", records.size());

        records.forEach(record -> {
            RecordAdapter recordAdapter = (RecordAdapter) record;

            String eventName = recordAdapter.getInternalObject().getEventName();
            StreamRecord streamRecord = recordAdapter.getInternalObject().getDynamodb();

            tryUntilSucceed(() -> {
                try {
                    if (OperationType.INSERT.toString().equals(eventName)) {
                        subscriber.onAdd(streamRecord.getNewImage());
                        checkpointer.checkpoint(record);
                    } else if (OperationType.MODIFY.toString().equals(eventName)) {
                        subscriber.onUpdate(streamRecord.getOldImage(), streamRecord.getNewImage());
                        checkpointer.checkpoint(record);
                    } else if (OperationType.REMOVE.toString().equals(eventName)) {
                        subscriber.onRemove(streamRecord.getOldImage());
                        checkpointer.checkpoint(record);
                    }
                } catch (InvalidStateException | ShutdownException e) {
                    log.error("Unable to checkpoint", e);
                }
            }, record);
        });
    }

    private void tryUntilSucceed(Runnable process, Record record) {
        try {
            retryer.call(() -> {
                process.run();
                return null;
            });
        } catch (ExecutionException | RetryException e) {
            log.error("Unable to process record {}", record);
        }
    }

    @Override
    public void shutdown(IRecordProcessorCheckpointer checkpointer, ShutdownReason reason) {
        log.debug("Received shutdown with reason: {}", reason.name());

        if (reason == ShutdownReason.TERMINATE) {
            try {
                checkpointer.checkpoint();
            } catch (InvalidStateException | ShutdownException e) {
                log.error("Unable to checkpoint", e);
            }
        }
    }
}
