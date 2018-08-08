package com.inttra.mercury.rates.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMappingException;
import com.inttra.mercury.rates.bb.LocalDynamoDBServerRule;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.domain.model.RateOwner;
import com.inttra.mercury.rates.infrastructure.utils.RandomUniqueIdFactory;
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

    private final RateKeyFactory rateKeyFactory = new RateKeyFactory(new RandomUniqueIdFactory());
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
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .effectiveDate(LocalDate.of(2018, 8, 2))
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));
        canonicalRate.setRangeKey(rateKeyFactory.createRangeKey(canonicalRate));

        //when
        rateDao.save(canonicalRate);

        //then
        assertThat(canonicalRate.getHashKey()).isNotBlank();
        assertThat(canonicalRate.getRangeKey()).isNotBlank();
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
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));
        canonicalRate.setRangeKey(rateKeyFactory.createRangeKey(canonicalRate));

        rateDao.save(canonicalRate);

        //when
        Optional<CanonicalRate> one = rateDao.findOne(canonicalRate.getHashKey(), canonicalRate.getRangeKey());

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
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .build();
        rateMin.setHashKey(rateKeyFactory.createHashKey(rateMin));
        rateMin.setRangeKey(rateKeyFactory.createRangeKey(rateMin));

        LocalDate date = LocalDate.of(2018, 8, 2);
        CanonicalRate rateLate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .expirationDate(date)
                .build();
        rateLate.setHashKey(rateKeyFactory.createHashKey(rateLate));
        rateLate.setRangeKey(rateKeyFactory.createRangeKey(rateLate));

        rateDao.saveAll(asList(rateMin, rateLate));

        //when
        List<CanonicalRate> ratesRangeFromMinDate = rateDao.findUpperRange(rateMin.getHashKey(), new RangeKeyStartFrom(null));

        List<CanonicalRate> ratesRangeFromLateDate = rateDao.findUpperRange(rateMin.getHashKey(), new RangeKeyStartFrom(date.minus(1, DAYS)));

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
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .build();
        canonicalRate1.setHashKey(rateKeyFactory.createHashKey(canonicalRate1));
        canonicalRate1.setRangeKey(rateKeyFactory.createRangeKey(canonicalRate1));

        CanonicalRate canonicalRate2 = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .comments("Almost the same")
                .build();
        canonicalRate2.setHashKey(rateKeyFactory.createHashKey(canonicalRate2));
        canonicalRate2.setRangeKey(rateKeyFactory.createRangeKey(canonicalRate2));

        //when/then
        assertThatCode(() -> rateDao.saveAll(asList(canonicalRate1, canonicalRate2)))
                .doesNotThrowAnyException();
        assertThat(canonicalRate1.getRangeKey()).isNotEqualTo(canonicalRate2.getRangeKey());
    }

    @Test
    public void shouldCareAboutVersion() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .origin(Location.builder()
                        .locationId(222000)
                        .build())
                .destination(Location.builder()
                        .locationId(600977)
                        .build())
                .expirationDate(LocalDate.of(2018, 8, 2))
                .build();
        canonicalRate.setHashKey(rateKeyFactory.createHashKey(canonicalRate));
        canonicalRate.setRangeKey(rateKeyFactory.createRangeKey(canonicalRate));

        //when
        rateDao.save(canonicalRate);
        canonicalRate.setVersion(null);

        //then
        assertThatThrownBy(() -> rateDao.save(canonicalRate)).isInstanceOf(StaleDataException.class);
    }
}