package com.inttra.mercury.providers.common.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProviderInvocationDao {

    private ProviderInvocationMapper mapper;

    @Inject
    public ProviderInvocationDao(ProviderInvocationMapper mapper) {
        this.mapper = mapper;
    }

    public void insertProviderInvocation(ProviderInvocation invocation) {
        mapper.insertProviderInvocation(invocation);
    }

    public ProviderInvocation getProviderInvocationById(int id) {
        return mapper.getProviderInvocationById(id);
    }

    public void updateProviderInvocationResponse(ProviderInvocation providerInvocation) {
        mapper.updateProviderInvocationResponse(providerInvocation);
    }

    public void updateProviderInvocationStatus(ProviderInvocation providerInvocation) {
        mapper.updateProviderInvocationStatus(providerInvocation);
    }
}
