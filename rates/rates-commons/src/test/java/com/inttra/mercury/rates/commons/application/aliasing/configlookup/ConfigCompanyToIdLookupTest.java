package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.CompanyToIdLookup;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigCompanyToIdLookupTest {
    private CompanyToIdLookup companyToIdLookup;

    @Before
    public void setUp() {
        companyToIdLookup = new ConfigCompanyToIdLookup(ImmutableMap.of("inttra", 1000));
    }

    @Test
    public void shouldReturnIdForExistingCompany() {
        //given
        //when
        Optional<Integer> companyId = companyToIdLookup.lookupCompanyId("inttra");

        //then
        assertThat(companyId).hasValue(1000);
    }

    @Test
    public void shouldReturnIdForExistingCompanyInUppercase() {
        //given
        //when
        Optional<Integer> companyId = companyToIdLookup.lookupCompanyId("INTTRA");

        //then
        assertThat(companyId).hasValue(1000);
    }

    @Test
    public void shouldReturnIdForExistingCompanyInCamelcase() {
        //given
        //when
        Optional<Integer> companyId = companyToIdLookup.lookupCompanyId("InTtRa");

        //then
        assertThat(companyId).hasValue(1000);
    }

    @Test
    public void shouldReturnEmptyIdForNonExistingCompany() {
        //given
        //when
        Optional<Integer> companyId = companyToIdLookup.lookupCompanyId("ABC");

        //then
        assertThat(companyId).isEmpty();
    }

    @Test
    public void shouldReturnEmptyIdForNull() {
        //given
        //when
        Optional<Integer> companyId = companyToIdLookup.lookupCompanyId(null);

        //then
        assertThat(companyId).isEmpty();
    }
}
