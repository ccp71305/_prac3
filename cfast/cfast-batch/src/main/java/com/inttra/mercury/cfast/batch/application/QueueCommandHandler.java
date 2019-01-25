package com.inttra.mercury.cfast.batch.application;

import com.google.inject.ImplementedBy;

@ImplementedBy(QueueCommandHandlerImpl.class)
public interface QueueCommandHandler {

    void onForecastSaveCommand(QueueCommand.ForecastSaveCommand command);

    void onSupplySaveCommand(QueueCommand.SupplySaveCommand command);

    void onForecastDeleteCommand(QueueCommand.ForecastDeleteCommand forecastDeleteCommand);

    void onSupplyDeleteCommand(QueueCommand.SupplyDeleteCommand supplyDeleteCommand);
}
