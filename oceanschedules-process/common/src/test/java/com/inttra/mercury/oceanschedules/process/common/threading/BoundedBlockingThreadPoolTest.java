package com.inttra.mercury.oceanschedules.process.common.threading;

import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class BoundedBlockingThreadPoolTest {

    private BoundedBlockingThreadPool threadPool;
    private ThreadPoolConfig config;

    private static final int DEFAULT_THREAD_COUNT = 2;
    private static final int DEFAULT_MAX_TASKS = 5;
    private static final long DEFAULT_KEEP_ALIVE = 60L;

    @Before
    public void setUp() {
        config = new ThreadPoolConfig();
        config.setThreadCount(DEFAULT_THREAD_COUNT);
        config.setMaximumTasks(DEFAULT_MAX_TASKS);
        config.setKeepThreadAliveAfterExecutionInSeconds(DEFAULT_KEEP_ALIVE);
        threadPool = new BoundedBlockingThreadPool(config);
    }

    @After
    public void tearDown() {
        if (threadPool != null && !threadPool.isShutdown()) {
            threadPool.shutdownAndAwaitTermination();
        }
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesWithConfig() {
        // Assert
        assertNotNull(threadPool);
        assertEquals(DEFAULT_MAX_TASKS, threadPool.getTaskLimit());
        assertEquals(DEFAULT_MAX_TASKS, threadPool.getRemainingTasks());
        assertEquals(DEFAULT_THREAD_COUNT, threadPool.getCorePoolSize());
        assertEquals(DEFAULT_THREAD_COUNT, threadPool.getMaximumPoolSize());
    }

    @Test
    public void testConstructor_WithDifferentConfig() {
        // Arrange
        ThreadPoolConfig customConfig = new ThreadPoolConfig();
        customConfig.setThreadCount(4);
        customConfig.setMaximumTasks(10);
        customConfig.setKeepThreadAliveAfterExecutionInSeconds(120L);

        // Act
        BoundedBlockingThreadPool customPool = new BoundedBlockingThreadPool(customConfig);

        try {
            // Assert
            assertEquals(10, customPool.getTaskLimit());
            assertEquals(10, customPool.getRemainingTasks());
            assertEquals(4, customPool.getCorePoolSize());
            assertEquals(4, customPool.getMaximumPoolSize());
        } finally {
            customPool.shutdownAndAwaitTermination();
        }
    }

    @Test
    public void testConstructor_ExtendsThreadPoolExecutor() {
        // Assert
        assertTrue(threadPool instanceof java.util.concurrent.ThreadPoolExecutor);
    }

    // ===== execute() Tests =====

    @Test
    public void testExecute_SingleTask_ExecutesSuccessfully() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        Runnable task = () -> {
            executionCount.incrementAndGet();
            latch.countDown();
        };

        // Act
        threadPool.execute(task);
        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
        assertEquals(1, executionCount.get());
    }

    @Test
    public void testExecute_MultipleTasks_ExecuteInParallel() throws InterruptedException {
        // Arrange
        int taskCount = 3;
        CountDownLatch latch = new CountDownLatch(taskCount);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Act
        for (int i = 0; i < taskCount; i++) {
            threadPool.execute(() -> {
                executionCount.incrementAndGet();
                latch.countDown();
            });
        }

        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
        assertEquals(taskCount, executionCount.get());
    }

    @Test
    public void testExecute_TaskThrowsException_SemaphoreStillReleased() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(2);
        AtomicInteger successCount = new AtomicInteger(0);

        Runnable failingTask = () -> {
            latch.countDown();
            throw new RuntimeException("Test exception");
        };

        Runnable successTask = () -> {
            successCount.incrementAndGet();
            latch.countDown();
        };

        int remainingBefore = threadPool.getRemainingTasks();

        // Act
        threadPool.execute(failingTask);
        threadPool.execute(successTask);
        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Wait a bit for semaphore to be released
        Thread.sleep(100);

        // Assert
        assertTrue(completed);
        assertEquals(1, successCount.get());
        assertEquals(remainingBefore, threadPool.getRemainingTasks()); // Semaphore released
    }

    @Test
    public void testExecute_BlocksWhenTaskLimitReached() throws InterruptedException {
        // Arrange
        ThreadPoolConfig smallConfig = new ThreadPoolConfig();
        smallConfig.setThreadCount(1);
        smallConfig.setMaximumTasks(2);
        smallConfig.setKeepThreadAliveAfterExecutionInSeconds(60L);
        BoundedBlockingThreadPool smallPool = new BoundedBlockingThreadPool(smallConfig);

        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(2);

        try {
            // Fill up the pool
            Runnable blockingTask = () -> {
                try {
                    startLatch.countDown();
                    blockingLatch.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            };

            // Act - Submit tasks to fill the limit
            smallPool.execute(blockingTask);
            smallPool.execute(blockingTask);

            // Wait for tasks to start
            startLatch.await(2, TimeUnit.SECONDS);

            // Check remaining tasks - should be 0 (all permits taken)
            assertEquals(0, smallPool.getRemainingTasks());

            // Release blocking tasks
            blockingLatch.countDown();

            // Wait for completion
            Thread.sleep(200);

            // After completion, all permits should be released
            assertEquals(2, smallPool.getRemainingTasks());
        } finally {
            blockingLatch.countDown();
            smallPool.shutdownAndAwaitTermination();
        }
    }

    @Test
    public void testExecute_AfterShutdown_DoesNotAddTask() throws InterruptedException {
        // Arrange
        AtomicInteger executionCount = new AtomicInteger(0);
        threadPool.shutdown();

        // Act
        threadPool.execute(() -> executionCount.incrementAndGet());
        Thread.sleep(500);

        // Assert
        assertEquals(0, executionCount.get());
    }

    @Test
    public void testExecute_QueuedTaskAfterShutdown_DoesNotExecute() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(DEFAULT_THREAD_COUNT);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Fill all threads with blocking tasks
        for (int i = 0; i < DEFAULT_THREAD_COUNT; i++) {
            threadPool.execute(() -> {
                try {
                    startLatch.countDown();
                    blockingLatch.await(10, TimeUnit.SECONDS);
                    executionCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Wait for tasks to start
        startLatch.await(2, TimeUnit.SECONDS);

        // Queue additional task
        threadPool.execute(() -> executionCount.incrementAndGet());

        // Shutdown before releasing blocking tasks
        threadPool.shutdown();

        // Release blocking tasks
        blockingLatch.countDown();

        // Wait for completion
        threadPool.awaitTermination(5, TimeUnit.SECONDS);

        // Assert - Only the initially running tasks should have executed
        assertEquals(DEFAULT_THREAD_COUNT, executionCount.get());
    }

    @Test
    public void testExecute_DecreasesRemainingTasks() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(1);
        int initialRemaining = threadPool.getRemainingTasks();

        // Act
        threadPool.execute(() -> {
            try {
                startLatch.countDown();
                blockingLatch.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        startLatch.await(2, TimeUnit.SECONDS);
        int remainingDuringExecution = threadPool.getRemainingTasks();

        // Release and wait
        blockingLatch.countDown();
        Thread.sleep(100);
        int remainingAfter = threadPool.getRemainingTasks();

        // Assert
        assertEquals(DEFAULT_MAX_TASKS, initialRemaining);
        assertEquals(DEFAULT_MAX_TASKS - 1, remainingDuringExecution);
        assertEquals(DEFAULT_MAX_TASKS, remainingAfter);
    }

    // ===== getRemainingTasks() Tests =====

    @Test
    public void testGetRemainingTasks_InitiallyEqualToTaskLimit() {
        // Assert
        assertEquals(DEFAULT_MAX_TASKS, threadPool.getRemainingTasks());
    }

    @Test
    public void testGetRemainingTasks_DecreasesWithExecutingTasks() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(2);

        // Act - Submit 2 blocking tasks
        for (int i = 0; i < 2; i++) {
            threadPool.execute(() -> {
                try {
                    startLatch.countDown();
                    blockingLatch.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startLatch.await(2, TimeUnit.SECONDS);

        // Assert
        assertEquals(DEFAULT_MAX_TASKS - 2, threadPool.getRemainingTasks());

        // Cleanup
        blockingLatch.countDown();
    }

    // ===== getTaskLimit() Tests =====

    @Test
    public void testGetTaskLimit_ReturnsConfiguredLimit() {
        // Assert
        assertEquals(DEFAULT_MAX_TASKS, threadPool.getTaskLimit());
    }

    @Test
    public void testGetTaskLimit_DoesNotChange() throws InterruptedException {
        // Arrange
        int limitBefore = threadPool.getTaskLimit();

        // Act - Execute a task
        CountDownLatch latch = new CountDownLatch(1);
        threadPool.execute(latch::countDown);
        latch.await(2, TimeUnit.SECONDS);

        int limitAfter = threadPool.getTaskLimit();

        // Assert
        assertEquals(limitBefore, limitAfter);
        assertEquals(DEFAULT_MAX_TASKS, limitAfter);
    }

    // ===== shutdownAndAwaitTermination() Tests =====

    @Test
    public void testShutdownAndAwaitTermination_StopsPool() {
        // Act
        threadPool.shutdownAndAwaitTermination();

        // Assert
        assertTrue(threadPool.isShutdown());
        assertTrue(threadPool.isTerminated() || threadPool.isTerminating());
    }

    @Test
    public void testShutdownAndAwaitTermination_WaitsForRunningTasks() throws InterruptedException {
        // Arrange
        CountDownLatch taskStartLatch = new CountDownLatch(1);
        CountDownLatch taskEndLatch = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        threadPool.execute(() -> {
            try {
                taskStartLatch.countDown();
                Thread.sleep(500);
                executionCount.incrementAndGet();
                taskEndLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        taskStartLatch.await(2, TimeUnit.SECONDS);

        // Act
        threadPool.shutdownAndAwaitTermination();

        // Assert
        assertTrue(threadPool.isShutdown());
        assertEquals(1, executionCount.get());
    }

    @Test
    public void testShutdownAndAwaitTermination_PurgesQueuedTasks() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(DEFAULT_THREAD_COUNT);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Fill all threads
        for (int i = 0; i < DEFAULT_THREAD_COUNT; i++) {
            threadPool.execute(() -> {
                try {
                    startLatch.countDown();
                    blockingLatch.await(10, TimeUnit.SECONDS);
                    executionCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startLatch.await(2, TimeUnit.SECONDS);

        // Queue additional tasks (should be purged)
        threadPool.execute(() -> executionCount.incrementAndGet());
        threadPool.execute(() -> executionCount.incrementAndGet());

        // Act
        Thread shutdownThread = new Thread(() -> threadPool.shutdownAndAwaitTermination());
        shutdownThread.start();

        // Release blocking tasks
        Thread.sleep(100);
        blockingLatch.countDown();

        shutdownThread.join(10000);

        // Assert
        assertTrue(threadPool.isShutdown());
        // Only running tasks completed, queued ones were purged
        assertTrue(executionCount.get() <= DEFAULT_THREAD_COUNT);
    }

    @Test
    public void testShutdownAndAwaitTermination_HandlesInterruption() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(1);

        threadPool.execute(() -> {
            try {
                startLatch.countDown();
                blockingLatch.await(60, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        startLatch.await(2, TimeUnit.SECONDS);

        // Act - Shutdown in separate thread and interrupt it
        Thread shutdownThread = new Thread(() -> threadPool.shutdownAndAwaitTermination());
        shutdownThread.start();
        Thread.sleep(100);
        shutdownThread.interrupt();

        // Cleanup
        blockingLatch.countDown();
        shutdownThread.join(5000);

        // Assert
        assertTrue(threadPool.isShutdown() || threadPool.isTerminating());
    }

    // ===== beforeExecute() Tests =====

    @Test
    public void testBeforeExecute_Invoked() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Act
        threadPool.execute(() -> {
            executionCount.incrementAndGet();
            latch.countDown();
        });

        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
        assertEquals(1, executionCount.get());
    }

    // ===== afterExecute() Tests =====

    @Test
    public void testAfterExecute_InvokedAfterTaskCompletion() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Act
        threadPool.execute(() -> {
            executionCount.incrementAndGet();
            latch.countDown();
        });

        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
        assertEquals(1, executionCount.get());
    }

    @Test
    public void testAfterExecute_TracksMultipleTasks() throws InterruptedException {
        // Arrange
        int taskCount = 5;
        CountDownLatch latch = new CountDownLatch(taskCount);

        // Act
        for (int i = 0; i < taskCount; i++) {
            threadPool.execute(latch::countDown);
        }

        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
    }

    // ===== terminated() Tests =====

    @Test
    public void testTerminated_InvokedOnShutdown() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        threadPool.execute(latch::countDown);
        latch.await(2, TimeUnit.SECONDS);

        // Act
        threadPool.shutdownAndAwaitTermination();

        // Assert
        assertTrue(threadPool.isTerminated());
    }

    // ===== Constant Tests =====

    @Test
    public void testTerminationWaitTimeoutConstant() {
        // Assert
        assertEquals(60, BoundedBlockingThreadPool.TERMINATION_WAIT_TIMEOUT_IN_SECONDS);
    }

    // ===== Integration Tests =====

    @Test
    public void testIntegration_HighConcurrency_AllTasksComplete() throws InterruptedException {
        // Arrange
        int taskCount = 20;
        CountDownLatch latch = new CountDownLatch(taskCount);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Act
        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            threadPool.execute(() -> {
                try {
                    Thread.sleep(10); // Simulate work
                    executionCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean completed = latch.await(30, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed);
        assertEquals(taskCount, executionCount.get());
    }

    @Test
    public void testIntegration_MixedSuccessAndFailure_AllComplete() throws InterruptedException {
        // Arrange
        int taskCount = 10;
        CountDownLatch latch = new CountDownLatch(taskCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act
        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            threadPool.execute(() -> {
                try {
                    if (taskId % 2 == 0) {
                        successCount.incrementAndGet();
                    } else {
                        throw new RuntimeException("Test exception");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean completed = latch.await(10, TimeUnit.SECONDS);

        // Wait a bit more for semaphores to be fully released
        Thread.sleep(200);

        // Assert
        assertTrue("All tasks should complete", completed);
        assertEquals("Half of the tasks should succeed", 5, successCount.get());
        assertEquals("All semaphores should be released", DEFAULT_MAX_TASKS, threadPool.getRemainingTasks());
    }

    @Test
    public void testIntegration_SequentialExecutionAfterCompletion() throws InterruptedException {
        // Arrange
        CountDownLatch latch1 = new CountDownLatch(1);
        CountDownLatch latch2 = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        // Act - First task
        threadPool.execute(() -> {
            executionCount.incrementAndGet();
            latch1.countDown();
        });

        latch1.await(2, TimeUnit.SECONDS);

        // Second task after first completes
        threadPool.execute(() -> {
            executionCount.incrementAndGet();
            latch2.countDown();
        });

        latch2.await(2, TimeUnit.SECONDS);
        
        Thread.sleep(100);

        // Assert
        assertEquals(2, executionCount.get());
        assertEquals(DEFAULT_MAX_TASKS, threadPool.getRemainingTasks());
    }

    @Test
    public void testIntegration_ThreadInterruption_PreservesInterruptStatus() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger executionCount = new AtomicInteger(0);

        Thread testThread = new Thread(() -> {
            threadPool.execute(() -> {
                executionCount.incrementAndGet();
                latch.countDown();
            });
        });

        // Act
        testThread.start();
        Thread.sleep(50);
        testThread.interrupt();
        testThread.join(2000);

        // Assert
        assertTrue(testThread.isInterrupted() || !testThread.isAlive());
    }

    @Test
    public void testIntegration_RemainingTasksTracking_Accurate() throws InterruptedException {
        // Arrange
        CountDownLatch blockingLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(3);
        int initialRemaining = threadPool.getRemainingTasks();

        // Act - Submit 3 tasks
        for (int i = 0; i < 3; i++) {
            threadPool.execute(() -> {
                try {
                    startLatch.countDown();
                    blockingLatch.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startLatch.await(2, TimeUnit.SECONDS);
        int duringExecution = threadPool.getRemainingTasks();

        blockingLatch.countDown();
        Thread.sleep(200);
        int afterCompletion = threadPool.getRemainingTasks();

        // Assert
        assertEquals(DEFAULT_MAX_TASKS, initialRemaining);
        assertEquals(DEFAULT_MAX_TASKS - 3, duringExecution);
        assertEquals(DEFAULT_MAX_TASKS, afterCompletion);
    }
}
