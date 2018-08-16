package com.inttra.mercury.oceanschedules.process.outbound;

import java.util.ArrayList;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class ScheduleProcessorTaskTest {

    public ScheduleProcessorTaskTest() {
    }

    /**
     * Test of process method, of class ScheduleProcessorTask.
     * null list
     */
    @Test(expected = NullPointerException.class)
    public void testProcessNullList() {
        System.out.println("testProcessNullMessageList");
        ScheduleProcessorTask scheduleProcesorTask = new ScheduleProcessorTask(null, null, null);
        scheduleProcesorTask.process(null);
    }

    /**
     * Test of process method, of class ScheduleProcessorTask.
     * empty list
     */
    @Test
    public void testProcessEmptyList() {
        System.out.println("testProcessEmptyList");
        ScheduleProcessorTask scheduleProcesorTask = new ScheduleProcessorTask(null, null, null);
        scheduleProcesorTask.process(new ArrayList<>());
    }
}
