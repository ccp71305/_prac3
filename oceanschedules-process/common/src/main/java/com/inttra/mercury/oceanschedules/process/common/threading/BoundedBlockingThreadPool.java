package com.inttra.mercury.oceanschedules.process.common.threading;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class BoundedBlockingThreadPool extends ThreadPoolExecutor {
    public static final int TERMINATION_WAIT_TIMEOUT_IN_SECONDS = 60;
    private final Semaphore taskDepth;
    private final ThreadLocal<Long> startTime = new ThreadLocal<Long>();
    private final AtomicLong numTasks = new AtomicLong();
    private final AtomicLong totalTime = new AtomicLong();
    private final int taskLimit;

    /**
     * Create a bounded thread pool executor -
     *      - Creates a fixed thread count executor with an unbounded queue
     *      - Limits entries to the queue
     *      - Instead of rejecting new requests with a RejectedExecutionHandler,
     *        the execute method will block until there is free space on the queue
     * @param threadPoolConfig - Configuration for the thread pool
     */
    @Inject
    public BoundedBlockingThreadPool(ThreadPoolConfig threadPoolConfig) {
        super(threadPoolConfig.getThreadCount(),
                threadPoolConfig.getThreadCount(),
                threadPoolConfig.getKeepThreadAliveAfterExecutionInSeconds(),
                TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>());
        this.taskLimit = threadPoolConfig.getMaximumTasks();
        taskDepth = new Semaphore(taskLimit);
    }

    /**
     * Runs command with the following conditions
     * If queue limit is not reached, then execute command
     *   -- If a thread is free, then command is executed in that thread
     *   -- If a thread is not free, then command is placed on the queue
     * If queue limit is reached, then block (instead of throwing RejectedExecutionHandler)
     * @param command - Command to be executed (@see Runnable)
     */
    @Override
    public void execute(Runnable command) {
        try {
            log.debug("{} - Acquiring lock - remaining tasks {}", command, taskDepth.availablePermits());
            taskDepth.acquire();
        } catch (InterruptedException e) {
            log.warn("Blocking queue was interrupted. Ending now...");
            Thread.currentThread().interrupt();
        }
        if (!isShutdown() && !isTerminating()) {
            // Warp command with try-finally
            // Guarantee semaphore will be released after each command execution, even on command failure
            super.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!isShutdown() && !isTerminating()) {
                            command.run();
                        } else {
                            log.info("{} - Shutdown requested. No work performed for queued task", command);
                        }
                    } catch(Exception e) {
                        log.error("{} - command execution failed due to {}", command, e.getMessage(), e);
                    } finally {
                        taskDepth.release();
                        log.debug("{} - Released lock {}", command, taskDepth.availablePermits());
                    }
                }
            });
        } else {
            log.info("{} - Shutdown requested. Not adding task to queue", command);
        }
    }

    public int getRemainingTasks() {
        return taskDepth.availablePermits();
    }

    /**
     * The upper bound of executor pool
     * @return int
     */
    public int getTaskLimit() {
        return taskLimit;
    }

    /**
     * Stop thread pool from accepting new requests
     * Wait for all running tasks to end
     */
    public void shutdownAndAwaitTermination() {
        shutdown(); // Disable new tasks from being submitted
        purge(); // clear queue of any remaining tasks
        try {
            // Wait a while for existing tasks to terminate
            if (!awaitTermination(TERMINATION_WAIT_TIMEOUT_IN_SECONDS, TimeUnit.SECONDS)) {
                shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!awaitTermination(TERMINATION_WAIT_TIMEOUT_IN_SECONDS, TimeUnit.SECONDS)) {
                    log.error("Executor service did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }
    }

    @Override
    protected void beforeExecute(Thread t, Runnable r) {
        super.beforeExecute(t, r);
        startTime.set(System.nanoTime());
        log.debug("beforeExecute - Starting command: {}", r);
    }

    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        try {
            long endTime = System.nanoTime();
            long taskTime = endTime - startTime.get();
            numTasks.incrementAndGet();
            totalTime.addAndGet(taskTime);
            log.debug("afterExecute - Ending command: {}, time = {} ms", r, (taskTime / 1000000.0) );
        } finally {
            super.afterExecute(r, t);
        }
    }

    @Override
    protected void terminated() {
        try {
            log.info("Terminated: avg time = {} ms", getAverageProcessTimeInMilliseconds());
        } finally {
            super.terminated();
        }
    }

    private double getAverageProcessTimeInMilliseconds() {
        return ((double)totalTime.get() / numTasks.get()) / 1000000.0;
    }
}
