package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReaderFactory;
import com.inttra.mercury.rates.batch.application.parsing.maersk.TradeLaneExtractor;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateKey;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.appianway.SimpleTxTracking;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.utils.ObjectCounter;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;

import java.util.Collections;
import java.util.Optional;

@Singleton
public class MaerskBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper;
    private final PostParsingRateHandler postParsingRateHandler;
    private final TradeLaneExtractor tradeLaneExtractor;
    private final SimpleTxTracking simpleTxTracking;
    private final FilenamePrepender filenamePrepender;

    @Inject
    public MaerskBatchJob(FileStorage fileStorage, UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper,
                          PostParsingRateHandler postParsingRateHandler, TradeLaneExtractor tradeLaneExtractor,
                          SimpleTxTracking simpleTxTracking, FilenamePrepender filenamePrepender) {
        this.fileStorage = fileStorage;
        this.unresolvedRateToCanonicalRateMapper = unresolvedRateToCanonicalRateMapper;
        this.postParsingRateHandler = postParsingRateHandler;
        this.tradeLaneExtractor = tradeLaneExtractor;
        this.simpleTxTracking = simpleTxTracking;
        this.filenamePrepender = filenamePrepender;
    }

    @Override
    public BatchWorkResult start(FileStorageItem fileStorageItem, Spy spy, MetaData workflow) {
        spy.obtainDebugData("File download: " + fileStorageItem);

        String content = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());

        try (CsvReader csvReader = new CsvReaderFactory().createFrom(content)) {
            ObjectCounter<UnresolvedRateKey> objectCounter = new ObjectCounter<>();

            while (csvReader.hasNext()) {
                UnresolvedRate unresolvedRate = csvReader.next();

                Optional<String> optionalTradeCode = tradeLaneExtractor
                        .extractTradeLaneFromFileName(fileStorageItem.getOriginalFileName());
                optionalTradeCode.ifPresent(unresolvedRate.getKey()::setTradeCode);

                objectCounter.register(unresolvedRate.getKey());

                Result<CanonicalRate> canonicalRateOrError = unresolvedRateToCanonicalRateMapper.map(unresolvedRate);
                if (canonicalRateOrError.isSuccess()) {
                    postParsingRateHandler.handle(canonicalRateOrError.get(), spy, fileStorageItem, workflow);
                } else {
                    String errorMessage = "ERR: " + filenamePrepender.prependFilename(
                            fileStorageItem.getOriginalFileName(), canonicalRateOrError.getErrorString());
                    spy.obtainErrorData(errorMessage);
                    simpleTxTracking.onError(workflow, Collections.singletonList(errorMessage));
                }
            }

            if (objectCounter.duplicates()) {
                spy.obtainWarnData("ERR: " + filenamePrepender.prependFilename(
                        fileStorageItem.getOriginalFileName(), "duplicate rates detected"));
            }

            return BatchWorkResult.builder()
                    .isSuccessful(true)
                    .batchSize(objectCounter.count())
                    .build();
        } catch (Exception ex) {
            spy.obtainErrorData("ERR: " + filenamePrepender.prependFilename(
                    fileStorageItem.getOriginalFileName(), "could not process maersk rates file"), ex);
            return BatchWorkResult.failure();
        }
    }
}
