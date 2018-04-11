package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import javax.annotation.Nonnull;
import java.util.Optional;

@Singleton
public class LightContractService {
    private final Store<String, LightContract> contractStore;

    @Inject
    public LightContractService(Store<String, LightContract> contractStore) {
        this.contractStore = contractStore;
    }

    public Optional<LightContract> getContractBy(@Nonnull String contractId) {
        return contractStore.getItem(contractId);
    }
}
