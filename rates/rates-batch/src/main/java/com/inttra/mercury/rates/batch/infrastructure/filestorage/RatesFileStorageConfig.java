package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class RatesFileStorageConfig {
    @NotBlank
    private String bucket;

    @NotBlank
    private String logPath;
}
