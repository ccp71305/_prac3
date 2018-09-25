package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import com.inttra.mercury.rates.batch.application.format.detection.FormatDetector;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * Maersk is supposed to submit files in csv format and specific naming pattern:
 * CustomerName_Carrier_Route_Commodity_ContractNumber_SequenceNumber
 */
@Slf4j
@Singleton
public class MaerskCsvFormatDetector implements FormatDetector {
    private static final Pattern filenamePattern = Pattern.compile(".*_(MAEU|SAFM)_.*.csv");

    @Override
    public CarrierSpecificFormat detect(FileStorageItem fileStorageItem) {
        String path = fileStorageItem.getOriginalFileName();
        if (filenamePattern.matcher(path).matches()) {
            return CarrierSpecificFormat.MAERSK_CSV;
        }
        return CarrierSpecificFormat.UNSUPPORTED;
    }
}
