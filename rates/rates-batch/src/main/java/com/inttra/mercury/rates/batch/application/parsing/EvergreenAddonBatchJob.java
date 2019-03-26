package com.inttra.mercury.rates.batch.application.parsing;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.spy.FilenamePrepender;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.commons.api.v1.Addons;
import com.inttra.mercury.rates.commons.application.AddonToCanonicalMapper;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class EvergreenAddonBatchJob implements BatchJob {
    private final FileStorage fileStorage;
    private final XmlMapper xmlMapper;
    private final AddonToCanonicalMapper addonToCanonicalMapper;
    private final PostParsingAddonHandler postParsingAddonHandler;
    private final FilenamePrepender filenamePrepender;

    @Inject
    public EvergreenAddonBatchJob(FileStorage fileStorage, XmlMapper xmlMapper, AddonToCanonicalMapper addonToCanonicalMapper,
                                  PostParsingAddonHandler postParsingAddonHandler, FilenamePrepender filenamePrepender) {
        this.fileStorage = fileStorage;
        this.xmlMapper = xmlMapper;
        this.postParsingAddonHandler = postParsingAddonHandler;
        this.addonToCanonicalMapper = addonToCanonicalMapper;
        this.filenamePrepender = filenamePrepender;
    }

    @Override
    public BatchWorkResult start(FileStorageItem fileStorageItem, Spy spy, MetaData workflow) {
        try {
            List<CanonicalAddon> canonicalAddons = getCanonicalAddons(fileStorageItem, spy);

            for (CanonicalAddon canonicalAddon : canonicalAddons) {
                postParsingAddonHandler.handle(canonicalAddon, spy, fileStorageItem, workflow);
            }

            return BatchWorkResult.builder()
                    .isSuccessful(true)
                    .batchSize(canonicalAddons.size())
                    .build();
        } catch (Exception ex) {
            spy.obtainErrorData("ERR: " + filenamePrepender.prependFilename(
                    fileStorageItem.getOriginalFileName(), "could not process evergreen addons file"), ex);
            return BatchWorkResult.failure();
        }
    }

    private List<CanonicalAddon> getCanonicalAddons(FileStorageItem fileStorageItem, Spy spy) {
        try {
            spy.obtainDebugData("File download: " + fileStorageItem);
            String ratesXml = fileStorage.get(fileStorageItem.getBucket(), fileStorageItem.getPath());
            Addons rates = xmlMapper.readValue(ratesXml, Addons.class);
            return rates.getAddonItem().stream()
                    .map(addonToCanonicalMapper)
                    .collect(Collectors.toList());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

}
