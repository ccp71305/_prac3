package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;

public interface PlanFactory<T> {
    ValidationPlan newValidationPlan(T contract, ValidationContext context);
}
