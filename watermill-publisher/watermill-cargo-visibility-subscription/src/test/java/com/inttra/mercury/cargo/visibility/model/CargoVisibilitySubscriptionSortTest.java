package com.inttra.mercury.cargo.visibility.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CargoVisibilitySubscriptionSortTest {
    @Test
    void testSortByModifiedOnDesc_variousCases() {
        Date now = new Date();
        Date earlier = new Date(now.getTime() - 10000);
        Date later = new Date(now.getTime() + 10000);

        CargoVisibilitySubscription sub1 = CargoVisibilitySubscription.builder().modifiedOn(now).build();
        CargoVisibilitySubscription sub2 = CargoVisibilitySubscription.builder().modifiedOn(later).build();
        CargoVisibilitySubscription sub3 = CargoVisibilitySubscription.builder().modifiedOn(earlier).build();
        CargoVisibilitySubscription sub4 = CargoVisibilitySubscription.builder().modifiedOn(null).build();
        CargoVisibilitySubscription sub5 = CargoVisibilitySubscription.builder().modifiedOn(now).build(); // same as sub1

        List<CargoVisibilitySubscription> list = Arrays.asList(sub1, sub2, sub3, sub4, sub5);
        CargoVisibilitySubscription.sortByModifiedOnDesc(list);

        // After sorting: sub2 (later), sub1/sub5 (now, same), sub3 (earlier), sub4 (null)
        assertEquals(sub2, list.get(0));
        assertTrue(list.get(1) == sub1 || list.get(1) == sub5);
        assertTrue(list.get(2) == sub1 || list.get(2) == sub5);
        assertEquals(sub3, list.get(3));
        assertEquals(sub4, list.get(4));
    }
}

