package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatesFileStorageConfig {
    @NotBlank
    private String bucket;

    @NotBlank
    private String logPath;
}
