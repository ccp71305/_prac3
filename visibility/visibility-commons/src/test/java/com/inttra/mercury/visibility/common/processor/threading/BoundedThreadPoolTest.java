package com.inttra.mercury.visibility.common.processor.threading;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BoundedThreadPoolTest {

    @Test
    public void singleThreadConstructor() {
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(1, 1);
        assertEquals(1, boundedThreadPool.getRemainingTasks());
        boundedThreadPool.shutdownAndAwaitTermination();
    }

    @Test
    public void tasksLimitReachedTest() {
        // 2 threads with max 4 tasks, 2 in queue, 2 active
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(2, 4);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                // do some work
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    System.out.println("Task was interrupted");
                }
            }
        };
        int cnt = 0;
        while (++cnt < 10) {
            if (boundedThreadPool.getRemainingTasks() == 0) {
                break;
            }
            boundedThreadPool.execute(task);
            // wait to add next task
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                System.out.println("Loop delay was interrupted");
            }
        }
        assertTrue(cnt >= 5);
        assertTrue(boundedThreadPool.getTaskCount() >= 4);
        boundedThreadPool.shutdownAndAwaitTermination();
    }

    @Test
    public void tasksLimitNeverReachedTest() {
        // 2 threads with max 4 tasks, 2 in queue, 2 active
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(2, 4);

        Runnable task = new Runnable() {
            @Override
            public void run() {
                // do some work
                // completes faster than next task to be added
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    System.out.println("Task was interrupted");
                }
            }
        };

        int cnt = 0;
        while (++cnt < 10) {
            if (boundedThreadPool.getRemainingTasks() == 0) {
                break;
            }
            boundedThreadPool.execute(task);
            // wait to add next task
            // this is longer than the time to complete the previous task
            // so task limit is never reached
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                System.out.println("Loop delay was interrupted");
            }
        }
        assertEquals(10, cnt);
        assertTrue(boundedThreadPool.getRemainingTasks() <= 4);
        assertEquals(9, boundedThreadPool.getTaskCount()); // # of tasks executed
        boundedThreadPool.shutdownAndAwaitTermination();
    }

    @Test
    public void tasksLimitExceededTest() {
        // 2 threads with max 4 tasks, 2 in queue, 2 active
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(2, 4);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                // do some work
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Task was interrupted");
                }
            }
        };
        int cnt = 0;
        long totalTime = 0;
        while (++cnt < 6) {
            long startTime = System.currentTimeMillis();
            boundedThreadPool.execute(task);
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
            // wait to add next task
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                System.err.println("Task was interrupted");
            }
        }
        assertEquals(6, cnt);
        assertEquals(5, boundedThreadPool.getTaskCount());

        // there is nearly 0 time delay when adding the first 4 tasks
        // when adding the 5th, the pool is blocked until one of the previous tasks complete
        assertTrue(totalTime > 100);
        boundedThreadPool.shutdownAndAwaitTermination();
    }

    @Test
    public void failedTaskTest() {
        // 2 threads with max 4 tasks, 2 in queue, 2 active
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(2, 4);
        AtomicInteger counter = new AtomicInteger(0);
        AtomicInteger work = new AtomicInteger(0);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                if (counter.incrementAndGet() > 3) {
                    throw new NullPointerException("Forced Exception");
                }
                // do some work
                try {
                    work.incrementAndGet();
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Task was interrupted");
                }
            }
        };
        int cnt = 0;
        while (++cnt < 6) {
            boundedThreadPool.execute(task);
            // wait to add next task
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                System.err.println("Task was interrupted");
            }
        }
        assertEquals(6, cnt);
        System.out.println("Work = " + work.get());
        assertTrue(work.get() <= 4);
    }

    @Test
    public void shutdownTaskTest() {
        BoundedThreadPool boundedThreadPool = new BoundedThreadPool(2, 4);
        AtomicInteger work = new AtomicInteger(0);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                // do some work
                try {
                    work.incrementAndGet();
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("Task was interrupted");
                }
            }
        };
        int cnt = 0;
        while (++cnt < 6) {
            boundedThreadPool.execute(task);
            // wait to add next task
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                System.err.println("Task was interrupted");
            }
            if (cnt > 2) {
                boundedThreadPool.shutdownAndAwaitTermination();
            }
        }
        System.out.println("Cnt = " + cnt);
        System.out.println("Task Count = " + boundedThreadPool.getTaskCount());
        System.out.println("Work = " +  work.get());
        assertTrue(cnt <= 6);
        assertEquals(3, boundedThreadPool.getTaskCount());
        assertTrue(2 <= work.get());
    }
    
}
