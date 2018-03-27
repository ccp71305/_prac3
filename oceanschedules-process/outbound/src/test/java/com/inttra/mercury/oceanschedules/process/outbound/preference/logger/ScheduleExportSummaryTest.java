package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the ScheduleExportSummary class
 *
 */
@RunWith(JMockit.class)
public class ScheduleExportSummaryTest {

    public ScheduleExportSummaryTest() {
    }

    @Test
    public void testScheduleExportSummary() {
        System.out.println("ScheduleExportSummary");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(new ScheduleExportRequest());
    }

    /**
     * Test of getExportStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetExportStartTime() {
        System.out.println("getExportStartTime");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(new ScheduleExportRequest());
        ZonedDateTime exportStartTime = summary.getExportStartTime();
        Assert.assertTrue(exportStartTime.isBefore(currentTime.plusSeconds(1L)) &&
                exportStartTime.isAfter(currentTime.minusSeconds(1L)));
    }

    /**
     * Test of getScheduleProcessingStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetScheduleProcessingStartTime() {
        System.out.println("testGetScheduleProcessingStartTime");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Schedule processing start time match", currentTime, summary.getScheduleExportRequest().getScheduleProcessingStartTime());
    }

    /**
     * Test of setScheduleProcessingStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetScheduleProcessingStartTime() {
        System.out.println("setScheduleProcessingStartTime");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Export start time match", currentTime, summary.getScheduleExportRequest().getScheduleProcessingStartTime());
    }

    /**
     * Test of getIncludeCarrierScacs method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetIncludeCarrierScacs() {
        System.out.println("getIncludeCarrierScacs");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setIncludeCarrierScacs(Sets.newHashSet("SUDU"));
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Carrier scacs object should match", 1, summary.getScheduleExportRequest().getIncludeCarrierScacs().size());
    }

    /**
     * Test of setIncludeCarrierScacs method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetIncludeCarrierScacs() {
        System.out.println("setIncludeCarrierScacs");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setIncludeCarrierScacs(Sets.newHashSet("USNYC"));
        Assert.assertEquals("Port combination object should match", 1, summary.getScheduleExportRequest().getIncludeCarrierScacs().size());
    }

    /**
     * Test of getIncludePortCombinations method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetIncludePortCombinations() {
        System.out.println("getIncludePortCombinations");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setIncludePortCombinations(Sets.newHashSet(new PortCombination("USNYC", "USFLL")));
        Assert.assertEquals("Port combination object should match", 1, summary.getScheduleExportRequest().getIncludePortCombinations().size());
    }

    /**
     * Test of setIncludePortCombinations method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetIncludePortCombinations() {
        System.out.println("setIncludePortCombinations");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setIncludePortCombinations(Sets.newHashSet(new PortCombination("USNYC", "USFLL")));
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setIncludeCarrierScacs(Sets.newHashSet("USNYC"));
        Assert.assertEquals("Port combination object should match", 1, summary.getScheduleExportRequest().getIncludePortCombinations().size());
    }

    /**
     * Test of getAcceptFutureDepartureDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptFutureDepartureDate() {
        System.out.println("getAcceptFutureDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertNull(summary.getScheduleExportRequest().getAcceptFutureDepartureDate());
    }

    /**
     * Test of setAcceptFutureDepartureDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptFutureDepartureDate() {
        System.out.println("setAcceptFutureDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setAcceptFutureDepartureDate(true);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertTrue(summary.getScheduleExportRequest().getAcceptFutureDepartureDate());
    }

    /**
     * Test of getFutureDepartureDateWeeksOut method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetFutureDepartureDateWeeksOut() {
        System.out.println("getFutureDepartureDateWeeksOut");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setFutureDepartureDateWeeksOut(8);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Future departure date weeks out must match", 8, summary.getScheduleExportRequest().getFutureDepartureDateWeeksOut());
    }

    /**
     * Test of setFutureDepartureDateWeeksOut method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetFutureDepartureDateWeeksOut() {
        System.out.println("setFutureDepartureDateWeeksOut");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setFutureDepartureDateWeeksOut(4);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Future departure date weeks out must match", 4, summary.getScheduleExportRequest().getFutureDepartureDateWeeksOut());
    }

    /**
     * Test of getAcceptFutureArrivalDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptFutureArrivalDate() {
        System.out.println("getAcceptFutureArrivalDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertNull(summary.getScheduleExportRequest().getAcceptFutureArrivalDate());
    }

    /**
     * Test of setAcceptFutureArrivalDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptFutureArrivalDate() {
        System.out.println("setAcceptFutureArrivalDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setAcceptFutureArrivalDate(true);
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertTrue(summary.getScheduleExportRequest().getAcceptFutureArrivalDate());
    }

    /**
     * Test of getAcceptSingleVoyageNumber method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptSingleVoyageNumber() {
        System.out.println("getAcceptSingleVoyageNumber");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertNull(summary.getScheduleExportRequest().getAcceptSingleVoyageNumber());
    }

    /**
     * Test of setAcceptSingleVoyageNumber method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptSingleVoyageNumber() {
        System.out.println("setAcceptSingleVoyageNumber");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptSingleVoyageNumber(true);
        Assert.assertTrue(summary.getScheduleExportRequest().getAcceptSingleVoyageNumber());
    }

    /**
     * Test of getAcceptOnlyShortenedScheduleIds method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptOnlyShortenedScheduleIds() {
        System.out.println("testGetAcceptOnlyShortenedScheduleIds");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertNull(summary.getScheduleExportRequest().getAcceptOnlyShortenedScheduleIds());
    }

    /**
     * Test of setAcceptOnlyShortenedScheduleIds method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptOnlyShortenedScheduleIds() {
        System.out.println("testSetAcceptOnlyShortenedScheduleIds");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        Assert.assertTrue(summary.getScheduleExportRequest().getAcceptOnlyShortenedScheduleIds());
    }

    /**
     * Test of getMessages method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetMessagesSuccess() {
        System.out.println("getMessages");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        Assert.assertEquals("Empty messages", 0, summary.getMessageLog().size());
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageSuccess() {
        System.out.println("addMessageSuccess");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        summary.addMessage("Hello");
        Assert.assertEquals("Message should match", "Hello", summary.getMessageLog().get(0));
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageEmpty() {
        System.out.println("addMessageNull");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        summary.addMessage(null);
        Assert.assertEquals("Message should be empty", 0, summary.getMessageLog().size());
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageNull() {
        System.out.println("addMessageEmpty");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary summary = new ScheduleExportSummary(scheduleExportRequest);
        summary.addMessage("");
        Assert.assertEquals("Message should be empty", 0, summary.getMessageLog().size());
    }
}
