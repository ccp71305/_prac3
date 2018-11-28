package com.inttra.mercury.aw.uploads.infrastructure.filestorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class FileStorageConfiguration {
    @NotBlank
    private String bucket;
}
