package com.inttra.mercury.common.listener.mq;

/**
 * The listener interface for receiving Queue messages.
 */
public interface Listener {
    /**
     * Start the listener
     */
    void startup();

    /**
     * Shutdown the listener
     */
    void shutdown();

}
