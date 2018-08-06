package com.inttra.mercury.rates.infrastructure.repository;

import com.inttra.mercury.rates.bb.LocalDynamoDBServerRule;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import org.junit.Rule;
import org.junit.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class RateDaoTest {
    @Rule
    public LocalDynamoDBServerRule serverRule = new LocalDynamoDBServerRule();

    @Test
    public void save() {
        RateDao rateDao = serverRule.getInjector().getInstance(RateDao.class);

        CanonicalRate canonicalRate = CanonicalRate.builder().build();
        rateDao.save(canonicalRate);

        assertThat(canonicalRate.getUniqueId()).isNotBlank();
    }
}