package com.inttra.mercury.cam.forecast.specifications;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.forecast.model.Forecast;

public final class ValidQuantityUpdateSpecification {
    public static final String INVALID_QUANTITY_ERROR = "Cannot reduce containerQuantity below total allocated containerQuantity";

    public boolean isInvalid(Forecast newForecast, Forecast oldForecast) {
        if (oldForecast.getAllocations() == null) {
            return false;
        }
        int allocatedQuantity = oldForecast.getAllocations().stream()
                .mapToInt(Allocation::getQuantity).sum();
        return newForecast.getTeuQuantity() < allocatedQuantity;
    }
}
