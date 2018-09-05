package com.inttra.mercury.rates.batch.application.format.detection;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.parsing.maersk.MaerskCsvFormatDetector;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;

@Singleton
public class CompositeFormatDetector implements FormatDetector {
    private final FormatDetector[] formatDetectors;

    @Inject
    public CompositeFormatDetector(MaerskCsvFormatDetector maerskCsvFormatDetector) {
        formatDetectors = new FormatDetector[]{maerskCsvFormatDetector};
    }

    @Override
    public CarrierSpecificFormat detect(FileStorageItem fileStorageItem) {
        for (FormatDetector formatDetector : formatDetectors) {
            CarrierSpecificFormat format = formatDetector.detect(fileStorageItem);
            if (format != CarrierSpecificFormat.UNSUPPORTED) {
                return format;
            }
        }

        return CarrierSpecificFormat.UNSUPPORTED;
    }
}
