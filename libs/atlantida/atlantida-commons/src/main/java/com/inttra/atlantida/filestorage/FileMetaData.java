package com.inttra.atlantida.filestorage;

import org.immutables.value.Value;

import java.util.List;

@Value.Immutable
public interface FileMetaData {
    List<FileItemMetaAttribute> getMetaData();
}
