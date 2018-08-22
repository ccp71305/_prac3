package com.inttra.mercury.rates.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMappingException;
import com.inttra.mercury.rates.bb.LocalDynamoDBServerRule;
import com.inttra.mercury.rates.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Carrier;
import com.inttra.mercury.rates.domain.model.RateOwner;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RateDaoTest {
    @Rule
    public LocalDynamoDBServerRule serverRule = new LocalDynamoDBServerRule();

    private final RateKeyFactory rateKeyFactory = new RateKeyFactory();
    private RateDao rateDao;

    @Before
    public void setUp() {
        rateDao = serverRule.getInjector().getInstance(RateDao.class);
    }

    @Test
    public void shouldSaveCompleteRate() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .effectiveFrom(LocalDate.of(2018, 8, 2))
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));

        //when
        rateDao.save(canonicalRate);

        //then
        assertThat(canonicalRate.getHashKey()).isNotBlank();
        assertThat(canonicalRate.getVersion()).isOne();
    }

    @Test
    public void shouldFailSavingIncompleteRate() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .build();

        //when//then
        assertThatThrownBy(() -> rateDao.save(canonicalRate))
                .isInstanceOf(DynamoDBMappingException.class);
    }

    @Test
    public void shouldFindSavedRateByIds() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));

        rateDao.save(canonicalRate);

        //when
        Optional<CanonicalRate> one = rateDao.findOne(canonicalRate.getHashKey());

        //then
        assertThat(one).isPresent()
                .hasValue(canonicalRate);
    }

    @Test
    public void shouldFindSavedRateByUpperRange() {
        //given
        CanonicalRate rateMin = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .build();
        rateMin.setHashKey(rateKeyFactory.createHashKey(rateMin));
        rateMin.setSearchHashKey(rateKeyFactory.createSearchHashKey(rateMin));
        rateMin.setSearchRangeKey(rateKeyFactory.createSearchRangeKey(rateMin));

        LocalDate date = LocalDate.of(2018, 8, 2);
        CanonicalRate rateLate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("SAFM").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .effectiveUntil(date)
                .build();
        rateLate.setHashKey(rateKeyFactory.createHashKey(rateLate));
        rateLate.setSearchHashKey(rateKeyFactory.createSearchHashKey(rateLate));
        rateLate.setSearchRangeKey(rateKeyFactory.createSearchRangeKey(rateLate));

        rateDao.saveAll(asList(rateMin, rateLate));

        //when
        List<CanonicalRate> ratesRangeFromMinDate = rateDao.findUpperRange(rateMin.getSearchHashKey(), new RangeKeyEffectiveUntil(null));

        List<CanonicalRate> ratesRangeFromLateDate = rateDao.findUpperRange(rateMin.getSearchHashKey(), new RangeKeyEffectiveUntil(date.minus(1, DAYS)));

        //then
        assertThat(ratesRangeFromMinDate).isNotEmpty()
                .contains(rateMin, rateLate);

        assertThat(ratesRangeFromLateDate).isNotEmpty()
                .contains(rateLate);
    }

    @Test
    public void shouldSaveRatesOfSameKeyValues() {
        //given
        CanonicalRate canonicalRate1 = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .build();
        canonicalRate1.setHashKey(rateKeyFactory.createHashKey(canonicalRate1));

        CanonicalRate canonicalRate2 = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .comments("Almost the same")
                .build();
        canonicalRate2.setHashKey(rateKeyFactory.createHashKey(canonicalRate2));

        //when/then
        assertThatCode(() -> rateDao.saveAll(asList(canonicalRate1, canonicalRate2)))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    public void shouldCareAboutVersion() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac("MAEU").build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .effectiveUntil(LocalDate.of(2018, 8, 2))
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));

        //when
        rateDao.save(canonicalRate);
        canonicalRate.setVersion(null);

        //then
        assertThatThrownBy(() -> rateDao.save(canonicalRate)).isInstanceOf(StaleDataException.class);
    }
}