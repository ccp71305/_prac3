package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class S3SpyWriter implements SpyWriter {
    private static final String S3_PATH_DELIMITER = "/";

    private final S3FileStorage s3FileStorage;
    private final UniqueIdFactory idFactory;
    private final String bucket;
    private final String folder;

    @Override
    public void writeData(Spy spy) {
        String path = folder + S3_PATH_DELIMITER + idFactory.createUniqueId() + ".log";
        String content = String.join("\n", spy.getData());
        s3FileStorage.put(bucket, path, content);
    }

}
