package com.inttra.mercury.rates.api.application.parsing;

import com.inttra.mercury.rates.api.infrastructure.filestorage.FileStorageItem;

public interface FormatDetector {
    CarrierSpecificFormat detect(FileStorageItem fileStorageItem);
}
