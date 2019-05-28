package com.inttra.mercury.cam.contract.resources;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.RateType;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    public void contract_shouldNotBeValid_withoutBothEffectiveDates() {
        // given
        contractToValidate.setEffectiveFrom(null);
        contractToValidate.setEffectiveUntil(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(2);
        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(nullError("effectiveFrom"), nullError("effectiveUntil"));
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
    public void validate_contractNumber_isNotBlank() {
        // given
        contractToValidate.setContractNumber(" ");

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
        assertThat(validationErrors).contains(nullError("effectiveUntil"));
    }

    @Test
    public void validate_emptyMqcType() {
        //given
        contractToValidate.setMqcType(null);

        //when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("mqcType", "may not be null"));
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
    public void validate_nullCommitments() {
        // given
        contractToValidate.setCommitments(Collections.singletonList(null));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("commitmentListWithoutNulls", "Commitments cannot contain null."));
    }

    @Test
    public void validate_whenContractMqc_contractLevelMqcsNotEmpty() {
        // given
        contractToValidate.setMqcType(MqcType.CONTRACT);
        contractToValidate.setContractLevelMqcs(null);

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("mqcValid", "Contract data must contain either a Contract MQC or a Term MQC."));
    }

    @Test
    public void validate_whenTermMqc_commitmentMqcsNotEmpy() {
        // given
        contractToValidate.setMqcType(MqcType.TERM);
        contractToValidate.setCommitments(Stream.of(Commitment.builder().rateType(RateType.FAK).build()).collect(Collectors.toList()));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("mqcValid", "Contract data must contain either a Contract MQC or a Term MQC."));
    }

    @Test
    public void validate_contractMqcAndTermMqcAllowBothNotEmpty() {
        //given
        contractToValidate.setContractLevelMqcs(54);
        contractToValidate.setCommitments(Stream.of(Commitment.builder().rateType(RateType.FAK).mqcsInTEUs(552).build()).collect(Collectors.toList()));

        //when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        //then
        assertThat(validationResults).isEmpty();
    }

    @Test
    public void validate_contractMqcWithinRange() {
        //given
        contractToValidate.setContractLevelMqcs(0);
        contractToValidate.setMqcType(MqcType.CONTRACT);
        contractToValidate.getCommitments().get(0).setMqcsInTEUs(null);

        //when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        //then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("contractLevelMqcs", "must be greater than or equal to 1"));
    }

    @Test
    public void validate_termMqcWithinRange() {
        //given
        contractToValidate.getCommitments().get(0).setMqcsInTEUs(-1);

        //when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        //then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("commitments[0].mqcsInTEUs", "must be greater than or equal to 1"));
    }

    @Test
    public void validate_fakTermHasAccount() {
        //given
        Commitment commitment = Commitment.builder()
                .rateType(RateType.FAK)
                .mqcsInTEUs(552)
                .accounts(Collections.singletonList(Account.builder().key("key").name("name").build()))
                .build();
        contractToValidate.setCommitments(Stream.of(commitment).collect(Collectors.toList()));

        //when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        //then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("commitments[0].accountListValidIfFAK", "Invalid contract term. FAK rate cannot be associated with Term Account Alias values."));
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
        List<Account> accounts = Stream.of(
                new Account("100", "Name100"),
                new Account("100", "Name100"))
                .collect(Collectors.toList());
        final Commitment c4 = Commitment.builder()
                .mqcsInTEUs(10)
                .rateType(RateType.NAC)
                .accounts(accounts).build();
        contractToValidate.setCommitments(ImmutableList.of(c1, c2, c3, c4));

        // when
        final Set<ConstraintViolation<Contract>> validationResults = validator.validate(contractToValidate);

        // then
        assertThat(validationResults).hasSize(3);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(
                new ValidationError(
                        "commitmentListWithDistinctAccounts",
                        "A named account cannot appear multiple times in a contract."),
                new ValidationError(
                        "commitmentListWithOnlyOneFak",
                        "A contract can contain only one FAK term."),
                new ValidationError(
                        "commitments[1].accountListValidIfNAC",
                        "Invalid contract term. NAC rate needs to be associated with Term Account Alias values.")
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
                .mqcType(MqcType.TERM)
                .build();
    }
}
