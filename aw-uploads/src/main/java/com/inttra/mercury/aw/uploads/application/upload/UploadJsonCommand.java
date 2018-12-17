package com.inttra.mercury.aw.uploads.application.upload;

import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadJsonCommand {
    private final String application;
    private final String type;
    private final String fileName;
    private final String content;
    private final TenantContext tenantContext;
}
