package com.inttra.mercury.providers.common.model.status;

import jakarta.validation.ValidationException;
import java.util.Optional;

public class Failure extends TransitionResult {
    private Status fromStatus;
    private Status toStatus;
    public Failure(Status fromStatus, Status toStatus) {
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }

    @Override
    public Optional<Status> calcStatus() {
        throw new ValidationException(String.format("State transition not allowed from %s to %s", fromStatus.getDisplayValue(), toStatus.getDisplayValue()));
    }
}
