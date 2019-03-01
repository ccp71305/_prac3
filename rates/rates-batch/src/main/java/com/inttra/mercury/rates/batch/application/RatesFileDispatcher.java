package com.inttra.mercury.rates.batch.application;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.logging.InMemorySpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.LoggingSpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.PrettifiedSpy;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.List;

@Slf4j
@Singleton
public class RatesFileDispatcher implements QueueMessagesHandler {
    private static final int NO_BATCH_PROCESSED = -1;
    private final RatesFileProcessor ratesFileProcessor;
    private final ObjectMapper mapper;
    private final SpyWriter spyWriter;
    private final Clock clock;
    private final TxTracking txTracking;

    @Inject
    public RatesFileDispatcher(RatesFileProcessor ratesFileProcessor, ObjectMapper mapper,
                               SpyWriter spyWriter, Clock clock, TxTracking txTracking) {
        this.spyWriter = spyWriter;
        this.mapper = mapper;
        this.clock = clock;
        this.ratesFileProcessor = ratesFileProcessor;
        this.txTracking = txTracking;
    }

    @Timed
    @Override
    public void onMessagesPolled(PickUpQueue queue, List<QueueMessage> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (QueueMessage message : messages) {
                handleMessage(queue, message);
            }
        }
    }

    private void handleMessage(PickUpQueue queue, QueueMessage message) {
        Spy spy = new PrettifiedSpy(new LoggingSpy(new InMemorySpy()), clock);
        spy.obtainInfoData("Message for processing: " + message.getBody());

        MetaData metaData = MetaData.from(message, mapper);
        Event startRunEvent = txTracking.logStartRunEvent(metaData, queue.toString(), message.getBody());

        try {
            if (!metaData.getOriginalFilename().isPresent()) {
                spy.obtainErrorData("Cannot obtain original filename from Metadata");
                throw new IllegalArgumentException("Cannot obtain original filename from Metadata");
            }
            FileStorageItem fileStorageItem = FileStorageItem.from(metaData);

            spy.obtainInfoData("File processing started: " + fileStorageItem.getOriginalFileName());
            ratesFileProcessor.process(fileStorageItem, spy);
            spy.obtainInfoData("File processing finished.");

            spyWriter.writeData(fileStorageItem, spy);
            txTracking.logSplitterSuccessCloseWorkflow(metaData);
            txTracking.logFileSuccessCloseRun(metaData, startRunEvent, message.getBody(), 0);

            queue.ack(message.getReceiptHandle());
        } catch (Exception ex) {
            spy.obtainErrorData("Error while processing message " + message, ex);
            spyWriter.writeData(spy);

            txTracking.logSplitterFailCloseWorkflow(metaData);
            txTracking.logFailureCloseEvent(metaData, startRunEvent, message.getBody(), ex.getMessage(), NO_BATCH_PROCESSED);
        }
    }
}