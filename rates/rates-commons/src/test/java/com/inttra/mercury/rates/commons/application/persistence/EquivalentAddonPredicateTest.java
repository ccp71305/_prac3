package com.inttra.mercury.rates.commons.application.persistence;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class EquivalentAddonPredicateTest {

    @Test
    public void shouldAcceptSameAddon() {
        //given
        CanonicalAddon canonicalAddon = createCanonicalAddon();
        CanonicalAddon copy = canonicalAddon.toBuilder().build();
        //when
        EquivalentAddonPredicate equivalentAddonPredicate = new EquivalentAddonPredicate(canonicalAddon);
        //then
        assertThat(equivalentAddonPredicate.test(copy)).isTrue();
    }

    @Test
    public void shouldAcceptEquivalentAddon() {
        //given
        CanonicalAddon canonicalAddon = createCanonicalAddon();
        CanonicalAddon copy = canonicalAddon.toBuilder()
                .hashKey("1")
                .searchRangeKey("2")
                .searchHashKey("3")
                .version(8)
                .build();
        Collections.reverse(copy.getCharges());
        //when
        EquivalentAddonPredicate equivalentAddonPredicate = new EquivalentAddonPredicate(canonicalAddon);
        //then
        assertThat(equivalentAddonPredicate.test(copy)).isTrue();
    }

    @Test
    public void shouldFailOnAnotherAddon() {
        //given
        CanonicalAddon canonicalAddon = createCanonicalAddon();
        CanonicalAddon copy = canonicalAddon.toBuilder()
                .tradeLane("new Trade lane")
                .build();
        //when
        EquivalentAddonPredicate equivalentAddonPredicate = new EquivalentAddonPredicate(canonicalAddon);
        //then
        assertThat(equivalentAddonPredicate.test(copy)).isFalse();
    }

    @Test
    public void shouldFailOnAnotherServiceName() {
        //given
        CanonicalAddon addon1 = createCanonicalAddon();
        CanonicalAddon addon2 = addon1.toBuilder()
                .serviceName("OP")
                .build();

        //when
        boolean isEquivalent = new EquivalentAddonPredicate(addon1).test(addon2);

        //then
        assertThat(isEquivalent).isFalse();
    }

    private CanonicalAddon createCanonicalAddon() {
        return CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 3, 15))
                .effectiveUntil(LocalDate.of(2018, 4, 14))
                .addOnLocation(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .portLocation(CanonicalLocation.builder()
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
                .containerType("20B2")
                .serviceMode("A1W")
                .serviceName("PALP")
                .comments("No comments")
                .tradeLane("EU-NA")
                .searchHashKey("ABC")
                .searchRangeKey("XYZ")
                .version(3)
                .build();
    }
}