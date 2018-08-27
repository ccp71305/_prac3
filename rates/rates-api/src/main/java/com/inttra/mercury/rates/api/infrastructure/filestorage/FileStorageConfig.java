package com.inttra.mercury.rates.api.infrastructure.filestorage;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class FileStorageConfig {
    @NotBlank
    private String bucket;
}
