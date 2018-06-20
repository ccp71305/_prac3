//package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;
//
//import org.junit.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.Assert.assertEquals;
//
//public class AnsiScheduleWrapperTest {
//
//    @Test
//    public void setSchedules() {
//        AnsiScheduleWrapper wrapper = new AnsiScheduleWrapper();
//        List<AnsiSchedule> schedules = new ArrayList<>();
//        wrapper.setSchedules(schedules);
//        assertEquals(wrapper.getSchedules().size(), 0);
//
//    }
//
//    @Test
//    public void getSchedules() {
//        AnsiScheduleWrapper wrapper = new AnsiScheduleWrapper();
//        List<AnsiSchedule> schedules = new ArrayList<>();
//        schedules.add(new AnsiSchedule());
//        wrapper.setSchedules(schedules);
//        assertEquals(wrapper.getSchedules().size(), 1);
//    }
//}