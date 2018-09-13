package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class FileStorageConfig {
    @NotBlank
    private String bucket;

    @NotBlank
    private String logPath;
}
