/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.inttra.mercury.oceanschedules.util.function;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import junit.framework.Assert;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author rmr001
 */
public class FunctionUtilsTest {
    
    public FunctionUtilsTest() {
    }
    
    /**
     * Test of mapContainsKey method, of class FunctionUtils.
     * null map
     */
    @Test
    public void testMapContainsKeyNullMap() {
        System.out.println("testMapContainsKeyNullMap");
        Map map = null;
        Assert.assertFalse("Expected boolean false ", FunctionUtils.mapContainsKey(map, "someKey"));
    }
    
    /**
     * Test of mapContainsKey method, of class FunctionUtils.
     * empty map
     */
    @Test
    public void testMapContainsKeyEmptyMap() {
        System.out.println("testMapContainsKeyEmptyMap");
        Map<String, String> map = new HashMap<>();
        
        Assert.assertFalse("Expected boolean false ", FunctionUtils.mapContainsKey(map, "someKey"));
    }
    
    /**
     * Test of mapContainsKey method, of class FunctionUtils.
     * success
     */
    @Test
    public void testMapContainsKeySuccess() {
        System.out.println("testMapContainsKeySuccess");
        Map<String, String> map = new HashMap<>();
        map.put("someKey", "someValue");
        
        Assert.assertTrue("Expected boolean true ", FunctionUtils.mapContainsKey(map, "someKey"));
    }

    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils.
     * null times
     */
    @Test
    public void testCalculateScheduleTransitDurationNullTimes() {
        System.out.println("testCalculateScheduleTransitDurationNullTimes");
        ZonedDateTime dateBegin = null;
        ZonedDateTime dateEnd = null;
        Integer scheduleTransitDuration = FunctionUtils.calculateScheduleTransitDuration().apply(dateBegin, dateEnd);
        Assert.assertEquals("Expected duration is null", null, scheduleTransitDuration);
    }
    
    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils.
     * same times
     */
    @Test
    public void testCalculateScheduleTransitDurationSameTimes() {
        System.out.println("testCalculateScheduleTransitDurationSameTimes");
        ZonedDateTime dateBegin = ZonedDateTime.now();
        ZonedDateTime dateEnd = dateBegin;
        Integer scheduleTransitDuration = FunctionUtils.calculateScheduleTransitDuration().apply(dateBegin, dateEnd);
        Assert.assertEquals("Expected duration = 0 + 1", new Integer(1), scheduleTransitDuration);
    }
    
    /**
     * Test of calculateScheduleTransitDuration method, of class FunctionUtils.
     * success
     */
    @Test
    public void testCalculateScheduleTransitDurationSuccess() {
        System.out.println("testCalculateScheduleTransitDurationSuccess");
        ZonedDateTime dateBegin = ZonedDateTime.now();
        ZonedDateTime dateEnd = dateBegin.plusDays(3);
        Integer scheduleTransitDuration = FunctionUtils.calculateScheduleTransitDuration().apply(dateBegin, dateEnd);
        Assert.assertEquals("Expected duration = 3 + 1", new Integer(4), scheduleTransitDuration);
    }
    
    /**
     * Test of calculatePermutations method, of class FunctionUtils.
     * null sets
     */
    @Test
    public void testCalculatePermutationsNullSets() {
        System.out.println("testCalculatePermutationsNullSets");
        Set<String> set1 = null;
        Set<String> set2 = null;
        Multimap<String, String> expected = HashMultimap.create();
        
        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1, set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }
    
    /**
     * Test of calculatePermutations method, of class FunctionUtils.
     * null set1
     */
    @Test
    public void testCalculatePermutationsNullSet1() {
        System.out.println("testCalculatePermutationsNullSet1");
        Set<String> set1 = null;
        Set<String> set2 = new HashSet<>();
        set2.add("item1");
        set2.add("item2");
        Multimap<String, String> expected = HashMultimap.create();
        
        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1, set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }
    
    /**
     * Test of calculatePermutations method, of class FunctionUtils.
     * null set2
     */
    @Test
    public void testCalculatePermutationsNullSet2() {
        System.out.println("testCalculatePermutationsNullSet2");
        Set<String> set1 = new HashSet<>();
        set1.add("item1");
        set1.add("item2");
        Set<String> set2 = null;
        Multimap<String, String> expected = HashMultimap.create();
        
        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1, set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }
    
    /**
     * Test of calculatePermutations method, of class FunctionUtils.
     * empty sets
     */
    @Test
    public void testCalculatePermutationsEmptySets() {
        System.out.println("testCalculatePermutationsEmptySets");
        Set<String> set1 = new HashSet<>();
        Set<String> set2 = new HashSet<>();
        Multimap<String, String> expected = HashMultimap.create();
        
        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1, set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }
    
    /**
     * Test of calculatePermutations method, of class FunctionUtils.
     * success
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
        
        Multimap<String, String> permutations = FunctionUtils.calculatePermutations().apply(set1, set2);
        Assert.assertEquals("Expected result to match ", expected, permutations);
    }
    
}
