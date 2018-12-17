package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.forecast.service.ForecastPersistenceHelper;
import com.inttra.mercury.cam.supply.service.SupplySaveService;

@Singleton
public class QueueCommandHandlerImpl implements QueueCommandHandler {
    private final ForecastPersistenceHelper forecastPersistenceHelper;
    private final SupplySaveService supplySaveService;

    @Inject
    public QueueCommandHandlerImpl(ForecastPersistenceHelper forecastPersistenceHelper,
                                   SupplySaveService supplySaveService) {
        this.forecastPersistenceHelper = forecastPersistenceHelper;
        this.supplySaveService = supplySaveService;
    }

    @Override
    public void onForecastSaveCommand(QueueCommand.ForecastSaveCommand command) {
        forecastPersistenceHelper.store(command.getForecast(), command.getContext());
    }

    @Override
    public void onSupplySaveCommand(QueueCommand.SupplySaveCommand command) {
        supplySaveService.save(command.getContext(), command.getSupply());
    }
}
