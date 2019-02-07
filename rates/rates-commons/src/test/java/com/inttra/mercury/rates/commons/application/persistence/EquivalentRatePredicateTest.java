package com.inttra.mercury.rates.commons.application.persistence;

import com.inttra.mercury.rates.commons.domain.model.CalculationType;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.CommodityCategory;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Customer;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class EquivalentRatePredicateTest {
    private static final String MAEU_SCAC = "MAEU";
    private static final int GLOBAL_PARENT_ID = 119;

    @Test
    public void shouldAcceptSameRate() {
        //given
        CanonicalRate canonicalRate = createCanonicalRate();
        CanonicalRate copy = canonicalRate.toBuilder().build();
        //when
        EquivalentRatePredicate equivalentRatePredicate = new EquivalentRatePredicate(canonicalRate);
        //then
        assertThat(equivalentRatePredicate.test(copy)).isTrue();
    }

    @Test
    public void shouldAcceptEquivalentRate() {
        //given
        CanonicalRate canonicalRate = createCanonicalRate();
        CanonicalRate copy = canonicalRate.toBuilder()
                .hashKey("1")
                .searchRangeKey("2")
                .searchHashKey("3")
                .version(8)
                .carrier(Carrier.builder()
                        .scac(MAEU_SCAC)
                        .inttraCompanyId(90000)
                        .name("Maersk Line Inc.")
                        .alias("Maersk")
                        .build())
                .rateOwner(RateOwner.builder()
                        .globalParentId(GLOBAL_PARENT_ID)
                        .inttraCompanyId(80000)
                        .name("AGILITILOGISTICS")
                        .alias("AL")
                        .build())
                .build();
        Collections.reverse(copy.getCharges());
        Collections.reverse(copy.getTransshipments());
        Collections.reverse(copy.getIncludedCommodities());
        Collections.reverse(copy.getExcludedCommodities());
        //when
        EquivalentRatePredicate equivalentRatePredicate = new EquivalentRatePredicate(canonicalRate);
        //then
        assertThat(equivalentRatePredicate.test(copy)).isTrue();
    }

    @Test
    public void shouldFailOnAnotherRateOwner() {
        //given
        CanonicalRate canonicalRate = createCanonicalRate();
        CanonicalRate copy = canonicalRate.toBuilder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(999)
                        .build())
                .build();
        //when
        EquivalentRatePredicate equivalentRatePredicate = new EquivalentRatePredicate(canonicalRate);
        //then
        assertThat(equivalentRatePredicate.test(copy)).isFalse();
    }

    @Test
    public void shouldFailOnAnotherRateNacCustomer() {
        //given
        CanonicalRate canonicalRate = createCanonicalRate();
        CanonicalRate copy = canonicalRate.toBuilder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(999)
                        .build())
                .nacCustomer(canonicalRate.getNacCustomer().toBuilder()
                        .alias("Tweaked Alias")
                        .build())
                .build();
        //when
        EquivalentRatePredicate equivalentRatePredicate = new EquivalentRatePredicate(canonicalRate);
        //then
        assertThat(equivalentRatePredicate.test(copy)).isFalse();
    }

    @Test
    public void shouldFailOnAnotherRouting() {
        //given
        CanonicalRate rate1 = createCanonicalRate();
        CanonicalRate rate2 = rate1.toBuilder()
                .routing(asList(
                        CanonicalLocation.builder()
                                .unloCode("NLROT")
                                .build(),
                        CanonicalLocation.builder()
                                .unloCode("BEZEE")
                                .build()
                ))
                .build();

        //when
        boolean isEquivalent = new EquivalentRatePredicate(rate1).test(rate2);

        //then
        assertThat(isEquivalent).isFalse();
    }

    private CanonicalRate createCanonicalRate() {
        return CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(GLOBAL_PARENT_ID)
                        .build())
                .effectiveFrom(LocalDate.of(2018, 3, 15))
                .effectiveUntil(LocalDate.of(2018, 4, 14))
                .carrier(Carrier.builder()
                        .scac(MAEU_SCAC)
                        .build())
                .origin(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USNYC")
                        .build())
                .charges(asList(
                        CanonicalCharge.builder()
                                .code(ChargeCodes.BAS.name())
                                .cost(Money.builder()
                                        .amount(100)
                                        .currency(Currency.USD.name())
                                        .build())
                                .rateBasis(ChargeRateBasis.PER_CONTAINER.name())
                                .build(),
                        CanonicalCharge.builder()
                                .code("FIO")
                                .cost(Money.builder()
                                        .amount(20)
                                        .currency(Currency.EUR.name())
                                        .build())
                                .rateBasis(ChargeRateBasis.PER_CONTAINER.name())
                                .build()
                ))
                .commodityCategory(CommodityCategory.NAC.name())
                .containerType("20B2")
                .reeferDryUseIndicator(true)
                .serviceName("A1W")
                .calculationType(CalculationType.TEU.name())
                .comments("No comments")
                .tradeLane("EU-NA")
                .searchHashKey("ABC")
                .searchRangeKey("XYZ")
                .dangerousGoodsIndicator(true)
                .includedCommodities(asList("Strong Alcohol 80 Barrel", "Bourbon"))
                .excludedCommodities(asList("Barley", "Rye", "Corn"))
                .nacCustomer(Customer.builder()
                        .name("Angels Envy, KN")
                        .alias("AE, KN")
                        .inttraCompanyId(9994)
                        .build())
                .moveTypeDescription(MoveType.DOOR_TO_DOOR.name())
                .routing(asList(
                        CanonicalLocation.builder()
                                .unloCode("BEANR")
                                .build(),
                        CanonicalLocation.builder()
                                .unloCode("USNYC")
                                .build()
                ))
                .transshipments(asList(
                        CanonicalLocation.builder()
                                .unloCode("USNAR")
                                .build(),
                        CanonicalLocation.builder()
                                .unloCode("USNFR")
                                .build()
                ))
                .version(3)
                .build();
    }
}