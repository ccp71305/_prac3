package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.application.aliasing.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.application.aliasing.configlookup.ConfigCompanyToIdLookup;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigCompanyLookupTest {
    private static final int JAS_ID = 10000;
    private static final int CRANE_ID = 20000;
    private CompanyToIdLookup companyToIdLookup;

    @Before
    public void setUp() {
        CompanyNameToIdConfig config = CompanyNameToIdConfig.builder()
                .companyNameToId(ImmutableMap.of("jas", JAS_ID, "crane", CRANE_ID))
                .build();
        companyToIdLookup = new ConfigCompanyToIdLookup(config.getCompanyNameToId());
    }

    @Test
    public void shouldReturnEmptyForUnmappedParam() {
        assertThat(companyToIdLookup.lookupCompanyId("")).isNotPresent();
        assertThat(companyToIdLookup.lookupCompanyId(null)).isNotPresent();
        assertThat(companyToIdLookup.lookupCompanyId("ZZZzzZz")).isNotPresent();
    }

    @Test
    public void shouldReturnMappedInclusion() {
        assertThat(companyToIdLookup.lookupCompanyId("FORWARDING OF JAS")).hasValue(JAS_ID);
    }

    @Test
    public void shouldReturnFirstMappedInclusion() {
        assertThat(companyToIdLookup.lookupCompanyId("CRANE FORWARDING OF JAS")).hasValue(CRANE_ID);
    }

    @Test
    public void shouldReturnFirstMappedInclusionIgnoringCase() {
        assertThat(companyToIdLookup.lookupCompanyId("COMPANY JaS CraNE")).hasValue(JAS_ID);
    }

}