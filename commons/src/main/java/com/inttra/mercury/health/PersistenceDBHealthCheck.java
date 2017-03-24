package com.inttra.mercury.health;

import com.codahale.metrics.health.HealthCheck;
import com.inttra.mercury.connectors.db.ITransact;

public class PersistenceDBHealthCheck extends HealthCheck {

    private final ITransact transact;

    public PersistenceDBHealthCheck(ITransact transact) {
        this.transact = transact;
    }

    @Override
    protected Result check() throws Exception {
        return transact.isReachable() ? Result.healthy() : Result.unhealthy("Can't reach database.");
    }
}