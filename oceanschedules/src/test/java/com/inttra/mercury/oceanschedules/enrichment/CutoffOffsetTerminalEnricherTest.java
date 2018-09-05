package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.enrichment.type.CutoffOffsetTerminalEnricher;
import com.inttra.mercury.oceanschedules.persistence.ScheduleCutoffOffsetDao;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class CutoffOffsetTerminalEnricherTest {

    private CutoffOffsetService cutoffOffsetService;

    private ScheduleCutoffOffsetDao scheduleCutoffOffsetDao;

    private CutoffOffsetTerminalEnricherMockUp cutoffOffsetTerminalEnricherMockUp;

    @Before
    public void setup() {
        cutoffOffsetTerminalEnricherMockUp = new CutoffOffsetTerminalEnricherMockUp();
        cutoffOffsetService = new CutoffOffsetService(scheduleCutoffOffsetDao);
    }

    @Test
    public void testApplyCutOffOffsetTerminalNull() {
        System.out.println("testApplyCutOffOffsetTerminalNull");
        List<Schedule> scheduleData = null;
        cutoffOffsetTerminalEnricherMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();

        CutoffOffsetTerminalEnricher.applyCutOffOffsetTerminal(cutoffOffsetService, scheduleData);

        Assert.assertNull(scheduleData);
    }

    /**
     * Tests if the setTerminalCutOffOffset function is called when schedule data is present. The
     * functionality of setTerminalCutOffOffset is mocked.
     */
    @Test
    public void testApplyCutOffOffsetTerminalSuccessTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalSuccessTerminalCutOff");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        scheduleData.add(schedule);
        cutoffOffsetTerminalEnricherMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();

        CutoffOffsetTerminalEnricher.applyCutOffOffsetTerminal(cutoffOffsetService, scheduleData);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }

    /**
     * Tests to make sure no change occurs when Hamburg Sud API already returns Terminal Cut Off
     * Date
     */
    @Test
    public void testApplyCutOffOffsetTerminalConsistsTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalConsistsTerminalCutOff");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        ZonedDateTime time = ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME);
        schedule.setTerminalCutoff(time);
        schedule.setOriginDepartureDate(time);
        scheduleData.add(schedule);
        cutoffOffsetTerminalEnricherMockUp.initializeApplyCutOffOffsetTerminalSuccessMockUp();

        CutoffOffsetTerminalEnricher.applyCutOffOffsetTerminal(cutoffOffsetService, scheduleData);

        Assert.assertEquals("Expected terminalCutoff value to be 2016-01-03T00:00:00Z",
                ZonedDateTime.parse("2016-01-03T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getTerminalCutoff());
    }
}
