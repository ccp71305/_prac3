package com.inttra.atlantida.filestorage;

import org.immutables.value.Value;

@Value.Immutable
public interface FileAddress {
    String getBucket();

    String getPath();
}
