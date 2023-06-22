package com.inttra.mercury.providers.common.model.status;

import java.util.Optional;

public class Success extends TransitionResult {

    private Optional<Status> status;

    public Success(Status status) {
        this.status = Optional.ofNullable(status);
    }

    @Override
    public Optional<Status> calcStatus() {
        return status;
    }
}
