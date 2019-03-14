package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Inject;
import com.google.inject.Provider;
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
    private final Provider<Clock> clock;

    @Inject
    public StatusUpdateService(UploadStatusRepository uploadStatusRepository, Provider<Clock> clock) {
        this.uploadStatusRepository = uploadStatusRepository;
        this.clock = clock;
    }

    public void markSuccessful(UploadStatus status) {
        status.markSuccessful();
        status.registerStatusCheckOccurred(LocalDateTime.now(clock.get()));
        uploadStatusRepository.save(status);
    }

    public void markFailed(UploadStatus status, List<String> errors) {
        status.markFailed(errors);
        status.registerStatusCheckOccurred(LocalDateTime.now(clock.get()));
        uploadStatusRepository.save(status);
    }

    public void statusChecked(UploadStatus status) {
        LocalDateTime now = LocalDateTime.now(clock.get());
        UploadStatus updatedStatus = new StatusTimeOutFunction(now, SECONDS_IN_DAY).apply(status);
        updatedStatus.registerStatusCheckOccurred(now);
        uploadStatusRepository.save(updatedStatus);
    }
}
