package com.inttra.mercury.rates.batch.application.parsing.maersk;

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
public class MaerskCsvFormatDetector implements FormatDetector {
    private static final int EXTENSION_LENGTH = 4;
    private static final int ONE_SYMBOL_LENGTH = 1;
    public static final String LOWER_CSV_EXT = ".csv";
    public static final String UPPER_CSV_EXT = ".CSV";
    private final Pattern filenamePattern = Pattern.compile("^(.*)_(.*)_(.*)_(.*)_(.*)_(\\d+)$");

    @Override
    public CarrierSpecificFormat detect(FileStorageItem fileStorageItem) {
        String path = fileStorageItem.getOriginalFileName();
        if (path.endsWith(LOWER_CSV_EXT) || path.endsWith(UPPER_CSV_EXT)) {
            int beginIndex = path.lastIndexOf("/") + ONE_SYMBOL_LENGTH;
            int endIndex = path.length() - EXTENSION_LENGTH;
            String filename = path.substring(beginIndex, endIndex);
            log.info("Checking filename pattern {}", filename);
            if (filenamePattern.matcher(filename).matches()) {
                return CarrierSpecificFormat.MAERSK_CSV;
            }
        }
        return CarrierSpecificFormat.UNSUPPORTED;
    }
}
