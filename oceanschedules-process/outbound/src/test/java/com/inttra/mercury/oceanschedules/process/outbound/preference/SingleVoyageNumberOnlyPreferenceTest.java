package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary(
                scheduleExportRequest));
        singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * null accept
     */
    @Test()
    public void testGetExportPreferenceFilterNullAccept() {
        System.out.println("testGetExportPreferenceFilterNullAccept");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary(
                scheduleExportRequest));
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new DeltaPortPairSchedule());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept null, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptNullSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(new ScheduleExportSummary(
                scheduleExportRequest));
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(true);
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(true);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new DeltaPortPairSchedule());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept true, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueSingleVoyageNumber");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(true);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(true);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(false);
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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(false);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(new DeltaPortPairSchedule());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class SingleVoyageNumberPreferenceOnlyTest
     * accept false, single voyage number
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptFalseSingleVoyageNumber() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseSingleVoyageNumber");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        scheduleExportRequest.setAcceptSingleVoyageNumber(false);
        SingleVoyageNumberOnlyPreference singleVoyageNumberOnlyPreference = new SingleVoyageNumberOnlyPreference(scheduleExportSummary);
        boolean result = singleVoyageNumberOnlyPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }
}
