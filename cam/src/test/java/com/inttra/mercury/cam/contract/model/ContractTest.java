package com.inttra.mercury.cam.contract.model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractTest {

    private Contract contract;

    private LocalDate now = LocalDate.now();

    @Before
    public void setUp() throws Exception {
        contract = Contract.builder()
                .effectiveFrom(now.minus(1, DAYS))
                .effectiveUntil(now.plus(1, DAYS))
                .build();
    }

    @Test
    public void isActive_shouldBeTrue_whenInTheMiddleOfRange() {
        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveFromAndTodayAreEqual() {
        // given
        contract.setEffectiveFrom(LocalDate.now());

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveUntilAndTodayAreEqual() {
        // given
        contract.setEffectiveUntil(LocalDate.now());

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayBeforeRange() {
        // given
        contract.setEffectiveFrom(now.plus(1, DAYS));

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayAfterRange() {
        // given
        contract.setEffectiveUntil(now.minus(1, DAYS));

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void shouldBeEqualByUniqueId() {
        LocalDate from = now.minus(1, DAYS);
        LocalDate to = now.plus(1, DAYS);
        Contract contract1 = Contract.builder()
                .carrierParticipantId(1)
                .contractNumber("ABC")
                .effectiveFrom(from)
                .effectiveUntil(to)
                .build();

        Contract contract2 = Contract.builder()
                .carrierParticipantId(10)
                .contractNumber("abc")
                .effectiveFrom(from)
                .effectiveUntil(to)
                .build();

        assertThat(contract1).isEqualTo(contract2);
    }

    @Test
    public void shouldExtractDatesFromUniqueId() {
        LocalDate from = now.minus(1, DAYS);
        LocalDate to = now.plus(1, DAYS);
        Contract contract = Contract.builder()
                .carrierParticipantId(1)
                .contractNumber("ABC")
                .effectiveFrom(from)
                .effectiveUntil(to)
                .build();

        String primaryKey = contract.constructPrimaryKey();

        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(primaryKey);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(primaryKey);

        assertThat(effectiveFrom).isPresent().hasValue(from);
        assertThat(effectiveUntil).isPresent().hasValue(to);
    }

    @Test
    public void shouldExtractDatesFromNoDatesContractId() {
        Contract contract = Contract.builder()
                .carrierParticipantId(1)
                .contractNumber("ABC")
                .build();

        String primaryKey = contract.constructPrimaryKey();

        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(primaryKey);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(primaryKey);

        assertThat(effectiveFrom).isEmpty();
        assertThat(effectiveUntil).isEmpty();
    }

    @Test
    public void shouldHandleNullsExtractingDateFromId() {
        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(null);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(null);

        assertThat(effectiveFrom).isEmpty();
        assertThat(effectiveUntil).isEmpty();
    }
}