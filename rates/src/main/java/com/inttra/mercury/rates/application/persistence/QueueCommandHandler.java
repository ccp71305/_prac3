package com.inttra.mercury.rates.application.persistence;

import com.google.inject.ImplementedBy;

@ImplementedBy(SavingCommandHandler.class)
public interface QueueCommandHandler {

    void onCanonicalRateSaveCommand(QueueCommand.CanonicalRateSaveCommand command);
}
