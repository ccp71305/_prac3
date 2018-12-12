package com.inttra.mercury.aw.uploads.application.upload;

import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.InputStream;

@Data
@AllArgsConstructor
public final class UploadFileCommand {
    private final String application;
    private final String type;
    private final String fileName;
    private final InputStream content;
    private final TenantContext tenantContext;
}
