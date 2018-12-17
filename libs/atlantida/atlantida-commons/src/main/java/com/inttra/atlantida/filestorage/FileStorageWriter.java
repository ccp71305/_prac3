package com.inttra.atlantida.filestorage;

import java.io.InputStream;

public interface FileStorageWriter {

    void put(FileAddress address, FileMetaData metaData, InputStream content);
}
