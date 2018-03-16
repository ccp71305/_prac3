package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import junit.framework.Assert;
import org.junit.Test;

/**
 * Test class for the SingleVoyageNumberOnlyPreference class
 *
 */
public class SingleVoyageNumberOnlyPreferenceTest {

    public SingleVoyageNumberOnlyPreferenceTest() {
    }

    /**
     * Test of SingleVoyageNumberPreferenceOnlyTest method, of class SingleVoyageNumberPreferenceOnlyTest
     * null summary
     */
    @Test(expected = NullPointerException.class)
    public void testSingleVoyageNumberOnlyPreferenceNullSummary() {
        System.out.println("testSingleVoyageNumberOnlyPreference");
        SingleVoyageNumberOnlyPreference singleVoyageNumberPreference = new SingleVoyageNumberOnlyPreference(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * null accept, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullAcceptNullPortPair() {
        System.out.println("testGetExportPreferenceFilterNullAcceptNullPortPair");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary());
        singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * null accept
     */
    @Test()
    public void testGetExportPreferenceFilterNullAccept() {
        System.out.println("testGetExportPreferenceFilterNullAccept");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary());
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new SchedulePortPair());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept null, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptNullSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary());
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept true, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterAcceptTrueNullPortPair() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullPortPair");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(true);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(null);
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept true, null voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueNullVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullVoyageNumber");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(true);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new SchedulePortPair());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept true, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(true);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept true, multiple voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueMultipleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueMultipleVoyageNumber");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(true);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setVoyageNumber("myVoyageNumber1,myVoyageNumber2");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept false, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterAcceptFalseNullPortPair() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseNullPortPair");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(false);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(null);
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept false, null voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptFalseNullVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseNullVoyageNumber");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptSingleVoyageNumber(false);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new SchedulePortPair());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept false, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptFalseSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseSingleVoyageNumber");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        scheduleExportSummary.setAcceptSingleVoyageNumber(false);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }
}
