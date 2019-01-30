package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.api.v1.RateBasis;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.Percentage;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class OceanFreightEnricherTest {
    private static final String OF_CODE = "OF";
    private static final String OCEAN_FREIGHT_CODE = "O.F.";
    private static final String PER_CONTAINER_BASIS = "PER_CONTAINER";
    private static final String PER_OCEAN_FREIGHT_BASIS = "PER_OCEAN_FREIGHT";
    private static final String USD_CURRENCY = "USD";

    private OceanFreightEnricher oceanFreightEnricher;


    @Before
    public void setUp() {
        oceanFreightEnricher = new OceanFreightEnricher();
    }

    @Test
    public void shouldNotUpdatePerOceanFreightChargeWithoutBaseCharge() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(CanonicalCharge.builder().cost(null).build());
            add(buildCharge(null, null, OF_CODE, PER_OCEAN_FREIGHT_BASIS, true, false));
        }};

        //when
        oceanFreightEnricher.updatePerOceanFreightCharges(charges);

        //then
        assertThat(findChargesWithPerOceanFreightBasis(charges).get(0).getCost()).isNull();
    }

    @Test
    public void shouldCorrectEnrichPerOceanFreightCharge() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(CanonicalCharge.builder().cost(null).build());
            add(buildCharge(buildMoney(100, USD_CURRENCY), null, OCEAN_FREIGHT_CODE, PER_CONTAINER_BASIS, false, true));
            add(buildCharge(null, new Percentage(10), OF_CODE, PER_OCEAN_FREIGHT_BASIS, true, false));
        }};

        //when
        oceanFreightEnricher.updatePerOceanFreightCharges(charges);

        //then
        assertThat(findChargesWithPerOceanFreightBasis(charges)).isNotEmpty();
        assertThat(findChargesWithPerOceanFreightBasis(charges).get(0).getCost())
                .isEqualTo(buildMoney(10, USD_CURRENCY));
    }

    @Test
    public void shouldCorrectEnrichTwoPerOceanFreightCharge() {
        //given
        List<CanonicalCharge> charges = new ArrayList<CanonicalCharge>() {{
            add(CanonicalCharge.builder().cost(null).build());
            add(buildCharge(buildMoney(100, USD_CURRENCY), null, OCEAN_FREIGHT_CODE, PER_CONTAINER_BASIS, false, true));
            add(buildCharge(null, new Percentage(10), OF_CODE, PER_OCEAN_FREIGHT_BASIS, true, false));
            add(buildCharge(null, new Percentage(10), OF_CODE, PER_OCEAN_FREIGHT_BASIS, true, false));
        }};

        //when
        oceanFreightEnricher.updatePerOceanFreightCharges(charges);

        //then
        assertThat(findChargesWithPerOceanFreightBasis(charges)).isNotEmpty();
        assertThat(findChargesWithPerOceanFreightBasis(charges).get(0).getCost()).isEqualTo(buildMoney(10, USD_CURRENCY));
        assertThat(findChargesWithPerOceanFreightBasis(charges).get(1).getCost()).isEqualTo(buildMoney(10, USD_CURRENCY));
    }

    private CanonicalCharge buildCharge(Money cost, Percentage percentage, String code, String basis, boolean included, boolean applicable) {
        return CanonicalCharge.builder()
                .cost(cost)
                .percentage(percentage)
                .rateBasis(basis)
                .code(code)
                .isIncluded(included)
                .isApplicable(applicable)
                .build();
    }

    private List<CanonicalCharge> findChargesWithPerOceanFreightBasis(List<CanonicalCharge> charges) {
        return charges.stream()
                .filter(charge -> RateBasis.PER_OCEAN_FREIGHT.name().equals(charge.getRateBasis()))
                .collect(Collectors.toList());
    }

    private Money buildMoney(double amount, String currency) {
        return Money.builder().amount(amount)
                .currency(currency)
                .build();
    }
}
