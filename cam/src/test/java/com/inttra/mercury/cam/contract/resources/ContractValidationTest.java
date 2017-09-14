package com.inttra.mercury.cam.contract.resources;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.RateType;
import lombok.Data;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractValidationTest {

    private static final String MAY_NOT_BE_EMPTY = "may not be empty";
    private static final String MAY_NOT_BE_NULL = "may not be null";

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Contract contractToValidate = createValidContract();

    @Test
    public void contract_shouldBeValid_withBothEffectiveDates() {
        // given

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isEmpty();
    }

    @Test
    public void contract_shouldBeValid_withoutBothEffectiveDates() {
        // given
        contractToValidate.setEffectiveFrom(null);
        contractToValidate.setEffectiveUntil(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isEmpty();
    }

    @Test
    public void validate_carrierParticipantId() {
        // given
        contractToValidate.setCarrierParticipantId(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(nullError("carrierParticipantId"));
    }

    @Test
    public void validate_contractNumber() {
        // given
        contractToValidate.setContractNumber("");

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("contractNumber"));
    }

    @Test
    public void validate_effectiveFromDate_beforeRange() {
        // given
        contractToValidate.setEffectiveFrom(LocalDate.MIN);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveFromValid",
                "Incorrect effectiveFrom date. Should be in (-2 years, +3 years) range."
        ));
    }
    
    @Test
    public void validate_effectiveFromDate_afterRange() {
        // given
        contractToValidate.setEffectiveFrom(LocalDate.MAX);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(2);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveFromValid",
                "Incorrect effectiveFrom date. Should be in (-2 years, +3 years) range."
        ));
    }

    @Test
    public void validate_effectiveUntilDate_beforeRange() {
        // given
        final LocalDate beforeDate = contractToValidate.getEffectiveFrom().minus(1, ChronoUnit.DAYS);
        contractToValidate.setEffectiveUntil(beforeDate);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveUntilValid",
                "Incorrect effectiveUntil date. Should be in (effectiveFrom, +3 years) range."
        ));
    }
    
    @Test
    public void validate_effectiveUntilDate_afterRange() {
        // given
        contractToValidate.setEffectiveUntil(LocalDate.MAX);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveUntilValid",
                "Incorrect effectiveUntil date. Should be in (effectiveFrom, +3 years) range."
        ));
    }

    @Test
    public void validate_effectiveDates() {
        // given
        contractToValidate.setEffectiveUntil(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveDateFromAndUntilPresent",
                "Both effectiveFrom and effectiveUntil dates must be present or none of them."
        ));
    }

    @Test
    public void validate_emptyCommitments() {
        // given
        contractToValidate.setCommitments(Collections.emptyList());

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("commitments"));
    }

    @Test
    public void validate_commitmentsContent() {
        // given
        final Commitment c1 = Commitment.builder().rateType(RateType.FAK).build();
        final Commitment c2 = Commitment.builder().rateType(RateType.NAC).build();
        final Commitment c3 = Commitment.builder().rateType(RateType.FAK).build();
        contractToValidate.setCommitments(ImmutableList.of(c1, c2, c3));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).isNotEmpty().hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "commitmentListValid",
                "Contract could contain only one commitment with type FAK")
        );
    }

    private Contract createValidContract() {
        final Commitment commitment = Commitment.builder().build();
        final LocalDate now = LocalDate.now();
        return Contract.builder()
                .carrierParticipantId(12)
                .contractNumber("contractNumber")
                .effectiveFrom(now)
                .effectiveUntil(now.plus(1, ChronoUnit.DAYS))
                .carrierName("carrierName")
                .comments("some comment")
                .commitments(ImmutableList.of(commitment))
                .build();
    }

    private List<ValidationError> convertToValidationErrors(final Set<ConstraintViolation<Contract>> validationResults) {
        return validationResults.stream()
                .map(this::toValidationError)
                .collect(Collectors.toList());
    }

    private ValidationError toValidationError(final ConstraintViolation<Contract> violation) {
        return new ValidationError(violation.getPropertyPath().toString(), violation.getMessage());
    }

    private ValidationError emptyError(final String property) {
        return new ValidationError(property, MAY_NOT_BE_EMPTY);
    }

    private ValidationError nullError(final String property) {
        return new ValidationError(property, MAY_NOT_BE_NULL);
    }

    @Data
    private class ValidationError {
        private final String propertyPath;
        private final String message;
    }
}
