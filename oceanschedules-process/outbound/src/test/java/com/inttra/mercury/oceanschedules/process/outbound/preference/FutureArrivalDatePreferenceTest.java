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
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(null);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * null start time, null port pair, accept true
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(true);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * null start time, null port pair, accept false
     */
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(false);
        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept true, past arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTruePastArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastArrivalDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(true);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setDestinationPortArrivalDate(currentTime.minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureArrivalDatePreference.
     * accept false, past arrival date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalsePastArrivalDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastArrivalDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(false);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setDestinationPortArrivalDate(currentTime.minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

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
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(true);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setDestinationPortArrivalDate(currentTime.plusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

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
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureArrivalDate(false);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setDestinationPortArrivalDate(currentTime.plusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureArrivalDatePreference futureArrivalDatePreference =
                new FutureArrivalDatePreference(scheduleExportSummary);
        boolean result = futureArrivalDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

}
