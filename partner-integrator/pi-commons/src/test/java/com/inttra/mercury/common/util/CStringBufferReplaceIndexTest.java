package com.inttra.mercury.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CStringBuffer - Batch 2
 * Tests covering: replace, substring, insert, reverse, instance indexOf/lastIndexOf methods
 */
class CStringBufferReplaceIndexTest {

    private CStringBuffer buffer;

    @BeforeEach
    void setUp() {
        buffer = new CStringBuffer();
    }

    // ==================== Replace Methods Tests ====================

    @Test
    void testReplaceWithString() {
        buffer.append("Hello World");
        buffer.replace(6, 11, "Java");
        assertEquals("Hello Java", buffer.toString());
        assertEquals(10, buffer.length());
    }

    @Test
    void testReplaceWithStringExpandsBuffer() {
        buffer.append("Hi");
        buffer.replace(0, 2, "HelloWorld");
        assertEquals("HelloWorld", buffer.toString());
        assertEquals(10, buffer.length());
    }

    @Test
    void testReplaceWithStringNegativeStartThrowsException() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace(-1, 2, "new"));
    }

    @Test
    void testReplaceWithStringStartGreaterThanEndThrowsException() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace(3, 1, "new"));
    }

    @Test
    void testReplaceWithStringEndExceedsLength() {
        buffer.append("test");
        buffer.replace(2, 100, "st");
        assertEquals("test", buffer.toString());
    }

    @Test
    void testReplaceCharWithChar() {
        buffer.append("Hello World");
        buffer.replace('o', 'a');
        assertEquals("Hella Warld", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharSameChar() {
        buffer.append("Hello");
        buffer.replace('o', 'o');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharInRange() {
        buffer.append("Hello World");
        buffer.replace('o', 'a', 0, 5);
        assertEquals("Hella World", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharInvalidFromIndex() {
        buffer.append("Hello");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace('o', 'a', 10, 5));
    }

    @Test
    void testReplaceCharWithCharNegativeToIndex() {
        buffer.append("Hello");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace('o', 'a', 0, -1));
    }

    @Test
    void testReplaceCharWithCharAdjustsToIndex() {
        buffer.append("Hello");
        buffer.replace('l', 'x', 0, 100);
        assertEquals("Hexxo", buffer.toString());
    }

    @Test
    void testReplaceStringWithString() {
        buffer.append("Hello World World");
        buffer.replace("World", "Java");
        assertEquals("Hello Java Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringFromIndex() {
        buffer.append("Hello World World");
        buffer.replace("World", "Java", 7);
        assertEquals("Hello World Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringInRange() {
        buffer.append("Hello World World World");
        // First World at 6, second at 12, third at 18
        // After replacing first: "Hello Java World World" (second now at 11, third at 17)
        // After replacing second: "Hello Java Java World" (third now at 16)
        // toIndex is checked against original positions, so replacement continues
        buffer.replace("World", "Java", 0, 17);
        assertEquals("Hello Java Java Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringEmptyOld() {
        buffer.append("Hello");
        buffer.replace("", "X");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringSameStrings() {
        buffer.append("Hello");
        buffer.replace("Hello", "Hello");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringNullNew() {
        buffer.append("Hello World");
        buffer.replace("World", null);
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testReplaceWithInputStream() throws IOException {
        buffer.append("Hello World");
        InputStream is = new ByteArrayInputStream("Java".getBytes());
        buffer.replace(6, 11, is, 4);
        assertEquals("Hello Java", buffer.toString());
    }

    @Test
    void testReplaceWithInputStreamShortStream() throws IOException {
        buffer.append("Hello World");
        InputStream is = new ByteArrayInputStream("X".getBytes());
        buffer.replace(6, 11, is, 4);
        assertEquals("Hello X", buffer.toString());
    }

    @Test
    void testReplaceWithInputStreamNegativeStartThrowsException() {
        InputStream is = new ByteArrayInputStream("test".getBytes());
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace(-1, 0, is, 4));
    }

    @Test
    void testReplaceWithInputStreamStartGreaterThanEndThrowsException() {
        buffer.append("test");
        InputStream is = new ByteArrayInputStream("new".getBytes());
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.replace(3, 1, is, 3));
    }

    // ==================== Substring Methods Tests ====================

    @Test
    void testSubstringFromStart() {
        buffer.append("Hello World");
        assertEquals("World", buffer.substring(6));
    }

    @Test
    void testSubstringWithRange() {
        buffer.append("Hello World");
        assertEquals("Hello", buffer.substring(0, 5));
    }

    @Test
    void testSubstringNegativeStartThrowsException() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.substring(-1, 2));
    }

    @Test
    void testSubstringEndExceedsLengthThrowsException() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.substring(0, 10));
    }

    @Test
    void testSubstringStartGreaterThanEndThrowsException() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.substring(3, 1));
    }

    @Test
    void testSubstringToDestination() {
        buffer.append("Hello World");
        CStringBuffer dest = new CStringBuffer();
        CStringBuffer result = buffer.substring(6, 11, dest);
        assertEquals("World", dest.toString());
        assertSame(dest, result);
    }

    @Test
    void testSubstringToDestinationInvalidRange() {
        buffer.append("test");
        CStringBuffer dest = new CStringBuffer();
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.substring(5, 10, dest));
    }

    // ==================== Insert Methods Tests ====================

    @Test
    void testInsertCharArray() {
        buffer.append("Hello");
        char[] chars = "World".toCharArray();
        buffer.insert(5, chars);
        assertEquals("HelloWorld", buffer.toString());
    }

    @Test
    void testInsertCharArrayWithOffset() {
        buffer.append("Hello");
        char[] chars = "123World789".toCharArray();
        buffer.insert(5, chars, 3, 5);
        assertEquals("HelloWorld", buffer.toString());
    }

    @Test
    void testInsertCharArrayInvalidIndex() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.insert(10, new char[]{'a'}));
    }

    @Test
    void testInsertCharArrayNegativeOffset() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.insert(0, new char[]{'a'}, -1, 1));
    }

    @Test
    void testInsertCharArrayNegativeLength() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.insert(0, new char[]{'a'}, 0, -1));
    }

    @Test
    void testInsertObject() {
        buffer.append("Hello");
        buffer.insert(5, Integer.valueOf(42));
        assertEquals("Hello42", buffer.toString());
    }

    @Test
    void testInsertObjectAtBeginning() {
        buffer.append("World");
        buffer.insert(0, "Hello");
        assertEquals("HelloWorld", buffer.toString());
    }

    @Test
    void testInsertInputStream() throws IOException {
        buffer.append("Hello");
        InputStream is = new ByteArrayInputStream("World".getBytes());
        buffer.insert(5, is, 5);
        assertEquals("HelloWorld", buffer.toString());
    }

    @Test
    void testInsertInputStreamShortStream() throws IOException {
        buffer.append("Hello");
        InputStream is = new ByteArrayInputStream("12".getBytes());
        buffer.insert(5, is, 5);
        assertEquals("Hello12", buffer.toString());
    }

    @Test
    void testInsertInputStreamInvalidOffset() {
        InputStream is = new ByteArrayInputStream("test".getBytes());
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.insert(10, is, 4));
    }

    @Test
    void testInsertString() {
        buffer.append("Hello");
        buffer.insert(5, " World");
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testInsertStringNull() {
        buffer.append("Hello");
        buffer.insert(5, (String) null);
        assertEquals("Hellonull", buffer.toString());
    }

    @Test
    void testInsertStringInvalidOffset() {
        buffer.append("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.insert(-1, "new"));
    }

    @Test
    void testInsertBoolean() {
        buffer.append("Value:");
        buffer.insert(6, true);
        assertEquals("Value:true", buffer.toString());
    }

    @Test
    void testInsertChar() {
        buffer.append("Helo");
        buffer.insert(2, 'l');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testInsertInt() {
        buffer.append("Number:");
        buffer.insert(7, 42);
        assertEquals("Number:42", buffer.toString());
    }

    @Test
    void testInsertLong() {
        buffer.append("Value:");
        buffer.insert(6, 123456789L);
        assertEquals("Value:123456789", buffer.toString());
    }

    @Test
    void testInsertFloat() {
        buffer.append("Pi:");
        buffer.insert(3, 3.14f);
        assertEquals("Pi:3.14", buffer.toString());
    }

    @Test
    void testInsertDouble() {
        buffer.append("E:");
        buffer.insert(2, 2.718);
        assertEquals("E:2.718", buffer.toString());
    }

    // ==================== Reverse Method Tests ====================

    @Test
    void testReverse() {
        buffer.append("Hello");
        buffer.reverse();
        assertEquals("olleH", buffer.toString());
    }

    @Test
    void testReverseEmptyBuffer() {
        buffer.reverse();
        assertEquals("", buffer.toString());
    }

    @Test
    void testReverseSingleChar() {
        buffer.append("A");
        buffer.reverse();
        assertEquals("A", buffer.toString());
    }

    @Test
    void testReverseEvenLength() {
        buffer.append("abcd");
        buffer.reverse();
        assertEquals("dcba", buffer.toString());
    }

    @Test
    void testReverseOddLength() {
        buffer.append("abc");
        buffer.reverse();
        assertEquals("cba", buffer.toString());
    }

    // ==================== Instance indexOf Methods Tests ====================

    @Test
    void testIndexOfChar() {
        buffer.append("Hello World");
        assertEquals(4, buffer.indexOf('o'));
    }

    @Test
    void testIndexOfCharNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOf('x'));
    }

    @Test
    void testIndexOfCharFromIndex() {
        buffer.append("Hello World");
        assertEquals(7, buffer.indexOf('o', 5));
    }

    @Test
    void testIndexOfCharFromIndexNegative() {
        buffer.append("Hello");
        assertEquals(4, buffer.indexOf('o', -1));
    }

    @Test
    void testIndexOfCharFromIndexExceedsLength() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOf('o', 10));
    }

    @Test
    void testIndexOfCharInRange() {
        buffer.append("Hello World");
        assertEquals(4, buffer.indexOf('o', 0, 5));
    }

    @Test
    void testIndexOfCharInRangeNotFound() {
        buffer.append("Hello World");
        assertEquals(-1, buffer.indexOf('o', 5, 7));
    }

    @Test
    void testCountOfChar() {
        buffer.append("Hello World");
        assertEquals(3, buffer.countOf('l'));
    }

    @Test
    void testCountOfCharNotFound() {
        buffer.append("Hello");
        assertEquals(0, buffer.countOf('x'));
    }

    @Test
    void testCountOfCharInRange() {
        buffer.append("Hello World");
        assertEquals(2, buffer.countOf('l', 0, 5));
    }

    @Test
    void testIndexOfCharArray() {
        buffer.append("Hello World");
        assertEquals(1, buffer.indexOf(new char[]{'e', 'a', 'i'}, 0));
    }

    @Test
    void testIndexOfCharArrayNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOf(new char[]{'x', 'y', 'z'}, 0));
    }

    @Test
    void testIndexOfCharArrayInRange() {
        buffer.append("Hello World");
        assertEquals(7, buffer.indexOf(new char[]{'o'}, 5, 10));
    }

    @Test
    void testIndexOfStringArray() {
        buffer.append("Hello World");
        assertEquals(0, buffer.indexOf(new String[]{"Hi", "Hello"}));
    }

    @Test
    void testIndexOfStringArrayFromIndex() {
        buffer.append("Hello World Hello");
        assertEquals(12, buffer.indexOf(new String[]{"Hello"}, 6));
    }

    @Test
    void testIndexOfStringArrayInRange() {
        buffer.append("Hello World Hello");
        assertEquals(0, buffer.indexOf(new String[]{"Hello", "World"}, 0, 11));
    }

    @Test
    void testIndexOfStringArrayNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOf(new String[]{"Goodbye", "Bye"}));
    }

    @Test
    void testIndexOfCharWithEscapeChar() {
        buffer.append("a\\bc");
        assertEquals(3, buffer.indexOf('c', '\\'));
    }

    @Test
    void testIndexOfCharWithEscapeCharEscaped() {
        buffer.append("a\\\\bc");
        assertEquals(1, buffer.indexOf('\\', '\\', 0));
    }

    @Test
    void testIndexOfCharWithEscapeCharInRange() {
        buffer.append("abc\\d");
        assertEquals(-1, buffer.indexOf('d', '\\', 0, 6));
    }

    @Test
    void testIndexOfStringWithEscapeChar() {
        buffer.append("Hello\\WorldWorld");
        assertEquals(11, buffer.indexOf("World", '\\', 0));
    }

    @Test
    void testIndexOfStringWithEscapeCharInRange() {
        buffer.append("Hello\\WorldWorld");
        assertEquals(11, buffer.indexOf("World", '\\', 0, 16));
    }

    @Test
    void testIndexOfString() {
        buffer.append("Hello World");
        assertEquals(6, buffer.indexOf("World"));
    }

    @Test
    void testIndexOfStringNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.indexOf("Goodbye"));
    }

    @Test
    void testIndexOfStringFromIndex() {
        buffer.append("Hello World World");
        assertEquals(12, buffer.indexOf("World", 7));
    }

    @Test
    void testIndexOfStringInRange() {
        buffer.append("Hello World World");
        assertEquals(6, buffer.indexOf("World", 0, 11));
    }

    @Test
    void testCountOfString() {
        buffer.append("Hello Hello Hello");
        assertEquals(3, buffer.countOf("Hello"));
    }

    @Test
    void testCountOfStringFromIndex() {
        buffer.append("Hello Hello Hello");
        assertEquals(2, buffer.countOf("Hello", 6));
    }

    @Test
    void testCountOfStringInRange() {
        buffer.append("Hello Hello Hello");
        assertEquals(2, buffer.countOf("Hello", 0, 12));
    }

    @Test
    void testCountOfStringArray() {
        buffer.append("Hello World Hello");
        assertEquals(3, buffer.countOf(new String[]{"Hello", "World"}));
    }

    @Test
    void testCountOfStringArrayFromIndex() {
        buffer.append("Hello World Hello");
        assertEquals(2, buffer.countOf(new String[]{"Hello", "World"}, 6));
    }

    @Test
    void testCountOfStringArrayInRange() {
        buffer.append("Hello World Hello");
        assertEquals(2, buffer.countOf(new String[]{"Hello", "World"}, 0, 11));
    }

    // ==================== Instance lastIndexOf Methods Tests ====================

    @Test
    void testLastIndexOfString() {
        buffer.append("Hello World World");
        assertEquals(12, buffer.lastIndexOf("World"));
    }

    @Test
    void testLastIndexOfStringFromIndex() {
        buffer.append("Hello World World");
        assertEquals(6, buffer.lastIndexOf("World", 11));
    }

    @Test
    void testLastIndexOfStringNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.lastIndexOf("Goodbye"));
    }

    @Test
    void testLastIndexOfStringWithEscapeChar() {
        buffer.append("Hello\\WorldWorld");
        assertEquals(11, buffer.lastIndexOf("World", '\\', 16));
    }

    @Test
    void testLastIndexOfChar() {
        buffer.append("Hello World");
        assertEquals(7, buffer.lastIndexOf('o'));
    }

    @Test
    void testLastIndexOfCharFromIndex() {
        buffer.append("Hello World");
        assertEquals(4, buffer.lastIndexOf('o', 6));
    }

    @Test
    void testLastIndexOfCharNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.lastIndexOf('x'));
    }

    @Test
    void testLastIndexOfCharInRange() {
        buffer.append("Hello World");
        assertEquals(7, buffer.lastIndexOf('o', 10, 2));
    }

    @Test
    void testLastIndexOfCharArray() {
        buffer.append("Hello World");
        assertEquals(10, buffer.lastIndexOf(new char[]{'d', 'x'}, 10));
    }

    @Test
    void testLastIndexOfCharArrayInRange() {
        buffer.append("Hello World");
        assertEquals(7, buffer.lastIndexOf(new char[]{'o'}, 10, 2));
    }

    @Test
    void testLastIndexOfCharArrayNotFound() {
        buffer.append("Hello");
        assertEquals(-1, buffer.lastIndexOf(new char[]{'x', 'y'}, 5));
    }

    // ==================== Delete Utility Methods Tests ====================

    @Test
    void testDeleteChar() {
        buffer.append("Hello");
        buffer.delete('l');
        assertEquals("Heo", buffer.toString());
    }

    @Test
    void testDeleteCharFromStart() {
        buffer.append("Hello World");
        buffer.delete('o', 5);
        assertEquals("Hello Wrld", buffer.toString());
    }

    @Test
    void testDeleteCharNotFound() {
        buffer.append("Hello");
        buffer.delete('x');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testDeleteString() {
        buffer.append("Hello World World");
        buffer.delete("World");
        assertEquals("Hello  ", buffer.toString());
    }

    @Test
    void testDeleteStringFromStart() {
        buffer.append("Hello World World");
        buffer.delete("World", 7);
        assertEquals("Hello World ", buffer.toString());
    }

    @Test
    void testDeleteStringNotFound() {
        buffer.append("Hello");
        buffer.delete("Goodbye");
        assertEquals("Hello", buffer.toString());
    }
}
