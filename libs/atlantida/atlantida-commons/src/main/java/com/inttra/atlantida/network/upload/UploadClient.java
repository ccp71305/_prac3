package com.inttra.atlantida.network.upload;

public interface UploadClient {
    void trackUpload(String application, String type, String uploadTrackingId, UploadTrackingInfo uploadTrackingInfo) throws UnableToTrackUploadException;
}
