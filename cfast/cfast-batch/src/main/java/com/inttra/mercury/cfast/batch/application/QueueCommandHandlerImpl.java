package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.forecast.service.ForecastByHeaderDeleter;
import com.inttra.mercury.cam.forecast.service.ForecastSaveService;
import com.inttra.mercury.cam.supply.service.SupplyByHeaderDeleter;
import com.inttra.mercury.cam.supply.service.SupplySaveService;

@Singleton
public class QueueCommandHandlerImpl implements QueueCommandHandler {
    private final ForecastSaveService forecastSaveService;
    private final SupplySaveService supplySaveService;
    private final ForecastByHeaderDeleter forecastByHeaderDeleter;
    private final SupplyByHeaderDeleter supplyByHeaderDeleter;

    @Inject
    public QueueCommandHandlerImpl(ForecastSaveService forecastSaveService,
                                   SupplySaveService supplySaveService,
                                   ForecastByHeaderDeleter forecastByHeaderDeleter,
                                   SupplyByHeaderDeleter supplyByHeaderDeleter) {
        this.forecastSaveService = forecastSaveService;
        this.supplySaveService = supplySaveService;
        this.forecastByHeaderDeleter = forecastByHeaderDeleter;
        this.supplyByHeaderDeleter = supplyByHeaderDeleter;
    }

    @Override
    public void onForecastSaveCommand(QueueCommand.ForecastSaveCommand command) {
        forecastSaveService.saveOrUpdateQuantity(command.getContext(), command.getForecast());
    }

    @Override
    public void onSupplySaveCommand(QueueCommand.SupplySaveCommand command) {
        supplySaveService.saveOrUpdateQuantity(command.getContext(), command.getSupply());
    }

    @Override
    public void onForecastDeleteCommand(QueueCommand.ForecastDeleteCommand forecastDeleteCommand) {
        forecastByHeaderDeleter.deleteByHeader(forecastDeleteCommand.getContext(), forecastDeleteCommand.getForecast());
    }

    @Override
    public void onSupplyDeleteCommand(QueueCommand.SupplyDeleteCommand supplyDeleteCommand) {
        supplyByHeaderDeleter.deleteByHeader(supplyDeleteCommand.getContext(), supplyDeleteCommand.getSupply());
    }
}
