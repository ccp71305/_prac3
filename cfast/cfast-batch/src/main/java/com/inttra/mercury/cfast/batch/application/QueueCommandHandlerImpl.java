package com.inttra.mercury.cfast.batch.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.forecast.service.ForecastByHeaderDeleter;
import com.inttra.mercury.cam.forecast.service.ForecastSaveResult;
import com.inttra.mercury.cam.forecast.service.ForecastSaveService;
import com.inttra.mercury.cam.supply.service.SupplyByHeaderDeleter;
import com.inttra.mercury.cam.supply.service.SupplySaveResult;
import com.inttra.mercury.cam.supply.service.SupplySaveService;

@Singleton
public class QueueCommandHandlerImpl implements QueueCommandHandler {
    private static final String DELIMITER = "|";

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
        ForecastSaveResult forecastSaveResult = forecastSaveService.saveOrUpdateQuantity(command.getContext(), command.getForecast());
        if (!forecastSaveResult.isSuccess()) {
            throw new RuntimeException(String.join(DELIMITER, forecastSaveResult.getErrors()));
        }
    }

    @Override
    public void onSupplySaveCommand(QueueCommand.SupplySaveCommand command) {
        SupplySaveResult supplySaveResult = supplySaveService.saveOrUpdateQuantity(command.getContext(), command.getSupply());
        if (!supplySaveResult.isSuccess()) {
            throw new RuntimeException(String.join(DELIMITER, supplySaveResult.getErrors()));
        }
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
