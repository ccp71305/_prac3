package com.inttra.mercury.oceanschedules.process.commons.externalwrapper.hystrix;

import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandKey;
import com.netflix.hystrix.HystrixCommandProperties;
import com.netflix.hystrix.HystrixThreadPoolProperties;

import java.util.concurrent.Callable;

import static com.inttra.mercury.oceanschedules.process.commons.externalwrapper.Throwables.wrap;


public class GenericHystrixCommandWithCallable<T> extends HystrixCommand<T> {

    private final Callable<T> callable;

    private static final HystrixCommandProperties.Setter CONFIGURATION = HystrixCommandProperties.Setter()
            .withExecutionTimeoutEnabled(false);

    private static final HystrixThreadPoolProperties.Setter THREAD_POOL =
            HystrixThreadPoolProperties.Setter().withMaxQueueSize(20).withQueueSizeRejectionThreshold(20);

    public GenericHystrixCommandWithCallable(String groupKey, String commandKey, Callable<T> callable) {
        super(Setter.withGroupKey(HystrixCommandGroupKey.Factory.asKey(groupKey))
                .andCommandKey(HystrixCommandKey.Factory.asKey(commandKey))
                .andCommandPropertiesDefaults(CONFIGURATION)
                .andThreadPoolPropertiesDefaults(THREAD_POOL));
        this.callable = callable;
    }

    @Override
    protected T run() throws Exception {
        try {
            return callable.call();
        } catch (Throwable throwable) {
            throw wrap(throwable);
        }
    }
}
