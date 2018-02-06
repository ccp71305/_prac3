package com.inttra.mercury.oceanschedules.process.commons.externalwrapper.hystrix;

import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandKey;
import com.netflix.hystrix.HystrixCommandProperties;
import com.netflix.hystrix.HystrixThreadPoolProperties;
import org.aopalliance.intercept.MethodInvocation;

import static com.inttra.mercury.oceanschedules.process.commons.externalwrapper.Throwables.wrap;


public class GenericHystrixCommandWithInvocation<T> extends HystrixCommand<T> {

    private final MethodInvocation invocation;

    private static final HystrixCommandProperties.Setter CONFIGURATION = HystrixCommandProperties.Setter()
            .withExecutionTimeoutEnabled(false);

    private static final HystrixThreadPoolProperties.Setter THREAD_POOL =
            HystrixThreadPoolProperties.Setter().withMaxQueueSize(20).withQueueSizeRejectionThreshold(20);

    public GenericHystrixCommandWithInvocation(String groupKey, String commandKey, MethodInvocation invocation) {
        super(Setter.withGroupKey(HystrixCommandGroupKey.Factory.asKey(groupKey))
                .andCommandKey(HystrixCommandKey.Factory.asKey(commandKey))
                .andCommandPropertiesDefaults(CONFIGURATION)
                .andThreadPoolPropertiesDefaults(THREAD_POOL));

        this.invocation = invocation;
    }

    @Override
    protected T run() throws Exception {
        try {
            return (T) invocation.proceed();
        } catch (Throwable throwable) {
            throw wrap(throwable);
        }
    }
}
