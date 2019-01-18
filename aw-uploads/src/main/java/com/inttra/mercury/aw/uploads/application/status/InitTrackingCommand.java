package com.inttra.mercury.aw.uploads.application.status;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class InitTrackingCommand {
    private String uploadTrackingId;
    private String application;
    private String type;
    private String fileName;
}