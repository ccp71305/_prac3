package com.inttra.mercury.oceanschedules.portpair.generator;

import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The intent of this class is to execute some tasks in the background (Fixed Thread Pool)
 * Wait for those tasks to complete, then terminate (stop server)
 */
@Slf4j
public class ListenerExecutor {

    private final List<SqsThreadPoolListener> listeners;
    private final CountDownLatch latch;
    private final ExecutorService taskRunner;

    public ListenerExecutor(List<SqsThreadPoolListener> listeners) {
        this.listeners = listeners;
        this.latch = new CountDownLatch(listeners.size());
        this.taskRunner = Executors.newFixedThreadPool(listeners.size());
    }

    /**
     * Start SQS Listeners, each executing in their own thread.
     * Release lock in countdown latch when listener completes processing.
     */
    public void startListening() {
        log.info("Starting listeners");
        listeners.stream()
                .filter(Objects::nonNull)
                .forEach(listener -> {
                    taskRunner.execute(() -> {
                        try {
                            listener.start();
                        } catch (Exception e) {
                            log.error("Listener {} exited with error", listener.getClass().getName(), e);
                        } finally {
                            log.info("count down");
                            latch.countDown();
                        }
                    });
                });
    }

    /**
     * Wait for listeners to stop processing (countdown latch reaches 0)
     */
    public void waitForCompletion() {
        log.info("Waiting for listeners to end");
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("Interrupt requested", e);
            Thread.currentThread().interrupt();
        } finally {
            // make sure listeners have stopped
            listeners.stream()
                    .filter(Objects::nonNull)
                    .forEach(SqsThreadPoolListener::stop);
            shutdown();
        }
    }

    private void shutdown() {
        taskRunner.shutdown(); // Disable new tasks from being submitted
        try {
            // Wait a while for existing tasks to terminate
            if (!taskRunner.awaitTermination(60, TimeUnit.SECONDS)) {
                taskRunner.shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!taskRunner.awaitTermination(60, TimeUnit.SECONDS)) {
                    log.error("ListenerExecutor threadpool did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            taskRunner.shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }
    }
}
