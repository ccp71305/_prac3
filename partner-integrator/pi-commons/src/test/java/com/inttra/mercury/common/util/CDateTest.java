package com.inttra.mercury.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CDateTest {

    private CTimeZone gmtTimeZone;
    private CTimeZone estTimeZone;
    private CTimeZone cetTimeZone;

    @BeforeEach
    void setUp() {
        // GMT (no offset)
        gmtTimeZone = new CTimeZone(0);
        
        // EST (UTC-5, with DST)
        estTimeZone = new CTimeZone(-5 * 60 * 60 * 1000,
                CTimeZone.MONTH_OCTOBER,
                CTimeZone.WEEK_IN_MONTH_FIRST,
                CTimeZone.DAY_SUNDAY,
                CTimeZone.MONTH_APRIL,
                CTimeZone.WEEK_IN_MONTH_LAST,
                CTimeZone.DAY_SUNDAY,
                2);
        
        // CET (UTC+2)
        cetTimeZone = new CTimeZone(2 * 60 * 60 * 1000,
                CTimeZone.MONTH_OCTOBER,
                CTimeZone.WEEK_IN_MONTH_FIRST,
                CTimeZone.DAY_SUNDAY,
                CTimeZone.MONTH_APRIL,
                CTimeZone.WEEK_IN_MONTH_LAST,
                CTimeZone.DAY_SUNDAY,
                1);
    }

    @Test
    void testDefaultConstructor() {
        CDate date = new CDate();
        assertNotNull(date);
        assertTrue(date.getTime() > 0);
    }

    @Test
    void testDefaultConstructorWithNullTimeZones() {
        // Tests setTimeZones() with null parameters - should default to GMT
        CDate date = new CDate(null, null);
        assertNotNull(date);
        assertNotNull(date.getInputTimeZone());
        assertNotNull(date.getOutputTimeZone());
        assertEquals(0, date.getInputTimeZone().getOffset());
        assertEquals(0, date.getOutputTimeZone().getOffset());
    }

    @Test
    void testConstructorWithTimeZones() {
        CDate date = new CDate(estTimeZone, cetTimeZone);
        assertNotNull(date);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testConstructorWithLongDate() {
        long testTime = System.currentTimeMillis();
        CDate date = new CDate(testTime, gmtTimeZone, gmtTimeZone);
        assertNotNull(date);
        assertTrue(date.getTime() > 0);
    }

    @Test
    void testConstructorWithLongDateAndTimeZones() {
        long testTime = 1609459200000L; // 2021-01-01 00:00:00 GMT
        CDate date = new CDate(testTime, estTimeZone, cetTimeZone);
        assertNotNull(date);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testConstructorWithDateObject() {
        Date testDate = new Date();
        CDate date = new CDate(testDate, gmtTimeZone, gmtTimeZone);
        assertNotNull(date);
        assertTrue(date.getTime() > 0);
    }

    @Test
    void testConstructorWithDateObjectAndTimeZones() {
        Date testDate = new Date();
        CDate date = new CDate(testDate, estTimeZone, cetTimeZone);
        assertNotNull(date);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testConstructorWithStringDate() throws ParseException {
        String dateString = "01-JAN-2021 12:30:45 PM";
        String format = CDate.FORMAT_DATE_TIME_SECONDS;
        CDate date = new CDate(dateString, format, gmtTimeZone, gmtTimeZone);
        assertNotNull(date);
        assertEquals(2021, date.getYear());
        assertEquals(0, date.getMonth());
        assertEquals(1, date.getDayOfMonth());
    }

    @Test
    void testConstructorWithStringDateAndTimeZones() throws ParseException {
        String dateString = "15-MAR-2020 03:45:30 PM";
        String format = CDate.FORMAT_DATE_TIME_SECONDS;
        CDate date = new CDate(dateString, format, estTimeZone, cetTimeZone);
        assertNotNull(date);
        assertEquals(2020, date.getYear());
        assertEquals(2, date.getMonth());
        assertEquals(15, date.getDayOfMonth());
    }

    @Test
    void testConstructorWithStringDateParseException() {
        String invalidDateString = "invalid-date";
        String format = CDate.FORMAT_DATE_TIME_SECONDS;
        assertThrows(ParseException.class, () -> {
            new CDate(invalidDateString, format, gmtTimeZone, gmtTimeZone);
        });
    }

    @Test
    void testConstructorWithIntegers() {
        CDate date = new CDate(2021, 5, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        assertNotNull(date);
        assertEquals(2021, date.getYear());
        assertEquals(5, date.getMonth());
        assertEquals(15, date.getDayOfMonth());
        assertEquals(14, date.getHourOfDay());
        assertEquals(30, date.getMinute());
        assertEquals(45, date.getSecond());
    }

    @Test
    void testConstructorWithIntegersAndTimeZones() {
        CDate date = new CDate(2022, 11, 25, 23, 59, 59, estTimeZone, cetTimeZone);
        assertNotNull(date);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testInitializeMethodViaConstructor() {
        // Tests initialize() private method through constructor
        CDate date = new CDate(2021, 0, 1, 0, 0, 0, gmtTimeZone, gmtTimeZone);
        assertEquals(2021, date.getYear());
        assertEquals(0, date.getMonth());
        assertEquals(1, date.getDayOfMonth());
        assertEquals(0, date.getHourOfDay());
        assertEquals(0, date.getMinute());
        assertEquals(0, date.getSecond());
    }

    @Test
    void testGetMaxDaysInMonthStatic_January() {
        assertEquals(31, CDate.getMaxDaysInMonth(0));
    }

    @Test
    void testGetMaxDaysInMonthStatic_February() {
        assertEquals(29, CDate.getMaxDaysInMonth(1));
    }

    @Test
    void testGetMaxDaysInMonthStatic_March() {
        assertEquals(31, CDate.getMaxDaysInMonth(2));
    }

    @Test
    void testGetMaxDaysInMonthStatic_April() {
        assertEquals(30, CDate.getMaxDaysInMonth(3));
    }

    @Test
    void testGetMaxDaysInMonthStatic_May() {
        assertEquals(31, CDate.getMaxDaysInMonth(4));
    }

    @Test
    void testGetMaxDaysInMonthStatic_June() {
        assertEquals(30, CDate.getMaxDaysInMonth(5));
    }

    @Test
    void testGetMaxDaysInMonthStatic_July() {
        assertEquals(31, CDate.getMaxDaysInMonth(6));
    }

    @Test
    void testGetMaxDaysInMonthStatic_August() {
        assertEquals(31, CDate.getMaxDaysInMonth(7));
    }

    @Test
    void testGetMaxDaysInMonthStatic_September() {
        assertEquals(30, CDate.getMaxDaysInMonth(8));
    }

    @Test
    void testGetMaxDaysInMonthStatic_October() {
        assertEquals(31, CDate.getMaxDaysInMonth(9));
    }

    @Test
    void testGetMaxDaysInMonthStatic_November() {
        assertEquals(30, CDate.getMaxDaysInMonth(10));
    }

    @Test
    void testGetMaxDaysInMonthStatic_December() {
        assertEquals(31, CDate.getMaxDaysInMonth(11));
    }

    @Test
    void testGetMaxDaysInMonthStatic_InvalidMonth() {
        assertEquals(-1, CDate.getMaxDaysInMonth(12));
        assertEquals(-1, CDate.getMaxDaysInMonth(-1));
    }

    @Test
    void testGetMonth() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(5, date.getMonth());
    }

    @Test
    void testGetDayOfMonth() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(15, date.getDayOfMonth());
    }

    @Test
    void testGetHourOfDay() {
        CDate date = new CDate(2021, 5, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(14, date.getHourOfDay());
    }

    @Test
    void testGetHour() {
        CDate date = new CDate(2021, 5, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(2, date.getHour()); // 14:00 in 24h = 2 PM in 12h format
    }

    @Test
    void testIsAMTime_Morning() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertTrue(date.isAMTime());
    }

    @Test
    void testIsAMTime_Afternoon() {
        CDate date = new CDate(2021, 5, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        assertFalse(date.isAMTime());
    }

    @Test
    void testIsAMTime_Midnight() {
        CDate date = new CDate(2021, 5, 15, 0, 0, 0, gmtTimeZone, gmtTimeZone);
        assertTrue(date.isAMTime());
    }

    @Test
    void testIsAMTime_Noon() {
        CDate date = new CDate(2021, 5, 15, 12, 0, 0, gmtTimeZone, gmtTimeZone);
        assertFalse(date.isAMTime());
    }

    @Test
    void testGetMinute() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(30, date.getMinute());
    }

    @Test
    void testGetSecond() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(45, date.getSecond());
    }

    @Test
    void testGetYear() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(2021, date.getYear());
    }

    @Test
    void testGetMaxDaysInMonth_January() {
        CDate date = new CDate(2021, 0, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_February_LeapYear() {
        CDate date = new CDate(2020, 1, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(29, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_February_NonLeapYear() {
        CDate date = new CDate(2021, 1, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(28, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_March() {
        CDate date = new CDate(2021, 2, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_April() {
        CDate date = new CDate(2021, 3, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(30, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_May() {
        CDate date = new CDate(2021, 4, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_June() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(30, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_July() {
        CDate date = new CDate(2021, 6, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_August() {
        CDate date = new CDate(2021, 7, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_September() {
        CDate date = new CDate(2021, 8, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(30, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_October() {
        CDate date = new CDate(2021, 9, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_November() {
        CDate date = new CDate(2021, 10, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(30, date.getMaxDaysInMonth());
    }

    @Test
    void testGetMaxDaysInMonth_December() {
        CDate date = new CDate(2021, 11, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(31, date.getMaxDaysInMonth());
    }

    @Test
    void testGetFourDigitYear() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("2021", date.getFourDigitYear());
    }

    @Test
    void testGetTwoDigitYear() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("21", date.getTwoDigitYear());
    }

    @Test
    void testGetTwoDigitDate_SingleDigit() {
        CDate date = new CDate(2021, 5, 5, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("05", date.getTwoDigitDate());
    }

    @Test
    void testGetTwoDigitDate_DoubleDigit() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("15", date.getTwoDigitDate());
    }

    @Test
    void testGetTwoDigitMonth_SingleDigit() {
        CDate date = new CDate(2021, 0, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("01", date.getTwoDigitMonth());
    }

    @Test
    void testGetTwoDigitMonth_DoubleDigit() {
        CDate date = new CDate(2021, 11, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals("12", date.getTwoDigitMonth());
    }

    @Test
    void testHasTime_WithTime() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertTrue(date.hasTime());
    }

    @Test
    void testHasTime_NoTime() {
        CDate date = new CDate(2021, 5, 15, 0, 0, 0, gmtTimeZone, gmtTimeZone);
        assertFalse(date.hasTime());
    }

    @Test
    void testHasTime_OnlyHours() {
        CDate date = new CDate(2021, 5, 15, 5, 0, 0, gmtTimeZone, gmtTimeZone);
        assertTrue(date.hasTime());
    }

    @Test
    void testHasTime_OnlyMinutes() {
        CDate date = new CDate(2021, 5, 15, 0, 30, 0, gmtTimeZone, gmtTimeZone);
        assertTrue(date.hasTime());
    }

    @Test
    void testHasTime_OnlySeconds() {
        CDate date = new CDate(2021, 5, 15, 0, 0, 45, gmtTimeZone, gmtTimeZone);
        assertTrue(date.hasTime());
    }

    @Test
    void testToString() {
        CDate date = new CDate(2021, 0, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        String result = date.toString();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Format is FORMAT_DATE_TIME_SECONDS: "dd-MMM-yyyy hh:mm:ss a"
        assertTrue(result.matches(".+-.+-.+ .+:.+:.+ (AM|PM)"));
    }

    @Test
    void testFormat_ValidFormat() {
        CDate date = new CDate(2021, 0, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        String result = date.format("yyyy-MM-dd");
        assertNotNull(result);
        assertTrue(result.contains("2021"));
    }

    @Test
    void testFormat_NullFormat() {
        CDate date = new CDate(2021, 0, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        String result = date.format(null);
        assertNull(result);
    }

    @Test
    void testFormat_ComplexFormat() {
        CDate date = new CDate(2021, 0, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        String result = date.format("yyyy-MM-dd HH:mm:ss");
        assertNotNull(result);
        assertTrue(result.contains("2021"));
        assertTrue(result.contains("14:30:45"));
    }

    @Test
    void testFormat_DefaultFormat() {
        CDate date = new CDate(2021, 0, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        String result = date.format(CDate.FORMAT_DATE_TIME_SECONDS);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Format is FORMAT_DATE_TIME_SECONDS: "dd-MMM-yyyy hh:mm:ss a"
        assertTrue(result.matches(".+-.+-.+ .+:.+:.+ (AM|PM)"));
    }

    @Test
    void testDayDifference_SameDay() {
        CDate date1 = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        CDate date2 = new CDate(2021, 5, 15, 14, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(0, date1.dayDifference(date2));
    }

    @Test
    void testDayDifference_OneDayApart() {
        CDate date1 = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        CDate date2 = new CDate(2021, 5, 16, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(1, date1.dayDifference(date2));
    }

    @Test
    void testDayDifference_MultipleDays() {
        CDate date1 = new CDate(2021, 5, 1, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        CDate date2 = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(14, date1.dayDifference(date2));
    }

    @Test
    void testDayDifference_ReversedDates() {
        CDate date1 = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        CDate date2 = new CDate(2021, 5, 1, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertEquals(14, date1.dayDifference(date2));
    }

    @Test
    void testSetOutputTimeZone() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        date.setOutputTimeZone(estTimeZone);
        assertEquals(estTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testSetOutputTimeZoneUpdatesDate() {
        // Tests setTimeZones() private method through setOutputTimeZone()
        CDate date = new CDate(2021, 5, 15, 12, 0, 0, gmtTimeZone, gmtTimeZone);
        long originalTime = date.getTime();
        date.setOutputTimeZone(cetTimeZone);
        // Time should change due to timezone conversion
        assertNotEquals(originalTime, date.getTime());
    }

    @Test
    void testGetInputTimeZone() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, estTimeZone, cetTimeZone);
        assertEquals(estTimeZone, date.getInputTimeZone());
    }

    @Test
    void testGetOutputTimeZone() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, estTimeZone, cetTimeZone);
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testSetTimeZonesWithNonNullInput() {
        // Tests setTimeZones() private method through constructor with non-null zones
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, estTimeZone, cetTimeZone);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testSetTimeZonesWithNullInput() {
        // Tests setTimeZones() private method with null input timezone
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, null, cetTimeZone);
        assertNotNull(date.getInputTimeZone());
        assertEquals(0, date.getInputTimeZone().getOffset());
        assertEquals(cetTimeZone, date.getOutputTimeZone());
    }

    @Test
    void testSetTimeZonesWithNullOutput() {
        // Tests setTimeZones() private method with null output timezone
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, estTimeZone, null);
        assertEquals(estTimeZone, date.getInputTimeZone());
        assertNotNull(date.getOutputTimeZone());
        assertEquals(0, date.getOutputTimeZone().getOffset());
    }

    @Test
    void testSetTimeZonesWithBothNull() {
        // Tests setTimeZones() private method with both timezones null
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, null, null);
        assertNotNull(date.getInputTimeZone());
        assertNotNull(date.getOutputTimeZone());
        assertEquals(0, date.getInputTimeZone().getOffset());
        assertEquals(0, date.getOutputTimeZone().getOffset());
    }

    @Test
    void testSerializable() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertTrue(date instanceof java.io.Serializable);
    }

    @Test
    void testExtendsDate() {
        CDate date = new CDate(2021, 5, 15, 10, 30, 45, gmtTimeZone, gmtTimeZone);
        assertTrue(date instanceof Date);
    }

    @Test
    void testDAY_MILLIS_Constant() {
        assertEquals(86400000, CDate.DAY_MILLIS);
    }

    @Test
    void testFORMAT_DATE_TIME_SECONDS_Constant() {
        assertEquals("dd-MMM-yyyy hh:mm:ss a", CDate.FORMAT_DATE_TIME_SECONDS);
    }

    @Test
    void testInitializeUpdatesAllFields() {
        // Tests initialize() private method through constructor - verifies all fields are set
        CDate date = new CDate(2022, 11, 31, 23, 59, 59, gmtTimeZone, gmtTimeZone);
        assertEquals(2022, date.getYear());
        assertEquals(11, date.getMonth());
        assertEquals(31, date.getDayOfMonth());
        assertEquals(23, date.getHourOfDay());
        assertEquals(59, date.getMinute());
        assertEquals(59, date.getSecond());
    }

    @Test
    void testSetOutputTimeZoneCallsInitialize() {
        // Tests that setOutputTimeZone() calls initialize() and updates all fields
        CDate date = new CDate(2021, 5, 15, 12, 30, 45, gmtTimeZone, gmtTimeZone);
        int originalYear = date.getYear();
        date.setOutputTimeZone(cetTimeZone);
        // After timezone change, all fields should still be valid
        assertNotNull(date.getYear());
        assertEquals(2021, date.getYear());
    }
}
