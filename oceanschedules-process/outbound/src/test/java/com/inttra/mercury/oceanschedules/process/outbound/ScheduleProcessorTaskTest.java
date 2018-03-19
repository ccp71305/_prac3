package com.inttra.mercury.oceanschedules.process.outbound;

import java.util.ArrayList;
import junit.framework.Assert;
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
    @Test
    public void testProcessNullList() {
        System.out.println("testProcessNullList");
        ScheduleProcessorTask scheduleProcesorTask = new ScheduleProcessorTask();
        Assert.assertTrue(scheduleProcesorTask.process(null));
    }

    /**
     * Test of process method, of class ScheduleProcessorTask.
     * empty list
     */
    @Test
    public void testProcessEmptyList() {
        System.out.println("testProcessEmptyList");
        ScheduleProcessorTask scheduleProcesorTask = new ScheduleProcessorTask();
        Assert.assertTrue(scheduleProcesorTask.process(new ArrayList<>()));
    }
}
