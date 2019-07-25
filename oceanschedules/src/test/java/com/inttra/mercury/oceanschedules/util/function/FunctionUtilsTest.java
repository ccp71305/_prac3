/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.util.function;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

/**
 *
 * @author rmr001
 */
@RunWith(JMockit.class)
public class FunctionUtilsTest {

    public FunctionUtilsTest() {
    }

    /**
     * Test of mapContainsKey method, of class FunctionUtils. null map
     */
    @Test
    public void testMapContainsKeyNullMap() {
        System.out.println("testMapContainsKeyNullMap");
        Map map = null;
        Assert.assertFalse("Expected boolean false ", mapContainsKey(map, "someKey"));
    }

    /**
     * Test of mapContainsKey method, of class FunctionUtils. empty map
     */
    @Test
    public void testMapContainsKeyEmptyMap() {
        System.out.println("testMapContainsKeyEmptyMap");
        Map<String, String> map = new HashMap<>();

        Assert.assertFalse("Expected boolean false ", mapContainsKey(map, "someKey"));
    }

    /**
     * Test of mapContainsKey method, of class FunctionUtils. success
     */
    @Test
    public void testMapContainsKeySuccess() {
        System.out.println("testMapContainsKeySuccess");
        Map<String, String> map = new HashMap<>();
        map.put("someKey", "someValue");

        Assert.assertTrue("Expected boolean true ", mapContainsKey(map, "someKey"));
    }

    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils. null times
     */
    @Test
    public void testCalculateScheduleTransitDurationNullTimes() {
        System.out.println("testCalculateScheduleTransitDurationNullTimes");
        ZonedDateTime dateBegin = null;
        ZonedDateTime dateEnd = null;
        Integer scheduleTransitDuration = FunctionUtils.calculateTransitDuration().apply(
                dateBegin, dateEnd);
        Assert.assertEquals("Expected duration is null", null, scheduleTransitDuration);
    }

    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils. same times
     */
    @Test
    public void testCalculateScheduleTransitDurationSameTimes() {
        System.out.println("testCalculateScheduleTransitDurationSameTimes");
        ZonedDateTime dateBegin = ZonedDateTime.now();
        ZonedDateTime dateEnd = dateBegin;
        Integer scheduleTransitDuration = FunctionUtils.calculateTransitDuration().apply(
                dateBegin, dateEnd);
        Assert.assertEquals("Expected duration = 0 + 1", new Integer(1), scheduleTransitDuration);
    }

    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils. success
     */
    @Test
    public void testCalculateScheduleTransitDurationSuccess() {
        System.out.println("testCalculateScheduleTransitDurationSuccess");
        ZonedDateTime dateBegin = ZonedDateTime.now();
        ZonedDateTime dateEnd = dateBegin.plusDays(3);
        Integer scheduleTransitDuration = FunctionUtils.calculateTransitDuration().apply(
                dateBegin, dateEnd);
        Assert.assertEquals("Expected duration = 3 + 1", new Integer(4), scheduleTransitDuration);
    }

    /**
     * Test of calculatePermutations method, of class FunctionUtils. null sets
     */
    @Test
    public void testCalculatePermutationsNullSets() {
        System.out.println("testCalculatePermutationsNullSets");
        Set<String> set1 = null;
        Set<String> set2 = null;
        Multimap<String, String> expected = HashMultimap.create();

        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1,
                set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }

    /**
     * Test of calculatePermutations method, of class FunctionUtils. null set1
     */
    @Test
    public void testCalculatePermutationsNullSet1() {
        System.out.println("testCalculatePermutationsNullSet1");
        Set<String> set1 = null;
        Set<String> set2 = new HashSet<>();
        set2.add("item1");
        set2.add("item2");
        Multimap<String, String> expected = HashMultimap.create();

        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1,
                set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }

    /**
     * Test of calculatePermutations method, of class FunctionUtils. null set2
     */
    @Test
    public void testCalculatePermutationsNullSet2() {
        System.out.println("testCalculatePermutationsNullSet2");
        Set<String> set1 = new HashSet<>();
        set1.add("item1");
        set1.add("item2");
        Set<String> set2 = null;
        Multimap<String, String> expected = HashMultimap.create();

        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1,
                set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }

