package com.inttra.mercury.providers.common.model.status;


import java.util.Optional;

public abstract class TransitionResult {
    public abstract Optional<Status> calcStatus();
}
