package com.inttra.mercury.cam.stream;

import com.amazonaws.services.dynamodbv2.model.OperationType;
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
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static com.inttra.mercury.cam.customer.model.Customer.CUSTOMER_KEY;

@Slf4j
public class CustomerRecordProcessor implements IRecordProcessor {

    private final Retryer<Void> retryer = RetryerBuilder.<Void>newBuilder()
            .retryIfExceptionOfType(ElasticSearchRepository.UnableToDeleteException.class)
            .withWaitStrategy(WaitStrategies.exponentialWait(100, 10, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.neverStop())
            .build();

    private final ElasticSearchRepository elasticSearchRepository;

    @Inject
    public CustomerRecordProcessor(ElasticSearchRepository elasticSearchRepository) {
        this.elasticSearchRepository = elasticSearchRepository;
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

            if (OperationType.REMOVE.toString().equals(recordAdapter.getInternalObject().getEventName())) {
                try {
                    retryer.call(() -> {
                        removeFromElasticSearch(checkpointer, record, recordAdapter);
                        return null;
                    });
                } catch (ExecutionException e) {
                    log.error("Unable to execute ES request", e);
                } catch (RetryException e) {
                    log.error("Failed after multiple retries", e);
                }
            }
        });
    }

    private void removeFromElasticSearch(IRecordProcessorCheckpointer checkpointer, Record record, RecordAdapter recordAdapter) {
        String customerKey = recordAdapter.getInternalObject().getDynamodb().getKeys().get(CUSTOMER_KEY).getS();

        log.debug("Customer remove: {}", customerKey);

        try {
            elasticSearchRepository.delete(ElasticSearchIndex.CUSTOMER.getIndexName(),
                    ElasticSearchIndex.CUSTOMER.getIndexType(), customerKey);
        } catch (ElasticSearchRepository.UnableToDeleteException e) {
            if (e.getResponseCode() == HttpStatus.SC_NOT_FOUND) {
                log.warn("Nothing to delete. Skipping record:" + record, e);
            } else {
                throw e;
            }
        }
        checkPoint(checkpointer, record);
    }

    @Override
    public void shutdown(IRecordProcessorCheckpointer checkpointer, ShutdownReason reason) {
        log.debug("Received shutdown with reason: {}", reason.name());

        if (reason == ShutdownReason.TERMINATE) {
            try {
                checkpointer.checkpoint();
            } catch (InvalidStateException | ShutdownException e) {
                throw new UnableToCheckpointException("Unable to checkpoint stream. Some records will be reprocessed again", e);
            }
        }
    }

    private void checkPoint(IRecordProcessorCheckpointer checkpointer, Record record) {
        try {
            checkpointer.checkpoint(record);
        } catch (InvalidStateException | ShutdownException e) {
            throw new UnableToCheckpointException("Unable to checkpoint stream. Some records will be reprocessed again", e);
        }
    }
}
