package com.inttra.mercury.aw.uploads.application;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.InputStream;

@Data
@AllArgsConstructor
public final class UploadFileCommand {
    private final Integer companyId;
    private final String application;
    private final String type;
    private final String fileName;
    private final InputStream content;
}
