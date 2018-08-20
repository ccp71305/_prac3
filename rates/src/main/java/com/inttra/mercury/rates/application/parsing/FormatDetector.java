package com.inttra.mercury.rates.application.parsing;

import com.inttra.mercury.rates.infrastructure.filestorage.FileStorageItem;

public interface FormatDetector {
    CarrierSpecificFormat detect(FileStorageItem fileStorageItem);
}
