package com.inttra.mercury.rates.batch.application.format.detection;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.evergreen.EvergreenFormatDetector;
import com.inttra.mercury.rates.batch.application.parsing.maersk.MaerskCsvFormatDetector;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class CompositeFormatDetector implements FormatDetector {
    private final FormatDetector[] formatDetectors;

    @Inject
    public CompositeFormatDetector(MaerskCsvFormatDetector maerskCsvFormatDetector,
                                   EvergreenFormatDetector evergreenFormatDetector) {
        formatDetectors = new FormatDetector[]{maerskCsvFormatDetector, evergreenFormatDetector};
    }

    @Override
    public CarrierSpecificFormat detect(FileStorageItem fileStorageItem) {
        for (FormatDetector formatDetector : formatDetectors) {
            CarrierSpecificFormat format = formatDetector.detect(fileStorageItem);
            if (format != CarrierSpecificFormat.UNSUPPORTED) {
                log.info("Detected format for {}: ", fileStorageItem, format);
                return format;
            }
        }
        log.info("Unable to detect format for {}: ", fileStorageItem);
        return CarrierSpecificFormat.UNSUPPORTED;
    }
}
