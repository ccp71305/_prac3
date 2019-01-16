package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.forecast.service.ForecastSaveService;
import com.inttra.mercury.cam.supply.service.SupplySaveService;

@Singleton
public class QueueCommandHandlerImpl implements QueueCommandHandler {
    private final ForecastSaveService forecastSaveService;
    private final SupplySaveService supplySaveService;

    @Inject
    public QueueCommandHandlerImpl(ForecastSaveService forecastSaveService,
                                   SupplySaveService supplySaveService) {
        this.forecastSaveService = forecastSaveService;
        this.supplySaveService = supplySaveService;
    }

    @Override
    public void onForecastSaveCommand(QueueCommand.ForecastSaveCommand command) {
        forecastSaveService.saveOrUpdateQuantity(command.getContext(), command.getForecast());
    }

    @Override
    public void onSupplySaveCommand(QueueCommand.SupplySaveCommand command) {
        supplySaveService.saveOrUpdateQuantity(command.getContext(), command.getSupply());
    }
}
