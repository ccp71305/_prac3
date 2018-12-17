package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.google.inject.Singleton;

@Singleton
public class UploadStatusDynamoDBKeyFactory {
    private static final String SEPARATOR = "|";

    public String searchByAppHashKey(Integer globalParticipantId, String application) {
        return globalParticipantId + SEPARATOR + application;
    }

    public String searchByAppAndTypeHashKey(Integer globalParticipantId, String application, String type) {
        return globalParticipantId + SEPARATOR + application + SEPARATOR + type;
    }
}
