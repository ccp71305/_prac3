package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.ZonedDateTime;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the FutureArrivalDatePreference class
 *
 */
@RunWith(JMockit.class)
public class FutureArrivalDatePreferenceTest {

    public FutureArrivalDatePreferenceTest() {
    }

    /**
     * Test of FutureArrivalDatePreference method, of class FutureArrivalDatePreference.
     * null ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testFutureArrivalDatePreference() {
        System.out.println("testFutureArrivalDatePreference");
        FutureArrivalDatePreference futureArrivalDatePreference = new FutureArrivalDatePreference(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * null start time, null port pair, accept null
     */
    @Test
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(null);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * null start time, null port pair, accept true
     */
    @Test
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(true);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * null start time, null port pair, accept false
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(false);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        futureArrivalDatePreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept true, past arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTruePastArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastArrivalDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(true);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setArrivalDate(currentTime.minusHours(1));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept false, past arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalsePastArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastArrivalDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(false);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setArrivalDate(currentTime.minusHours(1));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept true, future arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTrueFutureArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastArrivalDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(true);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setArrivalDate(currentTime.plusHours(1));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept false, future arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalseFutureArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastArrivalDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureArrivalDate(false);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setArrivalDate(currentTime.plusHours(1));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

}
