package com.inttra.atlantida.network.upload;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerUploadClient implements UploadClient {
    private static final String RETRYER_MESSAGE = "Cannot track upload.";

    private final UploadClient uploadClient;
    private final Retryer<Boolean> retryer;

    @Inject
    public RetryerUploadClient(@Bindings.Raw UploadClient uploadClient, RetryerFactory retryerFactory) {
        this.uploadClient = uploadClient;
        this.retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof UnableToTrackUploadException);
    }

    @Override
    public void trackUpload(String application, String type, String uploadTrackingId, UploadTrackingInfo uploadTrackingInfo) throws UnableToTrackUploadException {
        try {
            retryer.call(() -> {
                uploadClient.trackUpload(application, type, uploadTrackingId, uploadTrackingInfo);
                return true;
            });
        } catch (ExecutionException | RetryException e) {
            log.error("Failed track upload after several attempts", e);
            throw new UnableToTrackUploadException(e.getMessage());
        }
    }
}
