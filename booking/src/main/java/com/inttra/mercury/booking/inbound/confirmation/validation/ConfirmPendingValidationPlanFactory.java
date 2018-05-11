package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class ConfirmPendingValidationPlanFactory {

    private HeaderValidations headerValidations;

    public ConfirmPendingValidationPlanFactory(HeaderValidations headerValidations) {
        this.headerValidations = headerValidations;
    }

    public ValidationPlan newValidationPlan(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationRule<ConfirmPendingMessage>> rules = new ArrayList<>();
        rules.add(headerValidations::checkForMessageDate);
        rules.add(headerValidations::checkForSIDocumentDate);
        rules.add(headerValidations::checkForVGMCutOffDate);
        return new ValidationPlan(rules);
    }
}
