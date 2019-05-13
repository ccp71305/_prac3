package com.inttra.atlantida.filestorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimpleFileStorageConfig implements FileStorageConfig {
    private String bucket;
}
