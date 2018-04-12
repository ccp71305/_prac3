package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;

public interface PlanFactory {
    ValidationPlan newValidationPlan(Contract contract, ValidationContext context);
}
