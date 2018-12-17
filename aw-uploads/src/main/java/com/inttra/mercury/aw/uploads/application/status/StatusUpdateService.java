package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Singleton
public final class StatusUpdateService {
    public static final int SECONDS_IN_DAY = 60 * 60 * 24;
    private final UploadStatusRepository uploadStatusRepository;
    private final Clock clock;

    @Inject
    public StatusUpdateService(UploadStatusRepository uploadStatusRepository, Clock clock) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.clock = clock;
    }

    public void markSuccessful(UploadStatus status) {
        status.markSuccessful();
        status.registerStatusCheck(LocalDateTime.now(clock));
        uploadStatusRepository.save(status);
    }

    public void markFailed(UploadStatus status, List<String> errors) {
        status.markFailed(errors);
        status.registerStatusCheck(LocalDateTime.now(clock));
        uploadStatusRepository.save(status);
    }

    public void statusChecked(UploadStatus status) {
        UploadStatus updatedStatus = new StatusTimeOutFunction(LocalDateTime.now(clock), SECONDS_IN_DAY).apply(status);
        updatedStatus.registerStatusCheck(LocalDateTime.now(clock));
        uploadStatusRepository.save(updatedStatus);
    }
}
