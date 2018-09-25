package com.inttra.mercury.rates.batch.application.parsing.evergreen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import com.inttra.mercury.rates.batch.application.format.detection.FormatDetector;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * Evergreen is supposed to submit files in XML format, filename is containing SCAC code:
 * FORWARDING_EGLV_201909221322.xml
 */
@Slf4j
@Singleton
public class EvergreenFormatDetector implements FormatDetector {
    private static final Pattern filenamePattern = Pattern.compile(".*_EGLV_.*.xml");
    private static final int HEAD_SIZE = 200;
    private static final String RATE_ITEM_TAG = "RateItem>";
    private static final String ADDON_ITEM_TAG = "AddonItem>";

    private final FileStorage fileStorage;

    @Inject
    public EvergreenFormatDetector(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public CarrierSpecificFormat detect(FileStorageItem fileStorageItem) {
        String originalFileName = fileStorageItem.getOriginalFileName();
        if (filenamePattern.matcher(originalFileName).matches()) {
            String head = fileStorage.head(fileStorageItem.getBucket(), fileStorageItem.getPath(), HEAD_SIZE);
            if (head.contains(RATE_ITEM_TAG)) {
                return CarrierSpecificFormat.EVERGREEN_XML;
            }
            if (head.contains(ADDON_ITEM_TAG)) {
                return CarrierSpecificFormat.EVERGREEN_ADDON_XML;
            }
        }
        return CarrierSpecificFormat.UNSUPPORTED;
    }
}
