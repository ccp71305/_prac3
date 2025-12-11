package com.inttra.mercury.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CStringBuffer - Batch 3
 * Tests covering: trim operations, readBetween, replaceBetween, indexOfNth, 
 * regionMatches, and utility methods
 */
class CStringBufferTrimMatchUtilTest {

    private CStringBuffer buffer;

    @BeforeEach
    void setUp() {
        buffer = new CStringBuffer();
    }

    // ==================== Trim Methods Tests ====================

    @Test
    void testRightTrim() {
        buffer.append("Hello   ");
        buffer.rightTrim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testRightTrimNoSpaces() {
        buffer.append("Hello");
        buffer.rightTrim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testRightTrimEmptyBuffer() {
        buffer.rightTrim();
        assertEquals("", buffer.toString());
    }

    @Test
    void testRightTrimChar() {
        buffer.append("Hello***");
        buffer.rightTrim('*');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testRightTrimCharNoneFound() {
        buffer.append("Hello");
        buffer.rightTrim('*');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testRightTrimCharArray() {
        buffer.append("Hello.,;");
        buffer.rightTrim(new char[]{'.', ',', ';'});
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testRightTrimCharArrayMixed() {
        buffer.append("Hello.,;abc");
        buffer.rightTrim(new char[]{'.', ',', ';'});
        assertEquals("Hello.,;abc", buffer.toString());
    }

    @Test
    void testLeftTrim() {
        buffer.append("   Hello");
        buffer.leftTrim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testLeftTrimNoSpaces() {
        buffer.append("Hello");
        buffer.leftTrim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testLeftTrimChar() {
        buffer.append("***Hello");
        buffer.leftTrim('*');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testLeftTrimCharArray() {
        buffer.append(".,;Hello");
        buffer.leftTrim(new char[]{'.', ',', ';'});
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testTrim() {
        buffer.append("  Hello  ");
        buffer.trim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testTrimNoSpaces() {
        buffer.append("Hello");
        buffer.trim();
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testTrimOnlySpaces() {
        buffer.append("     ");
        buffer.trim();
        assertEquals("", buffer.toString());
    }

    // ==================== ReadBetween Methods Tests ====================

    @Test
    void testReadBetweenStrings() {
        buffer.append("Start[Content]End");
        String result = buffer.readBetween("[", "]", 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenStringsStartNull() {
        buffer.append("Content]End");
        String result = buffer.readBetween(null, "]", 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenStringsEndNull() {
        buffer.append("Start[Content");
        String result = buffer.readBetween("[", null, 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenStringsNotFound() {
        buffer.append("Hello World");
        String result = buffer.readBetween("[", "]", 0);
        assertNull(result);
    }

    @Test
    void testReadBetweenStringsEndNotFound() {
        buffer.append("Start[Content");
        String result = buffer.readBetween("[", "]", 0);
        assertNull(result);
    }

    @Test
    void testReadBetweenStringsFromIndex() {
        buffer.append("[Skip]Start[Content]End");
        String result = buffer.readBetween("[", "]", 6);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenChars() {
        buffer.append("Start(Content)End");
        String result = buffer.readBetween('(', ')', 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenCharsStartZero() {
        buffer.append("Content)End");
        String result = buffer.readBetween((char) 0, ')', 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenCharsEndZero() {
        buffer.append("Start(Content");
        String result = buffer.readBetween('(', (char) 0, 0);
        assertEquals("Content", result);
    }

    @Test
    void testReadBetweenCharsNotFound() {
        buffer.append("Hello World");
        String result = buffer.readBetween('(', ')', 0);
        assertNull(result);
    }

    // ==================== ReplaceBetween Methods Tests ====================

    @Test
    void testReplaceBetweenStrings() {
        buffer.append("Start[OldContent]End");
        String replaced = buffer.replaceBetween("NewContent", "[", "]", 0);
        assertEquals("OldContent", replaced);
        assertEquals("Start[NewContent]End", buffer.toString());
    }

    @Test
    void testReplaceBetweenStringsStartNull() {
        buffer.append("OldContent]End");
        String replaced = buffer.replaceBetween("NewContent", null, "]", 0);
        assertEquals("OldContent", replaced);
        assertEquals("NewContent]End", buffer.toString());
    }

    @Test
    void testReplaceBetweenStringsEndNull() {
        buffer.append("Start[OldContent");
        String replaced = buffer.replaceBetween("NewContent", "[", null, 0);
        assertEquals("OldContent", replaced);
        assertEquals("Start[NewContent", buffer.toString());
    }

    @Test
    void testReplaceBetweenStringsNotFound() {
        buffer.append("Hello World");
        String replaced = buffer.replaceBetween("New", "[", "]", 0);
        assertNull(replaced);
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testReplaceBetweenChars() {
        buffer.append("Start(OldContent)End");
        String replaced = buffer.replaceBetween("NewContent", '(', ')', 0);
        assertEquals("OldContent", replaced);
        assertEquals("Start(NewContent)End", buffer.toString());
    }

    @Test
    void testReplaceBetweenCharsStartZero() {
        buffer.append("OldContent)End");
        String replaced = buffer.replaceBetween("NewContent", (char) 0, ')', 0);
        assertEquals("OldContent", replaced);
        assertEquals("NewContent)End", buffer.toString());
    }

    @Test
    void testReplaceBetweenCharsEndZero() {
        buffer.append("Start(OldContent");
        String replaced = buffer.replaceBetween("NewContent", '(', (char) 0, 0);
        assertEquals("OldContent", replaced);
        assertEquals("Start(NewContent", buffer.toString());
    }

    @Test
    void testReplaceBetweenCharsNotFound() {
        buffer.append("Hello World");
        String replaced = buffer.replaceBetween("New", '(', ')', 0);
        assertNull(replaced);
        assertEquals("Hello World", buffer.toString());
    }

    // ==================== IndexOfNth Methods Tests ====================

    @Test
    void testIndexOfNthString() {
        buffer.append("Hello World Hello World Hello");
        assertEquals(12, buffer.indexOfNth("Hello", 0, 2));
    }

    @Test
    void testIndexOfNthStringFirst() {
        buffer.append("Hello World Hello");
        assertEquals(0, buffer.indexOfNth("Hello", 0, 1));
    }

    @Test
    void testIndexOfNthStringNotEnoughOccurrences() {
        buffer.append("Hello World Hello");
        assertEquals(-1, buffer.indexOfNth("Hello", 0, 5));
    }

    @Test
    void testIndexOfNthStringZeroOccurrence() {
        buffer.append("Hello World");
        assertEquals(-1, buffer.indexOfNth("Hello", 0, 0));
    }

    @Test
    void testIndexOfNthStringNegativeOccurrence() {
        buffer.append("Hello World");
        assertEquals(-1, buffer.indexOfNth("Hello", 0, -1));
    }

    @Test
    void testIndexOfNth() {
        buffer.append("Hello World Hello");
        // 'l' appears at positions: 2, 3, 9, 14, 15
        assertEquals(9, buffer.indexOfNth('l', 0, 17, 3));
    }

    @Test
    void testIndexOfNthCharFirst() {
        buffer.append("Hello");
        assertEquals(2, buffer.indexOfNth('l', 0, 5, 1));
    }

    @Test
    void testIndexOfNthCharNotEnoughOccurrences() {
        buffer.append("Hello");
        // Only 2 'l's at positions 2 and 3, requesting 5th returns last found (3)
        assertEquals(3, buffer.indexOfNth('l', 0, 5, 5));
    }

    @Test
    void testIndexOfNthCharZeroOccurrence() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOfNth('l', 0, 5, 0));
    }

    @Test
    void testIndexOfNthCharNegativeFromIndex() {
        buffer.append("Hello");
        assertEquals(2, buffer.indexOfNth('l', -1, 5, 1));
    }

    @Test
    void testIndexOfNthCharEndIndexExceedsLength() {
        buffer.append("Hello");
        assertEquals(2, buffer.indexOfNth('l', 0, 100, 1));
    }

    // ==================== RegionMatches Methods Tests ====================

    @Test
    void testRegionMatches() {
        buffer.append("Hello World");
        assertTrue(buffer.regionMatches(0, "Hello", 0, 5));
    }

    @Test
    void testRegionMatchesPartial() {
        buffer.append("Hello World");
        assertTrue(buffer.regionMatches(6, "World", 0, 5));
    }

    @Test
    void testRegionMatchesNoMatch() {
        buffer.append("Hello World");
        assertFalse(buffer.regionMatches(0, "World", 0, 5));
    }

    @Test
    void testRegionMatchesNegativeOffset() {
        buffer.append("Hello");
        assertFalse(buffer.regionMatches(-1, "Hello", 0, 5));
    }

    @Test
    void testRegionMatchesOffsetExceedsLength() {
        buffer.append("Hello");
        assertFalse(buffer.regionMatches(10, "Hello", 0, 5));
    }

    @Test
    void testRegionMatchesLengthExceeds() {
        buffer.append("Hello");
        assertFalse(buffer.regionMatches(0, "Hello", 0, 10));
    }

    @Test
    void testRegionMatchesIgnoreCase() {
        buffer.append("Hello World");
        assertTrue(buffer.regionMatches(true, 0, "hello", 0, 5));
    }

    @Test
    void testRegionMatchesIgnoreCaseMixed() {
        buffer.append("Hello World");
        assertTrue(buffer.regionMatches(true, 6, "WORLD", 0, 5));
    }

    @Test
    void testRegionMatchesIgnoreCaseFalse() {
        buffer.append("Hello World");
        assertFalse(buffer.regionMatches(false, 0, "hello", 0, 5));
    }

    @Test
    void testRegionMatchesIgnoreCaseNoMatch() {
        buffer.append("Hello World");
        assertFalse(buffer.regionMatches(true, 0, "Goodbye", 0, 5));
    }

    @Test
    void testRegionMatchesIgnoreCaseNegativeOffset() {
        buffer.append("Hello");
        assertFalse(buffer.regionMatches(true, -1, "Hello", 0, 5));
    }

    @Test
    void testRegionMatchesPartialOtherString() {
        buffer.append("Hello World");
        assertTrue(buffer.regionMatches(0, "HelloXXX", 0, 5));
    }

    @Test
    void testRegionMatchesEmptyLength() {
        buffer.append("Hello");
        assertTrue(buffer.regionMatches(0, "World", 0, 0));
    }

    // ==================== Utility Methods Tests ====================

    @Test
    void testAppendNewLine() {
        buffer.append("Hello");
        buffer.appendNewLine();
        assertEquals("Hello\n", buffer.toString());
    }

    @Test
    void testAppendNewLineMultiple() {
        buffer.append("Line1");
        buffer.appendNewLine();
        buffer.append("Line2");
        buffer.appendNewLine();
        assertEquals("Line1\nLine2\n", buffer.toString());
    }

    @Test
    void testAppendSpace() {
        buffer.append("Hello");
        buffer.appendSpace();
        buffer.append("World");
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testAppendSpaceMultiple() {
        buffer.append("A");
        buffer.appendSpace();
        buffer.append("B");
        buffer.appendSpace();
        buffer.append("C");
        assertEquals("A B C", buffer.toString());
    }

    @Test
    void testToString() {
        buffer.append("Hello World");
        String result = buffer.toString();
        assertEquals("Hello World", result);
        assertNotSame(buffer.getValue(), result.toCharArray());
    }

    @Test
    void testToStringEmpty() {
        assertEquals("", buffer.toString());
    }

    @Test
    void testGetValueReturnsInternalArray() {
        buffer.append("Hello");
        char[] value = buffer.getValue();
        assertNotNull(value);
        assertTrue(value.length >= buffer.length());
    }

    @Test
    void testSetSharedAndCopyInteraction() {
        buffer.append("Hello");
        buffer.setShared();
        // Modifying after setShared should trigger copy
        buffer.setCharAt(0, 'h');
        assertEquals("hello", buffer.toString());
    }

    @Test
    void testCombinedOperations() {
        buffer.append("  Start  ")
              .trim()
              .append(" Middle ")
              .trim()
              .appendSpace()
              .append("End")
              .appendNewLine();
        assertEquals("Start Middle End\n", buffer.toString());
    }

    @Test
    void testComplexReplaceAndSearch() {
        buffer.append("apple,banana,apple,cherry");
        buffer.replace("apple", "orange");
        assertEquals("orange,banana,orange,cherry", buffer.toString());
        assertEquals(2, buffer.countOf("orange"));
        assertEquals(14, buffer.indexOf("orange", 7));
    }

    @Test
    void testMultipleTrimsAndOperations() {
        buffer.append("...Hello...World...");
        buffer.leftTrim('.');
        buffer.rightTrim('.');
        assertEquals("Hello...World", buffer.toString());
    }

    @Test
    void testReverseAfterOperations() {
        buffer.append("Hello");
        buffer.appendSpace();
        buffer.append("World");
        buffer.reverse();
        assertEquals("dlroW olleH", buffer.toString());
    }

    @Test
    void testSubstringAndAppend() {
        buffer.append("Hello World");
        String sub = buffer.substring(6, 11);
        buffer.appendSpace();
        buffer.append(sub);
        assertEquals("Hello World World", buffer.toString());
    }

    @Test
    void testDeleteAndInsert() {
        buffer.append("Hello World");
        buffer.delete(5, 11);
        buffer.insert(5, " Java");
        assertEquals("Hello Java", buffer.toString());
    }

    @Test
    void testClearAndReuse() {
        buffer.append("Hello World");
        buffer.clear();
        assertEquals(0, buffer.length());
        buffer.append("New Content");
        assertEquals("New Content", buffer.toString());
    }

    @Test
    void testCapacityManagementWithLargeString() {
        String large = "A".repeat(1000);
        buffer.append(large);
        assertEquals(1000, buffer.length());
        assertTrue(buffer.capacity() >= 1000);
    }
}
