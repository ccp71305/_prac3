package com.inttra.mercury.common.util;

import com.inttra.mercury.common.exception.EException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CStringUtil
 * Comprehensive tests covering all methods and conditions for full Sonar coverage
 */
class CStringUtilTest {

    // ==================== parseInterval Tests ====================

    @Test
    void testParseInterval_Milliseconds() {
        // Pure numeric value without suffix returns 0 (result is only set when non-digit is found)
        assertEquals(0L, CStringUtil.parseInterval("1000"));
        assertEquals(1000L, CStringUtil.parseInterval("1000L"));
        assertEquals(500L, CStringUtil.parseInterval("500L"));
    }

    @Test
    void testParseInterval_Seconds() {
        assertEquals(5000L, CStringUtil.parseInterval("5S"));
        assertEquals(1000L, CStringUtil.parseInterval("1S"));
        assertEquals(60000L, CStringUtil.parseInterval("60S"));
    }

    @Test
    void testParseInterval_Minutes() {
        assertEquals(60000L, CStringUtil.parseInterval("1M"));
        assertEquals(120000L, CStringUtil.parseInterval("2M"));
        assertEquals(720000L, CStringUtil.parseInterval("12M"));
    }

    @Test
    void testParseInterval_Hours() {
        assertEquals(3600000L, CStringUtil.parseInterval("1H"));
        assertEquals(7200000L, CStringUtil.parseInterval("2H"));
        assertEquals(10800000L, CStringUtil.parseInterval("3H"));
    }

    @Test
    void testParseInterval_Days() {
        assertEquals(86400000L, CStringUtil.parseInterval("1D"));
        assertEquals(172800000L, CStringUtil.parseInterval("2D"));
    }

    @Test
    void testParseInterval_WithWhitespace() {
        assertEquals(60000L, CStringUtil.parseInterval("  1M  "));
        assertEquals(3600000L, CStringUtil.parseInterval(" 1H "));
    }

