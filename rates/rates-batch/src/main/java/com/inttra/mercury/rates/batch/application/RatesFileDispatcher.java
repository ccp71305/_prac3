package com.inttra.mercury.rates.batch.application;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.network.upload.SimpleUploadTrackingInfo;
import com.inttra.atlantida.network.upload.UploadTrackingInfo;
import com.inttra.atlantida.network.upload.UnableToTrackUploadException;
import com.inttra.atlantida.network.upload.UploadClient;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.QueueMessagesHandler;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.application.txtracking.MetaDataEnricher;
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
    private static final int BATCH_SIZE_UNKNOWN = -1;
    private static final String APPLICATION = "rates";
    private static final String TYPE = "rate";

    private final RatesFileProcessor ratesFileProcessor;
    private final ObjectMapper mapper;
    private final SpyWriter spyWriter;
    private final Clock clock;
    private final TxTracking txTracking;
    private final MetaDataEnricher metaDataEnricher;
    private final UploadClient uploadClient;

    @Inject
    public RatesFileDispatcher(RatesFileProcessor ratesFileProcessor, ObjectMapper mapper,
                               SpyWriter spyWriter, Clock clock, TxTracking txTracking,
                               MetaDataEnricher metaDataEnricher, UploadClient uploadClient) {
        this.spyWriter = spyWriter;
        this.mapper = mapper;
        this.clock = clock;
        this.ratesFileProcessor = ratesFileProcessor;
        this.txTracking = txTracking;
        this.metaDataEnricher = metaDataEnricher;
        this.uploadClient = uploadClient;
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
        metaDataEnricher.enrich(metaData);
        Event startRunEvent = txTracking.logStartRunEvent(metaData, queue.toString(), message.getBody());
        BatchWorkResult batchWorkResult = BatchWorkResult.builder()
                .batchSize(BATCH_SIZE_UNKNOWN)
                .isSuccessful(false)
                .build();

        try {
            if (!metaData.getOriginalFilename().isPresent()) {
                spy.obtainErrorData("Cannot obtain original filename from Metadata");
                throw new IllegalArgumentException("Cannot obtain original filename from Metadata");
            }
            FileStorageItem fileStorageItem = FileStorageItem.from(metaData);

            trackUpload(metaData);

            spy.obtainInfoData("File processing started: " + fileStorageItem.getOriginalFileName());
            batchWorkResult = ratesFileProcessor.process(fileStorageItem, spy, metaData);
            spy.obtainInfoData("File processing finished.");

            spyWriter.writeData(fileStorageItem, spy);
            txTracking.logSplitterSuccessCloseWorkflow(metaData);
            txTracking.logFileSuccessCloseRun(metaData, startRunEvent, message.getBody(), batchWorkResult.getBatchSize());

            queue.ack(message.getReceiptHandle());
        } catch (Exception ex) {
            spy.obtainErrorData("Error while processing message " + message, ex);
            spyWriter.writeData(spy);

            txTracking.logSplitterFailCloseWorkflow(metaData);
            txTracking.logFailureCloseEvent(metaData, startRunEvent, message.getBody(), ex.getMessage(), batchWorkResult.getBatchSize());
        }
    }

    private void trackUpload(MetaData metaData) {
        try {
            UploadTrackingInfo uploadTrackingInfo = SimpleUploadTrackingInfo.builder()
                    .fileName(metaData.getProjections().get(AppianWayConstants.Projection.PICKUP_FILENAME))
                    .inttraCompanyId(Integer.parseInt(metaData.getProjections().get(AppianWayConstants.Projection.INTTRA_COMPANY_ID)))
                    .userLoginName(metaData.getProjections().get(AppianWayConstants.Projection.LOGIN_NAME_ATTRIBUTE))
                    .userName(metaData.getProjections().get(AppianWayConstants.Projection.FIRST_NAME_ATTRIBUTE))
                    .userSurname(metaData.getProjections().get(AppianWayConstants.Projection.SUR_NAME_ATTRIBUTE))
                    .build();
            String uploadTrackingId = metaData.getProjections().get(AppianWayConstants.Projection.UPLOAD_TRACKING_ID);
            uploadClient.trackUpload(APPLICATION, TYPE, uploadTrackingId, uploadTrackingInfo);
        } catch (UnableToTrackUploadException ex) {
            throw new RuntimeException("File has to be registered as upload to proceed. Retrying.", ex);
        }
    }
}