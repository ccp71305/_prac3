package com.inttra.mercury.aw.uploads.application.status;

import com.inttra.mercury.aw.uploads.domain.StatusType;
import com.inttra.mercury.aw.uploads.domain.UploadStatus;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class StatusTimeOutFunctionTest {
    @Test
    public void shouldTimeOutStatus() {
        LocalDateTime clock10min = LocalDateTime.of(2018, 12, 16, 3, 10, 0);
        LocalDateTime clock11min = LocalDateTime.of(2018, 12, 16, 3, 11, 0);
        UploadStatus status = new UploadStatus("abc.xml",
                "cfast",
                "supply",
                "id",
                clock10min,
                clock10min,
                0,
                "dev",
                StatusType.PROCESSING,
                null,
                Collections.emptyList(), 0, 0, 0);
        status.registerStatusCheckOccurred(clock11min);
        StatusTimeOutFunction statusTimeOutFunction = new StatusTimeOutFunction(clock11min, 60);
        UploadStatus newStatus = statusTimeOutFunction.apply(status);

        assertThat(newStatus).isSameAs(status);
        assertThat(newStatus.getStatusType()).isSameAs(StatusType.TIMEOUT);
    }

    @Test
    public void shouldNotTimeOutStatus() {
        LocalDateTime clock10min = LocalDateTime.of(2018, 12, 16, 3, 10, 0);
        LocalDateTime clock11min = LocalDateTime.of(2018, 12, 16, 3, 11, 0);
        UploadStatus status = new UploadStatus("abc.xml",
                "cfast",
                "supply",
                "id",
                clock10min,
                clock10min,
                0,
                "dev",
                StatusType.PROCESSING,
                null,
                Collections.emptyList(), 0, 0, 0);
        StatusTimeOutFunction statusTimeOutFunction = new StatusTimeOutFunction(clock11min, 61);
        UploadStatus newStatus = statusTimeOutFunction.apply(status);

        assertThat(newStatus).isSameAs(status);
        assertThat(newStatus.getStatusType()).isSameAs(StatusType.PROCESSING);
    }
}