package com.inttra.atlantida.filestorage;

public interface FileStorageRangeReader {

    FileItem read(FileAddress fileAddress, long from, long to);
}
