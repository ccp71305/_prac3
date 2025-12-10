package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.Component;
import org.junit.Before;
import org.junit.Test;


import static org.assertj.core.api.Assertions.assertThat;

public class ComponentComparatorTest {

    private ComponentComparator comparator;

    @Before
    public void setUp() {
        comparator = new ComponentComparator();
    }

    @Test
    public void testCompare_firstComponentEarlier() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp("2023-01-15 10:30:00.00");

        Component component2 = new Component();
        component2.setStartTimestamp("2023-01-15 11:30:00.00");

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isNegative();
    }

    @Test
    public void testCompare_secondComponentEarlier() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp("2023-01-15 11:30:00.00");

        Component component2 = new Component();
        component2.setStartTimestamp("2023-01-15 10:30:00.00");

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isPositive();
    }

    @Test
    public void testCompare_equalTimestamps() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp("2023-01-15 10:30:00.00");

        Component component2 = new Component();
        component2.setStartTimestamp("2023-01-15 10:30:00.00");

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isZero();
    }

    @Test
    public void testCompare_firstComponentNullTimestamp() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp(null);

        Component component2 = new Component();
        component2.setStartTimestamp("2023-01-15 10:30:00.00");

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isZero();
    }

    @Test
    public void testCompare_secondComponentNullTimestamp() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp("2023-01-15 10:30:00.00");

        Component component2 = new Component();
        component2.setStartTimestamp(null);

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isZero();
    }

    @Test
    public void testCompare_bothComponentsNullTimestamp() {
        // given
        Component component1 = new Component();
        component1.setStartTimestamp(null);

        Component component2 = new Component();
        component2.setStartTimestamp(null);

        // when
        int result = comparator.compare(component1, component2);

        // then
        assertThat(result).isZero();
    }
}

