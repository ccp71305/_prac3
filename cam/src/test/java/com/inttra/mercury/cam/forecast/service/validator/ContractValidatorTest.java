package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class ContractValidatorTest {
    private static final LocalDateTime currentDateTime = LocalDateTime.of(2018, 2, 27, 12, 12);
    private static final LocalDate currentDate = currentDateTime.toLocalDate();

    private ContractValidator validator = new ContractValidator(Clock.fixed(currentDateTime.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    private Contract contract = Contract.builder()
            .effectiveFrom(currentDate.minus(1, DAYS))
            .effectiveUntil(currentDate.plus(1, DAYS))
            .build();

    @Test
    public void isActive_shouldBeTrue_whenInTheMiddleOfRange() {
        // when
        final boolean result = validator.isActive(contract);

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveFromAndTodayAreEqual() {
        // given
        contract.setEffectiveFrom(currentDate);

        // when
        final boolean result = validator.isActive(contract);

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveUntilAndTodayAreEqual() {
        // given
        contract.setEffectiveUntil(currentDate);

        // when
        final boolean result = validator.isActive(contract);

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayBeforeRange() {
        // given
        contract.setEffectiveFrom(currentDate.plus(1, DAYS));

        // when
        final boolean result = validator.isActive(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayAfterRange() {
        // given
        contract.setEffectiveUntil(currentDate.minus(1, DAYS));

        // when
        final boolean result = validator.isActive(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void hasExpired_shouldBeFalse_whenInTheMiddleOfRange() {
        // when
        final boolean result = validator.hasExpired(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void hasExpired_shouldBeFalse_whenEffectiveFromAndTodayAreEqual() {
        // given
        contract.setEffectiveFrom(currentDate);

        // when
        final boolean result = validator.hasExpired(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void hasExpired_shouldBeFalse_whenEffectiveUntilAndTodayAreEqual() {
        // given
        contract.setEffectiveUntil(currentDate);

        // when
        final boolean result = validator.hasExpired(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void hasExpired_shouldBeFalse_whenTodayBeforeRange() {
        // given
        contract.setEffectiveFrom(currentDate.plus(1, DAYS));

        // when
        final boolean result = validator.hasExpired(contract);

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void hasExpired_shouldBeTrue_whenTodayAfterRange() {
        // given
        contract.setEffectiveUntil(currentDate.minus(1, DAYS));

        // when
        final boolean result = validator.hasExpired(contract);

        // then
        assertThat(result).isTrue();
    }
}