package com.inttra.mercury.rates.batch.application.parsing;

import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;

public interface BatchJob {
    void start(FileStorageItem fileStorageItem, InformationLogger logger);
}
