package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
import java.time.ZonedDateTime;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the FutureDepartureDateRangePreferenceTest class
 *
 */
@RunWith(JMockit.class)
public class FutureDepartureDateRangePreferenceTest {

    public FutureDepartureDateRangePreferenceTest() {
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * null ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceNullSummary() {
        System.out.println("testFutureDepartureDateRangePreferenceNullSummary");
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(null);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * empty ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceEmptySummary() {
        System.out.println("testFutureDepartureDateRangePreferenceEmptySummary");
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(new ScheduleExportSummary());
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out not set, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceWeeksOutNotSetNullPortPair() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutNotSetNullPortPair");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        futureDepartureDateRangePreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out not set, future departure date
     */
    @Test()
    public void testFutureDepartureDateRangePreferenceWeeksOutNotSetFutureDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutNotSetFutureDepartureDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.plusHours(1));

        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        boolean result = futureDepartureDateRangePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * null schedule processing time
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceNullScheduleProcessingTime() {
        System.out.println("testFutureDepartureDateRangePreferenceNullWeeksOut");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setFutureDepartureDateWeeksOut(4);
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out earlier than future departure date
     */
    @Test()
    public void testFutureDepartureDateRangePreferenceWeeksOutEarlierThanDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutEarlierThanDepartureDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);
        scheduleExportSummary.setFutureDepartureDateWeeksOut(4);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.plusWeeks(4).plusHours(1));

        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        boolean result = futureDepartureDateRangePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out later than future departure date
     */
    @Test()
    public void testFutureDepartureDateRangePreferenceWeeksOutLaterThanDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutLaterThanDepartureDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);
        scheduleExportSummary.setFutureDepartureDateWeeksOut(4);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.plusWeeks(4).minusHours(1));

        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        boolean result = futureDepartureDateRangePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out later with past departure date
     */
    @Test()
    public void testFutureDepartureDateRangePreferenceWeeksOutLaterWithPastDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutLaterWithPastDepartureDate");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        scheduleExportSummary.setScheduleProcessingStartTime(currentTime);
        scheduleExportSummary.setFutureDepartureDateWeeksOut(4);
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDepartureDate(currentTime.minusHours(1));

        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        boolean result = futureDepartureDateRangePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }
}
