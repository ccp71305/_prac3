package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;

import static com.inttra.atlantida.helper.Predicates.isBlank;

@Singleton
public class LogFileNameFactory {
    private static final String LOG_EXT = ".log";
    private static final String DOT = ".";
    private static final int MAX_LENGTH = 8;
    private final IdFactory idFactory;

    @Inject
    public LogFileNameFactory(IdFactory idFactory) {
        this.idFactory = idFactory;
    }

    String createLogFileName(String originalFileName) {
        if (isBlank(originalFileName)) {
            return idFactory.get() + LOG_EXT;
        }
        int lastSlash = originalFileName.lastIndexOf("/");
        String fileName = originalFileName.substring(Math.max(lastSlash + 1, 0));
        String uniqueId = idFactory.get();
        if (isBlank(fileName)) {
            return uniqueId + LOG_EXT;
        }
        String uniquePart = uniqueId.substring(0, Math.min(uniqueId.length(), MAX_LENGTH));
        return fileName + DOT + uniquePart + LOG_EXT;
    }
}
