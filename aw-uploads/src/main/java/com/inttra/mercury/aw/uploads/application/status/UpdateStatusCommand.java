package com.inttra.mercury.aw.uploads.application.status;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class UpdateStatusCommand {
    private String uploadTrackingId;
}
