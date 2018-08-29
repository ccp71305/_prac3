package com.inttra.mercury.rates.batch.application.format.detection;

import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;

public interface FormatDetector {
    CarrierSpecificFormat detect(FileStorageItem fileStorageItem);
}
