package com.inttra.atlantida.filestorage;

import org.immutables.value.Value;

@Value.Immutable
public interface FileItem {

    FileAddress getAddress();

    FileMetaData getMetaData();

    String getContent();
}
