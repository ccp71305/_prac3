package com.inttra.mercury.rates.batch.application.parsing;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader;
import com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReaderFactory;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateKey;
import com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.utils.ObjectCounter;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;

import java.util.Optional;

@Singleton
public class MaerskBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper;
    private final PostParsingRateHandler postParsingRateHandler;

    @Inject
    public MaerskBatchJob(FileStorage fileStorage, UnresolvedRateToCanonicalRateMapper unresolvedRateToCanonicalRateMapper,
                          PostParsingRateHandler postParsingRateHandler) {
        this.fileStorage = fileStorage;
        this.unresolvedRateToCanonicalRateMapper = unresolvedRateToCanonicalRateMapper;
        this.postParsingRateHandler = postParsingRateHandler;
    }

    @Override
    public void start(FileStorageItem fileStorageItem, Spy spy) {
        spy.obtainDebugData("File download: " + fileStorageItem);

        String content = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());

        try (CsvReader csvReader = new CsvReaderFactory().createFrom(content)) {
            ObjectCounter<UnresolvedRateKey> objectCounter = new ObjectCounter<>();

            while (csvReader.hasNext()) {
                UnresolvedRate unresolvedRate = csvReader.next();

                Optional<String> optionalTradeCode = getTradeCodeFromFileName(fileStorageItem.getOriginalFileName());
                optionalTradeCode.ifPresent(unresolvedRate.getKey()::setTradeCode);

                objectCounter.register(unresolvedRate.getKey());

                Result<CanonicalRate> canonicalRateOrError = unresolvedRateToCanonicalRateMapper.map(unresolvedRate);
                if (canonicalRateOrError.isSuccess()) {
                    postParsingRateHandler.handle(canonicalRateOrError.get(), spy, fileStorageItem);
                } else {
                    spy.obtainErrorData("Error during mapping to canonical rate. " + canonicalRateOrError.getErrorString());
                }
            }

            if (objectCounter.duplicates()) {
                spy.obtainWarnData("Duplicate rates detected.");
            }
        } catch (Exception ex) {
            spy.obtainErrorData("Error during processing", ex);
        }
    }

    private Optional<String> getTradeCodeFromFileName(String fileName) {
        try {
            return Optional.of(fileName.split("_")[2]);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