    /**
     * Test of calculatePermutations method, of class FunctionUtils. empty sets
     */
    @Test
    public void testCalculatePermutationsEmptySets() {
        System.out.println("testCalculatePermutationsEmptySets");
        Set<String> set1 = new HashSet<>();
        Set<String> set2 = new HashSet<>();
        Multimap<String, String> expected = HashMultimap.create();

        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1,
                set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }

    /**
     * Test of calculatePermutations method, of class FunctionUtils. success
     */
    @Test
    public void testCalculatePermutationsSuccess() {
        System.out.println("testCalculatePermutationsSuccess");
        Set<String> set1 = new HashSet<>();
        set1.add("item1");
        set1.add("item2");
        Set<String> set2 = new HashSet<>();
        set2.add("item3");
        set2.add("item4");

        Multimap<String, String> expected = HashMultimap.create();
        expected.put("item1", "item3");
        expected.put("item1", "item4");
        expected.put("item2", "item3");
        expected.put("item2", "item4");

        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1,
                set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. null all
     */
    @Test
    public void testExtractSetOfSingleAttributesNull() {
        System.out.println("testExtractSetOfSingleAttributesNull");
        Set<String> expected = new HashSet();
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(null, null);
        Assert.assertEquals("Expected empty result set", expected, result);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. success
     */
    @Test
    public void testExtractSetOfSingleAttributesSuccess() {
        System.out.println("testExtractSetOfSingleAttributesSuccess");
        Map<String, Object> map = new HashMap<>();
        String mapValue = "[ \"SUDU\", \"ANRM\" ]";
        map.put("myAttribute", mapValue);
        Set<String> expected = Sets.newHashSet("SUDU", "ANRM");
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(map, "myAttribute");
        Assert.assertEquals("Expected result set containing \"SUDU\" and \"ANRM\" ", expected,
                result);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. primitive string type
     * success
     */
    @Test
    public void testExtractSetOfSingleAttributesPrimitiveTypeSuccess() {
        System.out.println("testExtractSetOfSingleAttributesPrimitiveTypeSuccess");
        Map<String, Object> map = new HashMap<>();
        String mapValue = "ANRM";
        map.put("myAttribute", mapValue);
        Set<String> expected = Sets.newHashSet("ANRM");
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(map, "myAttribute");
        Assert.assertEquals("Expected result set containing \"ANRM\" ", expected, result);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. primitive int type
     * success
     */
    @Test
    public void testExtractSetOfSingleAttributesPrimitiveIntegerSuccess() {
        System.out.println("testExtractSetOfSingleAttributesPrimitiveIntegerSuccess");
        Map<String, Object> map = new HashMap<>();
        int mapValue = 1;
        map.put("myAttribute", mapValue);
        Set<String> expected = Sets.newHashSet("1");
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(map, "myAttribute");
        Assert.assertEquals("Expected result set containing \"1\" ", expected, result);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. primitive boolean type
     * success
     */
    @Test
    public void testExtractSetOfSingleAttributesPrimitiveBooleanSuccess() {
        System.out.println("testExtractSetOfSingleAttributesPrimitiveBooleanSuccess");
        Map<String, Object> map = new HashMap<>();
        boolean mapValue = true;
        map.put("myAttribute", mapValue);
        Set<String> expected = Sets.newHashSet("true");
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(map, "myAttribute");
        Assert.assertEquals("Expected result set containing \"true\" ", expected, result);
    }

    /**
     * Test of extractSetOfSingleAttributes method, of class FunctionUtils. primitive char type
     * success
     */
    @Test
    public void testExtractSetOfSingleAttributesPrimitiveCharSuccess() {
        System.out.println("testExtractSetOfSingleAttributesPrimitiveCharSuccess");
        Map<String, Object> map = new HashMap<>();
        char mapValue = "x".charAt(0);
        map.put("myAttribute", mapValue);
        Set<String> expected = Sets.newHashSet("x");
        Set<String> result = FunctionUtils.extractSetOfSingleAttributes().apply(map, "myAttribute");
        Assert.assertEquals("Expected result set containing \"x\" ", expected, result);
    }
}
