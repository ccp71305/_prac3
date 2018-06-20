//package com.inttra.mercury.oceanschedules.process.inbound.models.edifact;
//
//import org.junit.Before;
//import org.junit.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.Assert.assertEquals;
//
//public class EdifactScheduleWrapperTest {
//    private EdifactScheduleWrapper edifactScheduleWrapper;
//
//    @Before
//    public void setUp() throws Exception {
//        edifactScheduleWrapper = new EdifactScheduleWrapper();
//        List<EdifactSchedule> es = new ArrayList<>();
//        es.add(new EdifactSchedule());
//
//        edifactScheduleWrapper.setSchedules(es);
//    }
//
//    @Test
//    public void setSchedules() {
//        List<EdifactSchedule> es = new ArrayList<>();
//        es.add(new EdifactSchedule());
//        es.add(new EdifactSchedule());
//        edifactScheduleWrapper.setSchedules(es);
//        assertEquals(edifactScheduleWrapper.getSchedules().size(), 2);
//    }
//
//    @Test
//    public void getSchedules() {
//        assertEquals(edifactScheduleWrapper.getSchedules().size(), 1);
//    }
//}
