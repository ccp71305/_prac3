package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import org.joda.time.DateTime;
import org.junit.Test;

import static org.junit.Assert.*;

public class OracleSqlUtilsTest {

    @Test
    public void testBuildDateClause_WithStartOfDayEndDate() {
        // Test when endDate has millisOfDay = 0 (start of day)
        String columnName = "CREATED_DATE";
        DateTime startDate = new DateTime(2023, 12, 25, 10, 30, 0, 0);
        DateTime endDate = new DateTime(2023, 12, 26, 0, 0, 0, 0); // Start of day
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify the structure and that end date was adjusted to 23:59:59
        assertTrue(result.contains("CREATED_DATE BETWEEN"));
        assertTrue(result.contains("to_date('25-Dec-2023 10:30:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('26-DEC-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithMidDayEndDate() {
        // Test when endDate has millisOfDay > 0 (not start of day)
        String columnName = "UPDATED_DATE";
        DateTime startDate = new DateTime(2023, 12, 25, 9, 15, 30, 0);
        DateTime endDate = new DateTime(2023, 12, 26, 14, 45, 30, 0); // Mid day
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify the structure and that end date was NOT adjusted
        assertTrue(result.contains("UPDATED_DATE BETWEEN"));
        assertTrue(result.contains("to_date('25-Dec-2023 09:15:30', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('26-DEC-2023 14:45:30', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithExactMidnight() {
        // Test with exact midnight (00:00:00.000)
        String columnName = "PROCESS_DATE";
        DateTime startDate = new DateTime(2023, 1, 1, 12, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 1, 31, 0, 0, 0, 0); // Exact midnight
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify that midnight end date is adjusted to 23:59:59
        assertTrue(result.contains("PROCESS_DATE BETWEEN"));
        assertTrue(result.contains("to_date('01-Jan-2023 12:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('31-JAN-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithEndDateHavingMilliseconds() {
        // Test when endDate has non-zero milliseconds (not start of day)
        String columnName = "EVENT_DATE";
        DateTime startDate = new DateTime(2023, 6, 15, 8, 30, 0, 0);
        DateTime endDate = new DateTime(2023, 6, 16, 0, 0, 0, 500); // Has milliseconds
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify that end date with milliseconds is NOT adjusted
        assertTrue(result.contains("EVENT_DATE BETWEEN"));
        assertTrue(result.contains("to_date('15-Jun-2023 08:30:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('16-JUN-2023 00:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithDifferentColumnNames() {
        // Test with various column names
        DateTime startDate = new DateTime(2023, 3, 10, 15, 45, 20, 0);
        DateTime endDate = new DateTime(2023, 3, 11, 0, 0, 0, 0);
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result1 = OracleSqlUtils.buildDateClause("BOOKING_DATE", dateRange);
        String result2 = OracleSqlUtils.buildDateClause("SHIPMENT_DATE", dateRange);
        String result3 = OracleSqlUtils.buildDateClause("LAST_MODIFIED_DATE", dateRange);
        
        assertTrue(result1.contains("BOOKING_DATE BETWEEN"));
        assertTrue(result2.contains("SHIPMENT_DATE BETWEEN"));
        assertTrue(result3.contains("LAST_MODIFIED_DATE BETWEEN"));
        
        // All should have same date formatting
        assertTrue(result1.contains("to_date('10-Mar-2023 15:45:20', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result2.contains("to_date('10-Mar-2023 15:45:20', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result3.contains("to_date('10-Mar-2023 15:45:20', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithSameDayRange() {
        // Test when start and end are on the same day
        String columnName = "TRANSACTION_DATE";
        DateTime startDate = new DateTime(2023, 7, 20, 9, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 7, 20, 0, 0, 0, 0); // Same day, start of day
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        assertTrue(result.contains("TRANSACTION_DATE BETWEEN"));
        assertTrue(result.contains("to_date('20-Jul-2023 09:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('20-JUL-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithLeapYear() {
        // Test with leap year date
        String columnName = "DELIVERY_DATE";
        DateTime startDate = new DateTime(2024, 2, 28, 12, 0, 0, 0);
        DateTime endDate = new DateTime(2024, 2, 29, 0, 0, 0, 0); // Leap day, start of day
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        assertTrue(result.contains("DELIVERY_DATE BETWEEN"));
        assertTrue(result.contains("to_date('28-Feb-2024 12:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('29-FEB-2024 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithYearEndTransition() {
        // Test year-end transition
        String columnName = "AUDIT_DATE";
        DateTime startDate = new DateTime(2023, 12, 31, 22, 30, 0, 0);
        DateTime endDate = new DateTime(2024, 1, 1, 0, 0, 0, 0); // New Year, start of day
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        assertTrue(result.contains("AUDIT_DATE BETWEEN"));
        assertTrue(result.contains("to_date('31-Dec-2023 22:30:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('01-JAN-2024 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithExactlyOneSecondAfterMidnight() {
        // Test with endDate having exactly one second after midnight
        String columnName = "STATUS_DATE";
        DateTime startDate = new DateTime(2023, 5, 15, 10, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 5, 16, 0, 0, 1, 0); // 00:00:01
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Should NOT be adjusted because it's not exactly midnight
        assertTrue(result.contains("STATUS_DATE BETWEEN"));
        assertTrue(result.contains("to_date('15-May-2023 10:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('16-MAY-2023 00:00:01', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithExactlyOneMinuteAfterMidnight() {
        // Test with endDate having exactly one minute after midnight
        String columnName = "COMPLETION_DATE";
        DateTime startDate = new DateTime(2023, 8, 10, 14, 15, 0, 0);
        DateTime endDate = new DateTime(2023, 8, 11, 0, 1, 0, 0); // 00:01:00
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Should NOT be adjusted because it's not exactly midnight
        assertTrue(result.contains("COMPLETION_DATE BETWEEN"));
        assertTrue(result.contains("to_date('10-Aug-2023 14:15:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('11-AUG-2023 00:01:00', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithEndTimeAt235959() {
        // Test when endDate is already at 23:59:59
        String columnName = "EXPIRY_DATE";
        DateTime startDate = new DateTime(2023, 11, 5, 8, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 11, 6, 23, 59, 59, 0);
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Should NOT be adjusted as it's already at end of day
        assertTrue(result.contains("EXPIRY_DATE BETWEEN"));
        assertTrue(result.contains("to_date('05-Nov-2023 08:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('06-NOV-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_WithNoonTime() {
        // Test with noon time for both dates
        String columnName = "INVOICE_DATE";
        DateTime startDate = new DateTime(2023, 4, 1, 12, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 4, 2, 12, 0, 0, 0);
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Should NOT be adjusted as endDate is not start of day
        assertTrue(result.contains("INVOICE_DATE BETWEEN"));
        assertTrue(result.contains("to_date('01-Apr-2023 12:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('02-APR-2023 12:00:00', 'DD-MON-YYYY HH24:MI:SS')"));
    }

    @Test
    public void testBuildDateClause_VerifyReturnFormat() {
        // Test to verify the exact format of the returned string
        String columnName = "TEST_DATE";
        DateTime startDate = new DateTime(2023, 9, 15, 10, 30, 45, 0);
        DateTime endDate = new DateTime(2023, 9, 16, 0, 0, 0, 0);
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify exact format matches expected SQL syntax
        String expectedStart = "to_date('15-Sep-2023 10:30:45', 'DD-MON-YYYY HH24:MI:SS')";
        String expectedEnd = "TO_DATE('16-SEP-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')";
        String expectedFull = "TEST_DATE BETWEEN " + expectedStart + " AND " + expectedEnd;
        
        assertEquals(expectedFull, result);
    }

    @Test
    public void testBuildDateClause_WithDifferentMonths() {
        // Test with different month names to ensure proper formatting
        String columnName = "ORDER_DATE";
        
        // Test January
        DateTime startJan = new DateTime(2023, 1, 15, 10, 0, 0, 0);
        DateTime endJan = new DateTime(2023, 1, 16, 0, 0, 0, 0);
        DateRange rangeJan = DateRange.builder().startDate(startJan).endDate(endJan).build();
        String resultJan = OracleSqlUtils.buildDateClause(columnName, rangeJan);
        assertTrue(resultJan.contains("15-Jan-2023"));
        assertTrue(resultJan.contains("16-JAN-2023 23:59:59"));
        
        // Test December
        DateTime startDec = new DateTime(2023, 12, 15, 10, 0, 0, 0);
        DateTime endDec = new DateTime(2023, 12, 16, 0, 0, 0, 0);
        DateRange rangeDec = DateRange.builder().startDate(startDec).endDate(endDec).build();
        String resultDec = OracleSqlUtils.buildDateClause(columnName, rangeDec);
        assertTrue(resultDec.contains("15-Dec-2023"));
        assertTrue(resultDec.contains("16-DEC-2023 23:59:59"));
    }

    @Test
    public void testBuildDateClause_EdgeCaseMillisecondsZero() {
        // Test specific case where millisOfDay exactly equals 0
        String columnName = "CREATE_TIMESTAMP";
        DateTime startDate = new DateTime(2023, 10, 20, 16, 45, 30, 0);
        DateTime endDate = new DateTime(2023, 10, 21, 0, 0, 0, 0).withMillisOfSecond(0);
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = OracleSqlUtils.buildDateClause(columnName, dateRange);
        
        // Verify that the end date is adjusted to end of day
        assertTrue(result.contains("CREATE_TIMESTAMP BETWEEN"));
        assertTrue(result.contains("to_date('20-Oct-2023 16:45:30', 'DD-MON-YYYY HH24:MI:SS')"));
        assertTrue(result.contains("TO_DATE('21-OCT-2023 23:59:59', 'DD-MON-YYYY HH24:MI:SS')"));
        
        // Verify exact format
        assertEquals(0, endDate.millisOfDay().get()); // Confirm our test setup
    }
}