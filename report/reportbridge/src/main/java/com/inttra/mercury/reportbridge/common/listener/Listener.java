package com.inttra.mercury.reportbridge.common.listener;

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
