package com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice;

import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.ExternalCallWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

@Slf4j
@AllArgsConstructor
public class RetriableMethodInterceptor implements MethodInterceptor {

    private final ExternalCallWrapper<Object> retryer;

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        try {
            return retryer.execute(invocation);

        } catch (Throwable e) {
            log.error(String.format("Unable to invoke: %s#%s", invocation.getThis().getClass().getSimpleName(),
                    invocation.getMethod().getName()), e);
            throw e;
        }
    }
}
