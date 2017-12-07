package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.model.Contract;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractsSortComparatorTest {
    @Test
    public void shouldSortByActivenessFirst() {
        //given
        Contract activeContract = Contract.builder()
                .contractNumber("XYZ")
                .effectiveFrom(LocalDate.now().minus(2, DAYS))
                .effectiveUntil(LocalDate.now().plus(2, DAYS))
                .build();

        Contract inactiveContract = Contract.builder()
                .contractNumber("ABC")
                .effectiveFrom(LocalDate.now().minus(20, DAYS))
                .effectiveUntil(LocalDate.now().minus(10, DAYS))
                .build();

        //when
        List<Contract> contracts = Arrays.asList(inactiveContract, activeContract);
        contracts.sort(new ContractsSortComparator());

        //then
        assertThat(activeContract.isActive()).isTrue();
        assertThat(inactiveContract.isActive()).isFalse();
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
        contracts.sort(new ContractsSortComparator());

        //then
        assertThat(contracts).containsExactly(firstContract, lastContract);
    }
}
