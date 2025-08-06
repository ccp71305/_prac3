package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RangeTest {
    @Test
    public void equals_returnsTrueForEqualObjects() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("age", 18, 30);
        Assertions.assertTrue(range1.equals(range2));
    }

    @Test
    public void equals_returnsFalseForDifferentNames() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("height", 18, 30);
        Assertions.assertFalse(range1.equals(range2));
    }

    @Test
    public void equals_returnsFalseForDifferentGteValues() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("age", 20, 30);
        Assertions.assertFalse(range1.equals(range2));
    }

    @Test
    public void equals_returnsFalseForDifferentLteValues() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("age", 18, 35);
        Assertions.assertFalse(range1.equals(range2));
    }

    @Test
    public void hashCode_isConsistentForEqualObjects() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("age", 18, 30);
        Assertions.assertEquals(range1.hashCode(), range2.hashCode());
    }

    @Test
    public void hashCode_differsForObjectsWithDifferentNames() {
        Range<Integer> range1 = new Range<>("age", 18, 30);
        Range<Integer> range2 = new Range<>("height", 18, 30);
        Assertions.assertNotEquals(range1.hashCode(), range2.hashCode());
    }

    @Test
    public void gettersReturnCorrectValues() {
        Range<Integer> range = new Range<>("age", 18, 30);
        Assertions.assertEquals("age", range.getName());
        Assertions.assertEquals(18, range.getGte());
        Assertions.assertEquals(30, range.getLte());
    }

    @Test
    public void settersUpdateValuesCorrectly() {
        Range<Integer> range = new Range<>("age", 18, 30);
        range.setName("height");
        range.setGte(150);
        range.setLte(200);
        Assertions.assertEquals("height", range.getName());
        Assertions.assertEquals(150, range.getGte());
        Assertions.assertEquals(200, range.getLte());
    }
}
