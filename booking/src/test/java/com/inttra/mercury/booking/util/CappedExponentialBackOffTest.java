package com.inttra.mercury.booking.util;

import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


public class CappedExponentialBackOffTest {

    @Test
    public void backoff_with_no_jitter() {
        
        ExecutorService executorService = Executors.newFixedThreadPool(6);
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Task task = new Task("Task-" + i, false);
            tasks.add(task);
        }

        List<Future<Retry>> results = null;

        try {
            results = executorService.invokeAll(tasks);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        executorService.shutdown();

        System.out.println("\n ------------- Results ------------");

        for (int i = 0; i < results.size(); i++) {
            Future<Retry> future = results.get(i);
            try {
                Retry result = future.get();
                System.out.println(result.getName() + ": " + result.getElapsedTime());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        /**
         * With just capped exponential back off with NO jitter, all tasks take the same time to completion.
         * The results are like this for this test which created 5 tasks to run in a thread pool of 6 threads
         *  ------------- Results ------------
         * Task-0: 2.429
         * Task-1: 2.429
         * Task-2: 2.429
         * Task-3: 2.429
         * Task-4: 2.429
         * 
         * As you can see the delay experienced by all the tasks was the same . 
         * 
         * This means, if there are N concurrent API clients trying network retries with no jitter, 
         * they will be hitting Network API again almost at the same time. This may be enough but there is no distribution of the load
         * 
         * AWS recommends using a jitter to get the best benefits for idempotent API retries  
         *  
         */
    }

    @Test
    public void backoff_with_jitter() {
        ExecutorService executorService = Executors.newFixedThreadPool(6);

        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Task task = new Task("Task-" + i, true);
            tasks.add(task);
        }

        List<Future<Retry>> results = null;

        try {
            results = executorService.invokeAll(tasks);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        executorService.shutdown();

        System.out.println("\n ------------- Results ------------");

        for (int i = 0; i < results.size(); i++) {
            Future<Retry> future = results.get(i);
            try {
                Retry result = future.get();
                System.out.println(result.getName() + ": " + result.getElapsedTime());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        /**
         * With  capped exponential back off WITH jitter, we introduce randomness and all tasks take DIFFERENT time to completion.
         * The results are like below. We created the same 5 tasks to run in a thread pool of 6 threads. 
         * This time we added jitter to the delay. 
         * {@link CappedExponentialBackOff.backoffWithJitter  
         * 
         *  ------------- Results ------------
         * Task-0: Starting 
         * Task-2: Starting 
         * Task-1: Starting 
         * Task-4: Starting 
         * Task-3: Starting 
         * 
         * Task-0: 4.4
         * Task-1: 3.988
         * Task-2: 4.091
         * Task-3: 3.195
         * Task-4: 4.968
         * 
         ** As you can see the delay experienced by the different tasks this time around are all different 
         *
         * This means, if there are N concurrent API clients trying network retries WITH jitter, 
         * they will be hitting Network API again at different times. 
         * This would lead to lesser contentions and a better distribution of the load
         *
         */
    }
    
    

    class Task implements Callable<Retry>{
        private final String name;
        private final boolean jitter;
        public Task(String name, boolean jitter){
            this.name = name;
            this.jitter = jitter;
        }
        @Override
        public Retry call() throws Exception {
            System.out.printf("%s: Starting \n", this.name);
            StopWatch timer = new StopWatch();
            for(int i=0; i<3; i++) { 
                if(!jitter)
                    CappedExponentialBackOff.backoffWithNoJitter(i, 3, 12000, 250);
                else
                    CappedExponentialBackOff.backoffWithJitter(i, 3, 12000, 250);
            }
            double time = timer.elapsedTime();            
            return new Retry(this.name, time);
        }
    }
    @Data
    class Retry{
        
        public Retry(String name, double elapsedTime){
            this.name = name;
            this.elapsedTime = elapsedTime;
        }
        String name;
        double elapsedTime;
    }
    
    class StopWatch{
        private final long start; 
        
        public StopWatch(){
            start = System.currentTimeMillis();
        }
        
        public double elapsedTime() {
            long now = System.currentTimeMillis();
            return (now - start)/1000.0;
        }
    }
        

}

