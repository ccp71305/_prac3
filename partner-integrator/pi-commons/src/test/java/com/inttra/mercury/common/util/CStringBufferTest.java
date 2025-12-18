package com.inttra.mercury.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Comprehensive test suite for CStringBuffer class
 * Part 1: Constructors, basic operations, and capacity management
 */
class CStringBufferTest {

    // Test Constructors
    @Test
    void testDefaultConstructor() {
        CStringBuffer buffer = new CStringBuffer();
        assertNotNull(buffer);
        assertEquals(0, buffer.length());
        assertEquals(16, buffer.capacity());
    }

    @Test
    void testConstructorWithLength() {
        CStringBuffer buffer = new CStringBuffer(50);
        assertEquals(0, buffer.length());
        assertEquals(50, buffer.capacity());
    }

    @Test
    void testConstructorWithLengthAndExpandFactor() {
        CStringBuffer buffer = new CStringBuffer(30, 1.5);
        assertEquals(0, buffer.length());
        assertEquals(30, buffer.capacity());
    }

    @Test
    void testConstructorWithString() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(5, buffer.length());
        assertEquals("Hello", buffer.toString());
        assertEquals(21, buffer.capacity()); // 5 + 16
    }

    @Test
    void testConstructorWithStringAndExpandFactor() {
        CStringBuffer buffer = new CStringBuffer("Test", 1.2);
        assertEquals(4, buffer.length());
        assertEquals("Test", buffer.toString());
    }

    @Test
    void testConstructorWithCharArray() {
        char[] chars = {'a', 'b', 'c'};
        CStringBuffer buffer = new CStringBuffer(chars);
        assertEquals(3, buffer.length());
        assertEquals("abc", buffer.toString());
    }

    @Test
    void testConstructorWithCharArrayAndInitSize() {
        char[] chars = {'x', 'y', 'z'};
        CStringBuffer buffer = new CStringBuffer(chars, 10);
        assertEquals(3, buffer.length());
        assertEquals("xyz", buffer.toString());
        assertEquals(13, buffer.capacity()); // 3 + 10
    }

    // Test setExpandFactor
    @Test
    void testSetExpandFactorGreaterThan1() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(1.5);
        // Factor > 1.0 should be set to 2.0
        buffer.append("test");
        assertNotNull(buffer);
    }

    @Test
    void testSetExpandFactorLessThan01() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(0.05);
        // Factor < 0.1 should be set to 1.1
        buffer.append("test");
        assertNotNull(buffer);
    }

    @Test
    void testSetExpandFactorNormal() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(0.5);
        // Factor should be set to 0.5 + 1 = 1.5
        buffer.append("test");
        assertNotNull(buffer);
    }

    // Test length and capacity
    @Test
    void testLength() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(5, buffer.length());
    }

    @Test
    void testCapacity() {
        CStringBuffer buffer = new CStringBuffer(100);
        assertEquals(100, buffer.capacity());
    }

    // Test ensureCapacity - tests private expandCapacity via public method
    @Test
    void testEnsureCapacity() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.ensureCapacity(50);
        assertTrue(buffer.capacity() >= 50);
    }

    @Test
    void testEnsureCapacityNoChange() {
        CStringBuffer buffer = new CStringBuffer(50);
        buffer.ensureCapacity(30);
        assertEquals(50, buffer.capacity());
    }

    @Test
    void testIncreaseCapacityBy() {
        CStringBuffer buffer = new CStringBuffer("test");
        int originalLength = buffer.length();
        buffer.increaseCapacityBy(50);
        assertTrue(buffer.capacity() >= originalLength + 50);
    }

    // Test setLength
    @Test
    void testSetLengthIncrease() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setLength(10);
        assertEquals(10, buffer.length());
    }

    @Test
    void testSetLengthDecrease() {
        CStringBuffer buffer = new CStringBuffer("testing");
        buffer.setLength(4);
        assertEquals(4, buffer.length());
        assertEquals("test", buffer.toString());
    }

    @Test
    void testSetLengthNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.setLength(-1));
    }

    // Test charAt
    @Test
    void testCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals('H', buffer.charAt(0));
        assertEquals('e', buffer.charAt(1));
        assertEquals('o', buffer.charAt(4));
    }

    @Test
    void testCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.charAt(-1));
    }

    @Test
    void testCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.charAt(10));
    }

    // Test byteAt
    @Test
    void testByteAt() {
        CStringBuffer buffer = new CStringBuffer("ABC");
        assertEquals((byte) 'A', buffer.byteAt(0));
        assertEquals((byte) 'B', buffer.byteAt(1));
    }

    // Test getChars
    @Test
    void testGetChars() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        char[] dest = new char[5];
        buffer.getChars(6, 11, dest, 0);
        assertEquals("World", new String(dest));
    }

    @Test
    void testGetCharsSrcBeginNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[4];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(-1, 4, dest, 0));
    }

    @Test
    void testGetCharsSrcEndOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[10];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(0, 10, dest, 0));
    }

    @Test
    void testGetCharsSrcBeginGreaterThanSrcEndThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[4];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(3, 1, dest, 0));
    }

    // Test setCharAt - tests private copy() when shared is true
    @Test
    void testSetCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.setCharAt(0, 'h');
        assertEquals("hello", buffer.toString());
    }

    @Test
    void testSetCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.setCharAt(-1, 'x'));
    }

    @Test
    void testSetCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.setCharAt(10, 'x'));
    }

    @Test
    void testSetCharAtWhenShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared(); // Make buffer shared
        buffer.setCharAt(0, 'T'); // Should trigger copy()
        assertEquals('T', buffer.charAt(0));
    }

    // Test append methods
    @Test
    void testAppendObject() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(Integer.valueOf(42));
        assertEquals("42", buffer.toString());
    }

    @Test
    void testAppendCStringBuffer() {
        CStringBuffer buffer1 = new CStringBuffer("Hello");
        CStringBuffer buffer2 = new CStringBuffer(" World");
        buffer1.append(buffer2);
        assertEquals("Hello World", buffer1.toString());
    }

    @Test
    void testAppendCStringBufferNull() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.append((CStringBuffer) null);
        assertEquals("testnull", buffer.toString());
    }

    @Test
    void testAppendString() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append("Hello");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testAppendStringNull() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.append((String) null);
        assertEquals("testnull", buffer.toString());
    }

    @Test
    void testAppendCharArray() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(new char[]{'a', 'b', 'c'});
        assertEquals("abc", buffer.toString());
    }

    @Test
    void testAppendCharArrayWithOffset() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(new char[]{'a', 'b', 'c', 'd', 'e'}, 1, 3);
        assertEquals("bcd", buffer.toString());
    }

    @Test
    void testAppendBoolean() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(true);
        assertEquals("true", buffer.toString());
        
        buffer.clear();
        buffer.append(false);
        assertEquals("false", buffer.toString());
    }

    @Test
    void testAppendChar() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append('X');
        assertEquals("X", buffer.toString());
    }

    @Test
    void testAppendInt() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(123);
        assertEquals("123", buffer.toString());
    }

    @Test
    void testAppendLong() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(123456789L);
        assertEquals("123456789", buffer.toString());
    }

    @Test
    void testAppendFloat() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(3.14f);
        assertTrue(buffer.toString().startsWith("3.14"));
    }

    @Test
    void testAppendDouble() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(2.71828);
        assertTrue(buffer.toString().startsWith("2.71828"));
    }

    // Test delete methods
    @Test
    void testDelete() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.delete(5, 11);
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testDeleteStartNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.delete(-1, 2));
    }

    @Test
    void testDeleteEndGreaterThanLength() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.delete(0, 10); // end is adjusted to count
        assertEquals("", buffer.toString());
    }

    @Test
    void testDeleteStartGreaterThanEndThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.delete(3, 1));
    }

    @Test
    void testDeleteSameStartAndEnd() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.delete(2, 2);
        assertEquals("test", buffer.toString());
    }

    @Test
    void testClear() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.clear();
        assertEquals(0, buffer.length());
    }

    @Test
    void testClearWithZeroInitLength() {
        CStringBuffer buffer = new CStringBuffer(0);
        buffer.append("test");
        buffer.clear();
        assertEquals(0, buffer.length());
    }

    @Test
    void testDeleteCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.deleteCharAt(1);
        assertEquals("Hllo", buffer.toString());
    }

    @Test
    void testDeleteCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.deleteCharAt(-1));
    }

    @Test
    void testDeleteCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.deleteCharAt(10));
    }

    @Test
    void testDeleteCharAtWhenShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared();
        buffer.deleteCharAt(0); // Should trigger copy()
        assertEquals("est", buffer.toString());
    }

    // Test clone
    @Test
    void testClone() {
        CStringBuffer buffer = new CStringBuffer("test");
        CStringBuffer cloned = buffer.clone();
        assertNotSame(buffer, cloned);
        // Verify cloned buffer is independent
        cloned.append("x");
        assertEquals(4, buffer.length());
        assertTrue(cloned.length() > buffer.length());
    }

    // Test getContent
    @Test
    void testGetContent() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] content = buffer.getContent();
        assertNotNull(content);
        assertTrue(content.length >= 4);
    }

    // Test getValue and setShared
    @Test
    void testGetValue() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] value = buffer.getValue();
        assertNotNull(value);
    }

    @Test
    void testSetShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared();
        // Verify it's shared by using setCharAt which triggers copy when shared
        buffer.setCharAt(0, 'T');
        assertEquals('T', buffer.charAt(0));
    }

    // Test toString
    @Test
    void testToString() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testToStringEmptyBuffer() {
        CStringBuffer buffer = new CStringBuffer();
        assertEquals("", buffer.toString());
    }

    // Test getCharBuffer and refreshWithCharBuffer
    @Test
    void testGetCharBuffer() {
        CStringBuffer buffer = new CStringBuffer("test");
        java.nio.CharBuffer charBuffer = buffer.getCharBuffer();
        assertNotNull(charBuffer);
    }

    @Test
    void testRefreshWithCharBuffer() {
        CStringBuffer buffer = new CStringBuffer(10);
        char[] chars = {'a', 'b', 'c'};
        java.nio.CharBuffer charBuffer = java.nio.CharBuffer.wrap(chars);
        buffer.refreshWithCharBuffer(charBuffer, 3);
        assertEquals(3, buffer.length());
    }

    // Test Serializable
    @Test
    void testSerializable() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertTrue(buffer instanceof java.io.Serializable);
    }

    // Test static indexOf method
    @Test
    void testStaticIndexOf() {
        char[] source = "Hello World".toCharArray();
        char[] target = "World".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 0);
        assertEquals(6, index);
    }

    @Test
    void testStaticIndexOfNotFound() {
        char[] source = "Hello World".toCharArray();
        char[] target = "xyz".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 0);
        assertEquals(-1, index);
    }

    @Test
    void testStaticIndexOfFromIndexGreaterThanSourceCount() {
        char[] source = "Hello".toCharArray();
        char[] target = "lo".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 10);
        assertEquals(-1, index);
    }

    @Test
    void testStaticIndexOfFromIndexNegative() {
        char[] source = "Hello".toCharArray();
        char[] target = "He".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, -5);
        assertEquals(0, index);
    }

    @Test
    void testStaticIndexOfEmptyTarget() {
        char[] source = "Hello".toCharArray();
        char[] target = new char[0];
        int index = CStringBuffer.indexOf(source, source.length, target, 0, 2);
        assertEquals(2, index);
    }

    // Test static lastIndexOf method
    @Test
    void testStaticLastIndexOf() {
        char[] source = "Hello World World".toCharArray();
        char[] target = "World".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, source.length - 1);
        assertEquals(12, index);
    }

    @Test
    void testStaticLastIndexOfFromIndexNegative() {
        char[] source = "Hello".toCharArray();
        char[] target = "He".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, -1);
        assertEquals(-1, index);
    }

    @Test
    void testStaticLastIndexOfFromIndexGreaterThanRightIndex() {
        char[] source = "Hello".toCharArray();
        char[] target = "lo".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, 100);
        assertEquals(3, index);
    }

    @Test
    void testStaticLastIndexOfEmptyTarget() {
        char[] source = "Hello".toCharArray();
        char[] target = new char[0];
        int index = CStringBuffer.lastIndexOf(source, source.length, target, 0, 2);
        assertEquals(2, index);
    }

    @Test
    void testStaticLastIndexOfNotFound() {
        char[] source = "Hello".toCharArray();
        char[] target = "xyz".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, source.length - 1);
        assertEquals(-1, index);
    }

    // ==================== Insert Methods Tests ====================

    @Test
    void testInsertCharArrayWithOffset() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.insert(5, new char[]{'_', 'X', 'Y', 'Z', '_'}, 1, 3);
        assertEquals("HelloXYZ World", buffer.toString());
    }

    @Test
    void testInsertCharArrayWithOffsetNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.insert(-1, new char[]{'a'}, 0, 1));
    }

    @Test
    void testInsertCharArrayWithOffsetInvalidRangeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.insert(0, new char[]{'a', 'b'}, 1, 3));
    }

    @Test
    void testInsertObject() {
        CStringBuffer buffer = new CStringBuffer("Value: ");
        buffer.insert(7, Integer.valueOf(42));
        assertEquals("Value: 42", buffer.toString());
    }

    @Test
    void testInsertObjectNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.insert(-1, "obj"));
    }

    @Test
    void testInsertString() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.insert(6, "Beautiful ");
        assertEquals("Hello Beautiful World", buffer.toString());
    }

    @Test
    void testInsertStringNull() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.insert(2, (String) null);
        assertEquals("tenullst", buffer.toString());
    }

    @Test
    void testInsertCharArray() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.insert(5, new char[]{' ', 'W', 'o', 'r', 'l', 'd'});
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testInsertBoolean() {
        CStringBuffer buffer = new CStringBuffer("Value: ");
        buffer.insert(7, true);
        assertEquals("Value: true", buffer.toString());
    }

    @Test
    void testInsertChar() {
        CStringBuffer buffer = new CStringBuffer("Hllo");
        buffer.insert(1, 'e');
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testInsertInt() {
        CStringBuffer buffer = new CStringBuffer("Result: ");
        buffer.insert(8, 123);
        assertEquals("Result: 123", buffer.toString());
    }

    @Test
    void testInsertLong() {
        CStringBuffer buffer = new CStringBuffer("ID: ");
        buffer.insert(4, 123456789L);
        assertEquals("ID: 123456789", buffer.toString());
    }

    @Test
    void testInsertFloat() {
        CStringBuffer buffer = new CStringBuffer("Pi: ");
        buffer.insert(4, 3.14f);
        assertTrue(buffer.toString().startsWith("Pi: 3.14"));
    }

    @Test
    void testInsertDouble() {
        CStringBuffer buffer = new CStringBuffer("E: ");
        buffer.insert(3, 2.71828);
        assertTrue(buffer.toString().startsWith("E: 2.71828"));
    }

    // ==================== Replace Methods Tests ====================

    @Test
    void testReplaceWithString() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.replace(6, 11, "Java");
        assertEquals("Hello Java", buffer.toString());
    }

    @Test
    void testReplaceWithStringExpanding() {
        CStringBuffer buffer = new CStringBuffer("Hi");
        buffer.replace(0, 2, "Hello World");
        assertEquals("Hello World", buffer.toString());
    }

    @Test
    void testReplaceCharWithChar() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.replace('o', 'O');
        assertEquals("HellO WOrld", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharSameChar() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace('t', 't');
        assertEquals("test", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.replace('o', 'O', 0, 5);
        assertEquals("HellO World", buffer.toString());
    }

    @Test
    void testReplaceCharWithCharFromIndexAdjustment() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace('t', 'T', -1, 4);
        assertEquals("TesT", buffer.toString());
    }

    @Test
    void testReplaceStringWithString() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        buffer.replace("World", "Java");
        assertEquals("Hello Java Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        buffer.replace("World", "Java", 12);
        assertEquals("Hello World Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        buffer.replace("World", "Java", 0, 11);
        // toIndex limits initial search, but after first replacement, all subsequent occurrences are replaced
        assertEquals("Hello Java Java", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringEmptyOldString() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace("", "X");
        assertEquals("test", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringNullNewString() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace("t", null);
        assertEquals("test", buffer.toString());
    }

    @Test
    void testReplaceStringWithStringSameStrings() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.replace("Hello", "Hello");
        assertEquals("Hello", buffer.toString());
    }

    // ==================== Substring Methods Tests ====================

    @Test
    void testSubstringFromStart() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals("World", buffer.substring(6));
    }

    @Test
    void testSubstringWithRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals("World", buffer.substring(6, 11));
    }

    @Test
    void testSubstringNegativeStartThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.substring(-1));
    }

    @Test
    void testSubstringEndGreaterThanLengthThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.substring(0, 10));
    }

    @Test
    void testSubstringStartGreaterThanEndThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.substring(3, 1));
    }

    @Test
    void testSubstringWithDestination() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        CStringBuffer dest = new CStringBuffer();
        buffer.substring(6, 11, dest);
        assertEquals("World", dest.toString());
    }

    // ==================== IndexOf Methods Tests ====================

    @Test
    void testIndexOfChar() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(4, buffer.indexOf('o'));
    }

    @Test
    void testIndexOfCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.indexOf('x'));
    }

    @Test
    void testIndexOfCharFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(7, buffer.indexOf('o', 5));
    }

    @Test
    void testIndexOfCharFromIndexNegative() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(4, buffer.indexOf('o', -1));
    }

    @Test
    void testIndexOfCharInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(4, buffer.indexOf('o', 0, 6));
    }

    @Test
    void testIndexOfCharArray() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(1, buffer.indexOf(new char[]{'a', 'e', 'i'}, 0, 11));
    }

    @Test
    void testIndexOfCharArrayNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.indexOf(new char[]{'x', 'y', 'z'}, 0));
    }

    @Test
    void testIndexOfString() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(6, buffer.indexOf("World"));
    }

    @Test
    void testIndexOfStringNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.indexOf("xyz"));
    }

    @Test
    void testIndexOfStringFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        assertEquals(12, buffer.indexOf("World", 7));
    }

    @Test
    void testIndexOfStringInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        assertEquals(6, buffer.indexOf("World", 0, 11));
    }

    @Test
    void testIndexOfStringArray() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(0, buffer.indexOf(new String[]{"World", "Hello"}));
    }

    @Test
    void testIndexOfStringArrayFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(6, buffer.indexOf(new String[]{"World", "xyz"}, 1));
    }

    @Test
    void testIndexOfStringArrayInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(0, buffer.indexOf(new String[]{"Hello"}, 0, 5));
    }

    @Test
    void testIndexOfStringArrayNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.indexOf(new String[]{"xyz", "abc"}));
    }

    @Test
    void testIndexOfCharWithEscapeChar() {
        CStringBuffer buffer = new CStringBuffer("test\\,value,next");
        assertEquals(11, buffer.indexOf(',', '\\'));
    }

    @Test
    void testIndexOfCharWithEscapeCharFromIndex() {
        CStringBuffer buffer = new CStringBuffer("test\\,value,next");
        assertEquals(11, buffer.indexOf(',', '\\', 0));
    }

    @Test
    void testIndexOfCharWithEscapeCharInRange() {
        CStringBuffer buffer = new CStringBuffer("test\\,value,next");
        assertEquals(11, buffer.indexOf(',', '\\', 0, 16));
    }

    @Test
    void testIndexOfStringWithEscapeChar() {
        CStringBuffer buffer = new CStringBuffer("test\\:value:next");
        assertEquals(11, buffer.indexOf(":", '\\', 0));
    }

    @Test
    void testIndexOfStringWithEscapeCharInRange() {
        CStringBuffer buffer = new CStringBuffer("test\\:value:next");
        assertEquals(11, buffer.indexOf(":", '\\', 0, 16));
    }

    // ==================== LastIndexOf Methods Tests ====================

    @Test
    void testLastIndexOfChar() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(7, buffer.lastIndexOf('o'));
    }

    @Test
    void testLastIndexOfCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.lastIndexOf('x'));
    }

    @Test
    void testLastIndexOfCharFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(4, buffer.lastIndexOf('o', 6));
    }

    @Test
    void testLastIndexOfCharInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(7, buffer.lastIndexOf('o', 10, 5));
    }

    @Test
    void testLastIndexOfCharArray() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(7, buffer.lastIndexOf(new char[]{'o', 'x'}, 10));
    }

    @Test
    void testLastIndexOfCharArrayInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(7, buffer.lastIndexOf(new char[]{'o', 'x'}, 10, 5));
    }

    @Test
    void testLastIndexOfString() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        assertEquals(12, buffer.lastIndexOf("World"));
    }

    @Test
    void testLastIndexOfStringFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World World");
        assertEquals(6, buffer.lastIndexOf("World", 10));
    }

    @Test
    void testLastIndexOfStringNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(-1, buffer.lastIndexOf("xyz"));
    }

    @Test
    void testLastIndexOfStringWithEscapeChar() {
        CStringBuffer buffer = new CStringBuffer("test\\:value:next");
        assertEquals(11, buffer.lastIndexOf(":", '\\', 16));
    }

    // ==================== CountOf Methods Tests ====================

    @Test
    void testCountOfChar() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(2, buffer.countOf('o'));
    }

    @Test
    void testCountOfCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(0, buffer.countOf('x'));
    }

    @Test
    void testCountOfCharInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(1, buffer.countOf('o', 0, 5));
    }

    @Test
    void testCountOfString() {
        CStringBuffer buffer = new CStringBuffer("test test test");
        assertEquals(3, buffer.countOf("test"));
    }

    @Test
    void testCountOfStringFromIndex() {
        CStringBuffer buffer = new CStringBuffer("test test test");
        assertEquals(2, buffer.countOf("test", 5));
    }

    @Test
    void testCountOfStringInRange() {
        CStringBuffer buffer = new CStringBuffer("test test test");
        assertEquals(2, buffer.countOf("test", 0, 10));
    }

    @Test
    void testCountOfStringArray() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(2, buffer.countOf(new String[]{"Hello", "World"}));
    }

    @Test
    void testCountOfStringArrayFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        assertEquals(1, buffer.countOf(new String[]{"World"}, 6));
    }

    @Test
    void testCountOfStringArrayInRange() {
        CStringBuffer buffer = new CStringBuffer("Hello World Hello");
        assertEquals(1, buffer.countOf(new String[]{"Hello"}, 0, 5));
    }

    // ==================== Reverse Test ====================

    @Test
    void testReverse() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.reverse();
        assertEquals("olleH", buffer.toString());
    }

    @Test
    void testReverseWhenShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared();
        buffer.reverse();
        assertEquals("tset", buffer.toString());
    }

    @Test
    void testReverseEmptyBuffer() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.reverse();
        assertEquals("", buffer.toString());
    }

    // ==================== Delete Char Tests ====================

    @Test
    void testDeleteChar() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.delete('o');
        assertEquals("Hell Wrld", buffer.toString());
    }

    @Test
    void testDeleteCharFromIndex() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.delete('o', 5);
        assertEquals("Hello Wrld", buffer.toString());
    }

    // ==================== Additional Edge Cases ====================

    @Test
    void testPackagePrivateConstructor() {
        char[] chars = {'t', 'e', 's', 't'};
        CStringBuffer buffer = new CStringBuffer(chars, 1, 2);
        assertEquals("es", buffer.toString());
    }

    @Test
    void testReadObject() throws Exception {
        // Test serialization/deserialization
        CStringBuffer original = new CStringBuffer("test");
        original.setShared();

        // Write to byte array
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // Read from byte array
        java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(baos.toByteArray());
        java.io.ObjectInputStream ois = new java.io.ObjectInputStream(bais);
        CStringBuffer deserialized = (CStringBuffer) ois.readObject();
        ois.close();

        assertEquals("test", deserialized.toString());
    }

    @Test
    void testExpandCapacityWithUseExpandFactor() {
        CStringBuffer buffer = new CStringBuffer(5, 0.5);
        // Trigger expansion
        buffer.append("This is a long string that will cause expansion");
        assertTrue(buffer.capacity() > 5);
        assertTrue(buffer.toString().equals("This is a long string that will cause expansion"));
    }

    @Test
    void testEnsureCapacityNegativeValue() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.ensureCapacity(-5);
        assertEquals(10, buffer.capacity());
    }

    @Test
    void testByteAtBoundary() {
        CStringBuffer buffer = new CStringBuffer("Test");
        assertEquals((byte) 'T', buffer.byteAt(0));
        assertEquals((byte) 't', buffer.byteAt(3));
    }

    @Test
    void testIndexOfCharFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.indexOf('t', 100));
    }

    @Test
    void testIndexOfCharInRangeEndIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(0, buffer.indexOf('t', 0, 100));
    }

    @Test
    void testCountOfCharFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(0, buffer.countOf('t', 100, 200));
    }

    @Test
    void testCountOfCharInRangeEndIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(2, buffer.countOf('t', 0, 100));
    }

    @Test
    void testIndexOfCharArrayFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.indexOf(new char[]{'t'}, 100, 200));
    }

    @Test
    void testIndexOfStringArrayFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.indexOf(new String[]{"test"}, 100, 200));
    }

    @Test
    void testCountOfStringFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(0, buffer.countOf("test", 100, 200));
    }

    @Test
    void testCountOfStringArrayFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(0, buffer.countOf(new String[]{"test"}, 100, 200));
    }

    @Test
    void testLastIndexOfCharFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(3, buffer.lastIndexOf('t', 100));
    }

    @Test
    void testLastIndexOfCharArrayFromIndexGreaterThanCount() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(3, buffer.lastIndexOf(new char[]{'t'}, 100));
    }

    @Test
    void testReplaceCharInRangeSameChar() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace('t', 't', 0, 4);
        assertEquals("test", buffer.toString());
    }

    @Test
    void testReplaceCharInRangeToIndexGreaterThanLength() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.replace('l', 'L', 0, 100);
        assertEquals("HeLLo", buffer.toString());
    }

    @Test
    void testReplaceStringInRangeInvalidFromIndex() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace("t", "T", -5, 4);
        assertEquals("TesT", buffer.toString());
    }

    @Test
    void testReplaceStringInRangeToIndexGreaterThanLength() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.replace("t", "T", 0, 100);
        assertEquals("TesT", buffer.toString());
    }

    @Test
    void testIndexOfCharWithEscapeCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.indexOf('x', '\\'));
    }

    @Test
    void testIndexOfCharWithEscapeCharAtBeginning() {
        CStringBuffer buffer = new CStringBuffer(",test");
        assertEquals(0, buffer.indexOf(',', '\\'));
    }

    @Test
    void testIndexOfStringWithEscapeCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.indexOf("xyz", '\\', 0));
    }

    @Test
    void testLastIndexOfStringWithEscapeCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertEquals(-1, buffer.lastIndexOf("xyz", '\\', 4));
    }

    @Test
    void testDeleteCharNotFound() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.delete('x');
        assertEquals("test", buffer.toString());
    }

    @Test
    void testConstructorWithNegativeLength() {
        assertThrows(NegativeArraySizeException.class, () -> new CStringBuffer(-1));
    }

    @Test
    void testAppendCharArrayNullPointerException() {
        CStringBuffer buffer = new CStringBuffer();
        assertThrows(NullPointerException.class, () -> buffer.append((char[]) null));
    }

    @Test
    void testInsertCharArrayIndexOutOfBounds() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.insert(10, new char[]{'a'}));
    }

    @Test
    void testReplaceInvalidStartIndex() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.replace(-1, 2, "x"));
    }

    @Test
    void testReplaceStartGreaterThanEnd() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> buffer.replace(3, 1, "x"));
    }

}
