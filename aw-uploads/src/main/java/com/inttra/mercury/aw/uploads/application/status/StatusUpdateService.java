package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.UploadStatusRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    public void markSuccessful(UpdateStatusCommand command) {
        Optional<UploadStatus> uploadStatusOptional = uploadStatusRepository.getById(
                command.getUploadTrackingId(), command.getTenantContext());
        uploadStatusOptional.ifPresent(status -> {
            status.markSuccessful();
            status.registerStatusCheck(LocalDateTime.now(clock));
            uploadStatusRepository.save(status);
        });
    }

    public void markFailed(UpdateStatusCommand command, List<String> errors) {
        Optional<UploadStatus> uploadStatusOptional = uploadStatusRepository.getById(
                command.getUploadTrackingId(), command.getTenantContext());
        uploadStatusOptional.ifPresent(status -> {
            status.markFailed(errors);
            status.registerStatusCheck(LocalDateTime.now(clock));
            uploadStatusRepository.save(status);
        });
    }

    public void statusChecked(UpdateStatusCommand command) {
        Optional<UploadStatus> uploadStatusOptional = uploadStatusRepository.getById(
                command.getUploadTrackingId(), command.getTenantContext());
        uploadStatusOptional
                .map(new StatusTimeOutFunction(LocalDateTime.now(clock), SECONDS_IN_DAY))
                .ifPresent(status -> {
                    status.registerStatusCheck(LocalDateTime.now(clock));
                    uploadStatusRepository.save(status);
                });
    }
}
