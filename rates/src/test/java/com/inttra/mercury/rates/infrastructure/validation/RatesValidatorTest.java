package com.inttra.mercury.rates.infrastructure.validation;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.ValidationInterface;
import com.inttra.mercury.rates.infrastructure.Validator;
import org.junit.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

public class RatesValidatorTest {
    private static final ValidationInterface<CanonicalRate> VALID = (rate) -> true;
    private static final ValidationInterface<CanonicalRate> NON_VALID = (rate) -> false;
    private static final String ALL_NON_VALID_FIELDS_ERROR = "Origin validation failure; Carrier validation failure; " +
            "ContainerType validation failure; Charge validation failure; RateOwner validation failure; EffectiveDate validation failure; " +
            "ExpirationDate validation failure; TotalRate validation failure; Destination validation failure; BaseRate validation failure; " +
            "NacCustomer validation failure; IncludeCommodities validation failure; ExcludeCommodities validation failure; " +
            "PartiesWithViewRights validation failure; TradeLane validation failure; TransitTimeInDays validation failure; " +
            "AmountOfTransShipments validation failure; FreeTimeExceptions validation failure";
    private static final String ONE_NON_VALID_FIELD_ERROR = "Destination validation failure";

    @Test
    public void shouldValidateAllFields() {
        Validator<CanonicalRate> validator = createFullValidator(VALID);

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrorMessagesAsString()).isEmpty();
    }

    @Test
    public void shouldNotValidateAllFields() {
        Validator<CanonicalRate> validator = createFullValidator(NON_VALID);

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrorMessagesAsString()).isEqualTo(ALL_NON_VALID_FIELDS_ERROR);
    }

    @Test
    public void shouldNotValidateByOneField() {
        Validator<CanonicalRate> validator = createFullValidator(VALID);
        validator.addValidation(NON_VALID, "Destination validation failure");

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrorMessagesAsString()).isEqualTo(ONE_NON_VALID_FIELD_ERROR);
    }

    @Test
    public void shouldValidateByOneField() {
        Validator<CanonicalRate> validator = new RatesValidator();
        validator.addValidation(VALID, "Destination validation failure");

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrorMessagesAsString()).isEmpty();
    }

    @Test
    public void shouldValidateByPartialFields() {
        Validator<CanonicalRate> validator = createPartialValidator(VALID);

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrorMessagesAsString()).isEmpty();
    }

    @Test
    public void shouldFailByOneFieldInMiddle() {
        Validator<CanonicalRate> validator = createPartialValidator(VALID);

        validator.addValidation(NON_VALID, "Destination validation failure")
                .addValidation(VALID, "ExcludeCommodities validation failure")
                .addValidation(VALID, "PartiesWithViewRights validation failure");

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrorMessagesAsString()).isEqualTo(ONE_NON_VALID_FIELD_ERROR);
    }

    @Test
    public void shouldFailByOneFieldAtTheEnd() {
        Validator<CanonicalRate> validator = createPartialValidator(VALID);
        validator.addValidation(NON_VALID, "Destination validation failure");

        Result result = validator.validate(createValidEmptyRate());

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrorMessagesAsString()).isEqualTo(ONE_NON_VALID_FIELD_ERROR);
    }

    private CanonicalRate createValidEmptyRate() {
        CanonicalRate rate = new CanonicalRate();
        rate.setCharges(new ArrayList<>());
        rate.setIncludedCommodities(new ArrayList<>());
        rate.setExcludedCommodities(new ArrayList<>());
        rate.setPartiesWithViewRights(new ArrayList<>());
        rate.setFreeTimeExceptions(new ArrayList<>());

        return rate;
    }


    private Validator<CanonicalRate> createPartialValidator(ValidationInterface<CanonicalRate> valInterface) {
        Validator<CanonicalRate> validator = new RatesValidator();
        validator.addValidation(valInterface, "Origin validation failure")
                .addValidation(valInterface, "Carrier validation failure")
                .addValidation(valInterface, "ContainerType validation failure")
                .addValidation(valInterface, "Charge validation failure")
                .addValidation(valInterface, "RateOwner validation failure")
                .addValidation(valInterface, "EffectiveDate validation failure")
                .addValidation(valInterface, "ExpirationDate validation failure")
                .addValidation(valInterface, "TotalRate validation failure");

        return validator;
    }

    private Validator<CanonicalRate> createFullValidator(ValidationInterface<CanonicalRate> valInterface) {
        Validator<CanonicalRate> validator = createPartialValidator(valInterface);
        validator.addValidation(valInterface, "Destination validation failure")
                .addValidation(valInterface, "BaseRate validation failure")
                .addValidation(valInterface, "NacCustomer validation failure")
                .addValidation(valInterface, "IncludeCommodities validation failure")
                .addValidation(valInterface, "ExcludeCommodities validation failure")
                .addValidation(valInterface, "PartiesWithViewRights validation failure")
                .addValidation(valInterface, "TradeLane validation failure")
                .addValidation(valInterface, "TransitTimeInDays validation failure")
                .addValidation(valInterface, "AmountOfTransShipments validation failure")
                .addValidation(valInterface, "FreeTimeExceptions validation failure");

        return validator;
    }
}
