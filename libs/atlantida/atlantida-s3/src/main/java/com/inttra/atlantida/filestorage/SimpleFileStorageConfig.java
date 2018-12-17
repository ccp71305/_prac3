package com.inttra.atlantida.filestorage;

import lombok.Data;

@Data
public class SimpleFileStorageConfig implements FileStorageConfig {
    private String bucket;
}
