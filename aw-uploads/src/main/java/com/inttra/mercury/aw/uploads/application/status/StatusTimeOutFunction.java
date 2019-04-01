package com.inttra.mercury.aw.uploads.application.status;

import com.inttra.mercury.aw.uploads.domain.NeedsUpdateSpecification;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;

import java.time.LocalDateTime;
import java.util.function.Function;

import static java.time.temporal.ChronoUnit.SECONDS;

public final class StatusTimeOutFunction implements Function<UploadStatus, UploadStatus> {
    private static final NeedsUpdateSpecification needsUpdate = new NeedsUpdateSpecification();
    private final LocalDateTime now;
    private final long secondsToTimeOut;

    public StatusTimeOutFunction(LocalDateTime now, long secondsToTimeOut) {
        this.now = now;
        this.secondsToTimeOut = secondsToTimeOut;
    }

    @Override
    public UploadStatus apply(UploadStatus uploadStatus) {
        if (needsUpdate.test(uploadStatus) && uploadStatusRequestedBefore(uploadStatus)) {
            long secondsInPendingState = uploadStatus.getUploadDate().until(now, SECONDS);
            if (secondsInPendingState >= secondsToTimeOut) {
                uploadStatus.markAsTimedOut();
            }
        }
        return uploadStatus;
    }

    private boolean uploadStatusRequestedBefore(UploadStatus uploadStatus) {
        return !uploadStatus.getUploadDate().isEqual(uploadStatus.getLastUpdateDateTime());
    }
}
