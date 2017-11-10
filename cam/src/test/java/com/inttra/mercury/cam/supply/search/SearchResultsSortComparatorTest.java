package com.inttra.mercury.cam.supply.search;

import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import lombok.val;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SearchResultsSortComparatorTest {
    private final SearchResultsSortComparator comparator = new SearchResultsSortComparator();

    @Test
    public void shouldSortSearchResultsByPortFirst() {
        //given
        val byService1 = createSupply(SupplyBy.SERVICE, 100, "A");
        val byPort1 = createSupply(SupplyBy.PORT, 100, "A");
        val byService2 = createSupply(SupplyBy.SERVICE, 100, "A");
        val byPort2 = createSupply(SupplyBy.PORT, 100, "A");
        List<Supply> supplies = Arrays.asList(byService2, byPort1, byPort2, byService1);

        //when
        supplies.sort(comparator);

        //then
        assertThat(supplies).containsExactly(byPort1, byPort2, byService1, byService2);
    }

    @Test
    public void shouldSortSearchResultsByTeuDesc() {
        //given
        val s100 = createSupply(SupplyBy.PORT, 100, "A");
        val s200 = createSupply(SupplyBy.PORT, 200, "A");
        val s300 = createSupply(SupplyBy.PORT, 300, "A");
        val s400 = createSupply(SupplyBy.PORT, 400, "A");
        List<Supply> supplies = Arrays.asList(s300, s100, s400, s200);

        //when
        supplies.sort(comparator);

        //then
        assertThat(supplies).containsExactly(s400, s300, s200, s100);
    }

    @Test
    public void shouldSortSearchResultsByCarrierNameNullsFirst() {
        //given
        val a = createSupply(SupplyBy.PORT, 100, "Alianca");
        val b = createSupply(SupplyBy.PORT, 100, "b");
        val c = createSupply(SupplyBy.PORT, 100, "Carrier CMDU");
        val nullName = createSupply(SupplyBy.PORT, 100, null);
        List<Supply> supplies = Arrays.asList(c, b, nullName, a);

        //when
        supplies.sort(comparator);

        //then
        assertThat(supplies).containsExactly(nullName, a, b, c);
    }

    private Supply createSupply(SupplyBy supplyBy, int teuQuantity, String carrierName) {
        return Supply.builder()
                .teuQuantity(teuQuantity)
                .details(SupplyDetails.builder()
                        .carrierName(carrierName)
                        .supplyBy(supplyBy)
                        .build())
                .build();
    }
}
