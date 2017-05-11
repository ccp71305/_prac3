package com.inttra.mercury.config;

/**
 *
 * this class holds jersey configuration pulled from the config.yml files
 */
public class JerseyClientParameters {

    private int minThreads;
    private int maxThreads;
    private int workQueueSize;
    private boolean gzipEnabled;
    private boolean gzipEnabledForRequests;
    private boolean chunkedEncodingEnabled;

    public int getMinThreads() {
        return minThreads;
    }

    public void setMinThreads(int minThreads) {
        this.minThreads = minThreads;
    }

    public int getMaxThreads() {
        return maxThreads;
    }

    public void setMaxThreads(int maxThreads) {
        this.maxThreads = maxThreads;
    }

    public int getWorkQueueSize() {
        return workQueueSize;
    }

    public void setWorkQueueSize(int workQueueSize) {
        this.workQueueSize = workQueueSize;
    }

    public boolean isGzipEnabled() {
        return gzipEnabled;
    }

    public void setGzipEnabled(boolean gzipEnabled) {
        this.gzipEnabled = gzipEnabled;
    }

    public boolean isGzipEnabledForRequests() {
        return gzipEnabledForRequests;
    }

    public void setGzipEnabledForRequests(boolean gzipEnabledForRequests) {
        this.gzipEnabledForRequests = gzipEnabledForRequests;
    }

    public boolean isChunkedEncodingEnabled() {
        return chunkedEncodingEnabled;
    }

    public void setChunkedEncodingEnabled(boolean chunkedEncodingEnabled) {
        this.chunkedEncodingEnabled = chunkedEncodingEnabled;
    }

}
