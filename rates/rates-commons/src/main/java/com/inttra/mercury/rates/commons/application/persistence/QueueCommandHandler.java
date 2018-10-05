package com.inttra.mercury.rates.commons.application.persistence;

import com.google.inject.ImplementedBy;

@ImplementedBy(SavingCommandHandler.class)
public interface QueueCommandHandler {

    void onCanonicalRateSaveCommand(QueueCommand.CanonicalRateSaveCommand command);

    void onCanonicalAddonSaveCommand(QueueCommand.CanonicalAddonSaveCommand command);
}
