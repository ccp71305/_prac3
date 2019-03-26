package com.inttra.mercury.rates.batch.application.spy;

import com.google.inject.Singleton;

@Singleton
public class FilenamePrepender {
    private static final String DELIMITER = " | ";

    public String prependFilename(String filename, String error) {
        return filename + DELIMITER + error;
    }
}
