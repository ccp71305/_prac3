package com.inttra.mercury.rates.batch.application.parsing;

import com.inttra.atlantida.appianway.MetaData;
import com.inttra.mercury.rates.batch.application.txtracking.BatchWorkResult;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;

public interface BatchJob {
    BatchWorkResult start(FileStorageItem fileStorageItem, Spy spy, MetaData workflow);
}
