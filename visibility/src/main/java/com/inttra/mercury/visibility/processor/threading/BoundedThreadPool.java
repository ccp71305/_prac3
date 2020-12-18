package com.inttra.mercury.visibility.processor.threading;

import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BoundedThreadPool extends ThreadPoolExecutor {
    public static final int TERMINATION_WAIT_TIMEOUT_IN_SECONDS = 25;
    public static final int TASK_MULTIPLIER = 10;
    private final int taskLimit;
    private final Semaphore taskDepth;

    public BoundedThreadPool(int threadCount) {
        this(threadCount, threadCount * TASK_MULTIPLIER);
    }

    @Inject
    public BoundedThreadPool(int threadCount, int taskLimit) {
        super(threadCount, threadCount,0L, TimeUnit.MILLISECONDS,new LinkedBlockingQueue<Runnable>());
        this.taskLimit = taskLimit;
        taskDepth = new Semaphore(taskLimit);
    }

    /**
     * General purpose execution of a {@link Runnable} task
     * Runs given task immediately, if task limit is not reached
     * If task limit is reached, then block until resources are free
     * @param runnable - Task (@see Runnable) to be executed
     * @throws IllegalArgumentException If runnable is null
     */
    @Override
    public void execute(Runnable runnable) throws IllegalArgumentException{
        try {
            if (runnable == null) {
                throw new IllegalArgumentException("Must provide a task to execute");
            }
            taskDepth.acquire();
            super.execute(runnable);
        } catch (InterruptedException e) {
            log.debug("Task was interrupted");
            taskDepth.release();
        }
    }

    protected void 	afterExecute(Runnable r, Throwable t) {
        taskDepth.release();
        super.afterExecute(r, t);
    }


    public int getRemainingTasks() {
        return taskDepth.availablePermits();
    }

    void shutdownAndAwaitTermination() {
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

}
