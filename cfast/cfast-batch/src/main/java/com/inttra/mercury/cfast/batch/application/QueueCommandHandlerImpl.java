package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.forecast.service.ForecastPersistenceHelper;

@Singleton
public class QueueCommandHandlerImpl implements QueueCommandHandler {
    private final ForecastPersistenceHelper forecastPersistenceHelper;

    @Inject
    public QueueCommandHandlerImpl(ForecastPersistenceHelper forecastPersistenceHelper) {
        this.forecastPersistenceHelper = forecastPersistenceHelper;
    }

    @Override
    public void onForecastSaveCommand(QueueCommand.ForecastSaveCommand command) {
        forecastPersistenceHelper.store(command.getForecast(), command.getContext());
    }

    @Override
    public void onSupplySaveCommand(QueueCommand.SupplySaveCommand command) {

    }
}
