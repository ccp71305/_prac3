package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.google.inject.Singleton;

@Singleton
public class UploadStatusDynamoDBKeyFactory {
    private static final String SEPERATOR = "|";

    public String searchHashKey(String application, Integer globalParticipantId) {
        return globalParticipantId + SEPERATOR + application;
    }

    public String searchRangeKey(String type) {
        return type;
    }
}
