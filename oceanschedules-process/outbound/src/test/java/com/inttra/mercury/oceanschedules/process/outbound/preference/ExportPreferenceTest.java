//package com.inttra.mercury.oceanschedules.process.outbound.preference;
//
//import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
//import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
//import java.util.function.Predicate;
//import static junit.framework.Assert.fail;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
///**
// * Test class for the ExportPreference class
// *
// */
//@RunWith(JMockit.class)
//public class ExportPreferenceTest {
//
//    public ExportPreferenceTest() {
//    }
//
//    /**
//     * Test of reportFilteredSchedulePortPair method, of class ExportPreference.
//     * null ScheduleExportSummary
//     */
//    @Test
//    public void testReportFilteredSchedulePortPairNullScheduleExportSummary() {
//        System.out.println("testReportFilteredSchedulePortPairNullScheduleExportSummary");
//        ExportPreference exportPreferenceInstance = (ExportPreference) new ExportPreference() {
//            @Override
//            public Predicate getExportPreferenceFilter() {
//                return null;
//            }
//        };
//        try {
//            exportPreferenceInstance.reportFilteredSchedulePortPair(null, "MyPreference", "1");
//        } catch (Exception ex) {
//            fail(ex.getMessage());
//        }
//    }
//
//    /**
//     * Test of reportFilteredSchedulePortPair method, of class ExportPreference.
//     * null preference name and port pair id
//     */
//    @Test
//    public void testReportFilteredSchedulePortPairNullPreferenceNameAndPortPairId() {
//        System.out.println("testReportFilteredSchedulePortPairNullPreferenceNameAndPortPairId");
//        ExportPreference exportPreferenceInstance = (ExportPreference) new ExportPreference() {
//            @Override
//            public Predicate getExportPreferenceFilter() {
//                return null;
//            }
//        };
//        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(new ScheduleExportRequest());
//        exportPreferenceInstance.reportFilteredSchedulePortPair(scheduleExportSummary.getMessageLog(), null, null);
//        String message = scheduleExportSummary.getMessageLog().get(0);
//        String expectedMessage = ExportPreference.class.getSimpleName() + " - ScheduleId unknown filtered.";
//        Assert.assertEquals("Message matches", expectedMessage, message);
//    }
//
//    /**
//     * Test of reportFilteredSchedulePortPair method, of class ExportPreference.
//     * null preference name
//     */
//    @Test
//    public void testReportFilteredSchedulePortPairNullPreferenceName() {
//        System.out.println("testReportFilteredSchedulePortPairNullPreferenceName");
//        ExportPreference exportPreferenceInstance = (ExportPreference) new ExportPreference() {
//            @Override
//            public Predicate getExportPreferenceFilter() {
//                return null;
//            }
//        };
//        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(new ScheduleExportRequest());
//        exportPreferenceInstance.reportFilteredSchedulePortPair(scheduleExportSummary.getMessageLog(), null, "1");
//        String message = scheduleExportSummary.getMessageLog().get(0);
//        String expectedMessage = ExportPreference.class.getSimpleName() + " - ScheduleId 1 filtered.";
//        Assert.assertEquals("Message matches", expectedMessage, message);
//    }
//
//    /**
//     * Test of reportFilteredSchedulePortPair method, of class ExportPreference.
//     * null port pair id
//     */
//    @Test
//    public void testReportFilteredSchedulePortPairNullPortPairId() {
//        System.out.println("testReportFilteredSchedulePortPairNullPortPairId");
//        ExportPreference exportPreferenceInstance = (ExportPreference) new ExportPreference() {
//            @Override
//            public Predicate getExportPreferenceFilter() {
//                return null;
//            }
//        };
//        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(new ScheduleExportRequest());
//        String preferenceName = "MyPreference";
//        exportPreferenceInstance.reportFilteredSchedulePortPair(scheduleExportSummary.getMessageLog(), preferenceName, null);
//        String message = scheduleExportSummary.getMessageLog().get(0);
//        String expectedMessage = preferenceName + " - ScheduleId unknown filtered.";
//        Assert.assertEquals("Message matches", expectedMessage, message);
//    }
//}