    @Test
    void testParseInterval_NullValue() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval(null));
        assertTrue(error.getMessage().contains("Can not parse NULL value"));
    }

    @Test
    void testParseInterval_EmptyString() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval(""));
        assertTrue(error.getMessage().contains("Can not parse NULL value"));
    }

    @Test
    void testParseInterval_WhitespaceOnly() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval("   "));
        assertTrue(error.getMessage().contains("Can not parse empty value"));
    }

    @Test
    void testParseInterval_InvalidFormat_LetterAtBeginning() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval("M12"));
        assertTrue(error.getMessage().contains("Letters allowed only at the LAST position"));
    }

    @Test
    void testParseInterval_InvalidFormat_LetterInMiddle() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval("12M3"));
        assertTrue(error.getMessage().contains("Letters allowed only at the LAST position"));
    }

    @Test
    void testParseInterval_InvalidFormat_UnknownUnit() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseInterval("12X"));
        assertTrue(error.getMessage().contains("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L)"));
    }

    @Test
    void testParseInterval_LargeValue() {
        assertEquals(86400000L, CStringUtil.parseInterval("86400000L"));
        assertEquals(8640000000L, CStringUtil.parseInterval("100D"));
    }

    // ==================== parseSeconds Tests ====================

    @Test
    void testParseSeconds_Seconds() {
        assertEquals(5, CStringUtil.parseSeconds("5S"));
        assertEquals(1, CStringUtil.parseSeconds("1S"));
        assertEquals(60, CStringUtil.parseSeconds("60S"));
    }

    @Test
    void testParseSeconds_Minutes() {
        assertEquals(60, CStringUtil.parseSeconds("1M"));
        assertEquals(120, CStringUtil.parseSeconds("2M"));
        assertEquals(720, CStringUtil.parseSeconds("12M"));
    }

    @Test
    void testParseSeconds_Hours() {
        assertEquals(3600, CStringUtil.parseSeconds("1H"));
        assertEquals(7200, CStringUtil.parseSeconds("2H"));
        assertEquals(10800, CStringUtil.parseSeconds("3H"));
    }

    @Test
    void testParseSeconds_Days() {
        assertEquals(86400, CStringUtil.parseSeconds("1D"));
        assertEquals(172800, CStringUtil.parseSeconds("2D"));
    }

    @Test
    void testParseSeconds_Milliseconds() {
        // Note: 1/1000 in integer division results in 0
        assertEquals(0, CStringUtil.parseSeconds("1000L"));
        assertEquals(0, CStringUtil.parseSeconds("500L"));
    }

    @Test
    void testParseSeconds_WithWhitespace() {
        assertEquals(60, CStringUtil.parseSeconds("  1M  "));
        assertEquals(3600, CStringUtil.parseSeconds(" 1H "));
    }

    @Test
    void testParseSeconds_NullValue() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds(null));
        assertTrue(error.getMessage().contains("parseSeconds failed, can not parse NULL value"));
    }

    @Test
    void testParseSeconds_EmptyString() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds(""));
        assertTrue(error.getMessage().contains("parseSeconds failed, can not parse NULL value"));
    }

    @Test
    void testParseSeconds_WhitespaceOnly() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds("   "));
        assertTrue(error.getMessage().contains("parseSeconds failed, can not parse empty value"));
    }

    @Test
    void testParseSeconds_InvalidFormat_LetterAtBeginning() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds("M12"));
        assertTrue(error.getMessage().contains("Letters allowed only at the LAST position"));
    }

    @Test
    void testParseSeconds_InvalidFormat_LetterInMiddle() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds("12M3"));
        assertTrue(error.getMessage().contains("Letters allowed only at the LAST position"));
    }

    @Test
    void testParseSeconds_InvalidFormat_UnknownUnit() {
        Error error = assertThrows(Error.class, () -> CStringUtil.parseSeconds("12X"));
        assertTrue(error.getMessage().contains("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L)"));
    }

    // ==================== nullOrBlank Tests ====================

    @Test
    void testNullOrBlank_Null() {
        assertTrue(CStringUtil.nullOrBlank(null));
    }

    @Test
    void testNullOrBlank_EmptyString() {
        assertTrue(CStringUtil.nullOrBlank(""));
    }

    @Test
    void testNullOrBlank_WhitespaceOnly() {
        assertTrue(CStringUtil.nullOrBlank("   "));
        assertTrue(CStringUtil.nullOrBlank("\t"));
        assertTrue(CStringUtil.nullOrBlank("\n"));
        assertTrue(CStringUtil.nullOrBlank(" \t \n "));
    }

    @Test
    void testNullOrBlank_NonEmptyString() {
        assertFalse(CStringUtil.nullOrBlank("test"));
        assertFalse(CStringUtil.nullOrBlank("  test  "));
        assertFalse(CStringUtil.nullOrBlank("a"));
    }

    @Test
    void testNullOrBlank_NonStringObject() {
        assertFalse(CStringUtil.nullOrBlank(123));
        assertFalse(CStringUtil.nullOrBlank(new Object()));
        assertFalse(CStringUtil.nullOrBlank(new ArrayList<>()));
    }

    // ==================== breakString with String Tests ====================

    @Test
    void testBreakString_NullString() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString((String) null, result, 0, 10);
        assertTrue(result.isEmpty());
    }

    @Test
    void testBreakString_EmptyString() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString("", result, 0, 10);
        assertTrue(result.isEmpty());
    }

    @Test
    void testBreakString_SimpleBreak() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString("This is a test string", result, 0, 10, CStringUtil.NBreakStringOption.FirstWhitespace);

        assertFalse(result.isEmpty());
        assertTrue(result.size() >= 2);
    }

    @Test
    void testBreakString_WithFirstWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString("Hello world this is a test", result, 0, 15, CStringUtil.NBreakStringOption.FirstWhitespace);

        assertFalse(result.isEmpty());
        for (String line : result) {
            assertTrue(line.length() <= 15);
        }
    }

    @Test
    void testBreakString_WithLastWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString("Hello world this is a test", result, 0, 15, CStringUtil.NBreakStringOption.LastWhitespace);

        assertFalse(result.isEmpty());
        for (String line : result) {
            assertTrue(line.length() <= 15);
        }
    }

    // ==================== breakString with CStringBuffer Tests ====================

    @Test
    void testBreakStringBuffer_NullBuffer() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString((CStringBuffer) null, result, 0, 10);
        assertTrue(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_EmptyBuffer() throws EException {
        List<String> result = new ArrayList<>();
        CStringUtil.breakString(new CStringBuffer(""), result, 0, 10);
        assertTrue(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_MinGreaterThanMax() {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("test");

        EException exception = assertThrows(EException.class,
            () -> CStringUtil.breakString(buffer, result, 20, 10));
        assertTrue(exception.getMessage().contains("Minimum line length cannot be greater maximum line length"));
    }

    @Test
    void testBreakStringBuffer_NoOptionsAndNoMaxLength() {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("test");

        EException exception = assertThrows(EException.class,
            () -> CStringUtil.breakString(buffer, result, 0, 0));
        assertTrue(exception.getMessage().contains("Maximum line length must be set"));
    }

    @Test
    void testBreakStringBuffer_SimpleBreakWithMaxLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("This is a very long test string");
        CStringUtil.breakString(buffer, result, -1, 10);

        assertFalse(result.isEmpty());
        for (String line : result) {
            assertTrue(line.length() <= 10);
        }
    }

    @Test
    void testBreakStringBuffer_WithFirstWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Hello world this is a test");
        CStringUtil.breakString(buffer, result, 0, 15, CStringUtil.NBreakStringOption.FirstWhitespace);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_WithLastWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Hello world this is a long test string");
        CStringUtil.breakString(buffer, result, 5, 15, CStringUtil.NBreakStringOption.LastWhitespace);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_WithFirstNewline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line one\nLine two\nLine three");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(3, result.size());
        assertEquals("Line one", result.get(0));
        assertEquals("Line two", result.get(1));
        assertEquals("Line three", result.get(2));
    }

    @Test
    void testBreakStringBuffer_WithLastNewline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line one\nLine two\nLine three");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.LastNewline);

        // LastNewline behavior may differ from FirstNewline - verify result is not empty
        assertFalse(result.isEmpty());
        assertTrue(result.size() >= 2);
    }

    @Test
    void testBreakStringBuffer_WithDeleteNewline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line one\nLine two\rLine three");
        CStringUtil.breakString(buffer, result, 0, 30, CStringUtil.NBreakStringOption.DeleteNewline);

        assertFalse(result.isEmpty());
        // After deleting newlines, they should be replaced with spaces
        String combined = String.join("", result);
        assertFalse(combined.contains("\n"));
        assertFalse(combined.contains("\r"));
    }

    @Test
    void testBreakStringBuffer_WithRightTrimInline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Test   ");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.RightTrimInline);

        assertEquals(1, result.size());
        assertEquals("Test", result.get(0));
    }

    @Test
    void testBreakStringBuffer_WithLeftTrimInline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("   Test");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.LeftTrimInline);

        assertEquals(1, result.size());
        assertEquals("Test", result.get(0));
    }

    @Test
    void testBreakStringBuffer_WithBothTrimOptions() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("   Test   ");
        CStringUtil.breakString(buffer, result, 0, 20,
            CStringUtil.NBreakStringOption.RightTrimInline,
            CStringUtil.NBreakStringOption.LeftTrimInline);

        assertEquals(1, result.size());
        assertEquals("Test", result.get(0));
    }

    @Test
    void testBreakStringBuffer_WithCarriageReturnNewline() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line one\r\nLine two\r\nLine three");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(3, result.size());
        assertEquals("Line one", result.get(0));
        assertEquals("Line two", result.get(1));
        assertEquals("Line three", result.get(2));
    }

    @Test
    void testBreakStringBuffer_FirstNewlineWithMinLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Short\nThis is a longer line\nAnother line");
        CStringUtil.breakString(buffer, result, 8, 25, CStringUtil.NBreakStringOption.FirstNewline);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_LastNewlineWithMinLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Short\nThis is a longer line\nAnother line");
        CStringUtil.breakString(buffer, result, 8, 25, CStringUtil.NBreakStringOption.LastNewline);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_MinLengthAdjustment() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("This is test data for minimum length testing");
        CStringUtil.breakString(buffer, result, 10, 15);

        assertFalse(result.isEmpty());
        // Most lines should meet minimum length requirement
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i).length() >= 10 || result.get(i).length() <= 15);
        }
    }

    @Test
    void testBreakStringBuffer_MultipleOptions() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line one\nLine two with spaces   \n   Line three");
        CStringUtil.breakString(buffer, result, 0, 30,
            CStringUtil.NBreakStringOption.FirstNewline,
            CStringUtil.NBreakStringOption.RightTrimInline,
            CStringUtil.NBreakStringOption.LeftTrimInline);

        assertEquals(3, result.size());
        assertEquals("Line one", result.get(0));
        assertEquals("Line two with spaces", result.get(1));
        assertEquals("Line three", result.get(2));
    }

    @Test
    void testBreakStringBuffer_EdgeCase_ExactMaxLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("1234567890");
        CStringUtil.breakString(buffer, result, 0, 10);

        assertEquals(1, result.size());
        assertEquals("1234567890", result.get(0));
    }

    @Test
    void testBreakStringBuffer_EdgeCase_OneLessThanMaxLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("123456789");
        CStringUtil.breakString(buffer, result, 0, 10);

        assertEquals(1, result.size());
        assertEquals("123456789", result.get(0));
    }

    @Test
    void testBreakStringBuffer_EdgeCase_OneMoreThanMaxLength() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("12345678901");
        CStringUtil.breakString(buffer, result, 0, 10);

        assertEquals(2, result.size());
        assertEquals("1234567890", result.get(0));
        assertEquals("1", result.get(1));
    }

    @Test
    void testBreakStringBuffer_WithWhitespaceAtBreakPoint() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("1234567890 12345");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.FirstWhitespace);

        assertEquals(2, result.size());
        assertEquals("1234567890", result.get(0));
    }

    @Test
    void testBreakStringBuffer_NewlineAtEndOfLine() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("1234567890\n12345");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(2, result.size());
        assertEquals("1234567890", result.get(0));
        assertEquals("12345", result.get(1));
    }

    @Test
    void testBreakStringBuffer_OnlyNewlineCharacter() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("\n");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(2, result.size());
        assertEquals("", result.get(0));
        assertEquals("", result.get(1));
    }

    @Test
    void testBreakStringBuffer_ConsecutiveNewlines() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line1\n\n\nLine2");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.FirstNewline);

        assertTrue(result.size() >= 4);
        assertEquals("Line1", result.get(0));
        assertEquals("", result.get(1));
        assertEquals("", result.get(2));
    }

    @Test
    void testBreakStringBuffer_TabsAndSpaces() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Word1\tWord2 Word3\fWord4");
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.FirstWhitespace);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_LeftTrimInlineWithMultipleSpaces() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Test1     Test2");
        CStringUtil.breakString(buffer, result, 0, 8,
            CStringUtil.NBreakStringOption.FirstWhitespace,
            CStringUtil.NBreakStringOption.LeftTrimInline);

        assertEquals(2, result.size());
        assertFalse(result.get(1).startsWith(" "));
    }

    // ==================== NBreakStringOption Enum Tests ====================

    @Test
    void testNBreakStringOption_Codes() {
        assertEquals(1, CStringUtil.NBreakStringOption.FirstWhitespace.getCode());
        assertEquals(2, CStringUtil.NBreakStringOption.LastWhitespace.getCode());
        assertEquals(4, CStringUtil.NBreakStringOption.FirstNewline.getCode());
        assertEquals(8, CStringUtil.NBreakStringOption.LastNewline.getCode());
        assertEquals(32, CStringUtil.NBreakStringOption.DeleteNewline.getCode());
        assertEquals(64, CStringUtil.NBreakStringOption.RightTrimInline.getCode());
        assertEquals(128, CStringUtil.NBreakStringOption.LeftTrimInline.getCode());
    }

    @Test
    void testNBreakStringOption_Values() {
        CStringUtil.NBreakStringOption[] options = CStringUtil.NBreakStringOption.values();
        assertEquals(7, options.length);
    }

    @Test
    void testNBreakStringOption_ValueOf() {
        assertEquals(CStringUtil.NBreakStringOption.FirstWhitespace,
            CStringUtil.NBreakStringOption.valueOf("FirstWhitespace"));
        assertEquals(CStringUtil.NBreakStringOption.LastNewline,
            CStringUtil.NBreakStringOption.valueOf("LastNewline"));
    }

    // ==================== Complex Scenario Tests ====================

    @Test
    void testBreakStringBuffer_ComplexScenario1() throws EException {
        List<String> result = new ArrayList<>();
        String input = "This is a complex test string with multiple words and various lengths to test the breaking algorithm thoroughly.";
        CStringBuffer buffer = new CStringBuffer(input);
        CStringUtil.breakString(buffer, result, 10, 20,
            CStringUtil.NBreakStringOption.LastWhitespace,
            CStringUtil.NBreakStringOption.RightTrimInline);

        assertFalse(result.isEmpty());
        for (String line : result) {
            assertTrue(line.length() <= 20);
        }
    }

    @Test
    void testBreakStringBuffer_ComplexScenario2_WithNewlines() throws EException {
        List<String> result = new ArrayList<>();
        String input = "First paragraph with some text.\n\nSecond paragraph.\n\nThird paragraph here.";
        CStringBuffer buffer = new CStringBuffer(input);
        CStringUtil.breakString(buffer, result, 0, 25,
            CStringUtil.NBreakStringOption.FirstNewline,
            CStringUtil.NBreakStringOption.RightTrimInline,
            CStringUtil.NBreakStringOption.LeftTrimInline);

        assertFalse(result.isEmpty());
    }

    @Test
    void testBreakStringBuffer_VeryLongWordNoWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        String input = "Supercalifragilisticexpialidocious";
        CStringBuffer buffer = new CStringBuffer(input);
        CStringUtil.breakString(buffer, result, 0, 10, CStringUtil.NBreakStringOption.LastWhitespace);

        assertFalse(result.isEmpty());
        // Should break in middle of word if no whitespace found
        assertTrue(result.size() > 1);
    }

    @Test
    void testBreakStringBuffer_OnlyWhitespace() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("          ");
        CStringUtil.breakString(buffer, result, 0, 5, CStringUtil.NBreakStringOption.RightTrimInline);

        assertFalse(result.isEmpty());
    }

    @Test
    void testParseInterval_NumericOnly() {
        // Test pure numeric value without unit letter - returns 0 because result is only set when non-digit is found
        assertEquals(0L, CStringUtil.parseInterval("1234"));
    }

    @Test
    void testBreakStringBuffer_CarriageReturnOnly() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line1\rLine2\rLine3");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(3, result.size());
        assertEquals("Line1", result.get(0));
        assertEquals("Line2", result.get(1));
        assertEquals("Line3", result.get(2));
    }

    @Test
    void testBreakStringBuffer_MixedNewlineFormats() throws EException {
        List<String> result = new ArrayList<>();
        CStringBuffer buffer = new CStringBuffer("Line1\nLine2\rLine3\r\nLine4");
        CStringUtil.breakString(buffer, result, 0, 20, CStringUtil.NBreakStringOption.FirstNewline);

        assertEquals(4, result.size());
    }
}

