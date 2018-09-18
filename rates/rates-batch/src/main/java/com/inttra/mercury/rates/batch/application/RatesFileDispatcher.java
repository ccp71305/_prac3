package com.inttra.mercury.rates.batch.application;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.MessagesHandler;
import com.inttra.mercury.rates.batch.infrastructure.PickUpQueue;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.appianway.Event;
import com.inttra.mercury.rates.batch.infrastructure.appianway.MetaData;
import com.inttra.mercury.rates.batch.infrastructure.appianway.TxTracking;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.logging.InMemorySpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.LoggingSpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.PrettifiedSpy;
import com.inttra.mercury.rates.batch.infrastructure.logging.SpyReportMeta;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.List;

@Slf4j
@Singleton
public class RatesFileDispatcher implements MessagesHandler {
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
    public void onMessagesPolled(PickUpQueue queue, List<Message> messages) {
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                handleMessage(queue, message);
            }
        }
    }

    private void handleMessage(PickUpQueue queue, Message message) {
        Spy spy = new PrettifiedSpy(new LoggingSpy(new InMemorySpy()), clock);
        spy.obtainDebugData("Message for processing: " + message);

        MetaData metaData = MetaData.from(message, mapper);
        Event startRunEvent = txTracking.start(metaData, queue.toString());

        try {
            if (!metaData.getOriginalFilename().isPresent()) {
                spy.obtainErrorData("Cannot obtain original filename from Metadata");
                throw new IllegalArgumentException("Cannot obtain original filename from Metadata");
            }
            FileStorageItem fileStorageItem = FileStorageItem.from(metaData);
            ratesFileProcessor.process(fileStorageItem, spy);

            spy.obtainDebugData("Sending acknowledge to queue");
            SpyReportMeta spyReportMeta = spyWriter.writeData(spy);

            txTracking.success(startRunEvent, metaData, spyReportMeta.getReportPath());
            queue.ack(message.getReceiptHandle());
        } catch (Exception ex) {
            spy.obtainErrorData("Error while processing message " + message, ex);
            SpyReportMeta spyReportMeta = spyWriter.writeData(spy);

            txTracking.failure(startRunEvent, metaData, spyReportMeta.getReportPath());
        }
    }
}