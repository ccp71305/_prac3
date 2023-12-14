package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;

import jakarta.validation.ValidationException;
import java.util.Map;
import java.util.Optional;

public abstract class StatusTransitionService {

    protected void validateStateTransition(Status fromStatus, Status toStatus) {
        Transition transition = new Transition(Optional.of(fromStatus), toStatus);
        TransitionResult transitionResult = getStatusTransitionMap().getOrDefault(transition, null);

        if(transitionResult == null) {
            throw new ValidationException(String.format("State transition not allowed from %s to %s", fromStatus.getDisplayValue(), toStatus.getDisplayValue()));
        }
        else {
            transitionResult.calcStatus();
        }
    }

    protected abstract Map<Transition, TransitionResult> getStatusTransitionMap();
}
