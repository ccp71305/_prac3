package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public final class FileStorageConfiguration {
    @NotBlank
    private String bucket;
}
