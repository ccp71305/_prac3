package com.inttra.mercury.booking.cargoscreen.processor.threading;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class BoundedThreadPool extends ThreadPoolExecutor {
    public static final int TERMINATION_WAIT_TIMEOUT_IN_SECONDS = 25;
    public static final int TASK_MULTIPLIER = 10;
    private final Semaphore taskDepth;
    private final ThreadLocal<Long> startTime = new ThreadLocal<Long>();
    private final AtomicLong numTasks = new AtomicLong();
    private final AtomicLong totalTime = new AtomicLong();
    private final int taskLimit;

    public BoundedThreadPool(int threadCount) {
        this(threadCount, threadCount * TASK_MULTIPLIER);
    }

    /**
     * Create a bounded thread pool executor
     * - Create a unbounded thread pool executor, with a limited number of tasks
     * @param threadCount - Core Pool Size/Max Pool Size (number of threads made available to Executor)
     * @param taskLimit - Number of tasks that can be executed at one time.
     *                    Any task above this limit will be added to a blocking queue
     */
    @Inject
    public BoundedThreadPool(int threadCount, int taskLimit) {
        super(threadCount, threadCount,0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
        this.taskLimit = taskLimit;
        taskDepth = new Semaphore(taskLimit);
    }

    /**
     * Runs given command
     * If a pooled thread is free, then execute command in that thread.
     * If a thread is not free and queue limit is not reached, then add command to queue
     * If a thread is not free and queue limit is reached, then block until command can be added to queue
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
            // Guarantee semaphore will be released after command execution, even on command failure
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
                        log.error("{} - failed due to {}", command, e.getMessage(), e);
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
        log.debug(String.format("beforeExecute - Starting command: %s", r));
        startTime.set(System.nanoTime());
    }

    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        try {
            long endTime = System.nanoTime();
            long taskTime = endTime - startTime.get();
            numTasks.incrementAndGet();
            totalTime.addAndGet(taskTime);
            log.debug(String.format("afterExecute - Ending command: %s, time = %.4fs", r, (taskTime / 1000000000.0) ));
        } finally {
            super.afterExecute(r, t);
        }
    }

    @Override
    protected void terminated() {
        try {
            log.info(String.format("Terminated: avg time = %f ms", getAverageProcessTimeInMilliseconds()));
        } finally {
            super.terminated();
        }
    }

    public double getAverageProcessTimeInMilliseconds() {
        return ((double)totalTime.get() / numTasks.get()) / 1000000.0;
    }
}
