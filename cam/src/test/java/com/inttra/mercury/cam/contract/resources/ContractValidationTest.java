package com.inttra.mercury.cam.contract.resources;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.core.model.RateType;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractValidationTest extends ValidationTestBase<Contract> {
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
        assertThat(validationResults).hasSize(1);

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
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("contractNumber"));
    }

    @Test
    public void validate_effectiveFromDate_afterRange() {
        // given
        contractToValidate.setEffectiveFrom(LocalDate.MAX.minus(3, ChronoUnit.YEARS));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveDateOrderValid",
                "Effective Until cannot occur sooner than Effective From."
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
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveDateOrderValid",
                "Effective Until cannot occur sooner than Effective From."
        ));
    }

    @Test
    public void validate_effectiveDates() {
        // given
        contractToValidate.setEffectiveUntil(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "effectiveDateUntilPresent",
                "Effective Until cannot be blank when Effective From is present."
        ));
    }

    @Test
    public void validate_emptyCommitments() {
        // given
        contractToValidate.setCommitments(Collections.emptyList());

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("commitments"));
    }

    @Test
    public void validate_commitmentsContent() {
        // given
        final Commitment c1 = Commitment.builder()
                .mqcsInTEUs(10)
                .rateType(RateType.FAK).build();
        final Commitment c2 = Commitment.builder()
                .mqcsInTEUs(10)
                .rateType(RateType.NAC).build();
        final Commitment c3 = Commitment.builder()
                .mqcsInTEUs(10)
                .rateType(RateType.FAK).build();
        contractToValidate.setCommitments(ImmutableList.of(c1, c2, c3));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(2);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                        "commitmentListWithMaxOneFAK",
                        "A contract can contain only one FAK term."),
                new ValidationError(
                        "commitments[1].accountKeySetForNAC",
                        "Account Key is required for rate type of NAC.")
        );
    }

    private Contract createValidContract() {
        final Commitment commitment = Commitment.builder()
                .rateType(RateType.FAK)
                .mqcsInTEUs(10).build();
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
}
