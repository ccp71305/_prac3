package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.time.LocalDateTime;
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
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(new ScheduleExportSummary(
                new ScheduleExportRequest()));
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out not set, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceWeeksOutNotSetNullPortPair() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutNotSetNullPortPair");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        futureDepartureDateRangePreference.getExportPreferenceFilter().test(null);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out not set, future departure date
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDateRangePreferenceWeeksOutNotSetFutureDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutNotSetFutureDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.plusHours(1).toString());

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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setFutureDepartureDateWeeksOut(4);
        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
    }

    /**
     * Test of FutureDepartureDateRangePreference method, of class FutureDepartureDateRangePreference.
     * weeks out earlier than future departure date
     */
    @Test()
    public void testFutureDepartureDateRangePreferenceWeeksOutEarlierThanDepartureDate() {
        System.out.println("testFutureDepartureDateRangePreferenceWeeksOutEarlierThanDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        scheduleExportRequest.setFutureDepartureDateWeeksOut(4);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.plusWeeks(4).plusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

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
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        scheduleExportRequest.setFutureDepartureDateWeeksOut(4);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.plusWeeks(4).minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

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
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        scheduleExportRequest.setFutureDepartureDateWeeksOut(4);
        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureDepartureDateRangePreference futureDepartureDateRangePreference = new FutureDepartureDateRangePreference(scheduleExportSummary);
        boolean result = futureDepartureDateRangePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }
}
