package com.inttra.mercury.cam.config;

import com.google.inject.Inject;

import javax.inject.Provider;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomerStreamWorkerProvider implements Provider<CustomerStreamWorker> {

    private final CustomerStreamWorker worker;

    @Inject
    public CustomerStreamWorkerProvider(CustomerStreamWorker worker) {
        this.worker = worker;
    }

    @Override
    public CustomerStreamWorker get() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.submit(worker);
        return worker;
    }
}
