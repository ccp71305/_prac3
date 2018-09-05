package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class ContractsSortComparatorTest {
    private static final LocalDateTime currentDateTime = LocalDateTime.of(2018, 2, 27, 12, 12);
    private static final LocalDate currentDate = currentDateTime.toLocalDate();

    private final ContractValidator contractValidator = new ContractValidator(Clock.fixed(currentDateTime.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
    private final ContractsSortComparator contractsSortComparator = new ContractsSortComparator(contractValidator);

    @Test
    public void shouldSortByActivenessFirst() {
        //given
        Contract activeContract = Contract.builder()
                .contractNumber("XYZ")
                .effectiveFrom(currentDate.minus(2, DAYS))
                .effectiveUntil(currentDate.plus(2, DAYS))
                .build();

        Contract inactiveContract = Contract.builder()
                .contractNumber("ABC")
                .effectiveFrom(currentDate.minus(20, DAYS))
                .effectiveUntil(currentDate.minus(10, DAYS))
                .build();

        //when
        List<Contract> contracts = Arrays.asList(inactiveContract, activeContract);
        contracts.sort(contractsSortComparator);

        //then
        assertThat(contractValidator.isActive(activeContract)).isTrue();
        assertThat(contractValidator.isActive(inactiveContract)).isFalse();
        assertThat(contracts).containsExactly(activeContract, inactiveContract);
    }

    @Test
    public void shouldSortByContractNumber() {
        //given
        Contract lastContract = Contract.builder()
                .contractNumber("XYZ")
                .build();

        Contract firstContract = Contract.builder()
                .contractNumber("abc")
                .build();

        //when
        List<Contract> contracts = Arrays.asList(lastContract, firstContract);
        contracts.sort(contractsSortComparator);

        //then
        assertThat(contracts).containsExactly(firstContract, lastContract);
    }
}
