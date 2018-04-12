package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.validation.PlanFactory;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import com.inttra.mercury.booking.validation.ValidationSupport;
import java.util.ArrayList;
import java.util.List;

public class ValidationPlanFactory implements PlanFactory<ConfirmPendingMessage> {

    private HeaderLocationValidations headerLocationValidations;

    private PartyValidations partyValidations;

    @Inject
    public ValidationPlanFactory() {
        this.headerLocationValidations = new HeaderLocationValidations();
        this.partyValidations = new PartyValidations();
    }

    public ValidationPlan newValidationPlan(ConfirmPendingMessage contract, ValidationContext context){
        List<ValidationRule> rules = new ArrayList<>();
        rules.add(ValidationSupport::mustBeJsr303Valid);

        rules.add(headerLocationValidations::executeHeaderLocationRules);
        rules.add(partyValidations::executeConfirmPendingPartyValidations);

        return new ValidationPlan(rules);
    }
}
