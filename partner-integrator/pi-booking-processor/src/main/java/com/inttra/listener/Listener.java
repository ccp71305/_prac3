package com.inttra.listener;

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
