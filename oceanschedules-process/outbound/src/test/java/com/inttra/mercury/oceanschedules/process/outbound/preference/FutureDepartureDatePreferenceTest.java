package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.LocalDateTime;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the FutureDepartureDatePreference class
 *
 */
@RunWith(JMockit.class)
public class FutureDepartureDatePreferenceTest {

    public FutureDepartureDatePreferenceTest() {
    }

    /**
     * Test of FutureDepartureDatePreference method, of class FutureDepartureDatePreference.
     * null ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDatePreference() {
        System.out.println("testFutureDepartureDatePreference");
        FutureDepartureDatePreference futureDepartureDatePreference = new FutureDepartureDatePreference(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept null
     */
    @Test
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(null);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept true
     */
    @Test
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(true);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept false
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(false);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        futureDepartureDatePreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept true, past departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTruePastDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(true);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.minusHours(1));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept false, past departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalsePastDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(false);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.minusHours(1));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept true, future departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTrueFutureDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(true);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.plusHours(1));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept false, future departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalseFutureDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setAcceptFutureDepartureDate(false);
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.plusHours(1));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }
}
