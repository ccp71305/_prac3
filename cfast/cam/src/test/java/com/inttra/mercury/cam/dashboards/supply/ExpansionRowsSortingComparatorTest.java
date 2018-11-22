package com.inttra.mercury.cam.dashboards.supply;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ExpansionRowsSortingComparatorTest {

    @Test
    public void shouldSortRowsByCustomerNameFulfilledBooked() {
        //given
        ImmutableList<ExpansionRow> expansionRows = ImmutableList.of(
                createRow(null, 4, 4),
                createRow("x", 2, 3),
                createRow("x", 2, 2),
                createRow("x", 7, 2),
                createRow("a", 1, 1)
        );

        //when
        List<ExpansionRow> sorted = expansionRows.stream()
                .sorted(new ExpansionRowsSortingComparator())
                .collect(Collectors.toList());

        //then
        assertThat(sorted).containsExactly(
                createRow("a", 1, 1),
                createRow("x", 7, 2),
                createRow("x", 2, 3),
                createRow("x", 2, 2),
                createRow(null, 4, 4)
        );
    }

    private ExpansionRow createRow(String name, int fulfilledTeu, int bookedTeu) {
        return ExpansionRow.builder()
                .customer(CustomerUnit.builder()
                        .name(name)
                        .build())
                .fulfilledTeu(fulfilledTeu)
                .bookedTeu(bookedTeu)
                .build();
    }
}