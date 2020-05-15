package com.inttra.mercury.visibility.localcache;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.aopalliance.intercept.MethodInvocation;

import java.util.Arrays;
import java.util.List;

@EqualsAndHashCode(of = {"cacheKey"})
@ToString
class MethodInvocationKeyWrapper {

    @Getter
    private List<Object> cacheKey;

    @Getter
    private MethodInvocation interceptorMethodInvocation;

    public MethodInvocationKeyWrapper(MethodInvocation methodInvocation) {
        this.cacheKey = Arrays.asList(methodInvocation.getArguments());
        this.interceptorMethodInvocation = methodInvocation;
    }

    public void dereferenceMethodInvocation() {
        this.interceptorMethodInvocation = null;
    }
}
